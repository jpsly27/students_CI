package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ResultatConnexion;

/**
 * Connexion (e-mail ou matricule + mot de passe, puis code par e-mail pour le bureau) et mots de passe.
 */
public interface AuthentificationPort {

    /**
     * identifiant : adresse e-mail ou matricule. origine : adresse IP de l'appareil ; les échecs répétés ne bloquent
     * que cette origine (voir VerrouConnexion). Un membre du bureau reçoit un code par e-mail (CodeRequis) ; les
     * autres sont connectés aussitôt.
     */
    ResultatConnexion connecter(String identifiant, String motDePasse, String origine);

    default ResultatConnexion connecter(String identifiant, String motDePasse) {
        return connecter(identifiant, motDePasse, null);
    }

    /** Second facteur du bureau : renvoie le compte si le code est bon. */
    Compte verifierCode(String compteId, String code);

    /** Nouveau code (le précédent ne vaut plus), dans la limite de 5 par heure. */
    void renvoyerCode(String compteId);

    /**
     * Envoie un lien si le compte existe (identifiant : e-mail ou matricule) ; ne révèle jamais s'il est connu. Au plus
     * trois liens par heure et par compte.
     */
    void demanderReinitialisation(String identifiant);

    /** Le compte est libéré de tout verrouillage et déconnecté de tous ses appareils. */
    void reinitialiserMotDePasse(String jeton, String nouveauMotDePasse);

    /** Depuis l'espace connecté, avec le mot de passe actuel. */
    void changerMotDePasse(String compteId, String actuel, String nouveau);
}
