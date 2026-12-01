package org.etudiantsci.adapters.utils;

import java.util.Locale;

public final class Recherches {

    private Recherches() {
    }

    /** Motif LIKE insensible à la casse (« %terme% »), ou null quand il n'y a rien à chercher. */
    public static String motif(String recherche) {
        if (recherche == null || recherche.isBlank()) {
            return null;
        }
        String echappe = recherche.strip().toLowerCase(Locale.ROOT).replace("%", "").replace("_", "");
        return echappe.isEmpty() ? null : "%" + echappe + "%";
    }
}
