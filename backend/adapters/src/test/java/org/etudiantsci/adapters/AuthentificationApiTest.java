package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.securite.RoleBureau;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AuthentificationApiTest extends TestIntegration {

    @Test
    void un_membre_se_connecte_par_email_ou_par_matricule_saisi_librement() {
        Membre membre = membre("Kouame");

        connecterEtudiant(membre.email().toUpperCase());
        ClientApi client = connecterEtudiant(membre.matricule().toLowerCase().replace("-", " "));

        ClientApi.Reponse moi = client.get("/api/v1/auth/me");
        assertThat((String) moi.json("$.etudiant.matricule")).isEqualTo(membre.matricule());
        assertThat((String) moi.json("$.etudiant.statut")).isEqualTo("ACTIF");
    }

    @Test
    void un_mauvais_mot_de_passe_est_refuse_puis_l_appareil_est_bloque() {
        Inscrit inscrit = inscrire("Bamba");
        ClientApi client = client();

        for (int essai = 1; essai <= 4; essai++) {
            ClientApi.Reponse reponse = client.post("/api/v1/auth/login",
                    Map.of("identifiant", inscrit.email(), "motDePasse", "Mauvais-2026"));
            assertThat(reponse.statut()).isEqualTo(401);
            assertThat(reponse.code()).isEqualTo("IDENTIFIANTS_INVALIDES");
        }
        ClientApi.Reponse cinquieme = client.post("/api/v1/auth/login",
                Map.of("identifiant", inscrit.email(), "motDePasse", "Mauvais-2026"));
        assertThat(cinquieme.statut()).isEqualTo(423);
        assertThat(cinquieme.code()).isEqualTo("COMPTE_VERROUILLE");

        ClientApi.Reponse inconnu = client.post("/api/v1/auth/login",
                Map.of("identifiant", "AMIMED-26-99999-Z", "motDePasse", MOT_DE_PASSE));
        assertThat(inconnu.statut()).as("même réponse qu'un mauvais mot de passe").isEqualTo(401);
    }

    @Test
    void le_bureau_doit_saisir_le_code_recu_par_email() {
        String email = creerCompteBureau(RoleBureau.PRESIDENT);
        ClientApi client = client();

        ClientApi.Reponse connexion = client.post("/api/v1/auth/login",
                Map.of("identifiant", email, "motDePasse", MOT_DE_PASSE));
        assertThat((String) connexion.json("$.etape")).isEqualTo("CODE_REQUIS");
        assertThat((String) connexion.json("$.emailMasque")).startsWith(email.charAt(0) + "•••@");
        assertThat(client.get("/api/v1/auth/me").statut()).as("pas de session avant le code").isEqualTo(401);
        assertThat(client.get("/api/v1/admin/synthese").statut()).isEqualTo(401);

        String bon = notifications.codePour(email);
        String faux = bon.equals("000000") ? "111111" : "000000";
        ClientApi.Reponse erreur = client.post("/api/v1/auth/login/code", Map.of("code", faux));
        assertThat(erreur.statut()).isEqualTo(401);
        assertThat(erreur.code()).isEqualTo("CODE_INVALIDE");
        assertThat((Integer) erreur.json("$.details.essaisRestants")).isEqualTo(4);

        ClientApi.Reponse moi = client.post("/api/v1/auth/login/code", Map.of("code", bon));
        assertThat(moi.statut()).as(moi.toString()).isEqualTo(200);
        assertThat((String) moi.json("$.bureau.role")).isEqualTo("PRESIDENT");
        assertThat((Object) moi.json("$.etudiant")).isNull();
        assertThat(client.get("/api/v1/admin/synthese").statut()).isEqualTo(200);
        assertThat(client.get("/api/v1/espace/fiche").statut()).as("pas de fiche d'étudiant").isEqualTo(403);

        ClientApi.Reponse reutilise = client().post("/api/v1/auth/login/code", Map.of("code", bon));
        assertThat(reutilise.code()).as("sans connexion en attente sur cet appareil").isEqualTo("CODE_EXPIRE");
    }

    @Test
    void cinq_codes_faux_annulent_le_code() {
        String email = creerCompteBureau(RoleBureau.TRESORIER);
        ClientApi client = client();
        client.post("/api/v1/auth/login", Map.of("identifiant", email, "motDePasse", MOT_DE_PASSE));
        String bon = notifications.codePour(email);
        String faux = bon.equals("000000") ? "111111" : "000000";

        for (int i = 0; i < 5; i++) {
            client.post("/api/v1/auth/login/code", Map.of("code", faux));
        }

        ClientApi.Reponse reponse = client.post("/api/v1/auth/login/code", Map.of("code", bon));
        assertThat(reponse.statut()).isEqualTo(422);
        assertThat(reponse.code()).isEqualTo("CODE_EXPIRE");

        ClientApi.Reponse renvoi = client.post("/api/v1/auth/login/code/renvoi", Map.of());
        assertThat(renvoi.statut()).isEqualTo(204);
        assertThat(client.post("/api/v1/auth/login/code", Map.of("code", notifications.codePour(email))).statut())
                .isEqualTo(200);
    }

    @Test
    void le_mot_de_passe_oublie_par_matricule_ferme_les_sessions_ouvertes() {
        Membre membre = membre("Soro");
        ClientApi ancienne = connecterEtudiant(membre.email());

        assertThat(client().post("/api/v1/auth/password/forgot", Map.of("identifiant", membre.matricule())).statut())
                .isEqualTo(202);
        assertThat(client().post("/api/v1/auth/password/forgot", Map.of("identifiant", "inconnu@exemple.com")).statut())
                .isEqualTo(202);
        ClientApi.Reponse reset = client().post("/api/v1/auth/password/reset",
                Map.of("jeton", notifications.reinitialisationPour(membre.email()), "motDePasse", "Nouveau-Garba-2026"));
        assertThat(reset.statut()).as(reset.toString()).isEqualTo(204);

        assertThat(ancienne.get("/api/v1/auth/me").statut()).isEqualTo(401);
        ClientApi.Reponse connexion = client().post("/api/v1/auth/login",
                Map.of("identifiant", membre.matricule(), "motDePasse", "Nouveau-Garba-2026"));
        assertThat(connexion.statut()).isEqualTo(200);
        ClientApi.Reponse reutilise = client().post("/api/v1/auth/password/reset",
                Map.of("jeton", notifications.reinitialisationPour(membre.email()), "motDePasse", "Encore-Autre-2026"));
        assertThat(reutilise.code()).isEqualTo("LIEN_INVALIDE");
    }

    @Test
    void le_mot_de_passe_se_change_avec_l_actuel() {
        Inscrit inscrit = inscrire("Gbagbo");

        ClientApi.Reponse faux = inscrit.client().put("/api/v1/compte/mot-de-passe",
                Map.of("actuel", "Mauvais-2026", "nouveau", "Nouveau-Mot-2026"));
        assertThat(faux.statut()).isEqualTo(400);
        assertThat((String) faux.json("$.details.actuel")).isEqualTo("Mot de passe actuel incorrect.");

        ClientApi.Reponse bon = inscrit.client().put("/api/v1/compte/mot-de-passe",
                Map.of("actuel", MOT_DE_PASSE, "nouveau", "Nouveau-Mot-2026"));
        assertThat(bon.statut()).isEqualTo(204);
        assertThat(client().post("/api/v1/auth/login", Map.of("identifiant", inscrit.email(), "motDePasse",
                "Nouveau-Mot-2026")).statut()).isEqualTo(200);
    }

    @Test
    void la_deconnexion_ferme_la_session() {
        Inscrit inscrit = inscrire("Yeo");

        assertThat(inscrit.client().post("/api/v1/auth/logout", Map.of()).statut()).isEqualTo(204);

        assertThat(inscrit.client().get("/api/v1/auth/me").statut()).isEqualTo(401);
    }
}
