package org.etudiantsci.domain.models.commun;

import java.text.Normalizer;
import java.util.Locale;
import java.util.random.RandomGenerator;

/**
 * Identifiants courts et lisibles :
 * - avec un nom : PRÉFIXE-3 premières lettres du nom-3 caractères aléatoires (COM-COC-7K2, RES-MAQ-X4P) ;
 * - sans nom : PRÉFIXE-8 caractères aléatoires (JOU-7KQ2M9XA).
 * Les caractères aléatoires excluent 0, 1, O, I et L, faciles à confondre.
 * L'unicité est garantie par le port GenerateurIdentifiants, qui retente en cas de doublon.
 */
public final class Identifiants {

    public static final String ALPHABET = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
    private static final int ALEATOIRE_NOMME = 3;
    private static final int ALEATOIRE_ANONYME = 8;

    private Identifiants() {
    }

    public static String candidat(TypeIdentifiant type, String nom, RandomGenerator aleatoire) {
        return type.isNomme()
                ? type.getPrefixe() + "-" + troisLettres(nom) + "-" + aleatoire(ALEATOIRE_NOMME, aleatoire)
                : type.getPrefixe() + "-" + aleatoire(ALEATOIRE_ANONYME, aleatoire);
    }

    /** « Maquis Chez Tantie Rose » -> MAQ ; « Port-Bouët » -> POR ; complété par des X sous 3 lettres. */
    static String troisLettres(String nom) {
        String lettres = Normalizer.normalize(nom == null ? "" : nom, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z]", "");
        return (lettres + "XXX").substring(0, 3);
    }

    private static String aleatoire(int longueur, RandomGenerator aleatoire) {
        StringBuilder resultat = new StringBuilder(longueur);
        for (int i = 0; i < longueur; i++) {
            resultat.append(ALPHABET.charAt(aleatoire.nextInt(ALPHABET.length())));
        }
        return resultat.toString();
    }
}
