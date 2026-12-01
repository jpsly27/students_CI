package org.etudiantsci.domain.models.membres;

import java.util.List;

/**
 * Chiffres d'accueil du portail du bureau.
 *
 * @param aValider      adhésions en attente dont l'adresse e-mail est confirmée
 * @param aConfirmer    inscriptions dont l'adresse e-mail n'est pas encore confirmée
 * @param parEtablissement membres actifs par établissement, le plus représenté d'abord
 */
public record SyntheseAdhesions(long membres, long aValider, long aConfirmer, long refuses, long nouveauxDuMois,
                                List<Repartition> parEtablissement, List<Repartition> parVille) {

    public record Repartition(String libelle, long nombre) {
    }
}
