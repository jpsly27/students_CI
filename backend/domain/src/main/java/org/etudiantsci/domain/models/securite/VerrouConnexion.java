package org.etudiantsci.domain.models.securite;

import org.etudiantsci.domain.models.commun.Empreintes;

import java.time.Duration;
import java.time.Instant;

/**
 * Échecs de connexion consécutifs pour un identifiant (e-mail ou matricule) DEPUIS une origine (adresse IP). Le
 * verrouillage progressif ({@link PolitiqueVerrouillage}) ne bloque que cette origine : un inconnu qui tape cinq
 * mauvais mots de passe ne bloque que lui-même, jamais le titulaire du compte connecté ailleurs. Il s'applique aussi
 * aux identifiants inconnus, pour que la réponse « trop de tentatives » ne révèle pas quels comptes existent.
 * <p>
 * Seules des empreintes SHA-256 sont stockées (ni l'identifiant saisi, ni l'IP).
 */
public record VerrouConnexion(String cle, String empreinteIdentifiant, int echecs, Instant verrouilleJusqua,
                              Instant majLe) {

    public static final String ORIGINE_INCONNUE = "inconnue";

    public static String cle(String identifiantNormalise, String origine) {
        return Empreintes.sha256(identifiantNormalise + "|"
                + (origine == null || origine.isBlank() ? ORIGINE_INCONNUE : origine));
    }

    public static String empreinteIdentifiant(String identifiantNormalise) {
        return Empreintes.sha256(identifiantNormalise);
    }

    public static VerrouConnexion nouveau(String cle, String empreinteIdentifiant) {
        return new VerrouConnexion(cle, empreinteIdentifiant, 0, null, null);
    }

    public boolean estVerrouille(Instant maintenant) {
        return verrouilleJusqua != null && verrouilleJusqua.isAfter(maintenant);
    }

    /** Un échec de plus ; verrouille cette origine quand la politique le prévoit. */
    public VerrouConnexion apresEchec(Instant maintenant) {
        int total = echecs + 1;
        Duration duree = PolitiqueVerrouillage.apresEchecs(total);
        return new VerrouConnexion(cle, empreinteIdentifiant, total,
                duree != null ? maintenant.plus(duree) : verrouilleJusqua, maintenant);
    }
}
