package org.etudiantsci.adapters.driver.apiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.etudiantsci.adapters.driven.impl.ServiceSatureException;
import org.etudiantsci.adapters.responses.ErreurApi;
import org.etudiantsci.domain.exceptions.AccesRefuseException;
import org.etudiantsci.domain.exceptions.CompteVerrouilleException;
import org.etudiantsci.domain.exceptions.ConflitException;
import org.etudiantsci.domain.exceptions.DomaineException;
import org.etudiantsci.domain.exceptions.EchecAuthentificationException;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.exceptions.RessourceIntrouvableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Traduit les exceptions en réponses {code, message, details} avec le bon statut HTTP.
 */
@Slf4j
@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(DomaineException.class)
    ResponseEntity<ErreurApi> domaine(DomaineException e, HttpServletRequest requete) {
        if ("COMPTE_DESACTIVE".equals(e.getCode()) && e instanceof AccesRefuseException) {
            // Compte désactivé pendant une session ouverte : la session s'arrête ici.
            HttpSession session = requete.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }
        return ResponseEntity.status(statut(e)).body(new ErreurApi(e.getCode(), e.getMessage(), e.getDetails()));
    }

    private static HttpStatus statut(DomaineException e) {
        if (e instanceof CompteVerrouilleException) {
            return HttpStatus.LOCKED;
        }
        if (e instanceof EchecAuthentificationException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (e instanceof AccesRefuseException) {
            return HttpStatus.FORBIDDEN;
        }
        if (e instanceof RessourceIntrouvableException) {
            return HttpStatus.NOT_FOUND;
        }
        if (e instanceof ConflitException) {
            return HttpStatus.CONFLICT;
        }
        if (e instanceof RegleMetierException) {
            return HttpStatus.UNPROCESSABLE_CONTENT;
        }
        return HttpStatus.BAD_REQUEST;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErreurApi> validation(MethodArgumentNotValidException e) {
        Map<String, Object> champs = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> champs.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .body(new ErreurApi("DONNEES_INVALIDES", "Certains champs sont à corriger.", champs));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ErreurApi> requeteIllisible(Exception e) {
        return ResponseEntity.badRequest()
                .body(ErreurApi.de("REQUETE_INVALIDE", "La requête est mal formée : vérifiez les valeurs saisies."));
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ErreurApi> formatNonGere() {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ErreurApi.de("REQUETE_INVALIDE", "Format de requête non pris en charge."));
    }

    /** Mémoire du serveur protégée : la demande est à refaire un peu plus tard. */
    @ExceptionHandler(ServiceSatureException.class)
    ResponseEntity<ErreurApi> sature(ServiceSatureException e) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).header("Retry-After", "5")
                .body(ErreurApi.de("SERVICE_OCCUPE", e.getMessage()));
    }

    @ExceptionHandler(AuthenticationCredentialsNotFoundException.class)
    ResponseEntity<ErreurApi> nonConnecte() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ErreurApi.de("NON_CONNECTE", "Connectez-vous pour continuer."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErreurApi> conflit(DataIntegrityViolationException e) {
        log.warn("Contrainte d'intégrité : {}", e.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErreurApi.de("CONFLIT", "Cette donnée existe déjà ou a été modifiée entre-temps. Rechargez la page."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ErreurApi> modifieeEntreTemps() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ErreurApi.de("MODIFIE_ENTRE_TEMPS", "Cette fiche vient d'être modifiée par quelqu'un d'autre : rechargez la page."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ErreurApi> introuvable() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErreurApi.de("INTROUVABLE", "Adresse inconnue."));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErreurApi> inattendue(Exception e) {
        String reference = UUID.randomUUID().toString().substring(0, 8);
        log.error("Erreur inattendue (référence {})", reference, e);
        return ResponseEntity.internalServerError().body(new ErreurApi("ERREUR_INTERNE",
                "Une erreur est survenue. Réessayez dans un instant.", Map.of("reference", reference)));
    }
}
