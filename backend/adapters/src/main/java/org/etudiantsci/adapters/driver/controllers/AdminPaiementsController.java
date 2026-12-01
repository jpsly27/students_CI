package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesCotisations;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.adapters.responses.ReponsesCotisations;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.StatutPaiement;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.ports.driver.PaiementsBureauPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/paiements")
@RequiredArgsConstructor
@Tag(name = "8. Bureau · paiements",
        description = "File des paiements déclarés (CONSULTER_COTISATIONS) ; validation et rejet après comparaison avec "
                + "le relevé du compte marchand (VALIDER_PAIEMENTS : président, trésorier).")
public class AdminPaiementsController {

    private final PaiementsBureauPort paiements;

    @GetMapping
    @Operation(summary = "Paiements",
            description = "`statut` DECLARE (file à traiter, plus anciens d'abord), VALIDE ou REJETE ; `cotisationId` ; "
                    + "`recherche` (nom, matricule, identifiant de transaction).")
    public Reponses.PageR<ReponsesCotisations.PaiementR> rechercher(ContexteBureau bureau,
                                                                    @RequestParam(required = false) StatutPaiement statut,
                                                                    @RequestParam(required = false) String cotisationId,
                                                                    @RequestParam(required = false) String recherche,
                                                                    @RequestParam(defaultValue = "0") int page,
                                                                    @RequestParam(defaultValue = "25") int taille) {
        return Reponses.PageR.de(paiements.rechercher(bureau, new Suivi.FiltrePaiements(statut, cotisationId, recherche),
                new Pagination(page, taille)), ReponsesCotisations.PaiementR::de);
    }

    @PostMapping("/{id}/validation")
    @Operation(summary = "Valider un paiement",
            description = "Attribue le numéro de reçu (REC-AAAA-NNNNN) et prévient l'étudiant par e-mail. 422 "
                    + "`PAIEMENT_DEJA_TRAITE`, `DEPASSEMENT`, `PROPRE_PAIEMENT` ; 409 `MODIFIE_ENTRE_TEMPS` si un autre "
                    + "membre du bureau vient de le traiter.")
    public ReponsesCotisations.PaiementR valider(ContexteBureau bureau, @PathVariable String id) {
        return ReponsesCotisations.PaiementR.de(paiements.valider(bureau, id));
    }

    @PostMapping("/{id}/rejet")
    @Operation(summary = "Rejeter un paiement", description = "`{ motif }` obligatoire, envoyé à l'étudiant, qui peut "
            + "déclarer à nouveau.")
    public ReponsesCotisations.PaiementR rejeter(ContexteBureau bureau, @PathVariable String id,
                                                 @RequestBody RequetesCotisations.Rejet corps) {
        return ReponsesCotisations.PaiementR.de(paiements.rejeter(bureau, id, corps.motif()));
    }
}
