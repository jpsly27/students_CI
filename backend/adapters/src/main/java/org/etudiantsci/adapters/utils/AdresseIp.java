package org.etudiantsci.adapters.utils;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Adresse IP du client, lue sans faire confiance à ce que l'appelant écrit lui-même.
 * <p>
 * Chaque relais (Render, puis Vercel devant lui) ajoute à droite de X-Forwarded-For l'adresse qu'il a vue ; ce qui
 * est plus à gauche vient de l'appelant et peut être inventé. On compte donc depuis la droite le nombre de relais de
 * confiance ({@code app.reseau.proxies-de-confiance} : 0 en local, 2 en production derrière Vercel et Render).
 * <ul>
 *     <li>{@link #client} : l'adresse du visiteur, telle que le relais le plus éloigné l'a vue ;</li>
 *     <li>{@link #pair} : l'adresse vue par le premier relais (Render), impossible à falsifier, mais commune à tous
 *     ceux qui passent par Vercel. Elle sert de second garde-fou aux limites de demandes, pour qui appellerait l'API
 *     directement en inventant son X-Forwarded-For.</li>
 * </ul>
 * Au journal d'audit, l'adresse est tronquée (« 41.207.x.x ») : collecte minimale des données personnelles.
 */
public final class AdresseIp {

    private static volatile int proxiesDeConfiance = 0;

    private AdresseIp() {
    }

    /** Appelé au démarrage (ConfigurationReseau). */
    public static void configurer(int relais) {
        proxiesDeConfiance = Math.max(0, relais);
    }

    public static String client(HttpServletRequest requete) {
        return depuisLaDroite(requete, proxiesDeConfiance);
    }

    public static String pair(HttpServletRequest requete) {
        return depuisLaDroite(requete, Math.min(proxiesDeConfiance, 1));
    }

    public static String requeteCouranteTronquee() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributs)) {
            return null;
        }
        return tronquer(client(attributs.getRequest()));
    }

    /** Chaîne des adresses, de l'origine annoncée jusqu'au voisin direct ; on prend la n-ième en partant de la droite. */
    static String depuisLaDroite(HttpServletRequest requete, int rang) {
        List<String> chaine = new ArrayList<>();
        String transmise = requete.getHeader("X-Forwarded-For");
        if (transmise != null) {
            for (String partie : transmise.split(",")) {
                if (!partie.isBlank()) {
                    chaine.add(partie.strip());
                }
            }
        }
        chaine.add(requete.getRemoteAddr());
        return chaine.get(Math.max(0, chaine.size() - 1 - rang));
    }

    static String tronquer(String ip) {
        if (ip == null) {
            return null;
        }
        if (ip.equals("127.0.0.1") || ip.equals("::1") || ip.equals("0:0:0:0:0:0:0:1")) {
            return "local";
        }
        if (ip.contains(".")) {
            String[] parties = ip.split("\\.");
            return parties.length == 4 ? parties[0] + "." + parties[1] + ".x.x" : "x.x.x.x";
        }
        String[] groupes = ip.split(":");
        return groupes.length >= 2 ? groupes[0] + ":" + groupes[1] + ":x" : ip;
    }
}
