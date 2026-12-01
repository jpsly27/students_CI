package org.etudiantsci.adapters.responses;

import java.util.Map;

/**
 * Format unique des erreurs de l'API (section 8 du cahier des charges).
 */
public record ErreurApi(String code, String message, Map<String, Object> details) {

    public static ErreurApi de(String code, String message) {
        return new ErreurApi(code, message, Map.of());
    }
}
