package org.etudiantsci.domain.services;

import org.etudiantsci.domain.models.membres.Etablissement;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;

/**
 * Assemble une fiche d'étudiant avec le libellé de son établissement (du référentiel, ou saisi en clair).
 */
final class Fiches {

    private Fiches() {
    }

    static FicheEtudiant de(Etudiant etudiant, Compte compte, EtablissementRepo etablissements) {
        String libelle = etudiant.getEtablissementId() == null
                ? etudiant.getEtablissementAutre()
                : etablissements.trouverParId(etudiant.getEtablissementId()).map(Etablissement::libelle)
                .orElse(etudiant.getEtablissementId());
        return new FicheEtudiant(etudiant, compte, libelle);
    }
}
