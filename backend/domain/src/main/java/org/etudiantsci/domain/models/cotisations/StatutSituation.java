package org.etudiantsci.domain.models.cotisations;

/**
 * Où en est un membre sur une cotisation (fiche détail du bureau, espace de l'étudiant). Un paiement en attente de
 * validation l'emporte sur « partiel » : c'est ce que le trésorier doit traiter.
 */
public enum StatutSituation {

    SOLDE("Soldé"),
    EN_ATTENTE("En attente de validation"),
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
