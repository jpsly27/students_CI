package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesEtudiants;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.ports.driver.EspaceEtudiantPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/espace")
@RequiredArgsConstructor
@Tag(name = "4. Espace étudiant", description = "Fiche et profil de l'étudiant connecté.")
public class EspaceController {

    private final EspaceEtudiantPort espace;

    @GetMapping("/fiche")
    @Operation(summary = "Ma fiche", description = "Statut de l'adhésion, matricule (une fois validée) et profil.")
    public Reponses.FicheR fiche(ContexteEtudiant etudiant) {
        return Reponses.FicheR.de(espace.fiche(etudiant));
    }

    @PutMapping("/profil")
    @Operation(summary = "Modifier mon profil",
            description = "Téléphone, établissement, filière, niveau, ville, contact d'urgence. Le nom, les prénoms, le sexe "
                    + "et la date de naissance sont corrigés par le bureau. 400 `DONNEES_INVALIDES`.")
    public Reponses.FicheR modifierProfil(ContexteEtudiant etudiant, @RequestBody RequetesEtudiants.Profil corps) {
        return Reponses.FicheR.de(espace.modifierProfil(etudiant, corps.toSaisie()));
    }
}
