package org.etudiantsci.domain.models.securite;

import org.etudiantsci.domain.models.commun.Erreurs;

/**
 * Au moins 10 caractères, dont une lettre et un chiffre.
 */
public final class PolitiqueMotDePasse {

    public static final int LONGUEUR_MIN = 10;

    private PolitiqueMotDePasse() {
    }

    public static void verifier(String motDePasse, String champ, Erreurs erreurs) {
        String valeur = motDePasse == null ? "" : motDePasse;
        erreurs.si(valeur.length() < LONGUEUR_MIN, champ, LONGUEUR_MIN + " caractères minimum, dont une lettre et un chiffre.")
                .si(valeur.length() > 128, champ, "128 caractères maximum.")
                .si(!valeur.matches("(?s).*\\p{L}.*") || !valeur.matches("(?s).*\\d.*"), champ,
                        "Ajoutez au moins une lettre et un chiffre.");
    }
}
