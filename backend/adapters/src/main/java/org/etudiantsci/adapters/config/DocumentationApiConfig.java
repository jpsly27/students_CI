package org.etudiantsci.adapters.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.csrf.CsrfToken;

/**
 * Documentation OpenAPI servie sur /api/v1/docs (JSON) et /api/v1/docs/ui (Swagger UI).
 */
@Configuration
public class DocumentationApiConfig {

    static {
        // Résolus côté serveur (session, jeton CSRF), jamais envoyés par le client : à ne pas afficher comme paramètres.
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(ContexteEtudiant.class, ContexteBureau.class, CsrfToken.class);
    }

    private static final String DESCRIPTION = """
            API du portail des étudiants ivoiriens au Sénégal.

            **Familles de routes**
            - `/api/v1/public/**` : sans compte (établissements, réglages de l'association, inscription).
            - `/api/v1/auth/**` : connexion (e-mail ou matricule), code du bureau, mot de passe oublié, confirmation
              de l'adresse e-mail, personne connectée (`/auth/me`).
            - `/api/v1/compte/**` : toute personne connectée (mot de passe, renvoi du lien de confirmation).
            - `/api/v1/espace/**` : étudiant connecté (sa fiche, son profil).
            - `/api/v1/admin/**` : bureau, après le code reçu par e-mail. Chaque action vérifie la permission du rôle.

            **Session et CSRF**
            - La connexion dépose le cookie de session `ETUDIANTSCI_SESSION` (HttpOnly, 12 h).
            - Toute requête POST, PUT, PATCH ou DELETE doit porter l'en-tête `X-XSRF-TOKEN` égal au cookie `XSRF-TOKEN`.
              Ce cookie est déposé par `GET /api/v1/auth/csrf` et renouvelé après chaque connexion.

            **Erreurs** : toujours `{ "code", "message", "details" }`. `message` est prêt à afficher ;
            `details` contient une erreur par champ pour les saisies invalides (400 `DONNEES_INVALIDES`).
            """;

    @Bean
    OpenAPI documentationApi() {
        return new OpenAPI()
                .info(new Info().title("API du portail des étudiants").version("v1").description(DESCRIPTION))
                .components(new Components()
                        .addSecuritySchemes("session", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE).name("ETUDIANTSCI_SESSION")
                                .description("Cookie de session déposé par la connexion"))
                        .addSecuritySchemes("csrf", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER).name("X-XSRF-TOKEN")
                                .description("Valeur du cookie XSRF-TOKEN, obligatoire en écriture")));
    }
}
