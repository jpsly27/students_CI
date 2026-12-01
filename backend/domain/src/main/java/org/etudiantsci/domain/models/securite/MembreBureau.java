package org.etudiantsci.domain.models.securite;

import java.time.Instant;

/**
 * Ligne de la liste du bureau. matricule : null pour un compte d'administration sans fiche d'adhérent.
 */
public record MembreBureau(String compteId, String nom, String email, String matricule, RoleBureau role,
                           boolean actif, Instant derniereConnexion) {
}
