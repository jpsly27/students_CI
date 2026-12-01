package org.etudiantsci.domain.models.securite;

import java.util.EnumSet;
import java.util.Set;

import static org.etudiantsci.domain.models.securite.Permission.*;

/**
 * Rôle d'un compte au bureau de l'association, avec ses permissions. Proposition du cahier des charges, à ajuster
 * selon l'organigramme du bureau (question 6).
 */
public enum RoleBureau {

    PRESIDENT("Président", EnumSet.allOf(Permission.class)),
    TRESORIER("Trésorier", EnumSet.of(CONSULTER_ETUDIANTS, CONSULTER_COTISATIONS, GERER_COTISATIONS, VALIDER_PAIEMENTS)),
    SECRETARIAT("Secrétariat / communication", EnumSet.of(CONSULTER_ETUDIANTS, VALIDER_INSCRIPTIONS, MODIFIER_ETUDIANTS,
            CONSULTER_COTISATIONS)),
    MEMBRE("Membre du bureau", EnumSet.of(CONSULTER_ETUDIANTS, CONSULTER_COTISATIONS));

    private final String libelle;
    private final Set<Permission> permissions;

    RoleBureau(String libelle, Set<Permission> permissions) {
        this.libelle = libelle;
        this.permissions = Set.copyOf(permissions);
    }

    public String getLibelle() {
        return libelle;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public boolean autorise(Permission permission) {
        return permissions.contains(permission);
    }
}
