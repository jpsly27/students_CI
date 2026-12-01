package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.Suivi;

/**
 * Suivi calculé par la base : membres ciblés (membres actifs, de l'établissement visé s'il y en a un) croisés avec
 * leurs paiements.
 */
public interface SuiviCotisationsRepo {

    Suivi.Totaux totaux(Cotisation cotisation);

    /** Membres ciblés, par nom. */
    Page<Suivi.SituationMembre> situations(Cotisation cotisation, Suivi.FiltreSituations filtre, Pagination pagination);
}
