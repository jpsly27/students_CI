package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.securite.VerrouConnexion;

import java.time.Instant;
import java.util.Optional;

/**
 * Échecs de connexion par identifiant et origine (voir {@link VerrouConnexion}).
 */
public interface VerrousConnexionRepo {

    Optional<VerrouConnexion> trouver(String cle);

    void enregistrer(VerrouConnexion verrou);

    void supprimer(String cle);

    /** Libère toutes les origines de cet identifiant (nouveau mot de passe, déverrouillage par l'administration). */
    void supprimerPourIdentifiant(String empreinteIdentifiant);

    /** Oublie les échecs anciens (rien de modifié depuis cette date). */
    void purger(Instant avant);
}
