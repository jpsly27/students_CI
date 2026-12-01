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
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.EtudiantResume;
import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.membres.FiltreEtudiants;
import org.etudiantsci.domain.models.membres.SaisieIdentite;
import org.etudiantsci.domain.models.membres.SyntheseAdhesions;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.etudiantsci.domain.ports.driven.SessionsComptes;
import org.etudiantsci.domain.ports.driver.AdministrationEtudiantsPort;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;

@DomaineService
public class AdministrationEtudiantsService implements AdministrationEtudiantsPort {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final EtablissementRepo etablissementRepo;
    private final ActivationAdhesion activation;
    private final NotificationsCompte notifications;
    private final SessionsComptes sessions;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public AdministrationEtudiantsService(CompteRepo compteRepo, EtudiantRepo etudiantRepo,
                                         EtablissementRepo etablissementRepo, ActivationAdhesion activation,
                                         NotificationsCompte notifications, SessionsComptes sessions,
                                         JournalAuditRepo journal, Clock horloge) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.etablissementRepo = etablissementRepo;
        this.activation = activation;
        this.notifications = notifications;
        this.sessions = sessions;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public Page<EtudiantResume> rechercher(ContexteBureau bureau, FiltreEtudiants filtre, Pagination pagination) {
        bureau.exiger(Permission.CONSULTER_ETUDIANTS);
        return etudiantRepo.rechercher(filtre, pagination);
    }

    @Override
    public FicheEtudiant fiche(ContexteBureau bureau, String compteId) {
        bureau.exiger(Permission.CONSULTER_ETUDIANTS);
        return fiche(etudiant(compteId), compte(compteId));
    }

    @Override
    public SyntheseAdhesions synthese(ContexteBureau bureau) {
        bureau.exiger(Permission.CONSULTER_ETUDIANTS);
        LocalDate aujourdhui = LocalDate.ofInstant(horloge.instant(), ZoneOffset.UTC);
        return etudiantRepo.synthese(aujourdhui.withDayOfMonth(1).atStartOfDay().toInstant(ZoneOffset.UTC));
    }

    @Override
    public FicheEtudiant valider(ContexteBureau bureau, String compteId) {
        bureau.exiger(Permission.VALIDER_INSCRIPTIONS);
        Etudiant etudiant = etudiant(compteId);
        Compte compte = compte(compteId);
        if (!compte.isEmailConfirme()) {
            throw new RegleMetierException("EMAIL_NON_CONFIRME",
                    "L'étudiant doit d'abord confirmer son adresse e-mail (lien reçu à l'inscription).");
        }
        if (!compte.isActif()) {
            throw new RegleMetierException("COMPTE_DESACTIVE", "Réactivez d'abord ce compte.");
        }
        activation.activer(etudiant, compte, bureau.acteur(), horloge.instant());
        return fiche(etudiant, compte);
    }

    @Override
    public FicheEtudiant refuser(ContexteBureau bureau, String compteId, String motif) {
        bureau.exiger(Permission.VALIDER_INSCRIPTIONS);
        new Erreurs().obligatoire(motif, "motif", 500).verifier();
        Etudiant etudiant = etudiant(compteId);
        Compte compte = compte(compteId);
        String avant = etudiant.getStatut().name();
        etudiant.refuser(motif);
        etudiantRepo.enregistrer(etudiant);
        tracer(bureau, ActionAudit.ADHESION_REFUSEE, etudiant, Valeurs.de("statut", avant),
                Valeurs.de("statut", etudiant.getStatut().name(), "motif", etudiant.getMotifRefus()));
        notifications.adhesionRefusee(compte, etudiant);
        return fiche(etudiant, compte);
    }

    @Override
    public FicheEtudiant corrigerIdentite(ContexteBureau bureau, String compteId, SaisieIdentite identite) {
        bureau.exiger(Permission.MODIFIER_ETUDIANTS);
        Erreurs erreurs = new Erreurs();
        identite.verifier(erreurs, LocalDate.ofInstant(horloge.instant(), ZoneOffset.UTC));
        erreurs.verifier();
        Etudiant etudiant = etudiant(compteId);
        Compte compte = compte(compteId);
        Map<String, Object> avant = identite(etudiant);
        etudiant.corrigerIdentite(identite);
        etudiantRepo.enregistrer(etudiant);
        compte.renommer(etudiant.nomComplet());
        compteRepo.enregistrer(compte);
        tracer(bureau, ActionAudit.IDENTITE_CORRIGEE, etudiant, avant, identite(etudiant));
        return fiche(etudiant, compte);
    }

    @Override
    public FicheEtudiant desactiver(ContexteBureau bureau, String compteId) {
        bureau.exiger(Permission.MODIFIER_ETUDIANTS);
        if (bureau.compteId().equals(compteId)) {
            throw new RegleMetierException("PROPRE_COMPTE", "Vous ne pouvez pas désactiver votre propre compte.");
        }
        Etudiant etudiant = etudiant(compteId);
        Compte compte = compte(compteId);
        if (compte.isMembreBureau()) {
            throw new RegleMetierException("MEMBRE_DU_BUREAU",
                    "Ce compte a un rôle au bureau : retirez-le d'abord (page Bureau).");
        }
        compte.desactiver();
        compteRepo.enregistrer(compte);
        sessions.fermerToutes(compte);
        tracer(bureau, ActionAudit.COMPTE_DESACTIVE, etudiant, null, null);
        return fiche(etudiant, compte);
    }

    @Override
    public FicheEtudiant reactiver(ContexteBureau bureau, String compteId) {
        bureau.exiger(Permission.MODIFIER_ETUDIANTS);
        Etudiant etudiant = etudiant(compteId);
        Compte compte = compte(compteId);
        compte.reactiver();
        compteRepo.enregistrer(compte);
        tracer(bureau, ActionAudit.COMPTE_REACTIVE, etudiant, null, null);
        return fiche(etudiant, compte);
    }

    private FicheEtudiant fiche(Etudiant etudiant, Compte compte) {
        return Fiches.de(etudiant, compte, etablissementRepo);
    }

    private Etudiant etudiant(String compteId) {
        return etudiantRepo.trouverParCompte(compteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
    }

    private Compte compte(String compteId) {
        return compteRepo.trouverParId(compteId)
                .orElseThrow(() -> new RessourceIntrouvableException("Étudiant introuvable."));
    }

    private static Map<String, Object> identite(Etudiant e) {
        return Valeurs.de("nom", e.getNom(), "prenoms", e.getPrenoms(), "sexe", e.getSexe().name(),
                "dateNaissance", e.getDateNaissance().toString());
    }

    private void tracer(ContexteBureau bureau, ActionAudit action, Etudiant cible, Map<String, Object> avant,
                        Map<String, Object> apres) {
        Instant maintenant = horloge.instant();
        journal.enregistrer(EvenementAudit.de(maintenant, bureau.acteur(), action, "etudiant", cible.getCompteId(),
                cible.nomComplet(), avant, apres));
    }
}
