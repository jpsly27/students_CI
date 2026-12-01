package org.etudiantsci.adapters.driven.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Envoi des e-mails par l'API HTTPS de Brevo (https://developers.brevo.com/reference/sendtransacemail). Sert quand le
 * SMTP est bloqué par l'hébergeur : Render bloque les ports 25, 465 et 587 sur ses services gratuits. Actif dès que
 * BREVO_API_KEY est renseignée ; l'expéditeur (MAIL_FROM) doit être une adresse vérifiée dans Brevo.
 */
@Component
public class EnvoiEmailBrevo {

    private static final Duration DELAI = Duration.ofSeconds(10);

    private final String cle;
    private final URI url;
    private final ObjectMapper json;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(DELAI).build();

    public EnvoiEmailBrevo(@Value("${app.email.brevo-cle:}") String cle,
                           @Value("${app.email.brevo-url:https://api.brevo.com/v3/smtp/email}") String url,
                           ObjectMapper json) {
        this.cle = cle == null ? "" : cle.strip();
        this.url = URI.create(url);
        this.json = json;
    }

    public boolean actif() {
        return !cle.isEmpty();
    }

    /** Lève EchecEnvoi si Brevo refuse le message (clé invalide, expéditeur non vérifié…) ou ne répond pas. */
    public void envoyer(String nomExpediteur, String emailExpediteur, String destinataire, String sujet, String texte) {
        String corps = json.writeValueAsString(Map.of(
                "sender", Map.of("name", nomExpediteur, "email", emailExpediteur),
                "to", List.of(Map.of("email", destinataire)),
                "subject", sujet,
                "textContent", texte));
        HttpRequest requete = HttpRequest.newBuilder(url)
                .timeout(DELAI)
                .header("api-key", cle)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corps))
                .build();
        try {
            HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
            if (reponse.statusCode() / 100 != 2) {
                throw new EchecEnvoi("Brevo a répondu " + reponse.statusCode() + " : " + reponse.body());
            }
        } catch (IOException e) {
            throw new EchecEnvoi("Brevo injoignable : " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new EchecEnvoi("Envoi interrompu");
        }
    }

    public static class EchecEnvoi extends RuntimeException {
        public EchecEnvoi(String message) {
            super(message);
        }
    }
}
