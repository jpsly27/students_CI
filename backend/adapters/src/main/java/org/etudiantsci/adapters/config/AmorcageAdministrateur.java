package org.etudiantsci.adapters.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.etudiantsci.domain.ports.driver.BureauPort;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Crée au démarrage le premier compte d'administration (rôle président, sans fiche d'adhérent), s'il est configuré
 * et n'existe pas encore : app.admin-initial.email / mot-de-passe / nom (variables ADMIN_EMAIL, ADMIN_MOT_DE_PASSE,
 * ADMIN_NOM). Un compte existant n'est jamais modifié. Ce compte nomme ensuite le vrai bureau.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AmorcageAdministrateur implements ApplicationRunner {

    private final BureauPort bureau;
    private final Environment environnement;

    @Override
    public void run(ApplicationArguments arguments) {
        String email = environnement.getProperty("app.admin-initial.email", "");
        String motDePasse = environnement.getProperty("app.admin-initial.mot-de-passe", "");
        String nom = environnement.getProperty("app.admin-initial.nom", "Administrateur");
        if (email.isBlank()) {
            return;
        }
        if (motDePasse.isBlank()) {
            log.warn("app.admin-initial.email est renseigné sans mot de passe : aucun compte d'administration créé.");
            return;
        }
        if (bureau.amorcerAdministrateur(email, nom, motDePasse)) {
            log.info("Compte d'administration initial créé : {}", email);
        }
    }
}
