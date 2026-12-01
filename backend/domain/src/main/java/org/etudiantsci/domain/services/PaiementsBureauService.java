package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.exceptions.RessourceIntrouvableException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.commun.Valeurs;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.Cumul;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.CotisationRepo;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.etudiantsci.domain.ports.driven.PaiementRepo;
import org.etudiantsci.domain.ports.driven.SequenceRecus;
import org.etudiantsci.domain.ports.driver.PaiementsBureauPort;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Traitement des paiements déclarés. Le trésorier compare chaque déclaration (numéro, identifiant de transaction,
 * montant) avec le relevé du compte marchand de l'association avant de valider ; personne ne valide son propre
 * paiement.
 */
@DomaineService
public class PaiementsBureauService implements PaiementsBureauPort {

    private final PaiementRepo paiementRepo;
    private final CotisationRepo cotisationRepo;
    private final CompteRepo compteRepo;
    private final SequenceRecus sequence;
    private final NotificationsCompte notifications;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public PaiementsBureauService(PaiementRepo paiementRepo, CotisationRepo cotisationRepo, CompteRepo compteRepo,
                                  SequenceRecus sequence, NotificationsCompte notifications, JournalAuditRepo journal,
                                  Clock horloge) {
        this.paiementRepo = paiementRepo;
        this.cotisationRepo = cotisationRepo;
        this.compteRepo = compteRepo;
        this.sequence = sequence;
        this.notifications = notifications;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public Page<Suivi.PaiementDetaille> rechercher(ContexteBureau bureau, Suivi.FiltrePaiements filtre,
                                                   Pagination pagination) {
        bureau.exiger(Permission.CONSULTER_COTISATIONS);
        return paiementRepo.rechercher(filtre, pagination);
    }

    @Override
    public Suivi.PaiementDetaille valider(ContexteBureau bureau, String paiementId) {
        bureau.exiger(Permission.VALIDER_PAIEMENTS);
        Paiement paiement = paiement(paiementId);
        exigerAutrui(bureau, paiement);
        Cotisation cotisation = cotisationRepo.trouverParId(paiement.getCotisationId()).orElseThrow();
        Cumul cumul = paiementRepo.cumul(cotisation.getId(), paiement.getEtudiantId());
        if (cumul.valide() + paiement.getMontant() > cotisation.getMontant()) {
            throw new RegleMetierException("DEPASSEMENT", "Ce paiement dépasserait le montant de la cotisation : "
                    + Cumul.montant(cumul.valide()) + " déjà validés sur " + Cumul.montant(cotisation.getMontant())
                    + ". Rejetez-le avec un motif.");
        }
        Instant maintenant = horloge.instant();
        paiement.valider(numeroRecu(maintenant), bureau.compteId(), maintenant);
        paiementRepo.enregistrer(paiement);
        tracer(bureau, ActionAudit.PAIEMENT_VALIDE, paiement, cotisation,
                Valeurs.de("statut", "VALIDE", "recu", paiement.getNumeroRecu()));
        long reste = Math.max(0, cotisation.getMontant() - cumul.valide() - paiement.getMontant());
        compteRepo.trouverParId(paiement.getEtudiantId())
                .ifPresent(c -> notifications.paiementValide(c, cotisation, paiement, reste));
        return detail(paiementId);
    }

    @Override
    public Suivi.PaiementDetaille rejeter(ContexteBureau bureau, String paiementId, String motif) {
        bureau.exiger(Permission.VALIDER_PAIEMENTS);
        new Erreurs().obligatoire(motif, "motif", 500).verifier();
        Paiement paiement = paiement(paiementId);
        exigerAutrui(bureau, paiement);
        Cotisation cotisation = cotisationRepo.trouverParId(paiement.getCotisationId()).orElseThrow();
        paiement.rejeter(motif, bureau.compteId(), horloge.instant());
        paiementRepo.enregistrer(paiement);
        tracer(bureau, ActionAudit.PAIEMENT_REJETE, paiement, cotisation,
                Valeurs.de("statut", "REJETE", "motif", paiement.getMotifRejet()));
        compteRepo.trouverParId(paiement.getEtudiantId())
                .ifPresent(c -> notifications.paiementRejete(c, cotisation, paiement));
        return detail(paiementId);
    }

    /** « REC-2026-00042 » : année de la validation et numéro d'ordre. */
    private String numeroRecu(Instant maintenant) {
        return "REC-" + maintenant.atZone(ZoneOffset.UTC).getYear() + "-" + "%05d".formatted(sequence.suivant());
    }

    private static void exigerAutrui(ContexteBureau bureau, Paiement paiement) {
        if (bureau.compteId().equals(paiement.getEtudiantId())) {
            throw new RegleMetierException("PROPRE_PAIEMENT",
                    "Vous ne pouvez pas traiter votre propre paiement : un autre membre du bureau doit le faire.");
        }
    }

    private Paiement paiement(String id) {
        return paiementRepo.trouverParId(id).orElseThrow(() -> new RessourceIntrouvableException("Paiement introuvable."));
    }

    private Suivi.PaiementDetaille detail(String id) {
        return paiementRepo.detail(id).orElseThrow();
    }

    private void tracer(ContexteBureau bureau, ActionAudit action, Paiement paiement, Cotisation cotisation,
                        java.util.Map<String, Object> apres) {
        journal.enregistrer(EvenementAudit.de(horloge.instant(), bureau.acteur(), action, "paiement", paiement.getId(),
                cotisation.getLibelle() + " · " + Cumul.montant(paiement.getMontant()),
                Valeurs.de("statut", "DECLARE", "etudiant", paiement.getEtudiantId(), "reference", paiement.getReference()),
                apres));
    }
}
