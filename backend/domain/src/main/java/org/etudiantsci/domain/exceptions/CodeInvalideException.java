package org.etudiantsci.domain.exceptions;

import java.util.Map;

/**
 * Code de connexion erroné. Comme tout échec d'authentification, la transaction est validée : l'essai consommé est
 * enregistré.
 */
public class CodeInvalideException extends EchecAuthentificationException {

    public CodeInvalideException(int essaisRestants) {
        super("CODE_INVALIDE", essaisRestants > 0
                        ? "Code incorrect. Il vous reste " + essaisRestants + (essaisRestants > 1 ? " essais." : " essai.")
                        : "Code incorrect. Reconnectez-vous pour recevoir un nouveau code.",
                Map.of("essaisRestants", essaisRestants));
    }
}
