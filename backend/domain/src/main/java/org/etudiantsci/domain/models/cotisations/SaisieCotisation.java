package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.models.commun.Erreurs;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Formulaire de création ou de modification d'une cotisation.
 * <p>
 * Cotisation MENSUELLE : mensualite, premierMois et nombreMois suffisent ; le montant total (mensualité × mois),
 * l'échéance (fin du dernier mois) et les versements multiples en découlent, montant et echeance saisis sont ignorés.
 *
 * @param montant          en FCFA, entier (cotisations annuelles et ponctuelles)
 * @param etablissementId  null : tous les membres ; sinon les membres de cet établissement seulement
 */
public record SaisieCotisation(String libelle, String description, Long montant, LocalDate echeance,
                               TypeCotisation type, Boolean versementsMultiples, String etablissementId,
                               List<MoyenPaiement> moyens, Long mensualite, YearMonth premierMois,
                               Integer nombreMois) {

    public static final long MONTANT_MAX = 10_000_000;
    public static final long MENSUALITE_MAX = 1_000_000;
    public static final int MOIS_MAX = 12;

    public List<MoyenPaiement> moyensOuVide() {
        return moyens == null ? List.of() : moyens;
    }

    public boolean isMensuelle() {
        return type == TypeCotisation.MENSUELLE;
    }

    /** Montant total dû par membre. Saisie vérifiée. */
    public long montantTotal() {
        return isMensuelle() ? mensualite * nombreMois : montant;
    }

    /** Saisie vérifiée. */
    public LocalDate echeanceEffective() {
        return isMensuelle() ? dernierMois().atEndOfMonth() : echeance;
    }

    public boolean versementsMultiplesEffectifs() {
        return isMensuelle() || Boolean.TRUE.equals(versementsMultiples);
    }

    private YearMonth dernierMois() {
        return premierMois.plusMonths(nombreMois - 1L);
    }

    /** etablissementConnu : etablissementId vide, ou désigne un établissement actif. */
    public void verifier(Erreurs erreurs, LocalDate aujourdhui, boolean etablissementConnu) {
        erreurs.obligatoire(libelle, "libelle", 120)
                .longueurMax(description, "description", 2000)
                .obligatoire(type, "type");
        if (isMensuelle()) {
            erreurs.obligatoire(mensualite, "mensualite")
                    .obligatoire(premierMois, "premierMois")
                    .obligatoire(nombreMois, "nombreMois")
                    .si(mensualite != null && (mensualite <= 0 || mensualite > MENSUALITE_MAX), "mensualite",
                            "Montant mensuel en FCFA attendu, entre 1 et 1 000 000.")
                    .si(nombreMois != null && (nombreMois < 1 || nombreMois > MOIS_MAX), "nombreMois",
                            "Entre 1 et " + MOIS_MAX + " mois.");
            if (premierMois != null && nombreMois != null && nombreMois >= 1) {
                erreurs.si(dernierMois().atEndOfMonth().isBefore(aujourdhui), "premierMois",
                        "Cette période est déjà terminée.");
            }
        } else {
            erreurs.obligatoire(montant, "montant")
                    .obligatoire(echeance, "echeance")
                    .si(montant != null && (montant <= 0 || montant > MONTANT_MAX), "montant",
                            "Montant en FCFA attendu, entre 1 et 10 000 000.")
                    .si(echeance != null && echeance.isBefore(aujourdhui), "echeance", "L'échéance est déjà passée.");
        }
        erreurs.si(!etablissementConnu, "etablissementId", "Choisissez un établissement de la liste.")
                .si(moyensOuVide().isEmpty(), "moyens", "Ajoutez au moins un moyen de paiement.")
                .si(moyensOuVide().size() > MoyenPaiement.MAX_PAR_COTISATION, "moyens",
                        MoyenPaiement.MAX_PAR_COTISATION + " moyens de paiement au plus.");
        for (int i = 0; i < moyensOuVide().size(); i++) {
            MoyenPaiement moyen = moyensOuVide().get(i);
            if (moyen == null) {
                erreurs.si(true, "moyens." + i + ".type", "Ce champ est obligatoire.");
            } else {
                moyen.verifier(erreurs, "moyens." + i);
            }
        }
    }
}
