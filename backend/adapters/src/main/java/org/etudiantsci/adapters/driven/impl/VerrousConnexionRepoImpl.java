package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.models.securite.VerrouConnexion;
import org.etudiantsci.domain.ports.driven.VerrousConnexionRepo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class VerrousConnexionRepoImpl implements VerrousConnexionRepo {

    private final JdbcTemplate jdbc;

    @Override
    public Optional<VerrouConnexion> trouver(String cle) {
        return jdbc.query("select cle, empreinte_identifiant, echecs, verrouille_jusqua, maj_le from verrou_connexion where cle = ?",
                (ligne, n) -> new VerrouConnexion(ligne.getString(1), ligne.getString(2), ligne.getInt(3),
                        instant(ligne.getTimestamp(4)), instant(ligne.getTimestamp(5))), cle).stream().findFirst();
    }

    @Override
    public void enregistrer(VerrouConnexion v) {
        jdbc.update("""
                insert into verrou_connexion (cle, empreinte_identifiant, echecs, verrouille_jusqua, maj_le) values (?, ?, ?, ?, ?)
                on conflict (cle) do update set echecs = excluded.echecs, verrouille_jusqua = excluded.verrouille_jusqua,
                                                maj_le = excluded.maj_le
                """, v.cle(), v.empreinteIdentifiant(), v.echecs(), horodatage(v.verrouilleJusqua()), horodatage(v.majLe()));
    }

    @Override
    public void supprimer(String cle) {
        jdbc.update("delete from verrou_connexion where cle = ?", cle);
    }

    @Override
    public void supprimerPourIdentifiant(String empreinteIdentifiant) {
        jdbc.update("delete from verrou_connexion where empreinte_identifiant = ?", empreinteIdentifiant);
    }

    @Override
    public void purger(Instant avant) {
        jdbc.update("delete from verrou_connexion where maj_le < ?", horodatage(avant));
    }

    private static Instant instant(Timestamp t) {
        return t == null ? null : t.toInstant();
    }

    private static Timestamp horodatage(Instant i) {
        return i == null ? null : Timestamp.from(i);
    }
}
