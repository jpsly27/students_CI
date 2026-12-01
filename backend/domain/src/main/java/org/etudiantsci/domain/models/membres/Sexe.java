package org.etudiantsci.domain.models.membres;

public enum Sexe {

    F("Femme"),
    M("Homme");

    private final String libelle;

    Sexe(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
