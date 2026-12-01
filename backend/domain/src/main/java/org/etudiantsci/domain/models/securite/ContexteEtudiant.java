package org.etudiantsci.domain.models.securite;

/**
 * Étudiant connecté (compte actif avec une fiche d'adhérent), relu en base à chaque requête.
 */
public record ContexteEtudiant(String compteId, String nom) {

    public Acteur acteur() {
        return new Acteur(compteId, nom);
    }
}
