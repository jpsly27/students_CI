package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.membres.Etablissement;
import org.etudiantsci.domain.models.membres.ParametresAdhesion;

import java.util.List;

/**
 * Données publiques des formulaires : établissements et réglages de l'association.
 */
public interface ReferentielsPort {

    List<Etablissement> etablissements();

    ParametresAdhesion parametres();
}
