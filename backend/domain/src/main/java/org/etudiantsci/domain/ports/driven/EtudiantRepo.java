package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.EtudiantResume;
import org.etudiantsci.domain.models.membres.FiltreEtudiants;
import org.etudiantsci.domain.models.membres.SyntheseAdhesions;

import java.time.Instant;
import java.util.Optional;

public interface EtudiantRepo {

    Optional<Etudiant> trouverParCompte(String compteId);

    /** matricule déjà normalisé. */
    Optional<Etudiant> trouverParMatricule(String matricule);

    Etudiant enregistrer(Etudiant etudiant);

    Page<EtudiantResume> rechercher(FiltreEtudiants filtre, Pagination pagination);

    /** debutDuMois : début du mois en cours (nouveaux membres). */
    SyntheseAdhesions synthese(Instant debutDuMois);
}
