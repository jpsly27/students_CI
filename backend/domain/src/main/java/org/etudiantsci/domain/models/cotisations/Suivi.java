package org.etudiantsci.domain.models.cotisations;

import java.time.Instant;
import java.util.List;

/**
 * Vues de lecture du suivi des cotisations (calculées par la base, jamais stockées).
 */
public final class Suivi {

    private Suivi() {
    }

    /**
     * Totaux d'une cotisation sur ses membres ciblés.
     *
     * @param attendu            montant × membres ciblés
     * @param encaisse           somme des paiements validés
     * @param resteAPercevoir    somme des restes à payer des membres ciblés
     * @param paiementsEnAttente nombre de paiements déclarés non traités, pour montantEnAttente FCFA
     * @param aJour              cotisation mensuelle : membres qui ont payé tous les mois commencés
     * @param enRetard           cotisation mensuelle : membres en retard d'au moins un mois
     * @param attenduADate       ce que les membres ciblés devaient avoir payé à ce jour (= attendu hors mensuelle)
     * @param retardADate        somme des retards à ce jour
     */
    public record Totaux(long cibles, long attendu, long encaisse, long resteAPercevoir, long soldes, long partiels,
                         long enAttente, long nonPayes, long paiementsEnAttente, long montantEnAttente, long aJour,
                         long enRetard, long attenduADate, long retardADate) {

        /** Membres soldés / membres ciblés, en pourcentage entier. */
        public int tauxPaiement() {
            return cibles == 0 ? 0 : (int) (soldes * 100 / cibles);
        }
    }

    /** Ligne de la liste des membres d'une cotisation. retard : dû à ce jour non encore validé. */
    public record SituationMembre(String compteId, String matricule, String nom, String prenoms, String etablissement,
                                  long verse, long enAttente, long reste, StatutSituation statut,
                                  Instant dernierVersement, long retard) {
    }

    public record FiltreSituations(String recherche, StatutSituation statut) {
    }

    /** Cotisation avec le libellé de sa cible et ses totaux. */
    public record FicheCotisation(Cotisation cotisation, String cible, Totaux totaux) {
    }

    /** Paiement avec ce qu'il faut pour le traiter sans ouvrir d'autre écran. */
    public record PaiementDetaille(Paiement paiement, String cotisationLibelle, long cotisationMontant,
                                   String etudiantNom, String matricule, String traiteParNom) {
    }

    public record FiltrePaiements(StatutPaiement statut, String cotisationId, String recherche) {
    }

    /**
     * Une cotisation vue par un membre : sa situation et ses paiements, du plus récent au plus ancien.
     *
     * @param duADate ce qu'il devait avoir payé à ce jour (mois commencés pour une mensuelle, sinon tout)
     * @param retard  dû à ce jour non encore validé
     */
    public record MaCotisation(Cotisation cotisation, Cumul cumul, long reste, long disponible,
                               StatutSituation statut, List<Paiement> paiements, long duADate, long retard) {
    }
}
