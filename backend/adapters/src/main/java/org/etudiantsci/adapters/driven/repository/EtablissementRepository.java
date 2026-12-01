package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.EtablissementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EtablissementRepository extends JpaRepository<EtablissementEntity, String> {

    List<EtablissementEntity> findByActifTrueOrderByPositionAscNomAsc();
}
