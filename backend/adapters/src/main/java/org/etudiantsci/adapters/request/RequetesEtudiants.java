package org.etudiantsci.adapters.request;

import io.swagger.v3.oas.annotations.media.Schema;
import org.etudiantsci.domain.models.membres.NiveauEtudes;
import org.etudiantsci.domain.models.membres.SaisieIdentite;
import org.etudiantsci.domain.models.membres.SaisieInscription;
import org.etudiantsci.domain.models.membres.SaisieProfil;
import org.etudiantsci.domain.models.membres.Sexe;
import org.etudiantsci.domain.models.securite.RoleBureau;

import java.time.LocalDate;

/**
 * Corps des requêtes sur les étudiants et le bureau. Les règles de saisie sont vérifiées par le domaine (erreurs par
 * champ, mêmes noms de champs qu'ici).
 */
public final class RequetesEtudiants {

    private RequetesEtudiants() {
    }

    public record Inscription(
            @Schema(example = "awa.kone@exemple.com") String email,
            @Schema(example = "Attieke-2026") String motDePasse,
            @Schema(example = "KONÉ") String nom,
            @Schema(example = "Awa Mariam") String prenoms,
            Sexe sexe,
            @Schema(example = "2003-05-14") LocalDate dateNaissance,
            @Schema(example = "77 123 45 67") String telephone,
            @Schema(example = "ETA-UCAD", description = "Vide si l'établissement n'est pas dans la liste") String etablissementId,
            @Schema(description = "Établissement saisi en clair, si etablissementId est vide") String etablissementAutre,
            @Schema(example = "Sciences économiques") String filiere,
            NiveauEtudes niveau,
            @Schema(example = "Dakar") String ville,
            String contactUrgenceNom,
            String contactUrgenceTelephone,
            @Schema(description = "Politique de confidentialité acceptée") Boolean consentement) {

        public SaisieInscription toSaisie() {
            return new SaisieInscription(email, motDePasse, new SaisieIdentite(nom, prenoms, sexe, dateNaissance),
                    new SaisieProfil(telephone, etablissementId, etablissementAutre, filiere, niveau, ville,
                            contactUrgenceNom, contactUrgenceTelephone),
                    Boolean.TRUE.equals(consentement));
        }
    }

    public record Profil(String telephone, String etablissementId, String etablissementAutre, String filiere,
                         NiveauEtudes niveau, String ville, String contactUrgenceNom, String contactUrgenceTelephone) {

        public SaisieProfil toSaisie() {
            return new SaisieProfil(telephone, etablissementId, etablissementAutre, filiere, niveau, ville,
                    contactUrgenceNom, contactUrgenceTelephone);
        }
    }

    public record Identite(String nom, String prenoms, Sexe sexe, LocalDate dateNaissance) {

        public SaisieIdentite toSaisie() {
            return new SaisieIdentite(nom, prenoms, sexe, dateNaissance);
        }
    }

    public record Refus(@Schema(example = "Pièce justificative illisible : renvoyez votre carte d'étudiant.") String motif) {
    }

    public record NouveauMembreBureau(
            @Schema(example = "AMIMED-26-00427-K", description = "Adresse e-mail ou matricule") String identifiant,
            RoleBureau role) {
    }

    public record ChangementRole(RoleBureau role) {
    }
}
