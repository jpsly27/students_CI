package org.etudiantsci.domain.models.cotisations;

/**
 * MENSUELLE : une seule cotisation pour l'année, payée mois par mois (mensualité × nombre de mois) ; chacun peut
 * payer plusieurs mois en un seul transfert (décision du président, 03/12/2026).
 */
public enum TypeCotisation {

    ANNUELLE("Annuelle"),
    MENSUELLE("Mensuelle"),
    PONCTUELLE("Ponctuelle");

    private final String libelle;

    TypeCotisation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
