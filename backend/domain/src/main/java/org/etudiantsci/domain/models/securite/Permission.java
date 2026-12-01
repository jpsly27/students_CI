package org.etudiantsci.domain.models.securite;

/**
 * Actions du portail du bureau soumises à autorisation (tableau « Acteurs et rôles » du cahier des charges).
 * Les phases suivantes ajouteront cotisations, paiements et annonces.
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
    CONSULTER_JOURNAL
}
