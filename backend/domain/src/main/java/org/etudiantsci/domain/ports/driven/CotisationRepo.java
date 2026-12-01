package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;

import java.util.List;
import java.util.Optional;

public interface CotisationRepo {

    Cotisation enregistrer(Cotisation cotisation);

    Optional<Cotisation> trouverParId(String id);

    /** statut null : toutes. Plus récentes d'abord. */
    List<Cotisation> lister(StatutCotisation statut);
}
