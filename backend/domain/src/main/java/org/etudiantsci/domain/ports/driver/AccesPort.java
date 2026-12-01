package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.models.securite.ProfilConnecte;

/**
 * Ce que la session autorise, relu en base à chaque requête (compte désactivé ou rôle retiré : effet immédiat).
 */
public interface AccesPort {

    /** 403 COMPTE_DESACTIVE, SANS_FICHE. */
    ContexteEtudiant contexteEtudiant(String compteId);

    /** 403 COMPTE_DESACTIVE, HORS_BUREAU. */
    ContexteBureau contexteBureau(String compteId);

    /** bureauVerifie : la session a passé le code de connexion (le rôle n'est renvoyé que dans ce cas). */
    ProfilConnecte profil(String compteId, boolean bureauVerifie);
}
