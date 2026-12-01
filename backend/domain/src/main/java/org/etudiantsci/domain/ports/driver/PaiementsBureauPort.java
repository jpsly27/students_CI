package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.securite.ContexteBureau;

/**
 * File des paiements déclarés et leur traitement par le trésorier (VALIDER_PAIEMENTS), après comparaison avec le
 * relevé du compte marchand de l'association.
 */
public interface PaiementsBureauPort {

    Page<Suivi.PaiementDetaille> rechercher(ContexteBureau bureau, Suivi.FiltrePaiements filtre, Pagination pagination);

    /** Attribue le numéro de reçu et prévient l'étudiant. 422 PAIEMENT_DEJA_TRAITE, DEPASSEMENT, PROPRE_PAIEMENT. */
    Suivi.PaiementDetaille valider(ContexteBureau bureau, String paiementId);

    /** motif obligatoire, envoyé à l'étudiant. */
    Suivi.PaiementDetaille rejeter(ContexteBureau bureau, String paiementId, String motif);
}
