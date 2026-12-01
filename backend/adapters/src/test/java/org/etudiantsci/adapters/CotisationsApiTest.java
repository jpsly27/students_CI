package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.securite.RoleBureau;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CotisationsApiTest extends TestIntegration {

    private static Map<String, Object> cotisation(long montant, boolean multiples, String etablissementId) {
        Map<String, Object> corps = new HashMap<>();
        corps.put("libelle", "Cotisation test " + UUID.randomUUID().toString().substring(0, 6));
        corps.put("montant", montant);
        corps.put("echeance", LocalDate.now().plusMonths(2).toString());
        corps.put("type", "ANNUELLE");
        corps.put("versementsMultiples", multiples);
        corps.put("etablissementId", etablissementId);
        corps.put("moyens", List.of(
                Map.of("type", "WAVE", "lien", "https://pay.wave.com/m/M_TEST/c/sn/"),
                Map.of("type", "ORANGE_MONEY", "numero", "#144#391*123456#", "instructions", "Code marchand de l'association")));
        return corps;
    }

    private static String creer(ClientApi tresorier, Map<String, Object> corps) {
        ClientApi.Reponse reponse = tresorier.post("/api/v1/admin/cotisations", corps);
        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(201);
        return reponse.json("$.cotisation.id");
    }

    private static ClientApi.Reponse declarer(ClientApi etudiant, String cotisationId, long montant, String reference) {
        return etudiant.post("/api/v1/espace/cotisations/" + cotisationId + "/paiements",
                Map.of("montant", montant, "moyen", "WAVE", "numeroPayeur", "77 123 45 67", "reference", reference));
    }

    private static String reference() {
        return "T_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    private static String dernierPaiement(ClientApi.Reponse maCotisation) {
        return maCotisation.json("$.paiements[0].id");
    }

    @Test
    void le_tresorier_cree_une_cotisation_avec_ses_moyens_de_paiement() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        Map<String, Object> invalide = cotisation(10_000, false, null);
        invalide.put("moyens", List.of(Map.of("type", "WAVE", "lien", "http://pay.wave.com/x")));
        invalide.put("montant", 0);

        ClientApi.Reponse erreur = tresorier.post("/api/v1/admin/cotisations", invalide);
        assertThat(erreur.statut()).isEqualTo(400);
        assertThat((Map<String, Object>) erreur.json("$.details")).containsKeys("montant", "moyens.0.lien");

        String id = creer(tresorier, cotisation(10_000, false, null));
        ClientApi.Reponse fiche = tresorier.get("/api/v1/admin/cotisations/" + id);
        assertThat((String) fiche.json("$.cotisation.cible")).isEqualTo("Tous les membres");
        assertThat((List<String>) fiche.json("$.cotisation.moyens[*].typeLibelle")).containsExactly("Wave", "Orange Money");
        assertThat(((Number) fiche.json("$.totaux.attendu")).longValue())
                .isEqualTo(((Number) fiche.json("$.totaux.cibles")).longValue() * 10_000);

        ClientApi secretariat = bureau(RoleBureau.SECRETARIAT);
        assertThat(secretariat.get("/api/v1/admin/cotisations").statut()).isEqualTo(200);
        assertThat(secretariat.post("/api/v1/admin/cotisations", cotisation(5_000, false, null)).statut()).isEqualTo(403);
    }

    @Test
    void parcours_complet_declaration_validation_recu_et_fiche_detail() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        String id = creer(tresorier, cotisation(10_000, true, null));
        Membre membre = membre("Kouadio");
        ClientApi etudiant = connecterEtudiant(membre.email());

        ClientApi.Reponse liste = etudiant.get("/api/v1/espace/cotisations");
        assertThat((List<String>) liste.json("$[*].cotisation.id")).contains(id);

        ClientApi.Reponse declaration = declarer(etudiant, id, 4_000, " t_ab12 cd34 ");
        assertThat(declaration.statut()).as(declaration.toString()).isEqualTo(201);
        assertThat((String) declaration.json("$.statut")).isEqualTo("EN_ATTENTE");
        assertThat(((Number) declaration.json("$.disponible")).longValue()).isEqualTo(6_000);
        assertThat((String) declaration.json("$.paiements[0].reference")).isEqualTo("T_AB12CD34");

        ClientApi.Reponse fileAttente = tresorier.get("/api/v1/admin/paiements?statut=DECLARE&cotisationId=" + id);
        assertThat((List<String>) fileAttente.json("$.elements[*].matricule")).containsExactly(membre.matricule());

        ClientApi.Reponse validation = tresorier.post("/api/v1/admin/paiements/" + dernierPaiement(declaration) + "/validation", Map.of());
        assertThat(validation.statut()).as(validation.toString()).isEqualTo(200);
        String recu = validation.json("$.numeroRecu");
        assertThat(recu).matches("REC-\\d{4}-\\d{5}");
        assertThat(notifications.recuPour(membre.email())).isEqualTo(recu + "|reste=6000");

        ClientApi.Reponse fiche = tresorier.get("/api/v1/admin/cotisations/" + id);
        assertThat(((Number) fiche.json("$.totaux.encaisse")).longValue()).isEqualTo(4_000);
        ClientApi.Reponse situation = tresorier.get("/api/v1/admin/cotisations/" + id + "/membres?recherche=" + membre.matricule());
        assertThat((String) situation.json("$.elements[0].statut")).isEqualTo("PARTIEL");
        assertThat(((Number) situation.json("$.elements[0].verse")).longValue()).isEqualTo(4_000);
        assertThat(((Number) situation.json("$.elements[0].reste")).longValue()).isEqualTo(6_000);

        String second = dernierPaiement(declarer(etudiant, id, 6_000, reference()));
        tresorier.post("/api/v1/admin/paiements/" + second + "/validation", Map.of());
        ClientApi.Reponse soldes = tresorier.get("/api/v1/admin/cotisations/" + id + "/membres?statut=SOLDE&taille=100");
        assertThat((List<String>) soldes.json("$.elements[*].compteId")).contains(membre.compteId());
        ClientApi.Reponse historique = tresorier.get("/api/v1/admin/cotisations/" + id + "/membres/" + membre.compteId() + "/paiements");
        assertThat((List<Integer>) historique.json("$[*].montant")).containsExactly(6_000, 4_000);
        assertThat((String) historique.json("$[0].traiteParNom")).startsWith("Bureau");

        ClientApi.Reponse encore = declarer(etudiant, id, 1_000, reference());
        assertThat(encore.statut()).isEqualTo(422);
        assertThat(encore.code()).isEqualTo("RIEN_A_PAYER");
    }

    @Test
    void en_une_fois_le_montant_doit_etre_complet_et_l_attente_bloque_un_second_paiement() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        String id = creer(tresorier, cotisation(10_000, false, null));
        ClientApi etudiant = connecterEtudiant(membre("Yace").email());

        ClientApi.Reponse partiel = declarer(etudiant, id, 5_000, reference());
        assertThat(partiel.statut()).isEqualTo(400);
        assertThat((String) partiel.json("$.details.montant")).contains("10 000 FCFA");

        assertThat(declarer(etudiant, id, 10_000, reference()).statut()).isEqualTo(201);
        assertThat(declarer(etudiant, id, 10_000, reference()).code()).isEqualTo("RIEN_A_PAYER");
    }

    @Test
    void un_identifiant_de_transaction_ne_sert_qu_une_fois_sauf_apres_rejet() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        String id = creer(tresorier, cotisation(2_000, false, null));
        Membre premier = membre("Gnagne");
        ClientApi etudiant = connecterEtudiant(premier.email());
        ClientApi autre = connecterEtudiant(membre("Dje").email());
        String ref = reference();

        String paiement = dernierPaiement(declarer(etudiant, id, 2_000, ref));
        ClientApi.Reponse doublon = declarer(autre, id, 2_000, ref.toLowerCase());
        assertThat(doublon.statut()).isEqualTo(409);
        assertThat(doublon.code()).isEqualTo("REFERENCE_DEJA_DECLAREE");

        assertThat(tresorier.post("/api/v1/admin/paiements/" + paiement + "/rejet", Map.of("motif", " ")).statut())
                .isEqualTo(400);
        ClientApi.Reponse rejet = tresorier.post("/api/v1/admin/paiements/" + paiement + "/rejet",
                Map.of("motif", "Introuvable dans le relevé Wave"));
        assertThat((String) rejet.json("$.statut")).isEqualTo("REJETE");
        assertThat(notifications.paiementRejetePour(premier.email())).isEqualTo("Introuvable dans le relevé Wave");
        assertThat(tresorier.post("/api/v1/admin/paiements/" + paiement + "/validation", Map.of()).code())
                .isEqualTo("PAIEMENT_DEJA_TRAITE");

        ClientApi.Reponse nouvelle = declarer(etudiant, id, 2_000, ref);
        assertThat(nouvelle.statut()).as("le rejet libère l'identifiant").isEqualTo(201);
        assertThat((List<String>) nouvelle.json("$.paiements[*].statut")).containsExactly("DECLARE", "REJETE");
    }

    @Test
    void seuls_les_membres_cibles_voient_et_paient_la_cotisation() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        String id = creer(tresorier, cotisation(3_000, false, "ETA-UGB"));
        ClientApi ucad = connecterEtudiant(membre("Bakayoko").email());

        assertThat((List<String>) ucad.get("/api/v1/espace/cotisations").json("$[*].cotisation.id")).doesNotContain(id);
        assertThat(ucad.get("/api/v1/espace/cotisations/" + id).statut()).isEqualTo(404);
        assertThat(declarer(ucad, id, 3_000, reference()).statut()).isEqualTo(404);
        assertThat((String) tresorier.get("/api/v1/admin/cotisations/" + id).json("$.cotisation.cible"))
                .isEqualTo("Université Gaston Berger (UGB)");

        Inscrit nonMembre = inscrire("Attente");
        assertThat((List<?>) nonMembre.client().get("/api/v1/espace/cotisations").json("$")).isEmpty();
    }

    @Test
    void une_cotisation_cloturee_refuse_les_declarations_et_reste_figee_une_fois_engagee() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        Map<String, Object> corps = cotisation(5_000, false, null);
        String id = creer(tresorier, corps);
        ClientApi etudiant = connecterEtudiant(membre("Konate").email());
        declarer(etudiant, id, 5_000, reference());

        corps.put("montant", 6_000);
        ClientApi.Reponse engagee = tresorier.put("/api/v1/admin/cotisations/" + id, corps);
        assertThat(engagee.code()).isEqualTo("COTISATION_ENGAGEE");
        corps.put("montant", 5_000);
        corps.put("libelle", "Cotisation renommée");
        assertThat((String) tresorier.put("/api/v1/admin/cotisations/" + id, corps).json("$.cotisation.libelle"))
                .isEqualTo("Cotisation renommée");

        String autre = creer(tresorier, cotisation(5_000, false, null));
        assertThat((String) tresorier.post("/api/v1/admin/cotisations/" + autre + "/cloture", Map.of())
                .json("$.cotisation.statut")).isEqualTo("CLOTUREE");
        assertThat(declarer(etudiant, autre, 5_000, reference()).code()).isEqualTo("COTISATION_CLOTUREE");
        tresorier.post("/api/v1/admin/cotisations/" + autre + "/reouverture", Map.of());
        assertThat(declarer(etudiant, autre, 5_000, reference()).statut()).isEqualTo(201);
    }

    @Test
    void personne_ne_valide_son_propre_paiement() {
        ClientApi president = bureau(RoleBureau.PRESIDENT);
        String id = creer(president, cotisation(1_000, false, null));
        Membre membre = membre("Sangare");
        president.post("/api/v1/admin/bureau", Map.of("identifiant", membre.email(), "role", "TRESORIER"));
        ClientApi tresorier = connecterBureau(membre.email(), membre.email());

        String paiement = dernierPaiement(declarer(tresorier, id, 1_000, reference()));
        ClientApi.Reponse reponse = tresorier.post("/api/v1/admin/paiements/" + paiement + "/validation", Map.of());

        assertThat(reponse.statut()).isEqualTo(422);
        assertThat(reponse.code()).isEqualTo("PROPRE_PAIEMENT");
        assertThat(president.post("/api/v1/admin/paiements/" + paiement + "/validation", Map.of()).statut()).isEqualTo(200);
    }

    @Test
    void le_membre_du_bureau_sans_role_financier_ne_valide_pas() {
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);
        String id = creer(tresorier, cotisation(1_500, false, null));
        String paiement = dernierPaiement(declarer(connecterEtudiant(membre("Ouedraogo").email()), id, 1_500, reference()));

        ClientApi membreBureau = bureau(RoleBureau.MEMBRE);
        assertThat(membreBureau.get("/api/v1/admin/paiements?statut=DECLARE").statut()).isEqualTo(200);
        assertThat(membreBureau.post("/api/v1/admin/paiements/" + paiement + "/validation", Map.of()).statut())
                .isEqualTo(403);
    }
}
