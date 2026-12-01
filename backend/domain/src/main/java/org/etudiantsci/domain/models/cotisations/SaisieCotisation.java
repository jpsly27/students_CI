package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.models.commun.Erreurs;

import java.time.LocalDate;
import java.util.List;

/**
 * Formulaire de création ou de modification d'une cotisation.
 *
 * @param montant          en FCFA, entier
 * @param etablissementId  null : tous les membres ; sinon les membres de cet établissement seulement
 */
public record SaisieCotisation(String libelle, String description, Long montant, LocalDate echeance,
                               TypeCotisation type, Boolean versementsMultiples, String etablissementId,
                               List<MoyenPaiement> moyens) {

    public static final long MONTANT_MAX = 10_000_000;

    public List<MoyenPaiement> moyensOuVide() {
        return moyens == null ? List.of() : moyens;
    }

    /** etablissementConnu : etablissementId vide, ou désigne un établissement actif. */
    public void verifier(Erreurs erreurs, LocalDate aujourdhui, boolean etablissementConnu) {
        erreurs.obligatoire(libelle, "libelle", 120)
                .longueurMax(description, "description", 2000)
                .obligatoire(montant, "montant")
                .obligatoire(echeance, "echeance")
                .obligatoire(type, "type")
                .si(montant != null && (montant <= 0 || montant > MONTANT_MAX), "montant",
                        "Montant en FCFA attendu, entre 1 et 10 000 000.")
                .si(echeance != null && echeance.isBefore(aujourdhui), "echeance", "L'échéance est déjà passée.")
                .si(!etablissementConnu, "etablissementId", "Choisissez un établissement de la liste.")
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
