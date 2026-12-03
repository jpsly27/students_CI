package org.etudiantsci.adapters.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.etudiantsci.domain.models.cotisations.TypeCotisation;
import org.hibernate.annotations.ColumnTransformer;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Cotisation ; ses moyens de paiement sont un tableau JSON (jsonb), converti par CotisationRepoImpl.
 */
@Entity
@Table(name = "cotisation")
@Getter
@Setter
@NoArgsConstructor
public class CotisationEntity {

    @Id
    private String id;
    private String libelle;
    private String description;
    private long montant;
    private LocalDate echeance;
    @Enumerated(EnumType.STRING)
    private TypeCotisation type;
    private boolean versementsMultiples;
    private String etablissementId;
    @Column(columnDefinition = "jsonb")
    @ColumnTransformer(write = "?::jsonb")
    private String moyens;
    @Enumerated(EnumType.STRING)
    private StatutCotisation statut;
    private Instant creeLe;
    private String creePar;
    private Instant clotureeLe;
    /** Cotisation mensuelle seulement. */
    private Long mensualite;
    /** Premier jour du premier mois (cotisation mensuelle). */
    private LocalDate premierMois;
    private Integer nombreMois;
}
