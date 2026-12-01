package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.membres.Matricule;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driver.AuthentificationPort;
import org.etudiantsci.domain.ports.driver.InscriptionPort;
import org.junit.jupiter.api.Test;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Démarrage complet avec le profil par défaut (dev) : migrations Flyway, validation du schéma, comptes de démonstration.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Testcontainers(disabledWithoutDocker = true)
class EtudiantsCiApplicationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private InscriptionPort inscription;
    @Autowired
    private AuthentificationPort authentification;
    @Autowired
    private CompteRepo compteRepo;
    @Autowired
    private EtudiantRepo etudiantRepo;
    @Autowired
    private Environment env;

    @Test
    void demarre_avec_postgresql_et_flyway() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void les_services_du_domaine_sont_transactionnels() {
        assertThat(AopUtils.isAopProxy(inscription)).isTrue();
        assertThat(AopUtils.isAopProxy(authentification)).isTrue();
    }

    @Test
    void le_profil_dev_cree_le_bureau_et_des_etudiants_de_demonstration() {
        var president = compteRepo.trouverParEmail(env.getRequiredProperty("app.dev.president.email")).orElseThrow();
        assertThat(president.getRoleBureau()).isEqualTo(RoleBureau.PRESIDENT);
        assertThat(etudiantRepo.trouverParCompte(president.getId())).hasValueSatisfying(e -> {
            assertThat(e.getStatut()).isEqualTo(StatutAdhesion.ACTIF);
            assertThat(Matricule.estValide(e.getMatricule())).as(e.getMatricule()).isTrue();
        });
        var aConfirmer = compteRepo.trouverParEmail(env.getRequiredProperty("app.dev.a-confirmer.email")).orElseThrow();
        assertThat(aConfirmer.isEmailConfirme()).isFalse();
    }
}
