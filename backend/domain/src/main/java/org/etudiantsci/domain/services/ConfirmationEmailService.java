package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Empreintes;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.JetonsCompte;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.etudiantsci.domain.ports.driven.ParametresAssociation;
import org.etudiantsci.domain.ports.driver.ConfirmationEmailPort;

import java.time.Clock;
import java.time.Instant;

/**
 * Lien de confirmation : identifiant du compte + « . » + HMAC(identifiant, adresse). Rien n'est stocké ; le lien
 * reste valable tant que l'adresse ne change pas, et le recliquer ne fait rien de plus.
 * <p>
 * Si l'association n'exige pas de validation par le bureau, l'adhésion est validée (matricule attribué) dès que
 * l'adresse est confirmée.
 */
@DomaineService
public class ConfirmationEmailService implements ConfirmationEmailPort {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final JetonsCompte jetons;
    private final NotificationsCompte notifications;
    private final JournalAuditRepo journal;
    private final ParametresAssociation association;
    private final ActivationAdhesion activation;
    private final Clock horloge;

    public ConfirmationEmailService(CompteRepo compteRepo, EtudiantRepo etudiantRepo, JetonsCompte jetons,
                                    NotificationsCompte notifications, JournalAuditRepo journal,
                                    ParametresAssociation association, ActivationAdhesion activation, Clock horloge) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.jetons = jetons;
        this.notifications = notifications;
        this.journal = journal;
        this.association = association;
        this.activation = activation;
        this.horloge = horloge;
    }

    @Override
    public void confirmer(String code) {
        RegleMetierException invalide = new RegleMetierException("LIEN_INVALIDE",
                "Ce lien de confirmation n'est pas valable : ouvrez le dernier e-mail reçu ou demandez-en un nouveau "
                        + "depuis votre espace.");
        String saisi = code == null ? "" : code.strip();
        int point = saisi.indexOf('.');
        if (point <= 0) {
            throw invalide;
        }
        Compte compte = compteRepo.trouverParId(saisi.substring(0, point))
                .filter(Compte::isActif)
                .filter(c -> Empreintes.egaux(jetons.jetonConfirmationEmail(c.getId(), c.getEmail()),
                        saisi.substring(point + 1)))
                .orElseThrow(() -> invalide);
        if (compte.isEmailConfirme()) {
            return;
        }
        Instant maintenant = horloge.instant();
        compte.confirmerEmail(maintenant);
        compteRepo.enregistrer(compte);
        journal.enregistrer(EvenementAudit.de(maintenant, Acteur.de(compte), ActionAudit.EMAIL_CONFIRME, "compte",
                compte.getId(), compte.getEmail(), null, null));
        if (!association.parametres().validationBureau()) {
            etudiantRepo.trouverParCompte(compte.getId())
                    .filter(e -> e.getStatut() == StatutAdhesion.EN_ATTENTE)
                    .ifPresent(e -> activation.activer(e, compte, Acteur.SYSTEME, maintenant));
        }
    }

    @Override
    public void renvoyer(String compteId) {
        compteRepo.trouverParId(compteId)
                .filter(c -> !c.isEmailConfirme())
                .ifPresent(c -> notifications.confirmationEmail(c, code(c)));
    }

    String code(Compte compte) {
        return ConfirmationEmailPort.code(compte.getId(), jetons.jetonConfirmationEmail(compte.getId(), compte.getEmail()));
    }
}
