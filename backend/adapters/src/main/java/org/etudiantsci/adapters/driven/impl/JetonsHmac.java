package org.etudiantsci.adapters.driven.impl;

import org.etudiantsci.domain.ports.driven.JetonsCompte;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;

/**
 * Signatures HMAC-SHA256 (clé app.cles.secret, variable APP_SECRET) des liens envoyés par e-mail, 22 caractères
 * base64url (132 bits). Sans la clé, impossible de les fabriquer ; avec elle, le serveur les recalcule sans rien
 * stocker. Changer la clé invalide les liens de confirmation déjà envoyés.
 */
@Component
public class JetonsHmac implements JetonsCompte {

    private static final int LONGUEUR = 22;
    private static final int CLE_MIN = 32;

    private final SecretKeySpec cle;

    public JetonsHmac(@Value("${app.cles.secret:}") String secret) {
        if (secret == null || secret.length() < CLE_MIN) {
            throw new IllegalStateException("app.cles.secret (variable APP_SECRET) doit contenir au moins " + CLE_MIN
                    + " caractères : c'est la clé qui signe les liens envoyés par e-mail.");
        }
        this.cle = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Override
    public String jetonConfirmationEmail(String compteId, String email) {
        return signer("email:" + compteId + ":" + email);
    }

    private String signer(String texte) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(cle);
            byte[] signature = mac.doFinal(texte.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(signature).substring(0, LONGUEUR);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 indisponible", e);
        }
    }
}
