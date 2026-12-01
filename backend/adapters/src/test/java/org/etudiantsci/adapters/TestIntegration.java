package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.HacheurMotDePasse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Base des tests d'API : vraie base PostgreSQL (Testcontainers), vraie chaîne de sécurité, e-mails capturés.
 * Chaque test crée ses propres comptes (adresses uniques) : pas de nettoyage entre les tests.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, NotificationsCapturees.class})
@Testcontainers(disabledWithoutDocker = true)
public abstract class TestIntegration {

    protected static final String MOT_DE_PASSE = "Attieke-2026";

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected CompteRepo compteRepo;
    @Autowired
    protected HacheurMotDePasse hacheur;
    @Autowired
    protected GenerateurIdentifiants identifiants;
    @Autowired
    protected NotificationsCapturees.Capture notifications;

    protected ClientApi client() {
        return new ClientApi(mockMvc);
    }

    protected static String emailUnique(String prefixe) {
        return prefixe + "-" + UUID.randomUUID().toString().substring(0, 8) + "@exemple.com";
    }

    /** Corps d'inscription valide ; à modifier pour les cas d'erreur. */
    protected static Map<String, Object> formulaire(String email, String nom) {
        Map<String, Object> corps = new HashMap<>();
        corps.put("email", email);
        corps.put("motDePasse", MOT_DE_PASSE);
        corps.put("nom", nom);
        corps.put("prenoms", "Awa");
        corps.put("sexe", "F");
        corps.put("dateNaissance", "2003-05-14");
        corps.put("telephone", "77 123 45 67");
        corps.put("etablissementId", "ETA-UCAD");
        corps.put("filiere", "Sciences économiques");
        corps.put("niveau", "LICENCE_3");
        corps.put("ville", "Dakar");
        corps.put("consentement", true);
        return corps;
    }

    /** Inscription par l'API publique ; le client renvoyé est connecté en tant qu'étudiant. */
    protected Inscrit inscrire(String nom) {
        ClientApi client = client();
        String email = emailUnique(nom.toLowerCase());
        ClientApi.Reponse reponse = client.post("/api/v1/public/inscriptions", formulaire(email, nom));
        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(201);
        return new Inscrit(client, email, reponse.json("$.compte.id"));
    }

    /** Clic sur le lien de confirmation reçu par e-mail. */
    protected void confirmer(String email) {
        ClientApi.Reponse reponse = client().post("/api/v1/auth/email/verify",
                Map.of("code", notifications.confirmationPour(email)));
        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(204);
    }

    /** Inscrit, adresse confirmée, adhésion validée par un président : renvoie l'inscrit et son matricule. */
    protected Membre membre(String nom) {
        Inscrit inscrit = inscrire(nom);
        confirmer(inscrit.email());
        ClientApi.Reponse validation = bureau(RoleBureau.PRESIDENT)
                .post("/api/v1/admin/etudiants/" + inscrit.compteId() + "/validation", Map.of());
        assertThat(validation.statut()).as(validation.toString()).isEqualTo(200);
        return new Membre(inscrit, validation.json("$.matricule"));
    }

    /** Compte du bureau sans fiche d'étudiant, créé en base ; renvoie son adresse. */
    protected String creerCompteBureau(RoleBureau role) {
        String email = emailUnique(role.name().toLowerCase());
        Compte compte = Compte.creer(identifiants.nouveau(TypeIdentifiant.COMPTE, "Bureau"), email,
                hacheur.hacher(MOT_DE_PASSE), "Bureau " + role.getLibelle(), Instant.now()).avecEmailConfirme(Instant.now());
        compte.attribuerRole(role);
        compteRepo.enregistrer(compte);
        return email;
    }

    /** Connexion complète d'un membre du bureau : mot de passe puis code reçu par e-mail. */
    protected ClientApi connecterBureau(String identifiant, String email) {
        ClientApi client = client();
        ClientApi.Reponse connexion = client.post("/api/v1/auth/login",
                Map.of("identifiant", identifiant, "motDePasse", MOT_DE_PASSE));
        assertThat(connexion.statut()).as(connexion.toString()).isEqualTo(200);
        assertThat((String) connexion.json("$.etape")).isEqualTo("CODE_REQUIS");
        ClientApi.Reponse code = client.post("/api/v1/auth/login/code", Map.of("code", notifications.codePour(email)));
        assertThat(code.statut()).as(code.toString()).isEqualTo(200);
        return client;
    }

    protected ClientApi bureau(RoleBureau role) {
        String email = creerCompteBureau(role);
        return connecterBureau(email, email);
    }

    protected ClientApi connecterEtudiant(String identifiant) {
        ClientApi client = client();
        ClientApi.Reponse reponse = client.post("/api/v1/auth/login",
                Map.of("identifiant", identifiant, "motDePasse", MOT_DE_PASSE));
        assertThat(reponse.statut()).as(reponse.toString()).isEqualTo(200);
        assertThat((String) reponse.json("$.etape")).isEqualTo("CONNECTE");
        return client;
    }

    protected record Inscrit(ClientApi client, String email, String compteId) {
    }

    protected record Membre(Inscrit inscrit, String matricule) {

        public String email() {
            return inscrit.email();
        }

        public String compteId() {
            return inscrit.compteId();
        }
    }
}
