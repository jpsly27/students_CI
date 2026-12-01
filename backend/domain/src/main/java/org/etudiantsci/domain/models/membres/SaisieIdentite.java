package org.etudiantsci.domain.models.membres;

import org.etudiantsci.domain.models.commun.Erreurs;

import java.time.LocalDate;

/**
 * Identité de l'étudiant : saisie à l'inscription, corrigée ensuite par le bureau seulement.
 */
public record SaisieIdentite(String nom, String prenoms, Sexe sexe, LocalDate dateNaissance) {

    static final int AGE_MIN = 14;
    static final int AGE_MAX = 70;

    public void verifier(Erreurs erreurs, LocalDate aujourdhui) {
        erreurs.obligatoire(nom, "nom", 80)
                .obligatoire(prenoms, "prenoms", 120)
                .obligatoire(sexe, "sexe")
                .obligatoire(dateNaissance, "dateNaissance");
        if (dateNaissance != null) {
            erreurs.si(dateNaissance.isAfter(aujourdhui.minusYears(AGE_MIN))
                            || dateNaissance.isBefore(aujourdhui.minusYears(AGE_MAX)), "dateNaissance",
                    "Vérifiez la date de naissance.");
        }
    }
}
