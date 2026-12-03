package org.etudiantsci.adapters;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class InscriptionApiTest extends TestIntegration {

    @Test
    void les_referentiels_publics_alimentent_le_formulaire() {
        ClientApi.Reponse reponse = client().get("/api/v1/public/referentiels");

        assertThat(reponse.statut()).isEqualTo(200);
        assertThat((String) reponse.json("$.association.sigle")).isEqualTo("AMIMED");
        assertThat((Boolean) reponse.json("$.association.validationBureau")).isTrue();
        assertThat((List<String>) reponse.json("$.etablissements[*].id")).contains("ETA-UCAD", "ETA-UGB");
        assertThat((List<String>) reponse.json("$.niveaux[*].libelle")).contains("Licence 1", "Master 2");
    }

    @Test
    void l_inscription_ouvre_la_session_sans_matricule_et_envoie_le_lien_de_confirmation() {
        Inscrit inscrit = inscrire("Kone");

        ClientApi.Reponse moi = inscrit.client().get("/api/v1/auth/me");
        assertThat(moi.statut()).as(moi.toString()).isEqualTo(200);
        assertThat((String) moi.json("$.etudiant.statut")).isEqualTo("EN_ATTENTE");
        assertThat((Object) moi.json("$.etudiant.matricule")).isNull();
        assertThat((Boolean) moi.json("$.compte.emailConfirme")).isFalse();
        assertThat((Object) moi.json("$.bureau")).isNull();
        assertThat((String) moi.json("$.etudiant.etablissement")).isEqualTo("Université Cheikh Anta Diop (UCAD)");
        assertThat(notifications.confirmationPour(inscrit.email())).startsWith(inscrit.compteId() + ".");

        assertThat(inscrit.client().get("/api/v1/espace/fiche").statut()).isEqualTo(200);
        assertThat(inscrit.client().get("/api/v1/admin/synthese").statut()).isEqualTo(403);
    }

    @Test
    void une_saisie_incomplete_renvoie_une_erreur_par_champ() {
        Map<String, Object> corps = formulaire(emailUnique("incomplet"), "Kone");
        corps.remove("nom");
        corps.put("motDePasse", "court");
        corps.put("telephone", "abc");
        corps.put("etablissementId", null);
        corps.put("consentement", false);

        ClientApi.Reponse reponse = client().post("/api/v1/public/inscriptions", corps);

        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(400);
        assertThat(reponse.code()).isEqualTo("DONNEES_INVALIDES");
        assertThat((Map<String, Object>) reponse.json("$.details"))
                .containsKeys("nom", "motDePasse", "telephone", "etablissementAutre", "consentement");
    }

    @Test
    void un_etablissement_hors_liste_peut_etre_saisi_en_clair() {
        Map<String, Object> corps = formulaire(emailUnique("autre"), "Bamba");
        corps.put("etablissementId", "");
        corps.put("etablissementAutre", "Institut de formation en santé");

        ClientApi.Reponse reponse = client().post("/api/v1/public/inscriptions", corps);

        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(201);
        assertThat((String) reponse.json("$.etudiant.etablissement")).isEqualTo("Institut de formation en santé");
    }

    @Test
    void une_adresse_deja_inscrite_est_refusee() {
        Inscrit inscrit = inscrire("Yao");

        ClientApi.Reponse reponse = client().post("/api/v1/public/inscriptions",
                formulaire(inscrit.email().toUpperCase(), "Yao"));

        assertThat(reponse.statut()).isEqualTo(409);
        assertThat(reponse.code()).isEqualTo("EMAIL_DEJA_UTILISE");
    }

    @Test
    void la_confirmation_de_l_adresse_ne_donne_pas_de_matricule_quand_le_bureau_valide() {
        Inscrit inscrit = inscrire("Traore");

        confirmer(inscrit.email());
        confirmer(inscrit.email());

        ClientApi.Reponse moi = inscrit.client().get("/api/v1/auth/me");
        assertThat((Boolean) moi.json("$.compte.emailConfirme")).isTrue();
        assertThat((String) moi.json("$.etudiant.statut")).isEqualTo("EN_ATTENTE");
        assertThat((Object) moi.json("$.etudiant.matricule")).isNull();
    }

    @Test
    void un_lien_de_confirmation_falsifie_est_refuse() {
        Inscrit inscrit = inscrire("Diallo");

        ClientApi.Reponse reponse = client().post("/api/v1/auth/email/verify",
                Map.of("code", inscrit.compteId() + ".faux-code-de-confirmation"));

        assertThat(reponse.statut()).isEqualTo(422);
        assertThat(reponse.code()).isEqualTo("LIEN_INVALIDE");
    }

    @Test
    void l_etudiant_modifie_son_profil_mais_pas_son_identite() {
        Inscrit inscrit = inscrire("Ouattara");
        Map<String, Object> profil = Map.of("telephone", "+221 76 000 11 22", "etablissementId", "ETA-UGB",
                "filiere", "Informatique", "niveau", "MASTER_1", "ville", "Saint-Louis",
                "contactUrgenceNom", "Mariam Ouattara", "contactUrgenceTelephone", "07 07 00 00 00");

        ClientApi.Reponse reponse = inscrit.client().put("/api/v1/espace/profil", profil);

        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(200);
        assertThat((String) reponse.json("$.telephone")).isEqualTo("+221760001122");
        assertThat((String) reponse.json("$.niveauLibelle")).isEqualTo("Master 1");
        assertThat((String) reponse.json("$.ville")).isEqualTo("Saint-Louis");
        assertThat((String) reponse.json("$.nom")).isEqualTo("Ouattara");
    }

    @Test
    void le_lien_de_confirmation_peut_etre_renvoye() {
        Inscrit inscrit = inscrire("Coulibaly");

        ClientApi.Reponse reponse = inscrit.client().post("/api/v1/compte/email/verification", Map.of());

        assertThat(reponse.statut()).isEqualTo(204);
        assertThat(client().post("/api/v1/compte/email/verification", Map.of()).statut()).isEqualTo(401);
    }
}
