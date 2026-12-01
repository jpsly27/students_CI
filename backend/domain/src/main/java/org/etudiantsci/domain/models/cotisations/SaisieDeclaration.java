package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.models.commun.Erreurs;

import java.util.Locale;

/**
 * Déclaration d'un paiement fait hors du portail : montant, moyen, numéro qui a payé et identifiant de la transaction
 * (reçu par SMS de l'opérateur).
 */
public record SaisieDeclaration(Long montant, TypeMoyen moyen, String numeroPayeur, String reference) {

    public void verifier(Erreurs erreurs) {
        String ref = referenceNormalisee();
        erreurs.obligatoire(montant, "montant")
                .si(montant != null && montant <= 0, "montant", "Montant en FCFA attendu.")
                .obligatoire(moyen, "moyen")
                .telephone(numeroPayeur, "numeroPayeur", true)
                .si(ref.isEmpty(), "reference", "Ce champ est obligatoire.")
                .si(!ref.isEmpty() && (ref.length() < 4 || ref.length() > 60), "reference",
                        "Identifiant de 4 à 60 caractères, tel qu'il figure dans le SMS de confirmation.");
    }

    /** « t_8f3k 2m9q » → « T_8F3K2M9Q » : sans espaces, en majuscules. */
    public String referenceNormalisee() {
        return reference == null ? "" : reference.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
    }
}
