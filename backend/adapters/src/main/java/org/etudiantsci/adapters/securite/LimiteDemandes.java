package org.etudiantsci.adapters.securite;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.etudiantsci.adapters.utils.AdresseIp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

/**
 * Limite le nombre de demandes par adresse IP sur les routes qui coûtent cher (vérification d'un mot de passe) ou qui
 * envoient un e-mail, et sur celles qu'un robot pourrait répéter (inscriptions).
 * <p>
 * Deux compteurs par règle : l'adresse du visiteur ({@link AdresseIp#client}) avec la limite de la règle, et
 * l'adresse vue par le premier relais ({@link AdresseIp#pair}), non falsifiable, avec une limite {@value #FACTEUR_PAIR}
 * fois plus large. Les limites restent larges : beaucoup d'étudiants d'une même cité universitaire partagent la
 * même adresse IP (Wi-Fi, opérateur mobile).
 * <p>
 * Au-delà : 429 {@code TROP_DE_DEMANDES} avec l'en-tête Retry-After. Désactivable ({@code app.limites.actives=false},
 * tests d'intégration).
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class LimiteDemandes extends OncePerRequestFilter {

    static final int FACTEUR_PAIR = 5;

    record Regle(String nom, String motif, int limite, Duration periode) {
    }

    static final List<Regle> REGLES = List.of(
            new Regle("connexion", "/api/v1/auth/login", 20, Duration.ofMinutes(5)),
            new Regle("code", "/api/v1/auth/login/code", 20, Duration.ofMinutes(5)),
            new Regle("renvoi-code", "/api/v1/auth/login/code/renvoi", 5, Duration.ofMinutes(15)),
            new Regle("oubli", "/api/v1/auth/password/forgot", 5, Duration.ofMinutes(15)),
            new Regle("lien", "/api/v1/auth/password/reset", 20, Duration.ofMinutes(15)),
            new Regle("lien", "/api/v1/auth/email/verify", 20, Duration.ofMinutes(15)),
            new Regle("renvoi-confirmation", "/api/v1/compte/email/verification", 3, Duration.ofHours(1)),
            new Regle("inscription", "/api/v1/public/inscriptions", 10, Duration.ofHours(1)));

    private final AntPathMatcher chemins = new AntPathMatcher();
    private final CompteurDemandes compteur;
    private final boolean actives;

    public LimiteDemandes(@Value("${app.limites.actives:true}") boolean actives, Clock horloge) {
        this.actives = actives;
        this.compteur = new CompteurDemandes(horloge);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest requete) {
        return !actives || !"POST".equals(requete.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain suite)
            throws ServletException, IOException {
        String chemin = requete.getRequestURI().substring(requete.getContextPath().length());
        for (Regle regle : REGLES) {
            if (chemins.match(regle.motif(), chemin)) {
                long attente = verifier(regle, requete);
                if (attente > 0) {
                    refuser(reponse, attente);
                    return;
                }
                break;
            }
        }
        suite.doFilter(requete, reponse);
    }

    private long verifier(Regle regle, HttpServletRequest requete) {
        String client = AdresseIp.client(requete);
        String pair = AdresseIp.pair(requete);
        long attente = compteur.consommer(regle.nom() + "|" + client, regle.limite(), regle.periode());
        if (attente == 0 && !pair.equals(client)) {
            attente = compteur.consommer(regle.nom() + "|relais|" + pair, regle.limite() * FACTEUR_PAIR, regle.periode());
        }
        return attente;
    }

    private static void refuser(HttpServletResponse reponse, long attenteSecondes) throws IOException {
        long minutes = Math.max(1, (attenteSecondes + 59) / 60);
        reponse.setStatus(429);
        reponse.setHeader("Retry-After", Long.toString(attenteSecondes));
        reponse.setContentType(MediaType.APPLICATION_JSON_VALUE);
        reponse.setCharacterEncoding("UTF-8");
        reponse.getWriter().write("{\"code\":\"TROP_DE_DEMANDES\",\"message\":\"Trop de tentatives depuis cette connexion. "
                + "Réessayez dans " + minutes + (minutes > 1 ? " minutes" : " minute") + ".\",\"details\":{}}");
    }

    /** Tests : remet les compteurs à zéro. */
    public void vider() {
        compteur.vider();
    }
}
