package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.securite.Compte;

/**
 * Sessions ouvertes (cookie de session du portail).
 */
public interface SessionsComptes {

    /** Ferme toutes les sessions de ce compte, sur tous les appareils. */
    void fermerToutes(Compte compte);
}
