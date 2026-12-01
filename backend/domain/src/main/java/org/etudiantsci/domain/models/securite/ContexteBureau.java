package org.etudiantsci.domain.models.securite;

import org.etudiantsci.domain.exceptions.AccesRefuseException;

import java.util.Set;

/**
 * Membre du bureau connecté (code reçu par e-mail compris), relu en base à chaque requête : un rôle retiré ou
 * changé prend effet à la requête suivante.
 */
public record ContexteBureau(String compteId, String nom, String email, RoleBureau role) {

    public Acteur acteur() {
        return new Acteur(compteId, nom + " · " + role.getLibelle().toLowerCase(java.util.Locale.ROOT));
    }

    public Set<Permission> permissions() {
        return role.getPermissions();
    }

    public void exiger(Permission permission) {
        if (!role.autorise(permission)) {
            throw new AccesRefuseException("Votre rôle au bureau (" + role.getLibelle() + ") ne permet pas cette action.");
        }
    }
}
