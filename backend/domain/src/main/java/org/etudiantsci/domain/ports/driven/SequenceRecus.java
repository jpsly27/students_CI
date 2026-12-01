package org.etudiantsci.domain.ports.driven;

/**
 * Numéros d'ordre des reçus : croissants, jamais réutilisés.
 */
public interface SequenceRecus {

    long suivant();
}
