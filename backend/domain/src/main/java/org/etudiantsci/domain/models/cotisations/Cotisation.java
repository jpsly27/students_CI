package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.StatutAdhesion;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Cotisation demandée aux membres : montant fixe par membre (FCFA), échéance, cible (tous les membres ou un
 * établissement), moyens de paiement. Les membres ciblés sont calculés au moment de la lecture : un nouveau membre
 * de la cible la doit aussi.
 * <p>
 * Une fois un paiement déclaré, montant, cible, type et versements multiples sont figés : ils servent au calcul du
 * reste à payer de chacun.
 */
public class Cotisation {

    private final String id;
    private String libelle;
    private String description;
    private long montant;
    private LocalDate echeance;
    private TypeCotisation type;
    private boolean versementsMultiples;
    private String etablissementId;
    private List<MoyenPaiement> moyens;
    private StatutCotisation statut;
    private final Instant creeLe;
    private final String creePar;
    private Instant clotureeLe;

    public Cotisation(String id, String libelle, String description, long montant, LocalDate echeance,
                      TypeCotisation type, boolean versementsMultiples, String etablissementId,
                      List<MoyenPaiement> moyens, StatutCotisation statut, Instant creeLe, String creePar,
                      Instant clotureeLe) {
        this.id = id;
        this.libelle = libelle;
        this.description = description;
        this.montant = montant;
        this.echeance = echeance;
        this.type = type;
        this.versementsMultiples = versementsMultiples;
        this.etablissementId = etablissementId;
        this.moyens = List.copyOf(moyens);
        this.statut = statut;
        this.creeLe = creeLe;
        this.creePar = creePar;
        this.clotureeLe = clotureeLe;
    }

    /** Saisie déjà vérifiée. */
    public static Cotisation creer(String id, SaisieCotisation s, String creePar, Instant maintenant) {
        return new Cotisation(id, Erreurs.nettoyer(s.libelle()), Erreurs.nettoyer(s.description()), s.montant(),
                s.echeance(), s.type(), Boolean.TRUE.equals(s.versementsMultiples()), Erreurs.nettoyer(s.etablissementId()),
                s.moyensOuVide(), StatutCotisation.OUVERTE, maintenant, creePar, null);
    }

    /**
     * Saisie déjà vérifiée. engagee : au moins un paiement non rejeté existe ; montant, cible, type et versements
     * multiples ne peuvent alors plus changer.
     */
    public void modifier(SaisieCotisation s, boolean engagee) {
        String cible = Erreurs.nettoyer(s.etablissementId());
        boolean multiples = Boolean.TRUE.equals(s.versementsMultiples());
        if (engagee && (s.montant() != montant || !Objects.equals(cible, etablissementId) || s.type() != type
                || multiples != versementsMultiples)) {
            throw new RegleMetierException("COTISATION_ENGAGEE",
                    "Des paiements ont déjà été déclarés : le montant, la cible, le type et les versements multiples ne "
                            + "peuvent plus changer. Créez une autre cotisation si besoin.");
        }
        libelle = Erreurs.nettoyer(s.libelle());
        description = Erreurs.nettoyer(s.description());
        montant = s.montant();
        echeance = s.echeance();
        type = s.type();
        versementsMultiples = multiples;
        etablissementId = cible;
        moyens = List.copyOf(s.moyensOuVide());
    }

    /** Membre actif de la cible (tous les membres, ou ceux de l'établissement visé). */
    public boolean cible(Etudiant etudiant) {
        return etudiant.getStatut() == StatutAdhesion.ACTIF
                && (etablissementId == null || etablissementId.equals(etudiant.getEtablissementId()));
    }

    public boolean isOuverte() {
        return statut == StatutCotisation.OUVERTE;
    }

    public void cloturer(Instant maintenant) {
        if (statut == StatutCotisation.CLOTUREE) {
            throw new RegleMetierException("DEJA_CLOTUREE", "Cette cotisation est déjà clôturée.");
        }
        statut = StatutCotisation.CLOTUREE;
        clotureeLe = maintenant;
    }

    public void rouvrir() {
        if (statut == StatutCotisation.OUVERTE) {
            throw new RegleMetierException("DEJA_OUVERTE", "Cette cotisation est déjà ouverte.");
        }
        statut = StatutCotisation.OUVERTE;
        clotureeLe = null;
    }

    public String getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public long getMontant() {
        return montant;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public TypeCotisation getType() {
        return type;
    }

    public boolean isVersementsMultiples() {
        return versementsMultiples;
    }

    public String getEtablissementId() {
        return etablissementId;
    }

    public List<MoyenPaiement> getMoyens() {
        return moyens;
    }

    public StatutCotisation getStatut() {
        return statut;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

    public String getCreePar() {
        return creePar;
    }

    public Instant getClotureeLe() {
        return clotureeLe;
    }
}
