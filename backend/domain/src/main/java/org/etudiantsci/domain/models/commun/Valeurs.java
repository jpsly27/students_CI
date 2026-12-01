package org.etudiantsci.domain.models.commun;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Petites cartes clé -> valeur pour le journal d'audit ; contrairement à Map.of, accepte les valeurs nulles.
 */
public final class Valeurs {

    private Valeurs() {
    }

    public static Map<String, Object> de(Object... clesValeurs) {
        if (clesValeurs.length % 2 != 0) {
            throw new IllegalArgumentException("Nombre pair d'arguments attendu");
        }
        Map<String, Object> valeurs = new LinkedHashMap<>();
        for (int i = 0; i < clesValeurs.length; i += 2) {
            valeurs.put((String) clesValeurs[i], clesValeurs[i + 1]);
        }
        return valeurs;
    }
}
