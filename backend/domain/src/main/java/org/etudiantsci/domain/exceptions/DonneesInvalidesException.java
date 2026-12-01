package org.etudiantsci.domain.exceptions;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Saisie invalide : details contient un message par champ, à afficher sous le champ concerné.
 */
public class DonneesInvalidesException extends DomaineException {

    public DonneesInvalidesException(Map<String, String> champs) {
        super("DONNEES_INVALIDES", "Certains champs sont à corriger.", new LinkedHashMap<>(champs));
    }

    public static DonneesInvalidesException champ(String champ, String message) {
        return new DonneesInvalidesException(Map.of(champ, message));
    }
}
