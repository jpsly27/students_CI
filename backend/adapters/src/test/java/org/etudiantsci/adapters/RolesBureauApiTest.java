package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.securite.RoleBureau;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Bureau annoncé par le président : président, vice-président, trésorière, trésorière adjointe.
 */
class RolesBureauApiTest extends TestIntegration {

    @Test
    void le_vice_president_fait_tout_sauf_composer_le_bureau() {
        Inscrit inscrit = inscrire("Vice");
        confirmer(inscrit.email());
        ClientApi vicePresident = bureau(RoleBureau.VICE_PRESIDENT);

        assertThat(vicePresident.post("/api/v1/admin/etudiants/" + inscrit.compteId() + "/validation", Map.of()).statut())
                .isEqualTo(200);
        assertThat(vicePresident.get("/api/v1/admin/journal").statut()).isEqualTo(200);
        assertThat(vicePresident.get("/api/v1/admin/paiements?statut=DECLARE").statut()).isEqualTo(200);
        ClientApi.Reponse bureau = vicePresident.post("/api/v1/admin/bureau",
                Map.of("identifiant", inscrit.email(), "role", "MEMBRE"));
        assertThat(bureau.statut()).isEqualTo(403);
    }

    @Test
    void la_tresoriere_adjointe_a_les_droits_de_la_tresoriere() {
        ClientApi adjointe = bureau(RoleBureau.TRESORIER_ADJOINT);

        ClientApi.Reponse moi = adjointe.get("/api/v1/auth/me");
        assertThat((String) moi.json("$.bureau.libelle")).isEqualTo("Trésorier(ère) adjoint(e)");
        assertThat((List<String>) moi.json("$.bureau.permissions"))
                .containsExactlyInAnyOrder("CONSULTER_ETUDIANTS", "CONSULTER_COTISATIONS", "GERER_COTISATIONS",
                        "VALIDER_PAIEMENTS");
    }

    @Test
    void le_president_nomme_le_vice_president_et_la_tresoriere_adjointe() {
        ClientApi president = bureau(RoleBureau.PRESIDENT);
        Membre vice = membre("Coulibaly");
        Membre adjointe = membre("Kone");

        assertThat(president.post("/api/v1/admin/bureau", Map.of("identifiant", vice.matricule(), "role", "VICE_PRESIDENT"))
                .statut()).isEqualTo(201);
        assertThat(president.post("/api/v1/admin/bureau", Map.of("identifiant", adjointe.email(), "role", "TRESORIER_ADJOINT"))
                .statut()).isEqualTo(201);

        List<String> roles = president.get("/api/v1/admin/bureau").json("$[*].role");
        assertThat(roles).contains("VICE_PRESIDENT", "TRESORIER_ADJOINT");
    }
}
