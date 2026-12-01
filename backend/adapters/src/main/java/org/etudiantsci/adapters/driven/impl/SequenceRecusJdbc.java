package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.ports.driven.SequenceRecus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Séquence PostgreSQL recu_seq (V2__cotisations.sql).
 */
@Component
@RequiredArgsConstructor
public class SequenceRecusJdbc implements SequenceRecus {

    private final JdbcTemplate jdbc;

    @Override
    public long suivant() {
        Long numero = jdbc.queryForObject("select nextval('recu_seq')", Long.class);
        if (numero == null) {
            throw new IllegalStateException("Séquence des reçus indisponible");
        }
        return numero;
    }
}
