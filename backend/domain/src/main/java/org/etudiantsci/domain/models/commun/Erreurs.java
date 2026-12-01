package org.etudiantsci.domain.models.commun;

import org.etudiantsci.domain.exceptions.DonneesInvalidesException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Collecte les erreurs de saisie champ par champ, puis lève une seule DonneesInvalidesException.
 */
public final class Erreurs {

    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");
    /** Numéros sénégalais (9 chiffres), ivoiriens (10 chiffres) ou internationaux avec indicatif. */
    private static final Pattern TELEPHONE = Pattern.compile("^\\+?[0-9]{8,15}$");

    private final Map<String, String> champs = new LinkedHashMap<>();

    public Erreurs si(boolean condition, String champ, String message) {
        if (condition) {
            champs.putIfAbsent(champ, message);
        }
        return this;
    }

    public Erreurs obligatoire(String valeur, String champ, int max) {
        si(estVide(valeur), champ, "Ce champ est obligatoire.");
        return longueurMax(valeur, champ, max);
    }

    public Erreurs obligatoire(Object valeur, String champ) {
        return si(valeur == null, champ, "Ce champ est obligatoire.");
    }

    public Erreurs longueurMax(String valeur, String champ, int max) {
        return si(valeur != null && valeur.strip().length() > max, champ, max + " caractères maximum.");
    }

    public Erreurs email(String valeur, String champ, boolean obligatoire) {
        if (estVide(valeur)) {
            return si(obligatoire, champ, "Ce champ est obligatoire.");
        }
        return si(!EMAIL.matcher(valeur.strip()).matches() || valeur.strip().length() > 254, champ,
                "Adresse e-mail attendue, par exemple prenom.nom@exemple.com.");
    }

    public Erreurs telephone(String valeur, String champ, boolean obligatoire) {
        if (estVide(valeur)) {
            return si(obligatoire, champ, "Ce champ est obligatoire.");
        }
        return si(!TELEPHONE.matcher(chiffres(valeur)).matches(), champ, "Numéro attendu, par exemple 77 123 45 67.");
    }

    public boolean aDesErreurs() {
        return !champs.isEmpty();
    }

    public void verifier() {
        if (!champs.isEmpty()) {
            throw new DonneesInvalidesException(champs);
        }
    }

    public static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    /** Supprime espaces, points, tirets et parenthèses d'un numéro saisi librement. */
    public static String chiffres(String telephone) {
        return telephone == null ? null : telephone.replaceAll("[\\s.\\-()]", "");
    }

    public static String nettoyer(String valeur) {
        return estVide(valeur) ? null : valeur.strip().replaceAll("\\s+", " ");
    }
}
