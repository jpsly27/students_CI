package org.etudiantsci.adapters.securite;

import java.io.Serializable;
import java.security.Principal;

/**
 * Ce qui est conservé dans la session : l'identifiant du compte seulement. Rôle, fiche et état du compte sont relus
 * en base à chaque requête (AccesPort). Le nom (adresse e-mail) sert à retrouver toutes les sessions du compte.
 */
public record CompteConnecte(String id, String email) implements Principal, Serializable {

    @Override
    public String getName() {
        return email;
    }
}
