package org.etudiantsci.domain.exceptions;

import java.util.Map;

public class IdentifiantsInvalidesException extends EchecAuthentificationException {

    public IdentifiantsInvalidesException() {
        super("IDENTIFIANTS_INVALIDES", "Identifiant ou mot de passe incorrect.", Map.of());
    }
}
