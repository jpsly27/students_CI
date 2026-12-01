package org.etudiantsci.adapters.config.security;

import org.etudiantsci.adapters.securite.ReponsesSecurite;
import org.etudiantsci.adapters.securite.SessionsAuthentification;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

/**
 * Sessions par cookie HttpOnly (stockées en base par Spring Session) et protection CSRF « SPA » : le frontend lit le
 * cookie XSRF-TOKEN et le renvoie dans l'en-tête X-XSRF-TOKEN. La connexion elle-même est vérifiée par le domaine
 * (AuthentificationPort), pas par un formulaire Spring.
 * <p>
 * Autorités de session : ETUDIANT (compte avec fiche d'adhérent), BUREAU (rôle au bureau ET code de connexion
 * saisi). Les permissions fines sont vérifiées par le domaine (ContexteBureau.exiger).
 */
@Configuration
@EnableWebSecurity
public class SecuriteConfig {

    @Bean
    SecurityFilterChain filtreSecurite(HttpSecurity http, ReponsesSecurite reponses,
                                       SecurityContextRepository depotContexte) throws Exception {
        http
                .csrf(csrf -> csrf.spa())
                .securityContext(contexte -> contexte.securityContextRepository(depotContexte))
                .authorizeHttpRequests(acces -> acces
                        .requestMatchers("/api/v1/espace/**").hasAuthority(SessionsAuthentification.ETUDIANT)
                        .requestMatchers("/api/v1/admin/**").hasAuthority(SessionsAuthentification.BUREAU)
                        .requestMatchers("/api/v1/compte/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(erreurs -> erreurs.authenticationEntryPoint(reponses).accessDeniedHandler(reponses))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable);
        return http.build();
    }

    @Bean
    SecurityContextRepository depotContexteSecurite() {
        return new HttpSessionSecurityContextRepository();
    }

    /** Aucun compte en mémoire : évite le mot de passe généré par Spring Boot. */
    @Bean
    UserDetailsService aucunUtilisateurEnMemoire() {
        return identifiant -> {
            throw new UsernameNotFoundException("Authentification gérée par le domaine");
        };
    }
}
