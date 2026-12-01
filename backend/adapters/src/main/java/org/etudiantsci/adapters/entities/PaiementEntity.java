package org.etudiantsci.adapters.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.cotisations.StatutPaiement;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;

import java.time.Instant;

@Entity
@Table(name = "paiement")
@Getter
@Setter
@NoArgsConstructor
public class PaiementEntity {

    @Id
    private String id;
    private String cotisationId;
    private String etudiantId;
    private long montant;
    @Enumerated(EnumType.STRING)
    private TypeMoyen moyen;
    private String numeroPayeur;
    private String reference;
    @Enumerated(EnumType.STRING)
    private StatutPaiement statut;
    private Instant declareLe;
    private String declarePar;
    private Instant traiteLe;
    private String traitePar;
    private String motifRejet;
    private String numeroRecu;
    /** Verrou optimiste : deux traitements simultanés du même paiement, le second est refusé (409). */
    @Version
    private Long version;

    public static PaiementEntity toEntity(Paiement p) {
        PaiementEntity e = new PaiementEntity();
        e.id = p.getId();
        e.cotisationId = p.getCotisationId();
        e.etudiantId = p.getEtudiantId();
        e.montant = p.getMontant();
        e.moyen = p.getMoyen();
        e.numeroPayeur = p.getNumeroPayeur();
        e.reference = p.getReference();
        e.statut = p.getStatut();
        e.declareLe = p.getDeclareLe();
        e.declarePar = p.getDeclarePar();
        e.traiteLe = p.getTraiteLe();
        e.traitePar = p.getTraitePar();
        e.motifRejet = p.getMotifRejet();
        e.numeroRecu = p.getNumeroRecu();
        e.version = p.getVersion();
        return e;
    }

    public Paiement toDomain() {
        return new Paiement(id, cotisationId, etudiantId, montant, moyen, numeroPayeur, reference, statut, declareLe,
                declarePar, traiteLe, traitePar, motifRejet, numeroRecu, version);
    }
}
