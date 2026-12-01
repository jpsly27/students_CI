package org.etudiantsci.adapters.driver.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.request.RequetesAuth;
import org.etudiantsci.adapters.responses.Reponses;
import org.etudiantsci.adapters.securite.CompteConnecte;
import org.etudiantsci.adapters.securite.SessionsAuthentification;
import org.etudiantsci.adapters.utils.AdresseIp;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ProfilConnecte;
import org.etudiantsci.domain.models.securite.ResultatConnexion;
import org.etudiantsci.domain.ports.driver.AccesPort;
import org.etudiantsci.domain.ports.driver.AuthentificationPort;
import org.etudiantsci.domain.ports.driver.ConfirmationEmailPort;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.util.Map;

/**
 * Connexion des étudiants et du bureau, mots de passe, confirmation de l'adresse e-mail.
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "1. Connexion", description = "Connexion par e-mail ou matricule, code du bureau, mot de passe oublié.")
public class AuthController {

    private final AuthentificationPort authentification;
    private final ConfirmationEmailPort confirmationEmail;
    private final AccesPort acces;
    private final SessionsAuthentification sessions;
    private final Clock horloge;

    @GetMapping("/csrf")
    @Operation(summary = "Obtenir le jeton CSRF",
            description = "Dépose le cookie `XSRF-TOKEN`, à renvoyer dans l'en-tête `X-XSRF-TOKEN` de toute écriture.")
    public Map<String, String> csrf(CsrfToken jeton) {
        return Map.of("enTete", jeton.getHeaderName());
    }

    @PostMapping("/login")
    @Operation(summary = "Se connecter",
            description = "`identifiant` : adresse e-mail ou matricule. Étudiant : session ouverte, `etape` = `CONNECTE`. "
                    + "Membre du bureau : un code à 6 chiffres part par e-mail, `etape` = `CODE_REQUIS` ; la session "
                    + "s'ouvre avec `POST /auth/login/code`.\n\nErreurs : 401 `IDENTIFIANTS_INVALIDES` (même réponse si "
                    + "le compte n'existe pas) ; 423 `COMPTE_VERROUILLE` après 5 échecs depuis cet appareil ; 403 "
                    + "`COMPTE_DESACTIVE` ; 422 `TROP_DE_CODES` ; 429 `TROP_DE_DEMANDES`.")
    public Reponses.Connexion connecter(@Valid @RequestBody RequetesAuth.Connexion connexion,
                                        HttpServletRequest requete, HttpServletResponse reponse) {
        ResultatConnexion resultat = authentification.connecter(connexion.identifiant(), connexion.motDePasse(),
                AdresseIp.client(requete));
        if (resultat instanceof ResultatConnexion.CodeRequis requis) {
            sessions.attendreCode(requete, reponse, requis.compteId(), horloge.instant());
            return Reponses.Connexion.codeRequis(requis.emailMasque());
        }
        Compte compte = ((ResultatConnexion.Connecte) resultat).compte();
        return Reponses.Connexion.connecte(ouvrir(requete, reponse, compte, false));
    }

    @PostMapping("/login/code")
    @Operation(summary = "Saisir le code du bureau",
            description = "Dans les 10 minutes qui suivent `POST /auth/login`, sur le même appareil. Ouvre la session "
                    + "avec l'accès au portail du bureau.\n\nErreurs : 401 `CODE_INVALIDE` (`details.essaisRestants`, 5 "
                    + "essais) ; 422 `CODE_EXPIRE` (reconnectez-vous).")
    public Reponses.Moi saisirCode(@Valid @RequestBody RequetesAuth.Code code, HttpServletRequest requete,
                                   HttpServletResponse reponse) {
        Compte compte = authentification.verifierCode(compteEnAttente(requete), code.code());
        return ouvrir(requete, reponse, compte, true);
    }

    @PostMapping("/login/code/renvoi")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Recevoir un nouveau code", description = "Le précédent ne vaut plus. 5 codes par heure au plus.")
    public void renvoyerCode(HttpServletRequest requete) {
        authentification.renvoyerCode(compteEnAttente(requete));
    }

    @GetMapping("/me")
    @Operation(summary = "Personne connectée",
            description = "Compte, fiche d'étudiant (null pour un compte d'administration) et rôle au bureau (null hors "
                    + "du bureau ou sans code). 401 `NON_CONNECTE`.")
    public Reponses.Moi moi() {
        CompteConnecte connecte = SessionsAuthentification.compteConnecte();
        if (connecte == null) {
            throw new AuthenticationCredentialsNotFoundException("Non connecté");
        }
        return Reponses.Moi.de(acces.profil(connecte.id(), SessionsAuthentification.aAutorite(SessionsAuthentification.BUREAU)));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Se déconnecter", description = "Ferme la session et efface le jeton CSRF.")
    public void deconnecter(HttpServletRequest requete, HttpServletResponse reponse) {
        sessions.fermer(requete, reponse);
    }

    @PostMapping("/password/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Demander un lien de réinitialisation",
            description = "`identifiant` : e-mail ou matricule. Lien `/mot-de-passe/nouveau?jeton=…` valable 30 minutes, "
                    + "usage unique, 3 par heure au plus. Répond toujours 202, que le compte existe ou non.")
    public void motDePasseOublie(@Valid @RequestBody RequetesAuth.MotDePasseOublie demande) {
        authentification.demanderReinitialisation(demande.identifiant());
    }

    @PostMapping("/password/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Choisir un nouveau mot de passe",
            description = "10 caractères au moins, dont une lettre et un chiffre. Ferme toutes les sessions du compte. "
                    + "400 `DONNEES_INVALIDES` ; 422 `LIEN_INVALIDE`.")
    public void nouveauMotDePasse(@Valid @RequestBody RequetesAuth.NouveauMotDePasse demande) {
        authentification.reinitialiserMotDePasse(demande.jeton(), demande.motDePasse());
    }

    @PostMapping("/email/verify")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Confirmer son adresse e-mail",
            description = "`{ code }` du lien `/confirmer-email/{code}`. Si l'association n'exige pas de validation par "
                    + "le bureau, le matricule est attribué à ce moment. 422 `LIEN_INVALIDE`.")
    public void confirmerEmail(@RequestBody RequetesAuth.Confirmation corps) {
        confirmationEmail.confirmer(corps.code());
    }

    private Reponses.Moi ouvrir(HttpServletRequest requete, HttpServletResponse reponse, Compte compte, boolean bureau) {
        ProfilConnecte profil = acces.profil(compte.getId(), bureau);
        sessions.ouvrir(requete, reponse, compte, profil.fiche() != null, bureau);
        return Reponses.Moi.de(profil);
    }

    private String compteEnAttente(HttpServletRequest requete) {
        String compteId = sessions.compteEnAttente(requete, horloge.instant());
        if (compteId == null) {
            throw new RegleMetierException("CODE_EXPIRE", "Reconnectez-vous pour recevoir un nouveau code.");
        }
        return compteId;
    }
}
