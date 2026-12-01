package org.etudiantsci.domain.exceptions;

import java.util.Map;

/**
 * Action refusée par une règle métier (transition interdite, état incompatible...).
 */
public class RegleMetierException extends DomaineException {

    public RegleMetierException(String code, String message) {
        super(code, message, Map.of());
    }

    public RegleMetierException(String code, String message, Map<String, Object> details) {
        super(code, message, details);
    }
}
