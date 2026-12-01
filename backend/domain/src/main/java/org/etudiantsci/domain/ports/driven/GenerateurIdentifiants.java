package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.commun.TypeIdentifiant;

/**
 * Fournit un identifiant court (voir Identifiants) qui n'existe pas encore pour ce type d'enregistrement.
 */
public interface GenerateurIdentifiants {

    /** nom : utilisé pour les types nommés (3 premières lettres), ignoré sinon. */
    String nouveau(TypeIdentifiant type, String nom);

    default String nouveau(TypeIdentifiant type) {
        return nouveau(type, null);
    }
}
