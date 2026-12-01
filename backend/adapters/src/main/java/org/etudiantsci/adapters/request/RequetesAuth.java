package org.etudiantsci.adapters.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Corps des requêtes de connexion et de mot de passe.
 */
public final class RequetesAuth {

    private RequetesAuth() {
    }

    public record Connexion(
            @Schema(example = "awa.kone@exemple.com", description = "Adresse e-mail ou matricule")
            @NotBlank(message = "Saisissez votre adresse e-mail ou votre matricule.") String identifiant,
            @Schema(example = "Attieke-2026")
            @NotBlank(message = "Saisissez votre mot de passe.") String motDePasse) {
    }

    public record Code(@Schema(example = "482913") @NotBlank(message = "Saisissez le code reçu par e-mail.") String code) {
    }

    public record MotDePasseOublie(
            @NotBlank(message = "Saisissez votre adresse e-mail ou votre matricule.") String identifiant) {
    }

    public record NouveauMotDePasse(@NotBlank String jeton,
                                    @NotBlank(message = "Choisissez un mot de passe.") String motDePasse) {
    }

    public record ChangementMotDePasse(String actuel, String nouveau) {
    }

    public record Confirmation(@Schema(example = "CPT-KON-2AB.x7Qk2mP9aBcD3eF4gH5iJk") String code) {
    }
}
