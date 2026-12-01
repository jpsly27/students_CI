package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.etudiantsci.adapters.config.ProprietesApplication;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.Cumul;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * E-mails texte en français, par l'API HTTPS de Brevo si BREVO_API_KEY est renseignée (hébergeur qui bloque le SMTP),
 * sinon par SMTP (Mailpit en local). Un échec d'envoi est journalisé sans bloquer l'action de l'utilisateur.
 * Les liens et les codes ne sont écrits dans les journaux qu'en développement (app.journaliser-liens).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationsEmail implements NotificationsCompte {

    private final JavaMailSender mail;
    private final EnvoiEmailBrevo brevo;
    private final ProprietesApplication app;

    @Override
    public void lienReinitialisation(Compte compte, String jeton) {
        String lien = app.urlPublique() + "/mot-de-passe/nouveau?jeton=" + jeton;
        journaliser("Lien de réinitialisation", compte, lien);
        envoyer(compte.getEmail(), "Réinitialisez votre mot de passe",
                "Bonjour " + compte.getNom() + ",\n\n"
                        + "Pour choisir un nouveau mot de passe, ouvrez ce lien dans les 30 minutes :\n"
                        + lien + "\n\n"
                        + "Le lien ne fonctionne qu'une fois. Si vous n'êtes pas à l'origine de cette demande, ignorez ce "
                        + "message : votre mot de passe actuel reste valable.\n\n" + signature());
    }

    @Override
    public void confirmationEmail(Compte compte, String codeConfirmation) {
        String lien = app.urlPublique() + "/confirmer-email/" + codeConfirmation;
        journaliser("Lien de confirmation", compte, lien);
        envoyer(compte.getEmail(), "Confirmez votre adresse e-mail",
                "Bonjour " + compte.getNom() + ",\n\n"
                        + "Bienvenue sur " + app.nom() + ". Pour confirmer votre adresse e-mail, ouvrez ce lien :\n"
                        + lien + "\n\n"
                        + "Si vous n'avez pas créé de compte, ignorez ce message.\n\n" + signature());
    }

    @Override
    public void codeConnexion(Compte compte, String code) {
        journaliser("Code de connexion", compte, code);
        envoyer(compte.getEmail(), "Votre code de connexion : " + code,
                "Bonjour " + compte.getNom() + ",\n\n"
                        + "Votre code de connexion au portail du bureau : " + code + "\n\n"
                        + "Il est valable 10 minutes. Si vous n'êtes pas en train de vous connecter, quelqu'un connaît votre "
                        + "mot de passe : changez-le sans attendre.\n\n" + signature());
    }

    @Override
    public void adhesionValidee(Compte compte, Etudiant etudiant) {
        envoyer(compte.getEmail(), "Bienvenue : votre matricule est " + etudiant.getMatricule(),
                "Bonjour " + etudiant.getPrenoms() + ",\n\n"
                        + "Votre adhésion est validée. Votre matricule est :\n\n"
                        + "    " + etudiant.getMatricule() + "\n\n"
                        + "Gardez-le : il vous sera demandé pour toutes les activités de l'association (cotisations "
                        + "comprises). Vous pouvez aussi l'utiliser pour vous connecter : " + app.urlPublique() + "/connexion\n\n"
                        + signature());
    }

    @Override
    public void adhesionRefusee(Compte compte, Etudiant etudiant) {
        envoyer(compte.getEmail(), "Votre demande d'adhésion",
                "Bonjour " + etudiant.getPrenoms() + ",\n\n"
                        + "Votre demande d'adhésion n'a pas été retenue.\nMotif : " + etudiant.getMotifRefus() + "\n\n"
                        + "Pour toute question, répondez au bureau de l'association.\n\n" + signature());
    }

    @Override
    public void paiementValide(Compte compte, Cotisation cotisation, Paiement paiement, long reste) {
        envoyer(compte.getEmail(), "Paiement validé : " + cotisation.getLibelle(),
                "Bonjour " + compte.getNom() + ",\n\n"
                        + "Votre paiement de " + Cumul.montant(paiement.getMontant()) + " pour « " + cotisation.getLibelle()
                        + " » est validé.\n\n"
                        + "Reçu n° " + paiement.getNumeroRecu() + "\n"
                        + "Moyen : " + paiement.getMoyen().getLibelle() + " · transaction " + paiement.getReference() + "\n"
                        + (reste > 0 ? "Reste à payer : " + Cumul.montant(reste) + "\n" : "Cette cotisation est soldée.\n")
                        + "\nVos cotisations : " + app.urlPublique() + "/espace/cotisations\n\n" + signature());
    }

    @Override
    public void paiementRejete(Compte compte, Cotisation cotisation, Paiement paiement) {
        envoyer(compte.getEmail(), "Paiement non validé : " + cotisation.getLibelle(),
                "Bonjour " + compte.getNom() + ",\n\n"
                        + "Le trésorier n'a pas pu valider votre déclaration de " + Cumul.montant(paiement.getMontant())
                        + " (transaction " + paiement.getReference() + ") pour « " + cotisation.getLibelle() + " ».\n"
                        + "Motif : " + paiement.getMotifRejet() + "\n\n"
                        + "Vous pouvez déclarer à nouveau votre paiement avec le bon identifiant de transaction : "
                        + app.urlPublique() + "/espace/cotisations/" + cotisation.getId() + "\n\n" + signature());
    }

    private void journaliser(String quoi, Compte compte, String valeur) {
        if (app.journaliserLiens()) {
            log.info("{} pour {} : {}", quoi, compte.getEmail(), valeur);
        }
    }

    private void envoyer(String destinataire, String sujet, String texte) {
        if (brevo.actif()) {
            try {
                brevo.envoyer(app.nom(), app.emailExpediteur(), destinataire, sujet, texte);
            } catch (EnvoiEmailBrevo.EchecEnvoi e) {
                log.warn("E-mail « {} » non envoyé à {} : {}", sujet, destinataire, e.getMessage());
            }
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(app.emailExpediteur());
        message.setTo(destinataire);
        message.setSubject(sujet);
        message.setText(texte);
        try {
            mail.send(message);
        } catch (MailException e) {
            log.warn("E-mail « {} » non envoyé à {} : {}", sujet, destinataire, e.getMessage());
        }
    }

    private String signature() {
        return "Le bureau · " + app.nom();
    }
}
