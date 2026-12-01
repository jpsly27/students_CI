package org.etudiantsci.domain.models;

import org.etudiantsci.domain.exceptions.DonneesInvalidesException;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.Cumul;
import org.etudiantsci.domain.models.cotisations.MoyenPaiement;
import org.etudiantsci.domain.models.cotisations.SaisieCotisation;
import org.etudiantsci.domain.models.cotisations.SaisieDeclaration;
import org.etudiantsci.domain.models.cotisations.StatutSituation;
import org.etudiantsci.domain.models.cotisations.TypeCotisation;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CotisationTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);
    private static final MoyenPaiement WAVE = new MoyenPaiement(TypeMoyen.WAVE, "https://pay.wave.com/m/M_TEST", null, null);

    private static SaisieCotisation saisie(long montant, boolean multiples) {
        return new SaisieCotisation("Cotisation annuelle", null, montant, AUJOURDHUI.plusMonths(2), TypeCotisation.ANNUELLE,
                multiples, null, List.of(WAVE));
    }

    private static Cotisation cotisation(long montant, boolean multiples) {
        return Cotisation.creer("COT-COT-2AB", saisie(montant, multiples), "CPT-TRE-3CD", Instant.now());
    }

    @Test
    void le_statut_d_un_membre_suit_ses_paiements() {
        Cotisation c = cotisation(10_000, true);

        assertThat(Cumul.RIEN.statut(c)).isEqualTo(StatutSituation.NON_PAYE);
        assertThat(new Cumul(5_000, 0).statut(c)).isEqualTo(StatutSituation.PARTIEL);
        assertThat(new Cumul(5_000, 5_000).statut(c)).isEqualTo(StatutSituation.EN_ATTENTE);
        assertThat(new Cumul(10_000, 0).statut(c)).isEqualTo(StatutSituation.SOLDE);
        assertThat(new Cumul(5_000, 2_000).reste(c)).isEqualTo(5_000);
        assertThat(new Cumul(5_000, 2_000).disponible(c)).isEqualTo(3_000);
    }

    @Test
    void en_une_fois_seul_le_montant_exact_est_accepte() {
        Cotisation c = cotisation(10_000, false);

        assertThatThrownBy(() -> Cumul.RIEN.verifierDeclaration(c, 5_000)).isInstanceOf(DonneesInvalidesException.class)
                .hasMessageContaining("corriger");
        Cumul.RIEN.verifierDeclaration(c, 10_000);
        assertThatThrownBy(() -> new Cumul(0, 10_000).verifierDeclaration(c, 10_000))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("en attente");
    }

    @Test
    void en_plusieurs_fois_rien_ne_depasse_le_montant() {
        Cotisation c = cotisation(10_000, true);

        new Cumul(4_000, 0).verifierDeclaration(c, 6_000);
        assertThatThrownBy(() -> new Cumul(4_000, 2_000).verifierDeclaration(c, 6_000))
                .isInstanceOf(DonneesInvalidesException.class)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails().get("montant"))
                        .asString().contains("4 000 FCFA"));
        assertThatThrownBy(() -> new Cumul(10_000, 0).verifierDeclaration(c, 1))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("soldée");
    }

    @Test
    void une_cotisation_engagee_garde_montant_et_cible() {
        Cotisation c = cotisation(10_000, false);

        assertThatThrownBy(() -> c.modifier(saisie(15_000, false), true))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("montant").hasMessageContaining("ne peuvent plus changer");
        c.modifier(new SaisieCotisation("Cotisation 2026-2027", "Votée en AG", 10_000L, AUJOURDHUI.plusMonths(3),
                TypeCotisation.ANNUELLE, false, null, List.of(WAVE)), true);
        assertThat(c.getLibelle()).isEqualTo("Cotisation 2026-2027");
        c.modifier(saisie(15_000, true), false);
        assertThat(c.getMontant()).isEqualTo(15_000);
    }

    @Test
    void les_moyens_de_paiement_exigent_un_lien_https_ou_un_numero() {
        Erreurs erreurs = new Erreurs();
        new SaisieCotisation("Fête", null, 5_000L, AUJOURDHUI.minusDays(1), TypeCotisation.PONCTUELLE, false, null,
                List.of(new MoyenPaiement(TypeMoyen.WAVE, "http://pay.example.com", null, null),
                        new MoyenPaiement(TypeMoyen.ORANGE_MONEY, null, null, "Composez le code")))
                .verifier(erreurs, AUJOURDHUI, true);

        assertThatThrownBy(erreurs::verifier).isInstanceOf(DonneesInvalidesException.class)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails())
                        .containsKeys("echeance", "moyens.0.lien", "moyens.1.numero"));
    }

    @Test
    void l_identifiant_de_transaction_est_normalise() {
        assertThat(new SaisieDeclaration(5_000L, TypeMoyen.WAVE, "771234567", " t_8f3k 2m9q ").referenceNormalisee())
                .isEqualTo("T_8F3K2M9Q");
    }
}
