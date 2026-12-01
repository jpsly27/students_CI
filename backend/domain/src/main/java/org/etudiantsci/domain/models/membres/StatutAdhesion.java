package org.etudiantsci.domain.models.membres;

/**
 * État de l'adhésion d'un étudiant. Le matricule est attribué au passage à ACTIF, une fois pour toutes.
 */
public enum StatutAdhesion {

    /** Inscrit : adresse e-mail à confirmer, puis validation par le bureau si l'association l'exige. */
    EN_ATTENTE("En attente"),
    ACTIF("Membre"),
    REFUSE("Refusée");

    private final String libelle;

    StatutAdhesion(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
