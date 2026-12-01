package org.etudiantsci.domain.exceptions;

import java.util.Map;

/**
 * La donnée existe déjà (e-mail, nom de référentiel...).
 */
public class ConflitException extends DomaineException {

    public ConflitException(String code, String message) {
        super(code, message, Map.of());
    }
}
