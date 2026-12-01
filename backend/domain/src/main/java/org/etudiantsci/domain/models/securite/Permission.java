package org.etudiantsci.domain.models.securite;

/**
 * Actions du portail du bureau soumises à autorisation (tableau « Acteurs et rôles » du cahier des charges).
 */
public enum Permission {
    /** Liste, fiches et synthèse des étudiants. */
    CONSULTER_ETUDIANTS,
    /** Valider ou refuser une adhésion (attribution du matricule). */
    VALIDER_INSCRIPTIONS,
    /** Corriger nom, prénoms, sexe, date de naissance ; désactiver ou réactiver un compte. */
    MODIFIER_ETUDIANTS,
    /** Attribuer et retirer les rôles du bureau. */
    GERER_BUREAU,
    CONSULTER_JOURNAL,
    /** Cotisations, fiches détail, paiements (lecture). */
    CONSULTER_COTISATIONS,
    /** Créer, modifier, clôturer et rouvrir une cotisation. */
    GERER_COTISATIONS,
    /** Valider ou rejeter un paiement déclaré (sur le relevé du compte de l'association). */
    VALIDER_PAIEMENTS
}
