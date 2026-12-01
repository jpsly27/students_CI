package org.etudiantsci.domain.exceptions;

import java.util.Map;

/**
 * L'utilisateur est identifié mais son rôle ou son compte ne permet pas l'action.
 */
public class AccesRefuseException extends DomaineException {

    public AccesRefuseException(String message) {
        super("ACCES_REFUSE", message, Map.of());
    }

    public AccesRefuseException(String code, String message) {
        super(code, message, Map.of());
    }
}
