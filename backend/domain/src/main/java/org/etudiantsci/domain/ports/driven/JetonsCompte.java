package org.etudiantsci.domain.ports.driven;

/**
 * Signature du lien de confirmation d'adresse e-mail : recalculable par le serveur seul, jamais stockée, liée à
 * l'adresse (elle ne vaut plus si l'adresse change).
 */
public interface JetonsCompte {

    String jetonConfirmationEmail(String compteId, String email);
}
