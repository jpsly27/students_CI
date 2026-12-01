package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.membres.ParametresAdhesion;

/**
 * Réglages de l'association lus dans la configuration (sigle, validation par le bureau).
 */
public interface ParametresAssociation {

    ParametresAdhesion parametres();
}
