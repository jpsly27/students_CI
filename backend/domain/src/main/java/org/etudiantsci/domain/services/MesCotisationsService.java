package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.ConflitException;
import org.etudiantsci.domain.exceptions.DonneesInvalidesException;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.exceptions.RessourceIntrouvableException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.commun.Valeurs;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.Cumul;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.cotisations.SaisieDeclaration;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.etudiantsci.domain.models.cotisations.StatutSituation;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.ports.driven.CotisationRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.PaiementRepo;
import org.etudiantsci.domain.ports.driver.MesCotisationsPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Cotisations de l'étudiant connecté et déclaration de ses paiements.
 */
@DomaineService
public class MesCotisationsService implements MesCotisationsPort {

    private final CotisationRepo cotisationRepo;
    private final PaiementRepo paiementRepo;
    private final EtudiantRepo etudiantRepo;
    private final GenerateurIdentifiants identifiants;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public MesCotisationsService(CotisationRepo cotisationRepo, PaiementRepo paiementRepo, EtudiantRepo etudiantRepo,
                                 GenerateurIdentifiants identifiants, JournalAuditRepo journal, Clock horloge) {
        this.cotisationRepo = cotisationRepo;
        this.paiementRepo = paiementRepo;
        this.etudiantRepo = etudiantRepo;
        this.identifiants = identifiants;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public List<Suivi.MaCotisation> lister(ContexteEtudiant contexte) {
        Etudiant etudiant = etudiant(contexte);
        if (etudiant.getStatut() != StatutAdhesion.ACTIF) {
            return List.of();
        }
        Set<String> payees = paiementRepo.cotisationsPayeesPar(etudiant.getCompteId());
        return cotisationRepo.lister(null).stream()
                .filter(c -> payees.contains(c.getId()) || (c.isOuverte() && c.cible(etudiant)))
                .map(c -> situation(c, etudiant))
                .sorted(Comparator.comparing((Suivi.MaCotisation m) -> m.statut() == StatutSituation.SOLDE)
                        .thenComparing(m -> m.cotisation().getEcheance()))
                .toList();
    }

    @Override
    public Suivi.MaCotisation consulter(ContexteEtudiant contexte, String cotisationId) {
        Etudiant etudiant = etudiant(contexte);
        return situation(visible(cotisationId, etudiant), etudiant);
    }

    @Override
    public Suivi.MaCotisation declarer(ContexteEtudiant contexte, String cotisationId, SaisieDeclaration saisie) {
        Erreurs erreurs = new Erreurs();
        saisie.verifier(erreurs);
        erreurs.verifier();
        Etudiant etudiant = etudiant(contexte);
        Cotisation cotisation = visible(cotisationId, etudiant);
        if (cotisation.getStatut() == StatutCotisation.CLOTUREE) {
            throw new RegleMetierException("COTISATION_CLOTUREE", "Cette cotisation est clôturée : contactez le trésorier.");
        }
        if (cotisation.getMoyens().stream().noneMatch(m -> m.type() == saisie.moyen())) {
            throw DonneesInvalidesException.champ("moyen", "Choisissez un des moyens de paiement proposés.");
        }
        paiementRepo.cumul(cotisationId, etudiant.getCompteId()).verifierDeclaration(cotisation, saisie.montant());
        if (paiementRepo.referenceDeclaree(saisie.moyen(), saisie.referenceNormalisee())) {
            throw new ConflitException("REFERENCE_DEJA_DECLAREE",
                    "Cet identifiant de transaction a déjà été déclaré. Vérifiez le SMS de confirmation de l'opérateur.");
        }
        Paiement paiement = paiementRepo.enregistrer(Paiement.declarer(identifiants.nouveau(TypeIdentifiant.PAIEMENT),
                cotisationId, etudiant.getCompteId(), saisie, contexte.compteId(), horloge.instant()));
        journal.enregistrer(EvenementAudit.de(horloge.instant(), contexte.acteur(), ActionAudit.PAIEMENT_DECLARE,
                "paiement", paiement.getId(), cotisation.getLibelle() + " · " + Cumul.montant(paiement.getMontant()),
                null, Valeurs.de("moyen", paiement.getMoyen().name(), "reference", paiement.getReference(),
                        "numero", paiement.getNumeroPayeur())));
        return situation(cotisation, etudiant);
    }

    /**
     * Une cotisation que l'étudiant peut voir : ouverte et qui le vise (membre actif), ou sur laquelle il a déjà un
     * paiement. Sinon 404, sans dire si elle existe.
     */
    private Cotisation visible(String cotisationId, Etudiant etudiant) {
        RessourceIntrouvableException introuvable = new RessourceIntrouvableException("Cotisation introuvable.");
        Cotisation cotisation = cotisationRepo.trouverParId(cotisationId).orElseThrow(() -> introuvable);
        boolean payee = paiementRepo.cotisationsPayeesPar(etudiant.getCompteId()).contains(cotisationId);
        if (!payee && !cotisation.cible(etudiant)) {
            throw introuvable;
        }
        return cotisation;
    }

    private Suivi.MaCotisation situation(Cotisation cotisation, Etudiant etudiant) {
        Cumul cumul = paiementRepo.cumul(cotisation.getId(), etudiant.getCompteId());
        List<Paiement> paiements = paiementRepo.paiementsDe(cotisation.getId(), etudiant.getCompteId()).stream()
                .map(Suivi.PaiementDetaille::paiement).toList();
        LocalDate aujourdhui = LocalDate.ofInstant(horloge.instant(), ZoneOffset.UTC);
        return new Suivi.MaCotisation(cotisation, cumul, cumul.reste(cotisation),
                cotisation.isOuverte() ? cumul.disponible(cotisation) : 0, cumul.statut(cotisation, aujourdhui), paiements,
                cotisation.duA(aujourdhui), cumul.retard(cotisation, aujourdhui));
    }

    private Etudiant etudiant(ContexteEtudiant contexte) {
        return etudiantRepo.trouverParCompte(contexte.compteId())
                .orElseThrow(() -> new RessourceIntrouvableException("Fiche d'étudiant introuvable."));
    }
}
