package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.cotisations.SaisieDeclaration;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;

import java.util.List;

/**
 * Cotisations vues par l'étudiant connecté : celles qui le visent (s'il est membre) et celles qu'il a déjà payées.
 */
public interface MesCotisationsPort {

    /** Vide tant que l'adhésion n'est pas validée (pas de matricule, pas de cotisation). */
    List<Suivi.MaCotisation> lister(ContexteEtudiant etudiant);

    Suivi.MaCotisation consulter(ContexteEtudiant etudiant, String cotisationId);

    /**
     * Déclare un paiement fait par mobile money. 422 COTISATION_CLOTUREE, RIEN_A_PAYER ; 400 montant ou moyen
     * invalide ; 409 REFERENCE_DEJA_DECLAREE.
     */
    Suivi.MaCotisation declarer(ContexteEtudiant etudiant, String cotisationId, SaisieDeclaration saisie);
}
