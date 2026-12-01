package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.JournalAuditEntity;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface JournalAuditRepository extends JpaRepository<JournalAuditEntity, String> {

    String FILTRES = """
            where (:action is null or j.action = :action)
              and j.survenuLe >= :du and j.survenuLe < :au
              and (:recherche is null or lower(j.acteurLibelle) like :recherche
                   or lower(j.libelleCible) like :recherche or lower(j.idCible) like :recherche)
            """;

    @Query(value = "select j from JournalAuditEntity j " + FILTRES + " order by j.survenuLe desc",
            countQuery = "select count(j) from JournalAuditEntity j " + FILTRES)
    Page<JournalAuditEntity> rechercher(@Param("action") ActionAudit action, @Param("du") Instant du,
                                        @Param("au") Instant au, @Param("recherche") String recherche,
                                        Pageable pageable);
}
