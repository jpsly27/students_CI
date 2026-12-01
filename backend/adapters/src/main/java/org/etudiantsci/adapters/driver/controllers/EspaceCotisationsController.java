package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesCotisations;
import org.etudiantsci.adapters.responses.ReponsesCotisations;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.ports.driver.MesCotisationsPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/espace/cotisations")
@RequiredArgsConstructor
@Tag(name = "4. Espace étudiant · cotisations",
        description = "Cotisations de l'étudiant connecté (membre avec matricule) et déclaration de ses paiements.")
public class EspaceCotisationsController {

    private final MesCotisationsPort mesCotisations;

    @GetMapping
    @Operation(summary = "Mes cotisations",
            description = "Ouvertes qui me visent, et toutes celles que j'ai déjà payées. Vide tant que l'adhésion n'est "
                    + "pas validée. Non soldées d'abord, par échéance.")
    public List<ReponsesCotisations.MaCotisationR> lister(ContexteEtudiant etudiant) {
        return mesCotisations.lister(etudiant).stream().map(ReponsesCotisations.MaCotisationR::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Une de mes cotisations", description = "Moyens de paiement, versé, reste, mes paiements. 404 si "
            + "elle ne me vise pas.")
    public ReponsesCotisations.MaCotisationR consulter(ContexteEtudiant etudiant, @PathVariable String id) {
        return ReponsesCotisations.MaCotisationR.de(mesCotisations.consulter(etudiant, id));
    }

    @PostMapping("/{id}/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Déclarer un paiement",
            description = "Après avoir payé par mobile money : `{ montant, moyen, numeroPayeur, reference }` (identifiant de "
                    + "la transaction reçu par SMS). Le trésorier le valide sur le relevé. 400 `DONNEES_INVALIDES` ; 409 "
                    + "`REFERENCE_DEJA_DECLAREE` ; 422 `COTISATION_CLOTUREE`, `RIEN_A_PAYER`.")
    public ReponsesCotisations.MaCotisationR declarer(ContexteEtudiant etudiant, @PathVariable String id,
                                                      @RequestBody RequetesCotisations.Declaration corps) {
        return ReponsesCotisations.MaCotisationR.de(mesCotisations.declarer(etudiant, id, corps.toSaisie()));
    }
}
