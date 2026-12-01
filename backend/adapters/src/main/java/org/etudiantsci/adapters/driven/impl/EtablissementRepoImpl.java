package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.EtablissementRepository;
import org.etudiantsci.adapters.entities.EtablissementEntity;
import org.etudiantsci.domain.models.membres.Etablissement;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EtablissementRepoImpl implements EtablissementRepo {

    private final EtablissementRepository etablissementRepository;

    @Override
    public List<Etablissement> actifs() {
        return etablissementRepository.findByActifTrueOrderByPositionAscNomAsc().stream()
                .map(EtablissementEntity::toDomain).toList();
    }

    @Override
    public Optional<Etablissement> trouverParId(String id) {
        return id == null ? Optional.empty() : etablissementRepository.findById(id).map(EtablissementEntity::toDomain);
    }
}
