package org.etudiantsci.adapters.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.hibernate.annotations.ColumnTransformer;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Ligne du journal d'audit ; avant / apres sont du JSON (jsonb). Ajout seul : voir le déclencheur de V1__socle.sql.
 */
@Entity
@Immutable
@Table(name = "journal_audit")
@Getter
@Setter
@NoArgsConstructor
public class JournalAuditEntity {

    @Id
    private String id;
    private Instant survenuLe;
    private String acteurId;
    private String acteurLibelle;
    @Enumerated(EnumType.STRING)
    private ActionAudit action;
    private String typeCible;
    private String idCible;
    private String libelleCible;
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String avant;
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String apres;
    private String ip;
}
