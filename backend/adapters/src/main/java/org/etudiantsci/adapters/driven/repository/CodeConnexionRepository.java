package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.CodeConnexionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface CodeConnexionRepository extends JpaRepository<CodeConnexionEntity, String> {

    Optional<CodeConnexionEntity> findFirstByCompteIdAndUtiliseLeIsNullOrderByCreeLeDesc(String compteId);

    @Modifying
    @Query("update CodeConnexionEntity c set c.utiliseLe = :maintenant where c.compteId = :compteId and c.utiliseLe is null")
    void invaliderPour(@Param("compteId") String compteId, @Param("maintenant") Instant maintenant);

    long countByCompteIdAndCreeLeGreaterThanEqual(String compteId, Instant depuis);
}
