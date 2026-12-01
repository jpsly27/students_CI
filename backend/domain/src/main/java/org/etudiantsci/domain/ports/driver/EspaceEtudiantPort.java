package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.membres.SaisieProfil;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;

/**
 * Espace de l'étudiant connecté : sa fiche et la partie du profil qu'il modifie lui-même.
 */
public interface EspaceEtudiantPort {

    FicheEtudiant fiche(ContexteEtudiant contexte);

    FicheEtudiant modifierProfil(ContexteEtudiant contexte, SaisieProfil saisie);
}
