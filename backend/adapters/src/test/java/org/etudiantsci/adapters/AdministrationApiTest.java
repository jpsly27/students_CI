package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.membres.Matricule;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AdministrationApiTest extends TestIntegration {

    @Test
    void valider_une_adhesion_attribue_un_matricule_et_l_envoie() {
        Inscrit inscrit = inscrire("Kone");
        confirmer(inscrit.email());
        ClientApi secretariat = bureau(RoleBureau.SECRETARIAT);

        ClientApi.Reponse reponse = secretariat.post("/api/v1/admin/etudiants/" + inscrit.compteId() + "/validation", Map.of());

        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(200);
        String matricule = reponse.json("$.matricule");
        assertThat(Matricule.estValide(matricule)).as(matricule).isTrue();
        assertThat(matricule).startsWith("AMIMED-");
        assertThat((String) reponse.json("$.statut")).isEqualTo("ACTIF");
        assertThat(notifications.matriculePour(inscrit.email())).isEqualTo(matricule);

        ClientApi.Reponse encore = secretariat.post("/api/v1/admin/etudiants/" + inscrit.compteId() + "/validation", Map.of());
        assertThat(encore.code()).isEqualTo("DEJA_MEMBRE");
    }

    @Test
    void pas_de_validation_avant_la_confirmation_de_l_adresse() {
        Inscrit inscrit = inscrire("Bamba");

        ClientApi.Reponse reponse = bureau(RoleBureau.PRESIDENT)
                .post("/api/v1/admin/etudiants/" + inscrit.compteId() + "/validation", Map.of());

        assertThat(reponse.statut()).isEqualTo(422);
        assertThat(reponse.code()).isEqualTo("EMAIL_NON_CONFIRME");
    }

    @Test
    void un_refus_exige_un_motif_et_peut_etre_rattrape() {
        Inscrit inscrit = inscrire("Toure");
        confirmer(inscrit.email());
        ClientApi president = bureau(RoleBureau.PRESIDENT);
        String chemin = "/api/v1/admin/etudiants/" + inscrit.compteId();

        assertThat(president.post(chemin + "/refus", Map.of("motif", " ")).statut()).isEqualTo(400);
        ClientApi.Reponse refus = president.post(chemin + "/refus", Map.of("motif", "Carte d'étudiant illisible"));
        assertThat((String) refus.json("$.statut")).isEqualTo("REFUSE");
        assertThat(notifications.refusPour(inscrit.email())).isEqualTo("Carte d'étudiant illisible");

        ClientApi.Reponse validation = president.post(chemin + "/validation", Map.of());
        assertThat((String) validation.json("$.statut")).isEqualTo("ACTIF");
        assertThat((Object) validation.json("$.motifRefus")).isNull();
    }

    @Test
    void chaque_role_ne_fait_que_ce_que_ses_permissions_autorisent() {
        Inscrit inscrit = inscrire("Diomande");
        confirmer(inscrit.email());
        ClientApi tresorier = bureau(RoleBureau.TRESORIER);

        assertThat(tresorier.get("/api/v1/admin/etudiants").statut()).isEqualTo(200);
        ClientApi.Reponse validation = tresorier.post("/api/v1/admin/etudiants/" + inscrit.compteId() + "/validation", Map.of());
        assertThat(validation.statut()).isEqualTo(403);
        assertThat(validation.code()).isEqualTo("ACCES_REFUSE");
        assertThat(tresorier.get("/api/v1/admin/journal").statut()).isEqualTo(403);
        assertThat(tresorier.post("/api/v1/admin/bureau", Map.of("identifiant", inscrit.email(), "role", "MEMBRE")).statut())
                .isEqualTo(403);
    }

    @Test
    void la_liste_se_filtre_par_matricule_et_par_adhesions_a_valider() {
        Membre membre = membre("Yapi");
        Inscrit aValider = inscrire("Yapi");
        confirmer(aValider.email());
        ClientApi president = bureau(RoleBureau.PRESIDENT);

        ClientApi.Reponse parMatricule = president.get("/api/v1/admin/etudiants?recherche=" + membre.matricule());
        assertThat((List<String>) parMatricule.json("$.elements[*].compteId")).containsExactly(membre.compteId());

        ClientApi.Reponse enAttente = president.get("/api/v1/admin/etudiants?aValider=true&taille=100");
        assertThat((List<String>) enAttente.json("$.elements[*].compteId"))
                .contains(aValider.compteId()).doesNotContain(membre.compteId());

        ClientApi.Reponse synthese = president.get("/api/v1/admin/synthese");
        assertThat(((Number) synthese.json("$.membres")).longValue()).isPositive();
        assertThat(((Number) synthese.json("$.aValider")).longValue()).isPositive();
    }

    @Test
    void le_bureau_corrige_l_identite_et_le_nom_du_compte_suit() {
        Membre membre = membre("Konan");
        ClientApi president = bureau(RoleBureau.PRESIDENT);

        ClientApi.Reponse reponse = president.put("/api/v1/admin/etudiants/" + membre.compteId() + "/identite",
                Map.of("nom", "KONAN", "prenoms", "Affoué Grâce", "sexe", "F", "dateNaissance", "2001-09-30"));

        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(200);
        assertThat((String) reponse.json("$.prenoms")).isEqualTo("Affoué Grâce");
        ClientApi.Reponse moi = connecterEtudiant(membre.email()).get("/api/v1/auth/me");
        assertThat((String) moi.json("$.compte.nom")).isEqualTo("Affoué Grâce KONAN");
    }

    @Test
    void un_compte_desactive_perd_ses_sessions_puis_revient_a_la_reactivation() {
        Membre membre = membre("Ble");
        ClientApi etudiant = connecterEtudiant(membre.email());
        ClientApi president = bureau(RoleBureau.PRESIDENT);
        String chemin = "/api/v1/admin/etudiants/" + membre.compteId();

        assertThat(president.post(chemin + "/desactivation", Map.of()).statut()).isEqualTo(200);

        assertThat(etudiant.get("/api/v1/auth/me").statut()).isEqualTo(401);
        ClientApi.Reponse connexion = client().post("/api/v1/auth/login",
                Map.of("identifiant", membre.matricule(), "motDePasse", MOT_DE_PASSE));
        assertThat(connexion.code()).isEqualTo("COMPTE_DESACTIVE");

        assertThat(president.post(chemin + "/reactivation", Map.of()).statut()).isEqualTo(200);
        connecterEtudiant(membre.matricule());
    }

    @Test
    void le_president_compose_le_bureau_et_un_role_retire_prend_effet_aussitot() {
        Membre membre = membre("Ahoua");
        String presidentEmail = creerCompteBureau(RoleBureau.PRESIDENT);
        ClientApi president = connecterBureau(presidentEmail, presidentEmail);

        ClientApi.Reponse ajout = president.post("/api/v1/admin/bureau",
                Map.of("identifiant", membre.matricule(), "role", "SECRETARIAT"));
        assertThat(ajout.statut()).as(ajout.toString()).isEqualTo(201);
        assertThat((String) ajout.json("$.matricule")).isEqualTo(membre.matricule());

        ClientApi secretaire = connecterBureau(membre.matricule(), membre.email());
        assertThat((String) secretaire.get("/api/v1/auth/me").json("$.bureau.role")).isEqualTo("SECRETARIAT");
        assertThat(secretaire.get("/api/v1/espace/fiche").statut()).as("garde son espace étudiant").isEqualTo(200);

        String presidentId = compteRepo.trouverParEmail(presidentEmail).orElseThrow().getId();
        ClientApi.Reponse propre = president.put("/api/v1/admin/bureau/" + presidentId, Map.of("role", "MEMBRE"));
        assertThat(propre.code()).isEqualTo("PROPRE_ROLE");

        assertThat(president.delete("/api/v1/admin/bureau/" + membre.compteId()).statut()).isEqualTo(204);
        ClientApi.Reponse apres = secretaire.get("/api/v1/admin/etudiants");
        assertThat(apres.statut()).isEqualTo(403);
        assertThat(apres.code()).isEqualTo("HORS_BUREAU");
    }

    @Test
    void pas_de_role_au_bureau_sans_adresse_confirmee() {
        Inscrit inscrit = inscrire("Zadi");

        ClientApi.Reponse reponse = bureau(RoleBureau.PRESIDENT).post("/api/v1/admin/bureau",
                Map.of("identifiant", inscrit.email(), "role", "MEMBRE"));

        assertThat(reponse.code()).isEqualTo("EMAIL_NON_CONFIRME");
    }

    @Test
    void le_journal_trace_les_validations_et_les_roles() {
        Membre membre = membre("Gnahore");
        ClientApi president = bureau(RoleBureau.PRESIDENT);
        president.post("/api/v1/admin/bureau", Map.of("identifiant", membre.email(), "role", "TRESORIER"));

        ClientApi.Reponse validations = president.get("/api/v1/admin/journal?action=ADHESION_VALIDEE&recherche="
                + membre.compteId());
        assertThat((List<String>) validations.json("$.elements[*].apres.matricule")).contains(membre.matricule());

        ClientApi.Reponse roles = president.get("/api/v1/admin/journal?action=ROLE_BUREAU_ATTRIBUE&recherche="
                + membre.compteId());
        assertThat((List<String>) roles.json("$.elements[*].apres.role")).containsExactly("TRESORIER");
    }
}
