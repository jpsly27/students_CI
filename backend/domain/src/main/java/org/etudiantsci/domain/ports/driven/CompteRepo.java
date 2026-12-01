package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.MembreBureau;
import org.etudiantsci.domain.models.securite.RoleBureau;

import java.util.List;
import java.util.Optional;

public interface CompteRepo {

    Optional<Compte> trouverParId(String id);

    /** email déjà normalisé (minuscules, sans espaces). */
    Optional<Compte> trouverParEmail(String email);

    boolean emailExiste(String email);

    Compte enregistrer(Compte compte);

    /** Comptes qui ont un rôle au bureau, président d'abord. */
    List<MembreBureau> membresDuBureau();

    long compterActifsAvecRole(RoleBureau role);
}
