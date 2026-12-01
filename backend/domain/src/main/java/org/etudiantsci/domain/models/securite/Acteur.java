package org.etudiantsci.domain.models.securite;

/**
 * Auteur d'une action, tel qu'il apparaît dans le journal d'audit.
 */
public record Acteur(String id, String libelle) {

    public static final Acteur SYSTEME = new Acteur(null, "Système");

    public static Acteur de(Compte compte) {
        return new Acteur(compte.getId(), compte.getNom());
    }
}
