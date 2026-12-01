package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.membres.EtudiantResume;
import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.membres.FiltreEtudiants;
import org.etudiantsci.domain.models.membres.SaisieIdentite;
import org.etudiantsci.domain.models.membres.SyntheseAdhesions;
import org.etudiantsci.domain.models.securite.ContexteBureau;

/**
 * Gestion des étudiants par le bureau.
 */
public interface AdministrationEtudiantsPort {

    Page<EtudiantResume> rechercher(ContexteBureau bureau, FiltreEtudiants filtre, Pagination pagination);

    FicheEtudiant fiche(ContexteBureau bureau, String compteId);

    SyntheseAdhesions synthese(ContexteBureau bureau);

    /** Attribue le matricule (s'il n'en a pas encore) ; l'adresse e-mail doit être confirmée. */
    FicheEtudiant valider(ContexteBureau bureau, String compteId);

    FicheEtudiant refuser(ContexteBureau bureau, String compteId, String motif);

    FicheEtudiant corrigerIdentite(ContexteBureau bureau, String compteId, SaisieIdentite identite);

    /** Ferme aussi toutes ses sessions. Un membre du bureau doit d'abord perdre son rôle. */
    FicheEtudiant desactiver(ContexteBureau bureau, String compteId);

    FicheEtudiant reactiver(ContexteBureau bureau, String compteId);
}
