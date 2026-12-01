package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.JetonReinitialisationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface JetonReinitialisationRepository extends JpaRepository<JetonReinitialisationEntity, String> {

    Optional<JetonReinitialisationEntity> findByJetonHache(String jetonHache);

    @Modifying
    @Query("update JetonReinitialisationEntity j set j.utiliseLe = :maintenant where j.compteId = :compteId and j.utiliseLe is null")
    void invaliderPour(@Param("compteId") String compteId, @Param("maintenant") Instant maintenant);

    long countByCompteIdAndExpireLeAfter(String compteId, Instant expireApres);
}
