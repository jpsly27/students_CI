package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.ConflitException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.SaisieIdentite;
import org.etudiantsci.domain.models.membres.SaisieInscription;
import org.etudiantsci.domain.models.membres.SaisieProfil;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.PolitiqueMotDePasse;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.HacheurMotDePasse;
import org.etudiantsci.domain.ports.driven.JetonsCompte;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.etudiantsci.domain.ports.driver.ConfirmationEmailPort;
import org.etudiantsci.domain.ports.driver.InscriptionPort;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Inscription : le compte et la fiche d'adhérent (en attente) sont créés ensemble, puis le lien de confirmation de
 * l'adresse e-mail est envoyé. Le matricule viendra avec la validation de l'adhésion.
 */
@DomaineService
public class InscriptionService implements InscriptionPort {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final EtablissementRepo etablissementRepo;
    private final HacheurMotDePasse hacheur;
    private final GenerateurIdentifiants identifiants;
    private final JetonsCompte jetons;
    private final NotificationsCompte notifications;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public InscriptionService(CompteRepo compteRepo, EtudiantRepo etudiantRepo, EtablissementRepo etablissementRepo,
                              HacheurMotDePasse hacheur, GenerateurIdentifiants identifiants, JetonsCompte jetons,
                              NotificationsCompte notifications, JournalAuditRepo journal, Clock horloge) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.etablissementRepo = etablissementRepo;
        this.hacheur = hacheur;
        this.identifiants = identifiants;
        this.jetons = jetons;
        this.notifications = notifications;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public Compte inscrire(SaisieInscription saisie) {
        Instant maintenant = horloge.instant();
        SaisieIdentite identite = saisie.identite() == null ? new SaisieIdentite(null, null, null, null) : saisie.identite();
        SaisieProfil profil = saisie.profil() == null
                ? new SaisieProfil(null, null, null, null, null, null, null, null) : saisie.profil();

        Erreurs erreurs = new Erreurs().email(saisie.email(), "email", true);
        PolitiqueMotDePasse.verifier(saisie.motDePasse(), "motDePasse", erreurs);
        identite.verifier(erreurs, LocalDate.ofInstant(maintenant, ZoneOffset.UTC));
        profil.verifier(erreurs, etablissementConnu(profil.etablissementId()));
        erreurs.si(!saisie.consentement(), "consentement",
                "Acceptez la politique de confidentialité pour créer votre compte.");
        erreurs.verifier();

        String email = Compte.normaliserEmail(saisie.email());
        if (compteRepo.emailExiste(email)) {
            throw new ConflitException("EMAIL_DEJA_UTILISE",
                    "Un compte existe déjà avec cette adresse. Connectez-vous ou réinitialisez votre mot de passe.");
        }
        String nomComplet = Erreurs.nettoyer(identite.prenoms()) + " " + Erreurs.nettoyer(identite.nom());
        Compte compte = compteRepo.enregistrer(Compte.creer(identifiants.nouveau(TypeIdentifiant.COMPTE, identite.nom()),
                email, hacheur.hacher(saisie.motDePasse()), nomComplet, maintenant));
        Etudiant etudiant = etudiantRepo.enregistrer(Etudiant.inscrire(compte.getId(), identite, profil, maintenant));

        journal.enregistrer(EvenementAudit.de(maintenant, Acteur.de(compte), ActionAudit.INSCRIPTION, "etudiant",
                compte.getId(), etudiant.nomComplet(), null, null));
        notifications.confirmationEmail(compte, ConfirmationEmailPort.code(compte.getId(),
                jetons.jetonConfirmationEmail(compte.getId(), compte.getEmail())));
        return compte;
    }

    private boolean etablissementConnu(String etablissementId) {
        return !Erreurs.estVide(etablissementId)
                && etablissementRepo.trouverParId(etablissementId.strip()).filter(e -> e.actif()).isPresent();
    }
}
