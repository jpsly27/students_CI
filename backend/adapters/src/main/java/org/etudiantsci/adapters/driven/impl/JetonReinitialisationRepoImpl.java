package org.etudiantsci.adapters.driven.impl;

import lombok.AllArgsConstructor;
import org.etudiantsci.adapters.driven.repository.JetonReinitialisationRepository;
import org.etudiantsci.adapters.entities.JetonReinitialisationEntity;
import org.etudiantsci.domain.models.securite.JetonReinitialisation;
import org.etudiantsci.domain.ports.driven.JetonReinitialisationRepo;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;

@Component
@AllArgsConstructor
public class JetonReinitialisationRepoImpl implements JetonReinitialisationRepo {

    private final JetonReinitialisationRepository jetonRepository;

    @Override
    public void enregistrer(JetonReinitialisation jeton) {
        jetonRepository.save(JetonReinitialisationEntity.toEntity(jeton));
    }

    @Override
    public Optional<JetonReinitialisation> trouverParHache(String jetonHache) {
        return jetonRepository.findByJetonHache(jetonHache).map(JetonReinitialisationEntity::toDomain);
    }

    @Override
    public void invaliderPour(String compteId, Instant maintenant) {
        jetonRepository.invaliderPour(compteId, maintenant);
    }

    @Override
    public long envoyesDepuis(String compteId, Instant depuis, java.time.Duration validite) {
        // La date d'envoi n'est pas stockée : envoyé après « depuis » <=> expire après « depuis + validité ».
        return jetonRepository.countByCompteIdAndExpireLeAfter(compteId, depuis.plus(validite));
    }
}
