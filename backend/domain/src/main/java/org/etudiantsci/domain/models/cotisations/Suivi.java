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
     * @param attendu          montant × membres ciblés
     * @param encaisse         somme des paiements validés
     * @param resteAPercevoir  attendu − encaissé (jamais négatif)
     * @param paiementsEnAttente nombre de paiements déclarés non traités, pour montantEnAttente FCFA
     */
    public record Totaux(long cibles, long attendu, long encaisse, long resteAPercevoir, long soldes, long partiels,
                         long enAttente, long nonPayes, long paiementsEnAttente, long montantEnAttente) {

        /** Membres soldés / membres ciblés, en pourcentage entier. */
        public int tauxPaiement() {
            return cibles == 0 ? 0 : (int) (soldes * 100 / cibles);
        }
    }

    /** Ligne de la liste des membres d'une cotisation. */
    public record SituationMembre(String compteId, String matricule, String nom, String prenoms, String etablissement,
                                  long verse, long enAttente, long reste, StatutSituation statut,
                                  Instant dernierVersement) {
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

    /** Une cotisation vue par un membre : sa situation et ses paiements, du plus récent au plus ancien. */
    public record MaCotisation(Cotisation cotisation, Cumul cumul, long reste, long disponible,
                               StatutSituation statut, List<Paiement> paiements) {
    }
}
