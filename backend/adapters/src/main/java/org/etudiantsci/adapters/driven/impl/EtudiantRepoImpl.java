package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.EtudiantRepository;
import org.etudiantsci.adapters.entities.CompteEntity;
import org.etudiantsci.adapters.entities.EtablissementEntity;
import org.etudiantsci.adapters.entities.EtudiantEntity;
import org.etudiantsci.adapters.utils.Recherches;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.EtudiantResume;
import org.etudiantsci.domain.models.membres.FiltreEtudiants;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.etudiantsci.domain.models.membres.SyntheseAdhesions;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EtudiantRepoImpl implements EtudiantRepo {

    private static final int REPARTITION_MAX = 10;

    private final EtudiantRepository etudiantRepository;
    private final JdbcTemplate jdbc;

    @Override
    public Optional<Etudiant> trouverParCompte(String compteId) {
        return compteId == null ? Optional.empty() : etudiantRepository.findById(compteId).map(EtudiantEntity::toDomain);
    }

    @Override
    public Optional<Etudiant> trouverParMatricule(String matricule) {
        return etudiantRepository.findByMatricule(matricule).map(EtudiantEntity::toDomain);
    }

    @Override
    public Etudiant enregistrer(Etudiant etudiant) {
        return etudiantRepository.save(EtudiantEntity.toEntity(etudiant)).toDomain();
    }

    @Override
    public Page<EtudiantResume> rechercher(FiltreEtudiants filtre, Pagination pagination) {
        String chiffres = Erreurs.chiffres(filtre.recherche());
        String motifChiffres = chiffres != null && chiffres.matches("\\+?\\d{3,}") ? "%" + chiffres + "%" : null;
        var resultats = etudiantRepository.rechercher(Recherches.motif(filtre.recherche()), motifChiffres,
                filtre.statut(), Erreurs.nettoyer(filtre.etablissementId()), filtre.aValider(), StatutAdhesion.EN_ATTENTE,
                PageRequest.of(pagination.page(), pagination.taille()));
        return new Page<>(resultats.getContent().stream().map(EtudiantRepoImpl::resume).toList(),
                resultats.getTotalElements(), pagination.page(), pagination.taille());
    }

    private static EtudiantResume resume(Object[] ligne) {
        EtudiantEntity e = (EtudiantEntity) ligne[0];
        CompteEntity c = (CompteEntity) ligne[1];
        EtablissementEntity t = (EtablissementEntity) ligne[2];
        return new EtudiantResume(e.getCompteId(), e.getMatricule(), e.getNom(), e.getPrenoms(), c.getEmail(),
                e.getTelephone(), t == null ? e.getEtablissementAutre() : t.toDomain().libelle(), e.getVille(),
                e.getNiveau(), e.getStatut(), c.getEmailConfirmeLe() != null, c.isActif(), e.getCreeLe());
    }

    @Override
    public SyntheseAdhesions synthese(Instant debutDuMois) {
        etudiantRepository.flush();
        long membres = compter("e.statut = 'ACTIF' and c.actif");
        long aValider = compter("e.statut = 'EN_ATTENTE' and c.email_confirme_le is not null");
        long aConfirmer = compter("e.statut = 'EN_ATTENTE' and c.email_confirme_le is null");
        long refuses = compter("e.statut = 'REFUSE'");
        Long nouveaux = jdbc.queryForObject("""
                select count(*) from etudiant e join compte c on c.id = e.compte_id
                where e.statut = 'ACTIF' and c.actif and e.adhesion_le >= ?
                """, Long.class, Timestamp.from(debutDuMois));
        List<SyntheseAdhesions.Repartition> parEtablissement = jdbc.query("""
                select coalesce(t.sigle, t.nom, e.etablissement_autre) as libelle, count(*) as nombre
                from etudiant e join compte c on c.id = e.compte_id left join etablissement t on t.id = e.etablissement_id
                where e.statut = 'ACTIF' and c.actif
                group by 1 order by 2 desc, 1 limit ?
                """, (l, n) -> new SyntheseAdhesions.Repartition(l.getString(1), l.getLong(2)), REPARTITION_MAX);
        List<SyntheseAdhesions.Repartition> parVille = jdbc.query("""
                select initcap(lower(trim(e.ville))) as libelle, count(*) as nombre
                from etudiant e join compte c on c.id = e.compte_id
                where e.statut = 'ACTIF' and c.actif
                group by 1 order by 2 desc, 1 limit ?
                """, (l, n) -> new SyntheseAdhesions.Repartition(l.getString(1), l.getLong(2)), REPARTITION_MAX);
        return new SyntheseAdhesions(membres, aValider, aConfirmer, refuses, nouveaux == null ? 0 : nouveaux,
                parEtablissement, parVille);
    }

    private long compter(String condition) {
        Long total = jdbc.queryForObject("select count(*) from etudiant e join compte c on c.id = e.compte_id where "
                + condition, Long.class);
        return total == null ? 0 : total;
    }
}
