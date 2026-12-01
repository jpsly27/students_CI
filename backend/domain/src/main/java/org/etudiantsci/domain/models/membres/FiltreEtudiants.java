package org.etudiantsci.domain.models.membres;

/**
 * Filtres de la liste des étudiants. recherche : nom, prénoms, e-mail, matricule ou téléphone.
 * aValider : adhésions en attente dont l'adresse e-mail est confirmée (ce que le bureau peut traiter).
 */
public record FiltreEtudiants(String recherche, StatutAdhesion statut, String etablissementId, boolean aValider) {
}
