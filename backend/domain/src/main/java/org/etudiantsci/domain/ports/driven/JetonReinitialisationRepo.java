package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.securite.JetonReinitialisation;

import java.time.Instant;
import java.util.Optional;

public interface JetonReinitialisationRepo {

    void enregistrer(JetonReinitialisation jeton);

    Optional<JetonReinitialisation> trouverParHache(String jetonHache);

    /** Marque comme utilisés les liens encore valides de ce compte (après le choix d'un nouveau mot de passe). */
    void invaliderPour(String compteId, Instant maintenant);

    /** Liens envoyés à ce compte depuis cette date (validite : durée de vie d'un lien). */
    long envoyesDepuis(String compteId, Instant depuis, java.time.Duration validite);
}
