package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.membres.Etablissement;

import java.util.List;
import java.util.Optional;

public interface EtablissementRepo {

    /** Établissements proposés à l'inscription, dans l'ordre d'affichage. */
    List<Etablissement> actifs();

    Optional<Etablissement> trouverParId(String id);
}
