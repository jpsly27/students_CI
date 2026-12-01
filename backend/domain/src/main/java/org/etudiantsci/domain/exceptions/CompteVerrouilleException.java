package org.etudiantsci.domain.exceptions;

import java.time.Instant;
import java.util.Map;

public class CompteVerrouilleException extends EchecAuthentificationException {

    public CompteVerrouilleException(Instant jusqua) {
        super("COMPTE_VERROUILLE",
                "Trop de tentatives depuis cet appareil : la connexion y est bloquée temporairement. Réessayez plus tard ou "
                        + "réinitialisez votre mot de passe.",
                Map.of("jusqua", jusqua.toString()));
    }
}
