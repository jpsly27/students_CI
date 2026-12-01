package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.EtudiantEntity;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EtudiantRepository extends JpaRepository<EtudiantEntity, String> {

    Optional<EtudiantEntity> findByMatricule(String matricule);

    String FILTRES = """
            where (:recherche is null or lower(e.nom) like :recherche or lower(e.prenoms) like :recherche
                   or lower(concat(e.prenoms, ' ', e.nom)) like :recherche or lower(c.email) like :recherche
                   or lower(e.matricule) like :recherche or e.telephone like :rechercheChiffres)
              and (:statut is null or e.statut = :statut)
              and (:etablissementId is null or e.etablissementId = :etablissementId)
              and (:aValider = false or (e.statut = :enAttente and c.emailConfirmeLe is not null))
            """;

    /** Étudiant, compte et établissement (null si saisi en clair). */
    @Query(value = "select e, c, t from EtudiantEntity e join CompteEntity c on c.id = e.compteId "
            + "left join EtablissementEntity t on t.id = e.etablissementId " + FILTRES + " order by e.creeLe desc",
            countQuery = "select count(e) from EtudiantEntity e join CompteEntity c on c.id = e.compteId " + FILTRES)
    Page<Object[]> rechercher(@Param("recherche") String recherche, @Param("rechercheChiffres") String rechercheChiffres,
                              @Param("statut") StatutAdhesion statut, @Param("etablissementId") String etablissementId,
                              @Param("aValider") boolean aValider, @Param("enAttente") StatutAdhesion enAttente,
                              Pageable pageable);
}
