package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.StatutAdhesion;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

/**
 * Cotisation demandée aux membres : montant fixe par membre (FCFA), échéance, cible (tous les membres ou un
 * établissement), moyens de paiement. Les membres ciblés sont calculés au moment de la lecture : un nouveau membre
 * de la cible la doit aussi.
 * <p>
 * Cotisation MENSUELLE : une seule cotisation pour l'année ; montant = mensualité × nombre de mois, échéance = fin du
 * dernier mois, versements multiples toujours permis (un ou plusieurs mois par transfert). Ce qui est dû à une date
 * donnée = mensualité × mois commencés depuis le premier mois.
 * <p>
 * Une fois un paiement déclaré, montant, cible, type, versements multiples et calendrier mensuel sont figés : ils
 * servent au calcul du reste à payer de chacun.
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
    private Long mensualite;
    private YearMonth premierMois;
    private Integer nombreMois;

    public Cotisation(String id, String libelle, String description, long montant, LocalDate echeance,
                      TypeCotisation type, boolean versementsMultiples, String etablissementId,
                      List<MoyenPaiement> moyens, StatutCotisation statut, Instant creeLe, String creePar,
                      Instant clotureeLe, Long mensualite, YearMonth premierMois, Integer nombreMois) {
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
        this.mensualite = mensualite;
        this.premierMois = premierMois;
        this.nombreMois = nombreMois;
    }

    /** Saisie déjà vérifiée. */
    public static Cotisation creer(String id, SaisieCotisation s, String creePar, Instant maintenant) {
        boolean mensuelle = s.isMensuelle();
        return new Cotisation(id, Erreurs.nettoyer(s.libelle()), Erreurs.nettoyer(s.description()), s.montantTotal(),
                s.echeanceEffective(), s.type(), s.versementsMultiplesEffectifs(), Erreurs.nettoyer(s.etablissementId()),
                s.moyensOuVide(), StatutCotisation.OUVERTE, maintenant, creePar, null,
                mensuelle ? s.mensualite() : null, mensuelle ? s.premierMois() : null, mensuelle ? s.nombreMois() : null);
    }

    /**
     * Saisie déjà vérifiée. engagee : au moins un paiement non rejeté existe ; montant, cible, type, versements
     * multiples et calendrier mensuel ne peuvent alors plus changer.
     */
    public void modifier(SaisieCotisation s, boolean engagee) {
        String cible = Erreurs.nettoyer(s.etablissementId());
        boolean mensuelle = s.isMensuelle();
        Long nouvelleMensualite = mensuelle ? s.mensualite() : null;
        YearMonth nouveauPremierMois = mensuelle ? s.premierMois() : null;
        Integer nouveauNombreMois = mensuelle ? s.nombreMois() : null;
        if (engagee && (s.montantTotal() != montant || !Objects.equals(cible, etablissementId) || s.type() != type
                || s.versementsMultiplesEffectifs() != versementsMultiples
                || !Objects.equals(nouvelleMensualite, mensualite) || !Objects.equals(nouveauPremierMois, premierMois)
                || !Objects.equals(nouveauNombreMois, nombreMois))) {
            throw new RegleMetierException("COTISATION_ENGAGEE",
                    "Des paiements ont déjà été déclarés : le montant, la cible, le type, les versements multiples et les "
                            + "mois ne peuvent plus changer. Créez une autre cotisation si besoin.");
        }
        libelle = Erreurs.nettoyer(s.libelle());
        description = Erreurs.nettoyer(s.description());
        montant = s.montantTotal();
        echeance = s.echeanceEffective();
        type = s.type();
        versementsMultiples = s.versementsMultiplesEffectifs();
        etablissementId = cible;
        moyens = List.copyOf(s.moyensOuVide());
        mensualite = nouvelleMensualite;
        premierMois = nouveauPremierMois;
        nombreMois = nouveauNombreMois;
    }

    /** Membre actif de la cible (tous les membres, ou ceux de l'établissement visé). */
    public boolean cible(Etudiant etudiant) {
        return etudiant.getStatut() == StatutAdhesion.ACTIF
                && (etablissementId == null || etablissementId.equals(etudiant.getEtablissementId()));
    }

    public boolean isMensuelle() {
        return type == TypeCotisation.MENSUELLE;
    }

    /** Mois commencés à cette date depuis le premier mois, entre 0 et le nombre de mois (0 si pas mensuelle). */
    public int moisDus(LocalDate jour) {
        if (!isMensuelle()) {
            return 0;
        }
        long ecart = YearMonth.from(jour).getLong(java.time.temporal.ChronoField.PROLEPTIC_MONTH)
                - premierMois.getLong(java.time.temporal.ChronoField.PROLEPTIC_MONTH) + 1;
        return (int) Math.max(0, Math.min(nombreMois, ecart));
    }

    /** Ce que chaque membre doit avoir payé à cette date : les mois commencés, ou tout pour une autre cotisation. */
    public long duA(LocalDate jour) {
        return isMensuelle() ? mensualite * moisDus(jour) : montant;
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

    public Long getMensualite() {
        return mensualite;
    }

    public YearMonth getPremierMois() {
        return premierMois;
    }

    public Integer getNombreMois() {
        return nombreMois;
    }
}
