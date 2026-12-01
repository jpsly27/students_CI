package org.etudiantsci.domain.models.cotisations;

/**
 * Moyen de paiement mobile money proposé pour une cotisation. Le paiement se fait hors du portail (pas
 * d'agrégateur) : l'étudiant le déclare ensuite, le trésorier le valide sur le relevé du compte de l'association.
 */
public enum TypeMoyen {

    WAVE("Wave"),
    ORANGE_MONEY("Orange Money"),
    FREE_MONEY("Free Money"),
    AUTRE("Autre");

    private final String libelle;

    TypeMoyen(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
