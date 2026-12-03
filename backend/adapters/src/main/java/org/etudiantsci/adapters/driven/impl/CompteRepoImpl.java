package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.CompteRepository;
import org.etudiantsci.adapters.entities.CompteEntity;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.MembreBureau;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CompteRepoImpl implements CompteRepo {

    private final CompteRepository compteRepository;
    private final JdbcTemplate jdbc;

    @Override
    public Optional<Compte> trouverParId(String id) {
        return id == null ? Optional.empty() : compteRepository.findById(id).map(CompteEntity::toDomain);
    }

    @Override
    public Optional<Compte> trouverParEmail(String email) {
        return compteRepository.findByEmail(email).map(CompteEntity::toDomain);
    }

    @Override
    public boolean emailExiste(String email) {
        return compteRepository.existsByEmail(email);
    }

    @Override
    public Compte enregistrer(Compte compte) {
        return compteRepository.save(CompteEntity.toEntity(compte)).toDomain();
    }

    @Override
    public List<MembreBureau> membresDuBureau() {
        // Les écritures JPA en attente doivent être visibles de la requête SQL ci-dessous.
        compteRepository.flush();
        return jdbc.query("""
                select c.id, c.nom, c.email, e.matricule, c.role_bureau, c.actif, c.derniere_connexion
                from compte c left join etudiant e on e.compte_id = c.id
                where c.role_bureau is not null
                order by case c.role_bureau when 'PRESIDENT' then 0 when 'VICE_PRESIDENT' then 1
                                            when 'TRESORIER' then 2 when 'TRESORIER_ADJOINT' then 3
                                            when 'SECRETARIAT' then 4 else 5 end, c.nom
                """, (ligne, n) -> {
            Timestamp derniere = ligne.getTimestamp(7);
            return new MembreBureau(ligne.getString(1), ligne.getString(2), ligne.getString(3), ligne.getString(4),
                    RoleBureau.valueOf(ligne.getString(5)), ligne.getBoolean(6),
                    derniere == null ? null : derniere.toInstant());
        });
    }

    @Override
    public long compterActifsAvecRole(RoleBureau role) {
        return compteRepository.countByRoleBureauAndActifTrue(role);
    }
}
