package org.etudiantsci.domain.models.membres;

import org.etudiantsci.domain.models.securite.Compte;

/**
 * Étudiant avec son compte et le libellé de son établissement (fiche du bureau, espace de l'étudiant).
 */
public record FicheEtudiant(Etudiant etudiant, Compte compte, String etablissement) {
}
