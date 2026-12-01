package org.etudiantsci.domain.models.membres;

/**
 * Niveau d'études déclaré (liste à valider avec le président : question 4 du cahier des charges).
 */
public enum NiveauEtudes {

    LICENCE_1("Licence 1"),
    LICENCE_2("Licence 2"),
    LICENCE_3("Licence 3"),
    MASTER_1("Master 1"),
    MASTER_2("Master 2"),
    DOCTORAT("Doctorat"),
    BTS_DUT("BTS / DUT"),
    AUTRE("Autre");

    private final String libelle;

    NiveauEtudes(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
