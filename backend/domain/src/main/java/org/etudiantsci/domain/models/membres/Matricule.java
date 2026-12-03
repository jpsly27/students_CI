package org.etudiantsci.domain.models.membres;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Matricule d'adhérent : {@code SIGLE-AA-NNNNN-C}, par exemple {@code AMIMED-26-00427-K}.
 * <ul>
 *     <li>SIGLE : sigle de l'association (configuration, 2 à 8 lettres) ;</li>
 *     <li>AA : année d'adhésion ;</li>
 *     <li>NNNNN : numéro d'ordre tiré d'une séquence de la base, jamais réutilisé ;</li>
 *     <li>C : lettre de contrôle calculée sur les 7 chiffres.</li>
 * </ul>
 * La lettre de contrôle détecte toute faute sur un chiffre et toute inversion de deux chiffres voisins : chiffre i
 * (1 à 7) pondéré par i, somme modulo 23 (nombre premier), lettre prise dans un alphabet de 23 lettres sans I, L
 * ni O. Un matricule mal recopié est donc refusé au lieu de désigner un autre étudiant.
 */
public final class Matricule {

    static final String LETTRES = "ABCDEFGHJKMNPQRSTUVWXYZ";
    public static final long NUMERO_MAX = 99_999;
    private static final Pattern SIGLE = Pattern.compile("^[A-Z]{2,8}$");
    private static final Pattern FORMAT = Pattern.compile("^([A-Z]{2,8})-(\\d{2})-(\\d{5})-([A-Z])$");
    private static final Pattern SANS_TIRETS = Pattern.compile("^([A-Z]{2,8})(\\d{2})(\\d{5})([A-Z])$");

    private Matricule() {
    }

    public static String composer(String sigle, int annee, long numero) {
        if (sigle == null || !SIGLE.matcher(sigle).matches()) {
            throw new IllegalArgumentException("Sigle de matricule invalide : 2 à 8 lettres majuscules attendues");
        }
        if (numero < 1 || numero > NUMERO_MAX) {
            throw new IllegalStateException("Numéro de matricule hors limites : " + numero);
        }
        String chiffres = "%02d%05d".formatted(annee % 100, numero);
        return sigle + "-" + chiffres.substring(0, 2) + "-" + chiffres.substring(2) + "-" + lettreControle(chiffres);
    }

    static char lettreControle(String chiffres) {
        int somme = 0;
        for (int i = 0; i < chiffres.length(); i++) {
            somme += (chiffres.charAt(i) - '0') * (i + 1);
        }
        return LETTRES.charAt(somme % LETTRES.length());
    }

    /**
     * Saisie libre (minuscules, espaces, tirets oubliés) remise en forme : « amimed 26 00427 k » → « AMIMED-26-00427-K ».
     * Ne vérifie pas la lettre de contrôle (voir {@link #estValide}).
     */
    public static String normaliser(String saisie) {
        if (saisie == null) {
            return "";
        }
        String compact = saisie.toUpperCase(Locale.ROOT).replaceAll("[\\s_]", "");
        Matcher sansTirets = SANS_TIRETS.matcher(compact.replace("-", ""));
        if (sansTirets.matches()) {
            return sansTirets.group(1) + "-" + sansTirets.group(2) + "-" + sansTirets.group(3) + "-" + sansTirets.group(4);
        }
        return compact;
    }

    /** Format correct et lettre de contrôle juste (matricule déjà normalisé). */
    public static boolean estValide(String matricule) {
        if (matricule == null) {
            return false;
        }
        Matcher m = FORMAT.matcher(matricule);
        return m.matches() && lettreControle(m.group(2) + m.group(3)) == m.group(4).charAt(0);
    }
}
