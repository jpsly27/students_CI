package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.CodeConnexionRepository;
import org.etudiantsci.adapters.entities.CodeConnexionEntity;
import org.etudiantsci.domain.models.securite.CodeConnexion;
import org.etudiantsci.domain.ports.driven.CodeConnexionRepo;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CodeConnexionRepoImpl implements CodeConnexionRepo {

    private final CodeConnexionRepository codeRepository;

    @Override
    public void enregistrer(CodeConnexion code) {
        codeRepository.save(CodeConnexionEntity.toEntity(code));
    }

    @Override
    public Optional<CodeConnexion> dernierNonUtilise(String compteId) {
        return codeRepository.findFirstByCompteIdAndUtiliseLeIsNullOrderByCreeLeDesc(compteId)
                .map(CodeConnexionEntity::toDomain);
    }

    @Override
    public void invaliderPour(String compteId, Instant maintenant) {
        codeRepository.invaliderPour(compteId, maintenant);
    }

    @Override
    public long envoyesDepuis(String compteId, Instant depuis) {
        return codeRepository.countByCompteIdAndCreeLeGreaterThanEqual(compteId, depuis);
    }
}
