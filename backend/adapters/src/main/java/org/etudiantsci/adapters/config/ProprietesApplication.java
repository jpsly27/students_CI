package org.etudiantsci.adapters.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propriétés app.* : nom affiché dans les e-mails, adresse publique du frontend (liens des e-mails), expéditeur, et
 * écriture des liens et codes dans les journaux (développement seulement).
 */
@ConfigurationProperties(prefix = "app")
public record ProprietesApplication(String nom, String urlPublique, String emailExpediteur, boolean journaliserLiens) {
}
