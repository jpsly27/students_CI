package org.etudiantsci.domain.models.membres;

/**
 * Réglages de l'association, fixés par la configuration (en attendant les réponses du président).
 *
 * @param sigle             préfixe des matricules (question 1 du cahier des charges)
 * @param validationBureau  true : le matricule est attribué quand le bureau valide l'adhésion ; false : dès que
 *                          l'adresse e-mail est confirmée (question 2)
 */
public record ParametresAdhesion(String nomAssociation, String sigle, boolean validationBureau) {
}
