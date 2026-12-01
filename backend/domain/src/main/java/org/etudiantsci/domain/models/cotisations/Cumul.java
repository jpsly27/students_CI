package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.exceptions.DonneesInvalidesException;
import org.etudiantsci.domain.exceptions.RegleMetierException;

/**
 * Ce qu'un membre a versé sur une cotisation : validé (encaissé) et déclaré (en attente de validation).
 */
public record Cumul(long valide, long declare) {

    public static final Cumul RIEN = new Cumul(0, 0);

    /** Reste à payer : ce qui n'est pas encore validé. */
    public long reste(Cotisation cotisation) {
        return Math.max(0, cotisation.getMontant() - valide);
    }

    /** Ce qu'il peut encore déclarer : ni validé, ni déjà en attente de validation. */
    public long disponible(Cotisation cotisation) {
        return Math.max(0, cotisation.getMontant() - valide - declare);
    }

    public StatutSituation statut(Cotisation cotisation) {
        if (valide >= cotisation.getMontant()) {
            return StatutSituation.SOLDE;
        }
        if (declare > 0) {
            return StatutSituation.EN_ATTENTE;
        }
        return valide > 0 ? StatutSituation.PARTIEL : StatutSituation.NON_PAYE;
    }

    /**
     * Un versement en une fois doit couvrir toute la cotisation ; en plusieurs fois, entre 1 FCFA et ce qui reste à
     * déclarer. Rien ne peut dépasser le montant de la cotisation.
     */
    public void verifierDeclaration(Cotisation cotisation, long montant) {
        long disponible = disponible(cotisation);
        if (disponible == 0) {
            throw new RegleMetierException("RIEN_A_PAYER", declare > 0
                    ? "Un paiement est déjà en attente de validation pour le reste de cette cotisation."
                    : "Cette cotisation est déjà soldée.");
        }
        if (!cotisation.isVersementsMultiples() && montant != cotisation.getMontant()) {
            throw DonneesInvalidesException.champ("montant",
                    "Cette cotisation se paie en une fois : " + montant(cotisation.getMontant()) + ".");
        }
        if (montant > disponible) {
            throw DonneesInvalidesException.champ("montant",
                    "Le montant dépasse ce qui reste à payer : " + montant(disponible) + " au plus.");
        }
    }

    /** « 10 000 FCFA » (espaces insécables fines comme séparateur de milliers). */
    public static String montant(long fcfa) {
        return String.format(java.util.Locale.FRANCE, "%,d FCFA", fcfa).replace(' ', ' ').replace(' ', ' ');
    }
}
