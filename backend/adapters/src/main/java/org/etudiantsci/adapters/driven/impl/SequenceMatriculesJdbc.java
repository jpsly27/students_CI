package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.ports.driven.SequenceMatricules;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Séquence PostgreSQL matricule_seq (V1__socle.sql) : nextval ne revient jamais en arrière, même si la transaction
 * est annulée.
 */
@Component
@RequiredArgsConstructor
public class SequenceMatriculesJdbc implements SequenceMatricules {

    private final JdbcTemplate jdbc;

    @Override
    public long suivant() {
        Long numero = jdbc.queryForObject("select nextval('matricule_seq')", Long.class);
        if (numero == null) {
            throw new IllegalStateException("Séquence des matricules indisponible");
        }
        return numero;
    }
}
