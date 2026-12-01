package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.CompteEntity;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CompteRepository extends JpaRepository<CompteEntity, String> {

    @Query("select c from CompteEntity c where lower(c.email) = lower(:email)")
    Optional<CompteEntity> findByEmail(@Param("email") String email);

    @Query("select count(c) > 0 from CompteEntity c where lower(c.email) = lower(:email)")
    boolean existsByEmail(@Param("email") String email);

    long countByRoleBureauAndActifTrue(RoleBureau role);
}
