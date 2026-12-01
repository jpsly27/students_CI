package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.Cumul;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PaiementRepo {

    /** Refusé (409) si un autre paiement l'a modifié entre-temps (version). */
    Paiement enregistrer(Paiement paiement);

    Optional<Paiement> trouverParId(String id);

    Optional<Suivi.PaiementDetaille> detail(String id);

    /** reference déjà normalisée ; les paiements rejetés ne comptent pas. */
    boolean referenceDeclaree(TypeMoyen moyen, String reference);

    Cumul cumul(String cotisationId, String etudiantId);

    /** Du plus récent au plus ancien. */
    List<Suivi.PaiementDetaille> paiementsDe(String cotisationId, String etudiantId);

    /** Au moins un paiement non rejeté : la cotisation est engagée. */
    boolean existePour(String cotisationId);

    /** Cotisations sur lesquelles ce membre a au moins un paiement (tous statuts). */
    Set<String> cotisationsPayeesPar(String etudiantId);

    /** Déclarés : plus anciens d'abord (file du trésorier) ; sinon plus récents d'abord. */
    Page<Suivi.PaiementDetaille> rechercher(Suivi.FiltrePaiements filtre, Pagination pagination);
}
