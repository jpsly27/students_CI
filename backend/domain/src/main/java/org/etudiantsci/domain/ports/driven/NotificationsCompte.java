package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.securite.Compte;

/**
 * Messages envoyés aux comptes (e-mail). Les jetons et codes passés ici sont en clair et ne sont conservés nulle
 * part ailleurs.
 */
public interface NotificationsCompte {

    void lienReinitialisation(Compte compte, String jeton);

    /** Lien de confirmation de l'adresse e-mail (inscription ou nouvel envoi). */
    void confirmationEmail(Compte compte, String codeConfirmation);

    /** Code à 6 chiffres des membres du bureau. */
    void codeConnexion(Compte compte, String code);

    /** Adhésion validée : le matricule est dans le message. */
    void adhesionValidee(Compte compte, Etudiant etudiant);

    void adhesionRefusee(Compte compte, Etudiant etudiant);

    /** Paiement validé : numéro de reçu, montant et reste à payer. */
    void paiementValide(Compte compte, Cotisation cotisation, Paiement paiement, long reste);

    void paiementRejete(Compte compte, Cotisation cotisation, Paiement paiement);
}
