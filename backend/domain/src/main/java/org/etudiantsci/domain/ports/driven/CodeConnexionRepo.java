package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.securite.CodeConnexion;

import java.time.Instant;
import java.util.Optional;

public interface CodeConnexionRepo {

    void enregistrer(CodeConnexion code);

    /** Dernier code envoyé à ce compte et pas encore utilisé (valide ou non : l'appelant vérifie). */
    Optional<CodeConnexion> dernierNonUtilise(String compteId);

    /** Marque comme utilisés les codes encore ouverts de ce compte (un nouveau code remplace les précédents). */
    void invaliderPour(String compteId, Instant maintenant);

    long envoyesDepuis(String compteId, Instant depuis);
}
