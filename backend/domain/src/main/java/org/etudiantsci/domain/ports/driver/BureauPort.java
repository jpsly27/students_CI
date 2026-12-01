package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.MembreBureau;
import org.etudiantsci.domain.models.securite.RoleBureau;

import java.util.List;

/**
 * Composition du bureau. Personne ne modifie son propre rôle : la passation se fait en nommant un nouveau
 * président, qui retire ensuite l'ancien.
 */
public interface BureauPort {

    List<MembreBureau> membres(ContexteBureau bureau);

    /** identifiant : adresse e-mail ou matricule d'un compte actif dont l'adresse est confirmée. */
    MembreBureau attribuer(ContexteBureau bureau, String identifiant, RoleBureau role);

    MembreBureau changerRole(ContexteBureau bureau, String compteId, RoleBureau role);

    void retirer(ContexteBureau bureau, String compteId);

    /**
     * Premier compte d'administration (président, sans fiche d'adhérent), créé au démarrage s'il n'existe pas.
     * Renvoie true s'il vient d'être créé ; un compte existant n'est jamais modifié.
     */
    boolean amorcerAdministrateur(String email, String nom, String motDePasse);
}
