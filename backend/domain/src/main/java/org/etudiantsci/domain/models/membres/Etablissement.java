package org.etudiantsci.domain.models.membres;

/**
 * Université ou école du référentiel. Un établissement absent de la liste est saisi en clair par l'étudiant
 * (etablissementAutre).
 */
public record Etablissement(String id, String nom, String sigle, String ville, boolean actif, int position) {

    /** « Université Gaston Berger (UGB) ». */
    public String libelle() {
        return sigle == null || sigle.isBlank() ? nom : nom + " (" + sigle + ")";
    }
}
