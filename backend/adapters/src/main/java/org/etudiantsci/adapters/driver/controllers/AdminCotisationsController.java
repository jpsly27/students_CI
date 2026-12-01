package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesCotisations;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.adapters.responses.ReponsesCotisations;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.etudiantsci.domain.models.cotisations.StatutSituation;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.ports.driver.GestionCotisationsPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/cotisations")
@RequiredArgsConstructor
@Tag(name = "7. Bureau · cotisations",
        description = "Lecture : CONSULTER_COTISATIONS (tout le bureau). Création et changements : GERER_COTISATIONS "
                + "(président, trésorier). Montants en FCFA entiers.")
public class AdminCotisationsController {

    private final GestionCotisationsPort cotisations;

    @GetMapping
    @Operation(summary = "Cotisations et leurs totaux", description = "`statut` : OUVERTE ou CLOTUREE (vide : toutes). "
            + "Plus récentes d'abord.")
    public List<ReponsesCotisations.FicheCotisationR> lister(ContexteBureau bureau,
                                                             @RequestParam(required = false) StatutCotisation statut) {
        return cotisations.lister(bureau, statut).stream().map(ReponsesCotisations.FicheCotisationR::de).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer une cotisation",
            description = "Libellé, montant par membre, échéance (pas dans le passé), type, versements multiples, cible "
                    + "(`etablissementId` vide : tous les membres), 1 à 4 moyens de paiement (lien https et/ou numéro). "
                    + "400 `DONNEES_INVALIDES` (champs `moyens.0.lien`…).")
    public ReponsesCotisations.FicheCotisationR creer(ContexteBureau bureau,
                                                      @RequestBody RequetesCotisations.Cotisation corps) {
        return ReponsesCotisations.FicheCotisationR.de(cotisations.creer(bureau, corps.toSaisie()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Fiche d'une cotisation",
            description = "Attendu (montant × membres ciblés), encaissé (paiements validés), reste à percevoir, membres "
                    + "soldés, partiels, en attente, non payés, taux de paiement, paiements en attente de validation.")
    public ReponsesCotisations.FicheCotisationR fiche(ContexteBureau bureau, @PathVariable String id) {
        return ReponsesCotisations.FicheCotisationR.de(cotisations.fiche(bureau, id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier une cotisation",
            description = "Même corps que la création. Après un paiement déclaré, montant, cible, type et versements "
                    + "multiples sont figés : 422 `COTISATION_ENGAGEE`.")
    public ReponsesCotisations.FicheCotisationR modifier(ContexteBureau bureau, @PathVariable String id,
                                                         @RequestBody RequetesCotisations.Cotisation corps) {
        return ReponsesCotisations.FicheCotisationR.de(cotisations.modifier(bureau, id, corps.toSaisie()));
    }

    @PostMapping("/{id}/cloture")
    @Operation(summary = "Clôturer", description = "Plus de nouvelle déclaration ; les paiements en attente restent à traiter.")
    public ReponsesCotisations.FicheCotisationR cloturer(ContexteBureau bureau, @PathVariable String id) {
        return ReponsesCotisations.FicheCotisationR.de(cotisations.cloturer(bureau, id));
    }

    @PostMapping("/{id}/reouverture")
    @Operation(summary = "Rouvrir")
    public ReponsesCotisations.FicheCotisationR rouvrir(ContexteBureau bureau, @PathVariable String id) {
        return ReponsesCotisations.FicheCotisationR.de(cotisations.rouvrir(bureau, id));
    }

    @GetMapping("/{id}/membres")
    @Operation(summary = "Situation de chaque membre ciblé",
            description = "Versé, en attente de validation, reste à payer, statut (SOLDE, EN_ATTENTE, PARTIEL, NON_PAYE), "
                    + "dernier versement. Filtres `statut`, `recherche` (nom, prénoms, matricule). Par nom.")
    public Reponses.PageR<ReponsesCotisations.SituationR> situations(ContexteBureau bureau, @PathVariable String id,
                                                                     @RequestParam(required = false) StatutSituation statut,
                                                                     @RequestParam(required = false) String recherche,
                                                                     @RequestParam(defaultValue = "0") int page,
                                                                     @RequestParam(defaultValue = "25") int taille) {
        return Reponses.PageR.de(cotisations.situations(bureau, id, new Suivi.FiltreSituations(recherche, statut),
                new Pagination(page, taille)), ReponsesCotisations.SituationR::de);
    }

    @GetMapping("/{id}/membres/{compteId}/paiements")
    @Operation(summary = "Historique des versements d'un membre", description = "Du plus récent au plus ancien.")
    public List<ReponsesCotisations.PaiementR> historique(ContexteBureau bureau, @PathVariable String id,
                                                          @PathVariable String compteId) {
        return cotisations.historique(bureau, id, compteId).stream().map(ReponsesCotisations.PaiementR::de).toList();
    }
}
