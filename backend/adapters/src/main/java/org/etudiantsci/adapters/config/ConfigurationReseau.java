package org.etudiantsci.adapters.config;

import org.etudiantsci.adapters.utils.AdresseIp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Nombre de relais (proxys) de confiance devant l'API : 0 en local, 2 en production (Vercel puis Render).
 * Voir {@link AdresseIp}.
 */
@Configuration
public class ConfigurationReseau {

    public ConfigurationReseau(@Value("${app.reseau.proxies-de-confiance:0}") int relais) {
        AdresseIp.configurer(relais);
    }
}
