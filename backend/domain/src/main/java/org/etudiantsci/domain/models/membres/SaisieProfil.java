package org.etudiantsci.domain.models.membres;

import org.etudiantsci.domain.models.commun.Erreurs;

/**
 * Partie du profil que l'étudiant modifie lui-même (le nom, les prénoms, le sexe et la date de naissance sont
 * corrigés par le bureau : SaisieIdentite).
 */
public record SaisieProfil(String telephone, String etablissementId, String etablissementAutre, String filiere,
                           NiveauEtudes niveau, String ville, String contactUrgenceNom,
                           String contactUrgenceTelephone) {

    /** etablissementConnu : etablissementId désigne un établissement actif du référentiel. */
    public void verifier(Erreurs erreurs, boolean etablissementConnu) {
        erreurs.telephone(telephone, "telephone", true);
        if (Erreurs.estVide(etablissementId)) {
            erreurs.obligatoire(etablissementAutre, "etablissementAutre", 150);
        } else {
            erreurs.si(!etablissementConnu, "etablissementId", "Choisissez un établissement de la liste.");
        }
        erreurs.obligatoire(filiere, "filiere", 120)
                .obligatoire(niveau, "niveau")
                .obligatoire(ville, "ville", 80)
                .longueurMax(contactUrgenceNom, "contactUrgenceNom", 120)
                .telephone(contactUrgenceTelephone, "contactUrgenceTelephone", false)
                .si(Erreurs.estVide(contactUrgenceNom) != Erreurs.estVide(contactUrgenceTelephone),
                        Erreurs.estVide(contactUrgenceNom) ? "contactUrgenceNom" : "contactUrgenceTelephone",
                        "Indiquez le nom et le téléphone du contact, ou aucun des deux.");
    }
}
