package org.etudiantsci.domain.models.securite;

import java.util.EnumSet;
import java.util.Set;

import static org.etudiantsci.domain.models.securite.Permission.*;

/**
 * Rôle d'un compte au bureau de l'association, avec ses permissions. Bureau annoncé par le président (03/12/2026) :
 * président, vice-président, trésorière, trésorière adjointe ; secrétariat et membre restent disponibles.
 */
public enum RoleBureau {

    PRESIDENT("Président(e)", EnumSet.allOf(Permission.class)),
    /** Remplace le président en tout, sauf la composition du bureau, qui reste au président. */
    VICE_PRESIDENT("Vice-président(e)", EnumSet.complementOf(EnumSet.of(GERER_BUREAU))),
    TRESORIER("Trésorier(ère)", EnumSet.of(CONSULTER_ETUDIANTS, CONSULTER_COTISATIONS, GERER_COTISATIONS, VALIDER_PAIEMENTS)),
    /** Mêmes droits que le trésorier : deux personnes peuvent traiter la file des paiements. */
    TRESORIER_ADJOINT("Trésorier(ère) adjoint(e)", EnumSet.of(CONSULTER_ETUDIANTS, CONSULTER_COTISATIONS,
            GERER_COTISATIONS, VALIDER_PAIEMENTS)),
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
