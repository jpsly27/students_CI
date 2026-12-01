package org.etudiantsci.domain.exceptions;

import java.util.Map;

/**
 * Échec de connexion. Le compteur d'échecs du compte est enregistré avant de lever l'exception :
 * les adaptateurs ne doivent pas annuler la transaction pour cette famille d'exceptions.
 */
public abstract class EchecAuthentificationException extends DomaineException {

    protected EchecAuthentificationException(String code, String message, Map<String, Object> details) {
        super(code, message, details);
    }
}
