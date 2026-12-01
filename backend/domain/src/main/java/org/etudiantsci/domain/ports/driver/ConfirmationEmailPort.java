package org.etudiantsci.domain.ports.driver;

/**
 * Confirmation de l'adresse e-mail (lien reçu à l'inscription). Sans adresse confirmée, pas d'adhésion validée ni de
 * rôle au bureau (le code de connexion du bureau part par e-mail).
 */
public interface ConfirmationEmailPort {

    /** code : celui du lien /confirmer-email/{code}. Sans effet si l'adresse est déjà confirmée. */
    void confirmer(String code);

    /** Renvoie le lien ; sans effet si l'adresse est déjà confirmée. */
    void renvoyer(String compteId);

    /** Code à placer dans le lien envoyé à ce compte. */
    static String code(String compteId, String signature) {
        return compteId + "." + signature;
    }
}
