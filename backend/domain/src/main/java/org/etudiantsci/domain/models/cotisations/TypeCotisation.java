package org.etudiantsci.domain.models.cotisations;

public enum TypeCotisation {

    ANNUELLE("Annuelle"),
    PONCTUELLE("Ponctuelle");

    private final String libelle;

    TypeCotisation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
