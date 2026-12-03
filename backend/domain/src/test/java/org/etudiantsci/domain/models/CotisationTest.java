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
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CotisationTest {

    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 3);
    private static final MoyenPaiement WAVE = new MoyenPaiement(TypeMoyen.WAVE, "https://pay.wave.com/m/M_TEST", null, null);

    private static SaisieCotisation saisie(long montant, boolean multiples) {
        return new SaisieCotisation("Cotisation annuelle", null, montant, AUJOURDHUI.plusMonths(2), TypeCotisation.ANNUELLE,
                multiples, null, List.of(WAVE), null, null, null);
    }

    private static SaisieCotisation mensuelle(long mensualite, YearMonth premierMois, int nombreMois) {
        return new SaisieCotisation("Cotisations mensuelles 2026-2027", null, null, null, TypeCotisation.MENSUELLE, false,
                null, List.of(WAVE), mensualite, premierMois, nombreMois);
    }

    private static Cotisation cotisation(SaisieCotisation saisie) {
        return Cotisation.creer("COT-COT-2AB", saisie, "CPT-TRE-3CD", Instant.now());
    }

    @Test
    void le_statut_d_un_membre_suit_ses_paiements() {
        Cotisation c = cotisation(saisie(10_000, true));

        assertThat(Cumul.RIEN.statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.NON_PAYE);
        assertThat(new Cumul(5_000, 0).statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.PARTIEL);
        assertThat(new Cumul(5_000, 5_000).statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.EN_ATTENTE);
        assertThat(new Cumul(10_000, 0).statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.SOLDE);
        assertThat(new Cumul(5_000, 2_000).reste(c)).isEqualTo(5_000);
        assertThat(new Cumul(5_000, 2_000).disponible(c)).isEqualTo(3_000);
    }

    @Test
    void en_une_fois_seul_le_montant_exact_est_accepte() {
        Cotisation c = cotisation(saisie(10_000, false));

        assertThatThrownBy(() -> Cumul.RIEN.verifierDeclaration(c, 5_000)).isInstanceOf(DonneesInvalidesException.class)
                .hasMessageContaining("corriger");
        Cumul.RIEN.verifierDeclaration(c, 10_000);
        assertThatThrownBy(() -> new Cumul(0, 10_000).verifierDeclaration(c, 10_000))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("en attente");
    }

    @Test
    void en_plusieurs_fois_rien_ne_depasse_le_montant() {
        Cotisation c = cotisation(saisie(10_000, true));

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
        Cotisation c = cotisation(saisie(10_000, false));

        assertThatThrownBy(() -> c.modifier(saisie(15_000, false), true))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("montant").hasMessageContaining("ne peuvent plus changer");
        c.modifier(new SaisieCotisation("Cotisation 2026-2027", "Votée en AG", 10_000L, AUJOURDHUI.plusMonths(3),
                TypeCotisation.ANNUELLE, false, null, List.of(WAVE), null, null, null), true);
        assertThat(c.getLibelle()).isEqualTo("Cotisation 2026-2027");
        c.modifier(saisie(15_000, true), false);
        assertThat(c.getMontant()).isEqualTo(15_000);
    }

    @Test
    void les_moyens_de_paiement_exigent_un_lien_https_ou_un_numero() {
        Erreurs erreurs = new Erreurs();
        new SaisieCotisation("Fête", null, 5_000L, AUJOURDHUI.minusDays(1), TypeCotisation.PONCTUELLE, false, null,
                List.of(new MoyenPaiement(TypeMoyen.WAVE, "http://pay.example.com", null, null),
                        new MoyenPaiement(TypeMoyen.ORANGE_MONEY, null, null, "Composez le code")), null, null, null)
                .verifier(erreurs, AUJOURDHUI, true);

        assertThatThrownBy(erreurs::verifier).isInstanceOf(DonneesInvalidesException.class)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails())
                        .containsKeys("echeance", "moyens.0.lien", "moyens.1.numero"));
    }

    @Test
    void une_cotisation_mensuelle_derive_son_total_et_son_echeance() {
        Cotisation c = cotisation(mensuelle(2_000, YearMonth.of(2026, 10), 10));

        assertThat(c.getMontant()).isEqualTo(20_000);
        assertThat(c.getEcheance()).isEqualTo(LocalDate.of(2027, 7, 31));
        assertThat(c.isVersementsMultiples()).isTrue();
        assertThat(c.moisDus(LocalDate.of(2026, 9, 30))).isZero();
        assertThat(c.moisDus(LocalDate.of(2026, 10, 1))).isEqualTo(1);
        assertThat(c.moisDus(AUJOURDHUI)).as("octobre, novembre, décembre").isEqualTo(3);
        assertThat(c.moisDus(LocalDate.of(2028, 1, 1))).isEqualTo(10);
        assertThat(c.duA(AUJOURDHUI)).isEqualTo(6_000);
    }

    @Test
    void un_membre_mensuel_est_a_jour_ou_en_retard_selon_les_mois_commences() {
        Cotisation c = cotisation(mensuelle(2_000, YearMonth.of(2026, 10), 10));

        assertThat(new Cumul(6_000, 0).statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.A_JOUR);
        assertThat(new Cumul(8_000, 0).statut(c, AUJOURDHUI)).as("en avance").isEqualTo(StatutSituation.A_JOUR);
        assertThat(new Cumul(2_000, 0).statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.EN_RETARD);
        assertThat(new Cumul(2_000, 0).retard(c, AUJOURDHUI)).isEqualTo(4_000);
        assertThat(Cumul.RIEN.statut(c, LocalDate.of(2026, 9, 15))).as("avant le premier mois").isEqualTo(StatutSituation.A_JOUR);
        assertThat(new Cumul(20_000, 0).statut(c, AUJOURDHUI)).isEqualTo(StatutSituation.SOLDE);
    }

    @Test
    void une_cotisation_mensuelle_se_paie_par_mois_entiers() {
        Cotisation c = cotisation(mensuelle(2_000, YearMonth.of(2026, 10), 10));

        new Cumul(2_000, 0).verifierDeclaration(c, 6_000);
        assertThatThrownBy(() -> new Cumul(2_000, 0).verifierDeclaration(c, 3_000))
                .isInstanceOf(DonneesInvalidesException.class)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails().get("montant"))
                        .asString().contains("multiple de 2 000 FCFA"));
    }

    @Test
    void une_periode_mensuelle_doit_etre_complete_et_pas_terminee() {
        Erreurs erreurs = new Erreurs();
        new SaisieCotisation("Mensuelle", null, null, null, TypeCotisation.MENSUELLE, false, null, List.of(WAVE),
                0L, YearMonth.of(2025, 1), 13).verifier(erreurs, AUJOURDHUI, true);

        assertThatThrownBy(erreurs::verifier).isInstanceOf(DonneesInvalidesException.class)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails())
                        .containsKeys("mensualite", "nombreMois").doesNotContainKeys("montant", "echeance"));
    }

    @Test
    void l_identifiant_de_transaction_est_normalise() {
        assertThat(new SaisieDeclaration(5_000L, TypeMoyen.WAVE, "771234567", " t_8f3k 2m9q ").referenceNormalisee())
                .isEqualTo("T_8F3K2M9Q");
    }
}
