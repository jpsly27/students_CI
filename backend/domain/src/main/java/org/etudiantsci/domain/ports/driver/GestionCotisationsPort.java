package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.SaisieCotisation;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.securite.ContexteBureau;

import java.util.List;

/**
 * Cotisations côté bureau : lecture (CONSULTER_COTISATIONS), création et changements (GERER_COTISATIONS).
 */
public interface GestionCotisationsPort {

    /** statut null : toutes, plus récentes d'abord, avec leurs totaux. */
    List<Suivi.FicheCotisation> lister(ContexteBureau bureau, StatutCotisation statut);

    Suivi.FicheCotisation fiche(ContexteBureau bureau, String cotisationId);

    Suivi.FicheCotisation creer(ContexteBureau bureau, SaisieCotisation saisie);

    /** 422 COTISATION_ENGAGEE si montant, cible, type ou versements multiples changent après un paiement. */
    Suivi.FicheCotisation modifier(ContexteBureau bureau, String cotisationId, SaisieCotisation saisie);

    Suivi.FicheCotisation cloturer(ContexteBureau bureau, String cotisationId);

    Suivi.FicheCotisation rouvrir(ContexteBureau bureau, String cotisationId);

    /** Membres ciblés : versé, en attente, reste à payer, statut, dernier versement. */
    Page<Suivi.SituationMembre> situations(ContexteBureau bureau, String cotisationId, Suivi.FiltreSituations filtre,
                                           Pagination pagination);

    /** Paiements d'un membre sur cette cotisation, du plus récent au plus ancien. */
    List<Suivi.PaiementDetaille> historique(ContexteBureau bureau, String cotisationId, String compteId);
}
