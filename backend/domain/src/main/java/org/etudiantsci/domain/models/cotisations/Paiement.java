package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.commun.Erreurs;

import java.time.Instant;

/**
 * Paiement d'une cotisation par un membre, déclaré puis validé (ou rejeté) par le trésorier. Seuls les paiements
 * validés comptent comme encaissés ; chacun reçoit alors un numéro de reçu. version : verrou optimiste (deux
 * trésoriers qui traitent le même paiement en même temps : le second est refusé).
 */
public class Paiement {

    private final String id;
    private final String cotisationId;
    private final String etudiantId;
    private final long montant;
    private final TypeMoyen moyen;
    private final String numeroPayeur;
    private final String reference;
    private StatutPaiement statut;
    private final Instant declareLe;
    private final String declarePar;
    private Instant traiteLe;
    private String traitePar;
    private String motifRejet;
    private String numeroRecu;
    private final Long version;

    public Paiement(String id, String cotisationId, String etudiantId, long montant, TypeMoyen moyen,
                    String numeroPayeur, String reference, StatutPaiement statut, Instant declareLe, String declarePar,
                    Instant traiteLe, String traitePar, String motifRejet, String numeroRecu, Long version) {
        this.id = id;
        this.cotisationId = cotisationId;
        this.etudiantId = etudiantId;
        this.montant = montant;
        this.moyen = moyen;
        this.numeroPayeur = numeroPayeur;
        this.reference = reference;
        this.statut = statut;
        this.declareLe = declareLe;
        this.declarePar = declarePar;
        this.traiteLe = traiteLe;
        this.traitePar = traitePar;
        this.motifRejet = motifRejet;
        this.numeroRecu = numeroRecu;
        this.version = version;
    }

    /** Saisie déjà vérifiée. declarePar : compte qui déclare (l'étudiant lui-même). */
    public static Paiement declarer(String id, String cotisationId, String etudiantId, SaisieDeclaration s,
                                    String declarePar, Instant maintenant) {
        return new Paiement(id, cotisationId, etudiantId, s.montant(), s.moyen(), Erreurs.chiffres(s.numeroPayeur().strip()),
                s.referenceNormalisee(), StatutPaiement.DECLARE, maintenant, declarePar, null, null, null, null, null);
    }

    public void valider(String numeroRecu, String par, Instant maintenant) {
        exigerDeclare();
        this.statut = StatutPaiement.VALIDE;
        this.numeroRecu = numeroRecu;
        this.traitePar = par;
        this.traiteLe = maintenant;
    }

    public void rejeter(String motif, String par, Instant maintenant) {
        exigerDeclare();
        this.statut = StatutPaiement.REJETE;
        this.motifRejet = motif.strip();
        this.traitePar = par;
        this.traiteLe = maintenant;
    }

    private void exigerDeclare() {
        if (statut != StatutPaiement.DECLARE) {
            throw new RegleMetierException("PAIEMENT_DEJA_TRAITE", "Ce paiement a déjà été " + statut.getLibelle()
                    .toLowerCase(java.util.Locale.ROOT) + ".");
        }
    }

    public String getId() {
        return id;
    }

    public String getCotisationId() {
        return cotisationId;
    }

    public String getEtudiantId() {
        return etudiantId;
    }

    public long getMontant() {
        return montant;
    }

    public TypeMoyen getMoyen() {
        return moyen;
    }

    public String getNumeroPayeur() {
        return numeroPayeur;
    }

    public String getReference() {
        return reference;
    }

    public StatutPaiement getStatut() {
        return statut;
    }

    public Instant getDeclareLe() {
        return declareLe;
    }

    public String getDeclarePar() {
        return declarePar;
    }

    public Instant getTraiteLe() {
        return traiteLe;
    }

    public String getTraitePar() {
        return traitePar;
    }

    public String getMotifRejet() {
        return motifRejet;
    }

    public String getNumeroRecu() {
        return numeroRecu;
    }

    public Long getVersion() {
        return version;
    }
}
