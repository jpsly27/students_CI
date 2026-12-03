package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.RessourceIntrouvableException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.commun.Valeurs;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.SaisieCotisation;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.membres.Etablissement;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.ports.driven.CotisationRepo;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.PaiementRepo;
import org.etudiantsci.domain.ports.driven.SuiviCotisationsRepo;
import org.etudiantsci.domain.ports.driver.GestionCotisationsPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@DomaineService
public class CotisationsService implements GestionCotisationsPort {

    static final String TOUS_LES_MEMBRES = "Tous les membres";

    private final CotisationRepo cotisationRepo;
    private final PaiementRepo paiementRepo;
    private final SuiviCotisationsRepo suivi;
    private final EtablissementRepo etablissementRepo;
    private final GenerateurIdentifiants identifiants;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public CotisationsService(CotisationRepo cotisationRepo, PaiementRepo paiementRepo, SuiviCotisationsRepo suivi,
                              EtablissementRepo etablissementRepo, GenerateurIdentifiants identifiants,
                              JournalAuditRepo journal, Clock horloge) {
        this.cotisationRepo = cotisationRepo;
        this.paiementRepo = paiementRepo;
        this.suivi = suivi;
        this.etablissementRepo = etablissementRepo;
        this.identifiants = identifiants;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public List<Suivi.FicheCotisation> lister(ContexteBureau bureau, StatutCotisation statut) {
        bureau.exiger(Permission.CONSULTER_COTISATIONS);
        return cotisationRepo.lister(statut).stream().map(this::fiche).toList();
    }

    @Override
    public Suivi.FicheCotisation fiche(ContexteBureau bureau, String cotisationId) {
        bureau.exiger(Permission.CONSULTER_COTISATIONS);
        return fiche(cotisation(cotisationId));
    }

    @Override
    public Suivi.FicheCotisation creer(ContexteBureau bureau, SaisieCotisation saisie) {
        bureau.exiger(Permission.GERER_COTISATIONS);
        verifier(saisie, aujourdhui());
        Cotisation cotisation = cotisationRepo.enregistrer(Cotisation.creer(
                identifiants.nouveau(TypeIdentifiant.COTISATION, saisie.libelle()), saisie, bureau.compteId(),
                horloge.instant()));
        tracer(bureau, ActionAudit.COTISATION_CREEE, cotisation, null, resume(cotisation));
        return fiche(cotisation);
    }

    @Override
    public Suivi.FicheCotisation modifier(ContexteBureau bureau, String cotisationId, SaisieCotisation saisie) {
        bureau.exiger(Permission.GERER_COTISATIONS);
        Cotisation cotisation = cotisation(cotisationId);
        // Une échéance déjà passée peut rester telle quelle (correction d'un libellé après la date).
        LocalDate aujourdhui = aujourdhui();
        verifier(saisie, cotisation.getEcheance().isBefore(aujourdhui) ? cotisation.getEcheance() : aujourdhui);
        Map<String, Object> avant = resume(cotisation);
        cotisation.modifier(saisie, paiementRepo.existePour(cotisationId));
        cotisationRepo.enregistrer(cotisation);
        tracer(bureau, ActionAudit.COTISATION_MODIFIEE, cotisation, avant, resume(cotisation));
        return fiche(cotisation);
    }

    @Override
    public Suivi.FicheCotisation cloturer(ContexteBureau bureau, String cotisationId) {
        bureau.exiger(Permission.GERER_COTISATIONS);
        Cotisation cotisation = cotisation(cotisationId);
        cotisation.cloturer(horloge.instant());
        cotisationRepo.enregistrer(cotisation);
        tracer(bureau, ActionAudit.COTISATION_CLOTUREE, cotisation, null, null);
        return fiche(cotisation);
    }

    @Override
    public Suivi.FicheCotisation rouvrir(ContexteBureau bureau, String cotisationId) {
        bureau.exiger(Permission.GERER_COTISATIONS);
        Cotisation cotisation = cotisation(cotisationId);
        cotisation.rouvrir();
        cotisationRepo.enregistrer(cotisation);
        tracer(bureau, ActionAudit.COTISATION_ROUVERTE, cotisation, null, null);
        return fiche(cotisation);
    }

    @Override
    public Page<Suivi.SituationMembre> situations(ContexteBureau bureau, String cotisationId,
                                                  Suivi.FiltreSituations filtre, Pagination pagination) {
        bureau.exiger(Permission.CONSULTER_COTISATIONS);
        return suivi.situations(cotisation(cotisationId), aujourdhui(), filtre, pagination);
    }

    @Override
    public List<Suivi.PaiementDetaille> historique(ContexteBureau bureau, String cotisationId, String compteId) {
        bureau.exiger(Permission.CONSULTER_COTISATIONS);
        cotisation(cotisationId);
        return paiementRepo.paiementsDe(cotisationId, compteId);
    }

    private void verifier(SaisieCotisation saisie, LocalDate echeanceMin) {
        Erreurs erreurs = new Erreurs();
        String etablissementId = Erreurs.nettoyer(saisie.etablissementId());
        saisie.verifier(erreurs, echeanceMin, etablissementId == null
                || etablissementRepo.trouverParId(etablissementId).filter(Etablissement::actif).isPresent());
        erreurs.verifier();
    }

    private Suivi.FicheCotisation fiche(Cotisation cotisation) {
        return new Suivi.FicheCotisation(cotisation, cible(cotisation), suivi.totaux(cotisation, aujourdhui()));
    }

    private String cible(Cotisation cotisation) {
        return cotisation.getEtablissementId() == null ? TOUS_LES_MEMBRES
                : etablissementRepo.trouverParId(cotisation.getEtablissementId()).map(Etablissement::libelle)
                .orElse(cotisation.getEtablissementId());
    }

    private Cotisation cotisation(String id) {
        return cotisationRepo.trouverParId(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Cotisation introuvable."));
    }

    private LocalDate aujourdhui() {
        return LocalDate.ofInstant(horloge.instant(), ZoneOffset.UTC);
    }

    private static Map<String, Object> resume(Cotisation c) {
        return Valeurs.de("libelle", c.getLibelle(), "montant", c.getMontant(), "echeance", c.getEcheance().toString(),
                "type", c.getType().name(), "mensualite", c.getMensualite(),
                "premierMois", c.getPremierMois() == null ? null : c.getPremierMois().toString(), "nombreMois", c.getNombreMois(),
                "cible", c.getEtablissementId() == null ? "TOUS" : c.getEtablissementId(),
                "versementsMultiples", c.isVersementsMultiples(),
                "moyens", c.getMoyens().stream().map(m -> m.type().name()).toList());
    }

    private void tracer(ContexteBureau bureau, ActionAudit action, Cotisation cible, Map<String, Object> avant,
                        Map<String, Object> apres) {
        journal.enregistrer(EvenementAudit.de(horloge.instant(), bureau.acteur(), action, "cotisation", cible.getId(),
                cible.getLibelle(), avant, apres));
    }
}
