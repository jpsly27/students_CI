package org.etudiantsci.adapters.dev;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.NiveauEtudes;
import org.etudiantsci.domain.models.membres.SaisieIdentite;
import org.etudiantsci.domain.models.membres.SaisieProfil;
import org.etudiantsci.domain.models.membres.Sexe;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.HacheurMotDePasse;
import org.etudiantsci.domain.services.ActivationAdhesion;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Profil dev : un président et un trésorier (membres, avec matricule), une étudiante membre, un étudiant à valider
 * (adresse confirmée) et une inscrite dont l'adresse reste à confirmer. Rien n'est créé si le président existe.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DonneesDeveloppement implements ApplicationRunner {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final HacheurMotDePasse hacheur;
    private final GenerateurIdentifiants identifiants;
    private final ActivationAdhesion activation;
    private final TransactionTemplate transaction;
    private final Environment env;
    private final Clock horloge;

    private record Personne(String cle, String nom, String prenoms, Sexe sexe, String etablissementId, String filiere,
                            NiveauEtudes niveau, String ville, boolean emailConfirme, boolean membre, RoleBureau role) {
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (compteRepo.emailExiste(email("president"))) {
            return;
        }
        transaction.executeWithoutResult(t -> {
            creer(new Personne("president", "KOUASSI", "Jean-Marc", Sexe.M, "ETA-UCAD", "Droit public",
                    NiveauEtudes.MASTER_2, "Dakar", true, true, RoleBureau.PRESIDENT));
            creer(new Personne("tresorier", "TRAORÉ", "Fatoumata", Sexe.F, "ETA-ISM", "Finance comptabilité",
                    NiveauEtudes.MASTER_1, "Dakar", true, true, RoleBureau.TRESORIER));
            creer(new Personne("membre", "KONÉ", "Awa Mariam", Sexe.F, "ETA-UGB", "Sciences économiques",
                    NiveauEtudes.LICENCE_3, "Saint-Louis", true, true, null));
            creer(new Personne("en-attente", "N'GUESSAN", "Yao Hervé", Sexe.M, "ETA-UIDT", "Génie civil",
                    NiveauEtudes.LICENCE_2, "Thiès", true, false, null));
            creer(new Personne("a-confirmer", "BAMBA", "Inès", Sexe.F, null, "Médecine",
                    NiveauEtudes.AUTRE, "Dakar", false, false, null));
        });
        log.info("Comptes de démonstration créés (mot de passe : app.dev.mot-de-passe) : {}, {}, {}, {}, {}",
                email("president"), email("tresorier"), email("membre"), email("en-attente"), email("a-confirmer"));
    }

    private void creer(Personne p) {
        Instant maintenant = horloge.instant();
        Compte compte = Compte.creer(identifiants.nouveau(TypeIdentifiant.COMPTE, p.nom()), email(p.cle()),
                hacheur.hacher(env.getRequiredProperty("app.dev.mot-de-passe")), p.prenoms() + " " + p.nom(), maintenant);
        if (p.emailConfirme()) {
            compte.confirmerEmail(maintenant);
        }
        if (p.role() != null) {
            compte.attribuerRole(p.role());
        }
        compteRepo.enregistrer(compte);
        Etudiant etudiant = etudiantRepo.enregistrer(Etudiant.inscrire(compte.getId(),
                new SaisieIdentite(p.nom(), p.prenoms(), p.sexe(), LocalDate.of(2002, 3, 18)),
                new SaisieProfil("771234567", p.etablissementId(), p.etablissementId() == null
                        ? "Institut de formation en santé de Dakar" : null, p.filiere(), p.niveau(), p.ville(), null, null),
                maintenant));
        if (p.membre()) {
            activation.activer(etudiant, compte, Acteur.SYSTEME, maintenant);
        }
    }

    private String email(String cle) {
        return env.getRequiredProperty("app.dev." + cle + ".email");
    }
}
