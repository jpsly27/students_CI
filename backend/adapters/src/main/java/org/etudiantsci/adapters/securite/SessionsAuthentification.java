package org.etudiantsci.adapters.securite;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.models.securite.Compte;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Ouvre et ferme la session après une connexion vérifiée par le domaine.
 * <p>
 * Un membre du bureau passe par une étape intermédiaire : après son mot de passe, la session ne retient que
 * l'identifiant du compte en attente de code (10 minutes), sans aucune autorité ; elle n'est ouverte qu'avec le code.
 */
@Component
@RequiredArgsConstructor
public class SessionsAuthentification {

    public static final String ETUDIANT = "ETUDIANT";
    public static final String BUREAU = "BUREAU";
    static final String ATTENTE_CODE = "connexion.attenteCode";
    static final Duration DUREE_ATTENTE = Duration.ofMinutes(10);

    private final SecurityContextRepository depotContexte;
    private final CookieCsrfTokenRepository depotCsrf = CookieCsrfTokenRepository.withHttpOnlyFalse();

    private record AttenteCode(String compteId, Instant depuis) implements Serializable {
    }

    /** aUneFiche : autorité ETUDIANT ; bureau : autorité BUREAU (code de connexion vérifié). */
    public void ouvrir(HttpServletRequest requete, HttpServletResponse reponse, Compte compte, boolean aUneFiche,
                       boolean bureau) {
        HttpSession session = nouvelleSession(requete);
        session.removeAttribute(ATTENTE_CODE);
        List<GrantedAuthority> autorites = new ArrayList<>();
        if (aUneFiche) {
            autorites.add(new SimpleGrantedAuthority(ETUDIANT));
        }
        if (bureau) {
            autorites.add(new SimpleGrantedAuthority(BUREAU));
        }
        var authentification = UsernamePasswordAuthenticationToken.authenticated(
                new CompteConnecte(compte.getId(), compte.getEmail()), null, autorites);
        SecurityContext contexte = SecurityContextHolder.createEmptyContext();
        contexte.setAuthentication(authentification);
        SecurityContextHolder.setContext(contexte);
        depotContexte.saveContext(contexte, requete, reponse);
        // Nouveau jeton CSRF après connexion : le frontend le redemande (GET /auth/csrf)
        depotCsrf.saveToken(null, requete, reponse);
    }

    /** Mot de passe vérifié, code envoyé : rien n'est encore autorisé. */
    public void attendreCode(HttpServletRequest requete, HttpServletResponse reponse, String compteId,
                             Instant maintenant) {
        SecurityContextHolder.clearContext();
        depotContexte.saveContext(SecurityContextHolder.createEmptyContext(), requete, reponse);
        nouvelleSession(requete).setAttribute(ATTENTE_CODE, new AttenteCode(compteId, maintenant));
    }

    /** Compte qui attend son code dans cette session, ou null (aucun, ou plus de 10 minutes). */
    public String compteEnAttente(HttpServletRequest requete, Instant maintenant) {
        HttpSession session = requete.getSession(false);
        if (session == null || !(session.getAttribute(ATTENTE_CODE) instanceof AttenteCode attente)) {
            return null;
        }
        return attente.depuis().plus(DUREE_ATTENTE).isAfter(maintenant) ? attente.compteId() : null;
    }

    public void fermer(HttpServletRequest requete, HttpServletResponse reponse) {
        HttpSession session = requete.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        depotCsrf.saveToken(null, requete, reponse);
    }

    /** Nouvel identifiant de session à chaque étape de connexion (fixation de session). */
    private static HttpSession nouvelleSession(HttpServletRequest requete) {
        if (requete.getSession(false) != null) {
            requete.changeSessionId();
            return requete.getSession(false);
        }
        return requete.getSession(true);
    }

    public static CompteConnecte compteConnecte() {
        var authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification != null && authentification.getPrincipal() instanceof CompteConnecte connecte) {
            return connecte;
        }
        return null;
    }

    public static boolean aAutorite(String autorite) {
        var authentification = SecurityContextHolder.getContext().getAuthentication();
        return authentification != null && authentification.getAuthorities().stream()
                .anyMatch(a -> autorite.equals(a.getAuthority()));
    }
}
