package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesEtudiants;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.membres.FiltreEtudiants;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.etudiantsci.domain.models.membres.SyntheseAdhesions;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.ports.driver.AdministrationEtudiantsPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "5. Bureau · étudiants",
        description = "Session du bureau (code de connexion saisi). Permissions : CONSULTER_ETUDIANTS pour lire, "
                + "VALIDER_INSCRIPTIONS pour valider ou refuser, MODIFIER_ETUDIANTS pour corriger l'identité et désactiver.")
public class AdminEtudiantsController {

    private final AdministrationEtudiantsPort administration;

    @GetMapping("/synthese")
    @Operation(summary = "Chiffres d'accueil", description = "Membres, adhésions à valider, inscriptions à confirmer, "
            + "nouveaux membres du mois, répartition par établissement et par ville.")
    public SyntheseAdhesions synthese(ContexteBureau bureau) {
        return administration.synthese(bureau);
    }

    @GetMapping("/etudiants")
    @Operation(summary = "Liste des étudiants",
            description = "`recherche` (nom, prénoms, e-mail, matricule, téléphone), `statut` (EN_ATTENTE, ACTIF, REFUSE), "
                    + "`etablissementId`, `aValider=true` (en attente avec adresse confirmée). Plus récents d'abord.")
    public Reponses.PageR<Reponses.ResumeR> rechercher(ContexteBureau bureau,
                                                       @RequestParam(required = false) String recherche,
                                                       @RequestParam(required = false) StatutAdhesion statut,
                                                       @RequestParam(required = false) String etablissementId,
                                                       @RequestParam(defaultValue = "false") boolean aValider,
                                                       @RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int taille) {
        return Reponses.PageR.de(administration.rechercher(bureau,
                new FiltreEtudiants(recherche, statut, etablissementId, aValider), new Pagination(page, taille)),
                Reponses.ResumeR::de);
    }

    @GetMapping("/etudiants/{compteId}")
    @Operation(summary = "Fiche d'un étudiant", description = "404 `INTROUVABLE`.")
    public Reponses.FicheR fiche(ContexteBureau bureau, @PathVariable String compteId) {
        return Reponses.FicheR.de(administration.fiche(bureau, compteId));
    }

    @PostMapping("/etudiants/{compteId}/validation")
    @Operation(summary = "Valider l'adhésion",
            description = "Attribue le matricule (s'il n'en a pas encore) et l'envoie par e-mail. 422 `EMAIL_NON_CONFIRME`, "
                    + "`DEJA_MEMBRE`, `COMPTE_DESACTIVE`.")
    public Reponses.FicheR valider(ContexteBureau bureau, @PathVariable String compteId) {
        return Reponses.FicheR.de(administration.valider(bureau, compteId));
    }

    @PostMapping("/etudiants/{compteId}/refus")
    @Operation(summary = "Refuser l'adhésion", description = "`{ motif }` obligatoire, envoyé à l'étudiant. 422 `DEJA_MEMBRE`.")
    public Reponses.FicheR refuser(ContexteBureau bureau, @PathVariable String compteId,
                                   @RequestBody RequetesEtudiants.Refus corps) {
        return Reponses.FicheR.de(administration.refuser(bureau, compteId, corps.motif()));
    }

    @PutMapping("/etudiants/{compteId}/identite")
    @Operation(summary = "Corriger l'identité", description = "Nom, prénoms, sexe, date de naissance. 400 `DONNEES_INVALIDES`.")
    public Reponses.FicheR corrigerIdentite(ContexteBureau bureau, @PathVariable String compteId,
                                            @RequestBody RequetesEtudiants.Identite corps) {
        return Reponses.FicheR.de(administration.corrigerIdentite(bureau, compteId, corps.toSaisie()));
    }

    @PostMapping("/etudiants/{compteId}/desactivation")
    @Operation(summary = "Désactiver le compte",
            description = "Connexion refusée, sessions fermées ; le matricule reste réservé. 422 `PROPRE_COMPTE`, "
                    + "`MEMBRE_DU_BUREAU`.")
    public Reponses.FicheR desactiver(ContexteBureau bureau, @PathVariable String compteId) {
        return Reponses.FicheR.de(administration.desactiver(bureau, compteId));
    }

    @PostMapping("/etudiants/{compteId}/reactivation")
    @Operation(summary = "Réactiver le compte")
    public Reponses.FicheR reactiver(ContexteBureau bureau, @PathVariable String compteId) {
        return Reponses.FicheR.de(administration.reactiver(bureau, compteId));
    }
}
