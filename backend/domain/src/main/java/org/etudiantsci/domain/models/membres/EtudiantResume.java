package org.etudiantsci.domain.models.membres;

import java.time.Instant;

/**
 * Ligne de la liste des étudiants du portail du bureau.
 */
public record EtudiantResume(String compteId, String matricule, String nom, String prenoms, String email,
                             String telephone, String etablissement, String ville, NiveauEtudes niveau,
                             StatutAdhesion statut, boolean emailConfirme, boolean compteActif, Instant creeLe) {
}
