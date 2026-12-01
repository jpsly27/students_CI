package org.etudiantsci.domain.exceptions;

import java.util.Map;

/**
 * Ressource inexistante, ou hors de portée de l'utilisateur connecté (même réponse dans les deux cas).
 */
public class RessourceIntrouvableException extends DomaineException {

    public RessourceIntrouvableException(String message) {
        super("INTROUVABLE", message, Map.of());
    }

    /** Variante au code plus précis, avec des détails pour l'écran d'erreur. */
    public RessourceIntrouvableException(String code, String message, Map<String, Object> details) {
        super(code, message, details);
    }
}
