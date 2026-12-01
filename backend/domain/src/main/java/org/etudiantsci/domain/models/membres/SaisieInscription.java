package org.etudiantsci.domain.models.membres;

/**
 * Formulaire d'inscription d'un étudiant : compte, identité, profil et consentement à la politique de
 * confidentialité (obligatoire).
 */
public record SaisieInscription(String email, String motDePasse, SaisieIdentite identite, SaisieProfil profil,
                                boolean consentement) {
}
