package org.etudiantsci.domain.models.audit;

/**
 * Actions sensibles inscrites au journal d'audit (cahier des charges : « qui, quand, quoi »).
 */
public enum ActionAudit {

    CONNEXION("Connexion"),
    CONNEXION_ECHOUEE("Connexion échouée"),
    COMPTE_VERROUILLE("Connexion bloquée"),
    CODE_CONNEXION_ECHOUE("Code de connexion erroné"),
    REINITIALISATION_DEMANDEE("Réinitialisation demandée"),
    MOT_DE_PASSE_REINITIALISE("Mot de passe réinitialisé"),
    MOT_DE_PASSE_MODIFIE("Mot de passe modifié"),
    EMAIL_CONFIRME("Adresse e-mail confirmée"),
    INSCRIPTION("Inscription d'un étudiant"),
    ADHESION_VALIDEE("Adhésion validée, matricule attribué"),
    ADHESION_REFUSEE("Adhésion refusée"),
    PROFIL_MODIFIE("Profil modifié"),
    IDENTITE_CORRIGEE("Identité corrigée par le bureau"),
    COMPTE_DESACTIVE("Compte désactivé"),
    COMPTE_REACTIVE("Compte réactivé"),
    ROLE_BUREAU_ATTRIBUE("Rôle au bureau attribué"),
    ROLE_BUREAU_RETIRE("Rôle au bureau retiré"),
    ADMINISTRATEUR_CREE("Compte d'administration créé");

    private final String libelle;

    ActionAudit(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
