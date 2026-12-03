package org.etudiantsci.domain.models.cotisations;

/**
 * Où en est un membre sur une cotisation (fiche détail du bureau, espace de l'étudiant). Un paiement en attente de
 * validation l'emporte sur le reste : c'est ce que le trésorier doit traiter.
 * <p>
 * Cotisation mensuelle : À_JOUR ou EN_RETARD selon les mois dus à ce jour. Autres cotisations : PARTIEL ou NON_PAYE.
 */
public enum StatutSituation {

    SOLDE("Soldé"),
    EN_ATTENTE("En attente de validation"),
    A_JOUR("À jour"),
    EN_RETARD("En retard"),
    PARTIEL("Partiel"),
    NON_PAYE("Non payé");

    private final String libelle;

    StatutSituation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
