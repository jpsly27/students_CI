package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.CotisationEntity;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CotisationRepository extends JpaRepository<CotisationEntity, String> {

    List<CotisationEntity> findAllByOrderByCreeLeDesc();

    List<CotisationEntity> findByStatutOrderByCreeLeDesc(StatutCotisation statut);
}
