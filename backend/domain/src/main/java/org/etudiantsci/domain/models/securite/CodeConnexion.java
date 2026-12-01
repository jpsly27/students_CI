package org.etudiantsci.domain.models.securite;

import org.etudiantsci.domain.models.commun.Empreintes;

import java.time.Duration;
import java.time.Instant;

/**
 * Code à 6 chiffres envoyé par e-mail aux membres du bureau après leur mot de passe (double authentification).
 * Seule l'empreinte est stockée ; valable {@link #VALIDITE}, {@link #ESSAIS_MAX} essais, usage unique.
 */
public record CodeConnexion(String id, String compteId, String codeHache, Instant creeLe, Instant expireLe,
                            int essais, Instant utiliseLe) {

    public static final Duration VALIDITE = Duration.ofMinutes(10);
    public static final int ESSAIS_MAX = 5;
    public static final int LONGUEUR = 6;

    public static CodeConnexion nouveau(String id, String compteId, String code, Instant maintenant) {
        return new CodeConnexion(id, compteId, empreinte(compteId, code), maintenant, maintenant.plus(VALIDITE), 0,
                null);
    }

    /** L'empreinte dépend du compte : un même code n'a pas la même empreinte pour deux comptes. */
    public static String empreinte(String compteId, String code) {
        return Empreintes.sha256(compteId + ":" + (code == null ? "" : code.strip()));
    }

    public boolean estValide(Instant maintenant) {
        return utiliseLe == null && essais < ESSAIS_MAX && expireLe.isAfter(maintenant);
    }

    public boolean correspond(String code) {
        return Empreintes.egaux(codeHache, empreinte(compteId, code));
    }

    public CodeConnexion apresEchec() {
        return new CodeConnexion(id, compteId, codeHache, creeLe, expireLe, essais + 1, utiliseLe);
    }

    public CodeConnexion utilise(Instant maintenant) {
        return new CodeConnexion(id, compteId, codeHache, creeLe, expireLe, essais, maintenant);
    }

    public int essaisRestants() {
        return Math.max(0, ESSAIS_MAX - essais);
    }
}
