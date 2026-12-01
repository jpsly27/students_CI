package org.etudiantsci.domain.models;

import org.etudiantsci.domain.models.securite.CodeConnexion;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class CodeConnexionTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-01T10:00:00Z");

    @Test
    void seule_l_empreinte_est_gardee_et_elle_depend_du_compte() {
        CodeConnexion code = CodeConnexion.nouveau("COD-1", "CPT-KOU-2AB", "482913", MAINTENANT);

        assertThat(code.codeHache()).doesNotContain("482913");
        assertThat(code.correspond("482913")).isTrue();
        assertThat(code.correspond(" 482913 ")).isTrue();
        assertThat(code.correspond("482914")).isFalse();
        assertThat(CodeConnexion.empreinte("CPT-AUT-3CD", "482913")).isNotEqualTo(code.codeHache());
    }

    @Test
    void expire_apres_dix_minutes_cinq_essais_ou_un_usage() {
        CodeConnexion code = CodeConnexion.nouveau("COD-1", "CPT-KOU-2AB", "482913", MAINTENANT);

        assertThat(code.estValide(MAINTENANT.plusSeconds(599))).isTrue();
        assertThat(code.estValide(MAINTENANT.plusSeconds(600))).isFalse();
        assertThat(code.utilise(MAINTENANT).estValide(MAINTENANT)).isFalse();

        CodeConnexion essaye = code;
        for (int i = 0; i < CodeConnexion.ESSAIS_MAX - 1; i++) {
            essaye = essaye.apresEchec();
        }
        assertThat(essaye.estValide(MAINTENANT)).isTrue();
        assertThat(essaye.essaisRestants()).isEqualTo(1);
        assertThat(essaye.apresEchec().estValide(MAINTENANT)).isFalse();
    }
}
