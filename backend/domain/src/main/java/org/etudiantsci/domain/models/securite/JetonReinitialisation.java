package org.etudiantsci.domain.models.securite;

import org.etudiantsci.domain.models.commun.Empreintes;

import java.time.Instant;

/**
 * Lien de réinitialisation de mot de passe : seul le hachage du jeton est conservé ; usage unique, 30 minutes.
 */
public record JetonReinitialisation(String id, String compteId, String jetonHache, Instant expireLe, Instant utiliseLe) {

    public boolean estValide(Instant maintenant) {
        return utiliseLe == null && expireLe.isAfter(maintenant);
    }

    public JetonReinitialisation utilise(Instant maintenant) {
        return new JetonReinitialisation(id, compteId, jetonHache, expireLe, maintenant);
    }

    /** Empreinte SHA-256 (hexadécimal) du jeton envoyé par e-mail : c'est elle qui est stockée et recherchée. */
    public static String empreinte(String jeton) {
        return Empreintes.sha256(jeton);
    }
}
