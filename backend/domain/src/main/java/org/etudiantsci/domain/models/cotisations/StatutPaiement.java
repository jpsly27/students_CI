package org.etudiantsci.domain.models.cotisations;

public enum StatutPaiement {

    /** Déclaré par l'étudiant, pas encore comparé au relevé : jamais compté comme encaissé. */
    DECLARE("En attente de validation"),
    VALIDE("Validé"),
    REJETE("Rejeté");

    private final String libelle;

    StatutPaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
