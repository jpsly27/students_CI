package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.models.commun.Identifiants;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.EnumMap;
import java.util.Map;

/**
 * Tire un identifiant court (Identifiants.candidat) et vérifie qu'il est libre dans la table du type ; sinon, en tire
 * un autre. Tout nouveau type ajoute ici sa table.
 */
@Component
@RequiredArgsConstructor
public class GenerateurIdentifiantsJdbc implements GenerateurIdentifiants {

    private static final int ESSAIS_MAX = 25;
    private static final Map<TypeIdentifiant, String> TABLES = new EnumMap<>(Map.of(
            TypeIdentifiant.COMPTE, "compte",
            TypeIdentifiant.ETABLISSEMENT, "etablissement",
            TypeIdentifiant.JETON_REINITIALISATION, "jeton_reinitialisation",
            TypeIdentifiant.CODE_CONNEXION, "code_connexion",
            TypeIdentifiant.JOURNAL_AUDIT, "journal_audit",
            TypeIdentifiant.COTISATION, "cotisation",
            TypeIdentifiant.PAIEMENT, "paiement"));

    private final JdbcTemplate jdbc;
    private final SecureRandom aleatoire = new SecureRandom();

    @Override
    public String nouveau(TypeIdentifiant type, String nom) {
        String table = TABLES.get(type);
        for (int essai = 0; essai < ESSAIS_MAX; essai++) {
            String candidat = Identifiants.candidat(type, nom, aleatoire);
            Boolean pris = jdbc.queryForObject("select exists(select 1 from " + table + " where id = ?)", Boolean.class, candidat);
            if (!Boolean.TRUE.equals(pris)) {
                return candidat;
            }
        }
        throw new IllegalStateException("Aucun identifiant libre trouvé pour " + type + " (" + nom + ")");
    }
}
