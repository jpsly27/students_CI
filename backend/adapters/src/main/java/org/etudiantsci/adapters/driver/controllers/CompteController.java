package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesAuth;
import org.etudiantsci.adapters.securite.CompteConnecte;
import org.etudiantsci.adapters.securite.SessionsAuthentification;
import org.etudiantsci.domain.ports.driver.AuthentificationPort;
import org.etudiantsci.domain.ports.driver.ConfirmationEmailPort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Actions de toute personne connectée sur son propre compte.
 */
@RestController
@RequestMapping("/api/v1/compte")
@RequiredArgsConstructor
@Tag(name = "3. Mon compte", description = "Mot de passe et confirmation de l'adresse e-mail (toute personne connectée).")
public class CompteController {

    private final AuthentificationPort authentification;
    private final ConfirmationEmailPort confirmationEmail;

    @PutMapping("/mot-de-passe")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Changer son mot de passe",
            description = "`{ actuel, nouveau }`. 400 `DONNEES_INVALIDES` (`actuel` incorrect, `nouveau` trop faible).")
    public void changerMotDePasse(@RequestBody RequetesAuth.ChangementMotDePasse corps) {
        authentification.changerMotDePasse(connecte().id(), corps.actuel(), corps.nouveau());
    }

    @PostMapping("/email/verification")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Renvoyer le lien de confirmation", description = "Sans effet si l'adresse est déjà confirmée. 3 par heure.")
    public void renvoyerConfirmation() {
        confirmationEmail.renvoyer(connecte().id());
    }

    private static CompteConnecte connecte() {
        CompteConnecte connecte = SessionsAuthentification.compteConnecte();
        if (connecte == null) {
            throw new AuthenticationCredentialsNotFoundException("Non connecté");
        }
        return connecte;
    }
}
