package org.etudiantsci.domain.models;

import org.etudiantsci.domain.models.membres.Matricule;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MatriculeTest {

    @Test
    void compose_sigle_annee_numero_et_lettre_de_controle() {
        String matricule = Matricule.composer("AEIS", 2026, 427);

        assertThat(matricule).matches("AEIS-26-00427-[A-Z]");
        assertThat(Matricule.estValide(matricule)).isTrue();
    }

    @Test
    void la_lettre_de_controle_detecte_toute_faute_sur_un_chiffre() {
        String matricule = Matricule.composer("AEIS", 2026, 427);
        String chiffres = matricule.substring(5, 7) + matricule.substring(8, 13);
        for (int position = 0; position < chiffres.length(); position++) {
            for (char autre = '0'; autre <= '9'; autre++) {
                if (autre == chiffres.charAt(position)) {
                    continue;
                }
                String faux = chiffres.substring(0, position) + autre + chiffres.substring(position + 1);
                String saisi = "AEIS-" + faux.substring(0, 2) + "-" + faux.substring(2) + "-" + matricule.charAt(14);
                assertThat(Matricule.estValide(saisi)).as(saisi).isFalse();
            }
        }
    }

    @Test
    void la_lettre_de_controle_detecte_l_inversion_de_deux_chiffres_voisins() {
        for (long numero = 1; numero < 3000; numero += 7) {
            String matricule = Matricule.composer("AEIS", 2026, numero);
            String chiffres = matricule.substring(5, 7) + matricule.substring(8, 13);
            for (int i = 0; i < chiffres.length() - 1; i++) {
                if (chiffres.charAt(i) == chiffres.charAt(i + 1)) {
                    continue;
                }
                String inverse = chiffres.substring(0, i) + chiffres.charAt(i + 1) + chiffres.charAt(i) + chiffres.substring(i + 2);
                String saisi = "AEIS-" + inverse.substring(0, 2) + "-" + inverse.substring(2) + "-" + matricule.charAt(14);
                assertThat(Matricule.estValide(saisi)).as(saisi).isFalse();
            }
        }
    }

    @Test
    void la_saisie_libre_est_remise_en_forme() {
        String matricule = Matricule.composer("AEIS", 2026, 42);

        assertThat(Matricule.normaliser(" " + matricule.toLowerCase() + " ")).isEqualTo(matricule);
        assertThat(Matricule.normaliser(matricule.replace("-", ""))).isEqualTo(matricule);
        assertThat(Matricule.normaliser(matricule.replace("-", " "))).isEqualTo(matricule);
    }

    @Test
    void refuse_un_format_inconnu() {
        assertThat(Matricule.estValide("AEIS-26-427-K")).isFalse();
        assertThat(Matricule.estValide("awa@exemple.com")).isFalse();
        assertThat(Matricule.estValide(null)).isFalse();
        assertThatThrownBy(() -> Matricule.composer("aeis", 2026, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Matricule.composer("AEIS", 2026, 100_000)).isInstanceOf(IllegalStateException.class);
    }
}
