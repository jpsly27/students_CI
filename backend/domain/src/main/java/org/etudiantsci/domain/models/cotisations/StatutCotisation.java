package org.etudiantsci.domain.models.cotisations;

/**
 * Une cotisation clôturée n'accepte plus de déclaration ; les paiements déjà déclarés restent à traiter.
 */
public enum StatutCotisation {

    OUVERTE("Ouverte"),
    CLOTUREE("Clôturée");

    private final String libelle;

    StatutCotisation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
