package org.etudiantsci.domain.ports.driven;

/**
 * Numéros d'ordre des matricules : croissants, jamais réutilisés, même si la transaction qui en a tiré un échoue
 * (un numéro peut donc manquer, jamais servir deux fois).
 */
public interface SequenceMatricules {

    long suivant();
}
