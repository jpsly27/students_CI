package org.etudiantsci.adapters.driven.repository;

import org.etudiantsci.adapters.entities.PaiementEntity;
import org.etudiantsci.domain.models.cotisations.StatutPaiement;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface PaiementRepository extends JpaRepository<PaiementEntity, String> {

    boolean existsByMoyenAndReferenceAndStatutNot(TypeMoyen moyen, String reference, StatutPaiement statut);

    boolean existsByCotisationIdAndStatutNot(String cotisationId, StatutPaiement statut);

    @Query("select distinct p.cotisationId from PaiementEntity p where p.etudiantId = :etudiantId")
    Set<String> cotisationsPayeesPar(@Param("etudiantId") String etudiantId);
}
