package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesEtudiants;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.adapters.securite.SessionsAuthentification;
import org.etudiantsci.domain.models.membres.NiveauEtudes;
import org.etudiantsci.domain.models.membres.ParametresAdhesion;
import org.etudiantsci.domain.models.membres.Sexe;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ProfilConnecte;
import org.etudiantsci.domain.ports.driver.AccesPort;
import org.etudiantsci.domain.ports.driver.InscriptionPort;
import org.etudiantsci.domain.ports.driver.ReferentielsPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
@Tag(name = "2. Public", description = "Sans compte : données des formulaires et inscription.")
public class PublicController {

    private final ReferentielsPort referentiels;
    private final InscriptionPort inscription;
    private final AccesPort acces;
    private final SessionsAuthentification sessions;

    public record AssociationR(String nom, String sigle, boolean validationBureau) {
    }

    public record ReferentielsR(AssociationR association, List<Reponses.EtablissementR> etablissements,
                                List<Reponses.CodeLibelle> niveaux, List<Reponses.CodeLibelle> sexes) {
    }

    @GetMapping("/referentiels")
    @Operation(summary = "Données du formulaire d'inscription",
            description = "Association (nom, sigle des matricules, validation par le bureau), établissements, niveaux "
                    + "d'études et sexes, avec leurs libellés.")
    public ReferentielsR referentiels() {
        ParametresAdhesion p = referentiels.parametres();
        return new ReferentielsR(new AssociationR(p.nomAssociation(), p.sigle(), p.validationBureau()),
                referentiels.etablissements().stream().map(Reponses.EtablissementR::de).toList(),
                Arrays.stream(NiveauEtudes.values()).map(n -> new Reponses.CodeLibelle(n.name(), n.getLibelle())).toList(),
                Arrays.stream(Sexe.values()).map(s -> new Reponses.CodeLibelle(s.name(), s.getLibelle())).toList());
    }

    @PostMapping("/inscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "S'inscrire",
            description = "Crée le compte et la fiche d'adhérent (en attente), envoie le lien de confirmation de l'adresse "
                    + "e-mail et ouvre la session. Le matricule est attribué à la validation de l'adhésion.\n\n"
                    + "Erreurs : 400 `DONNEES_INVALIDES` (une erreur par champ) ; 409 `EMAIL_DEJA_UTILISE` ; 429 "
                    + "`TROP_DE_DEMANDES` (10 inscriptions par heure et par adresse IP).")
    public Reponses.Moi inscrire(@RequestBody RequetesEtudiants.Inscription corps, HttpServletRequest requete,
                                 HttpServletResponse reponse) {
        Compte compte = inscription.inscrire(corps.toSaisie());
        ProfilConnecte profil = acces.profil(compte.getId(), false);
        sessions.ouvrir(requete, reponse, compte, true, false);
        return Reponses.Moi.de(profil);
    }
}
