package org.etudiantsci.domain.models.commun;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Empreinte SHA-256 (hexadécimal) d'un jeton : c'est elle qui est stockée et recherchée, jamais le jeton.
 */
public final class Empreintes {

    private Empreintes() {
    }

    /** Comparaison en temps constant de deux jetons (signature d'un QR). */
    public static boolean egaux(String attendu, String recu) {
        return attendu != null && recu != null && MessageDigest.isEqual(attendu.getBytes(StandardCharsets.UTF_8),
                recu.getBytes(StandardCharsets.UTF_8));
    }

    public static String sha256(String jeton) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest((jeton == null ? "" : jeton).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
