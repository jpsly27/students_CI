package org.etudiantsci.domain.models.securite;

import org.etudiantsci.domain.models.membres.FicheEtudiant;

/**
 * Ce que le frontend doit savoir de la personne connectée (GET /auth/me).
 *
 * @param fiche null pour un compte d'administration sans fiche d'adhérent
 * @param role  null si le compte n'est pas au bureau ou si la session n'a pas passé le code de connexion
 */
public record ProfilConnecte(Compte compte, FicheEtudiant fiche, RoleBureau role) {
}
