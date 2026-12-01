package org.etudiantsci.domain.models.securite;

/**
 * Issue d'une connexion par mot de passe : session ouverte tout de suite (étudiant), ou code envoyé par e-mail à
 * saisir d'abord (membre du bureau).
 */
public sealed interface ResultatConnexion {

    record Connecte(Compte compte) implements ResultatConnexion {
    }

    record CodeRequis(String compteId, String emailMasque) implements ResultatConnexion {
    }

    /** « k•••@gmail.com » : assez pour reconnaître sa boîte, pas assez pour la révéler. */
    static String masquer(String email) {
        int arobase = email.indexOf('@');
        if (arobase <= 0) {
            return "•••";
        }
        return email.charAt(0) + "•••" + email.substring(arobase);
    }
}
