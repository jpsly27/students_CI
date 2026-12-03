package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.securite.RoleBureau;
import org.junit.jupiter.api.Test;

import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Cotisation mensuelle (décision du président) : une seule cotisation pour l'année, payée mois par mois, plusieurs
 * mois possibles en un seul transfert.
 */
class CotisationMensuelleApiTest extends TestIntegration {

    private static final long MENSUALITE = 2_000;

    private static String reference() {
        return "T_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private static ClientApi.Reponse declarer(ClientApi etudiant, String id, long montant) {
        return etudiant.post("/api/v1/espace/cotisations/" + id + "/paiements",
                Map.of("montant", montant, "moyen", "WAVE", "numeroPayeur", "77 123 45 67", "reference", reference()));
    }

    @Test
    void un_membre_paie_plusieurs_mois_en_un_transfert_et_redevient_a_jour() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        // Trois mois commencés à ce jour : il y a deux mois, le mois dernier, ce mois-ci.
        YearMonth premierMois = YearMonth.now(ZoneOffset.UTC).minusMonths(2);
        ClientApi.Reponse creation = tresorier.post("/api/v1/admin/cotisations", Map.of(
                "libelle", "Cotisations mensuelles " + UUID.randomUUID().toString().substring(0, 4),
                "type", "MENSUELLE", "mensualite", MENSUALITE, "premierMois", premierMois.toString(), "nombreMois", 6,
                "moyens", List.of(Map.of("type", "WAVE", "lien", "https://pay.wave.com/m/M_TEST/c/sn/"))));
        assertThat(creation.statut()).as(creation.toString()).isEqualTo(201);
        String id = creation.json("$.cotisation.id");
        assertThat(((Number) creation.json("$.cotisation.montant")).longValue()).isEqualTo(6 * MENSUALITE);
        assertThat((String) creation.json("$.cotisation.premierMois")).isEqualTo(premierMois.toString());
        assertThat((Boolean) creation.json("$.cotisation.versementsMultiples")).isTrue();

        Membre membre = membre("Mensuel");
        ClientApi etudiant = connecterEtudiant(membre.email());
        ClientApi.Reponse avant = etudiant.get("/api/v1/espace/cotisations/" + id);
        assertThat((String) avant.json("$.statut")).isEqualTo("EN_RETARD");
        assertThat(((Number) avant.json("$.duADate")).longValue()).isEqualTo(3 * MENSUALITE);

        ClientApi.Reponse fractionne = declarer(etudiant, id, 3_000);
        assertThat(fractionne.statut()).isEqualTo(400);
        assertThat((String) fractionne.json("$.details.montant")).contains("multiple de 2 000 FCFA");

        String unMois = ((List<String>) declarer(etudiant, id, MENSUALITE).json("$.paiements[*].id")).get(0);
        tresorier.post("/api/v1/admin/paiements/" + unMois + "/validation", Map.of());
        ClientApi.Reponse enRetard = etudiant.get("/api/v1/espace/cotisations/" + id);
        assertThat((String) enRetard.json("$.statut")).isEqualTo("EN_RETARD");
        assertThat(((Number) enRetard.json("$.retard")).longValue()).isEqualTo(2 * MENSUALITE);

        String deuxMois = ((List<String>) declarer(etudiant, id, 2 * MENSUALITE).json("$.paiements[*].id")).get(0);
        tresorier.post("/api/v1/admin/paiements/" + deuxMois + "/validation", Map.of());
        ClientApi.Reponse aJour = etudiant.get("/api/v1/espace/cotisations/" + id);
        assertThat((String) aJour.json("$.statut")).isEqualTo("A_JOUR");
        assertThat(((Number) aJour.json("$.retard")).longValue()).isZero();
        assertThat(((Number) aJour.json("$.reste")).longValue()).isEqualTo(3 * MENSUALITE);

        ClientApi.Reponse situation = tresorier.get("/api/v1/admin/cotisations/" + id + "/membres?statut=A_JOUR&recherche="
                + membre.matricule());
        assertThat((List<String>) situation.json("$.elements[*].compteId")).containsExactly(membre.compteId());
        ClientApi.Reponse fiche = tresorier.get("/api/v1/admin/cotisations/" + id);
        long cibles = ((Number) fiche.json("$.totaux.cibles")).longValue();
        assertThat(((Number) fiche.json("$.totaux.attenduADate")).longValue()).isEqualTo(cibles * 3 * MENSUALITE);
        assertThat(((Number) fiche.json("$.totaux.aJour")).longValue()).isPositive();
        assertThat(((Number) fiche.json("$.totaux.enRetard")).longValue()).isEqualTo(cibles - 1);
    }

    @Test
    void une_mensuelle_sans_calendrier_est_refusee() {
        ClientApi.Reponse reponse = bureau(RoleBureau.TRESORIER).post("/api/v1/admin/cotisations", Map.of(
                "libelle", "Mensuelle incomplète", "type", "MENSUELLE",
                "moyens", List.of(Map.of("type", "WAVE", "lien", "https://pay.wave.com/m/M_TEST/c/sn/"))));

        assertThat(reponse.statut()).isEqualTo(400);
        assertThat((Map<String, Object>) reponse.json("$.details")).containsKeys("mensualite", "premierMois", "nombreMois");
    }
}
