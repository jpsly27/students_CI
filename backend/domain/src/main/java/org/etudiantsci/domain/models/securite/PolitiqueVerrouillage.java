package org.etudiantsci.domain.models.securite;

import java.time.Duration;

/**
 * Verrouillage progressif après des échecs de connexion consécutifs :
 * 5 échecs -> 15 min, 10 -> 30 min, 15 -> 1 h... plafonné à 24 h.
 */
public final class PolitiqueVerrouillage {

    public static final int SEUIL = 5;
    private static final Duration PREMIER_VERROUILLAGE = Duration.ofMinutes(15);
    private static final Duration VERROUILLAGE_MAX = Duration.ofHours(24);

    private PolitiqueVerrouillage() {
    }

    /** Durée du verrouillage déclenché par ce nombre d'échecs consécutifs, ou null s'il n'en déclenche pas. */
    public static Duration apresEchecs(int echecsConsecutifs) {
        if (echecsConsecutifs < SEUIL || echecsConsecutifs % SEUIL != 0) {
            return null;
        }
        int palier = Math.min(echecsConsecutifs / SEUIL - 1, 10);
        Duration duree = PREMIER_VERROUILLAGE.multipliedBy(1L << palier);
        return duree.compareTo(VERROUILLAGE_MAX) > 0 ? VERROUILLAGE_MAX : duree;
    }
}
