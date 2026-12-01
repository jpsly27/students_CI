package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesEtudiants;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.FiltreJournal;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.StatutPaiement;
import org.etudiantsci.domain.models.cotisations.StatutSituation;
import org.etudiantsci.domain.models.cotisations.TypeCotisation;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.etudiantsci.domain.ports.driver.BureauPort;
import org.etudiantsci.domain.ports.driver.JournalPort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "6. Bureau · composition et journal",
        description = "Rôles du bureau (président seulement : GERER_BUREAU) et journal d'audit (CONSULTER_JOURNAL).")
public class AdminBureauController {

    private final BureauPort bureauPort;
    private final JournalPort journal;

    public record RoleR(String code, String libelle, List<Permission> permissions) {
    }

    public record ReferentielsAdminR(List<RoleR> roles, List<Reponses.CodeLibelle> statuts,
                                     List<Reponses.CodeLibelle> actions, List<Reponses.CodeLibelle> moyens,
                                     List<Reponses.CodeLibelle> typesCotisation,
                                     List<Reponses.CodeLibelle> statutsSituation,
                                     List<Reponses.CodeLibelle> statutsPaiement) {
    }

    @GetMapping("/referentiels")
    @Operation(summary = "Libellés des listes du portail du bureau", description = "Rôles et leurs permissions, statuts "
            + "d'adhésion, actions du journal.")
    public ReferentielsAdminR referentiels(ContexteBureau bureau) {
        return new ReferentielsAdminR(
                Arrays.stream(RoleBureau.values())
                        .map(r -> new RoleR(r.name(), r.getLibelle(), r.getPermissions().stream().sorted().toList())).toList(),
                Arrays.stream(StatutAdhesion.values()).map(s -> new Reponses.CodeLibelle(s.name(), s.getLibelle())).toList(),
                Arrays.stream(ActionAudit.values()).map(a -> new Reponses.CodeLibelle(a.name(), a.getLibelle())).toList(),
                Arrays.stream(TypeMoyen.values()).map(m -> new Reponses.CodeLibelle(m.name(), m.getLibelle())).toList(),
                Arrays.stream(TypeCotisation.values()).map(t -> new Reponses.CodeLibelle(t.name(), t.getLibelle())).toList(),
                Arrays.stream(StatutSituation.values()).map(s -> new Reponses.CodeLibelle(s.name(), s.getLibelle())).toList(),
                Arrays.stream(StatutPaiement.values()).map(s -> new Reponses.CodeLibelle(s.name(), s.getLibelle())).toList());
    }

    @GetMapping("/bureau")
    @Operation(summary = "Membres du bureau", description = "Président d'abord.")
    public List<Reponses.MembreBureauR> membres(ContexteBureau bureau) {
        return bureauPort.membres(bureau).stream().map(Reponses.MembreBureauR::de).toList();
    }

    @PostMapping("/bureau")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Donner un rôle au bureau",
            description = "`{ identifiant (e-mail ou matricule), role }`. Prend effet à la prochaine connexion du titulaire. "
                    + "404 `COMPTE_INTROUVABLE` ; 422 `PROPRE_ROLE`, `EMAIL_NON_CONFIRME`, `COMPTE_DESACTIVE`, "
                    + "`DERNIER_PRESIDENT`.")
    public Reponses.MembreBureauR attribuer(ContexteBureau bureau, @RequestBody RequetesEtudiants.NouveauMembreBureau corps) {
        return Reponses.MembreBureauR.de(bureauPort.attribuer(bureau, corps.identifiant(), corps.role()));
    }

    @PutMapping("/bureau/{compteId}")
    @Operation(summary = "Changer de rôle", description = "Effet immédiat. Mêmes erreurs que l'attribution.")
    public Reponses.MembreBureauR changer(ContexteBureau bureau, @PathVariable String compteId,
                                          @RequestBody RequetesEtudiants.ChangementRole corps) {
        return Reponses.MembreBureauR.de(bureauPort.changerRole(bureau, compteId, corps.role()));
    }

    @DeleteMapping("/bureau/{compteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Retirer du bureau", description = "Effet immédiat. 422 `PROPRE_ROLE`, `DERNIER_PRESIDENT`.")
    public void retirer(ContexteBureau bureau, @PathVariable String compteId) {
        bureauPort.retirer(bureau, compteId);
    }

    @GetMapping("/journal")
    @Operation(summary = "Journal d'audit",
            description = "`action`, `recherche` (auteur, cible), `du`, `au` (AAAA-MM-JJ, inclus). Plus récent d'abord.")
    public Reponses.PageR<Reponses.EntreeJournalR> journal(ContexteBureau bureau,
                                                           @RequestParam(required = false) ActionAudit action,
                                                           @RequestParam(required = false) String recherche,
                                                           @RequestParam(required = false)
                                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
                                                           @RequestParam(required = false)
                                                           @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "30") int taille) {
        return Reponses.PageR.de(journal.rechercher(bureau, new FiltreJournal(action, recherche, du, au),
                new Pagination(page, taille)), Reponses.EntreeJournalR::de);
    }
}
