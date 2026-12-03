package org.etudiantsci.adapters.responses;

import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.MoyenPaiement;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.cotisations.Suivi;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Réponses JSON des cotisations et paiements. Montants en FCFA entiers ; énumérations avec leur libellé.
 */
public final class ReponsesCotisations {

    private ReponsesCotisations() {
    }

    public record MoyenR(String type, String typeLibelle, String lien, String numero, String instructions) {

        static MoyenR de(MoyenPaiement m) {
            return new MoyenR(m.type().name(), m.type().getLibelle(), m.lien(), m.numero(), m.instructions());
        }
    }

    /**
     * cible : « Tous les membres » ou l'établissement visé (null dans l'espace étudiant). mensualite, premierMois
     * (« 2026-10 ») et nombreMois : cotisation MENSUELLE seulement.
     */
    public record CotisationR(String id, String libelle, String description, long montant, LocalDate echeance,
                              String type, String typeLibelle, boolean versementsMultiples, String etablissementId,
                              String cible, List<MoyenR> moyens, String statut, String statutLibelle, Instant creeLe,
                              Instant clotureeLe, Long mensualite, String premierMois, Integer nombreMois) {

        static CotisationR de(Cotisation c, String cible) {
            return new CotisationR(c.getId(), c.getLibelle(), c.getDescription(), c.getMontant(), c.getEcheance(),
                    c.getType().name(), c.getType().getLibelle(), c.isVersementsMultiples(), c.getEtablissementId(), cible,
                    c.getMoyens().stream().map(MoyenR::de).toList(), c.getStatut().name(), c.getStatut().getLibelle(),
                    c.getCreeLe(), c.getClotureeLe(), c.getMensualite(),
                    c.getPremierMois() == null ? null : c.getPremierMois().toString(), c.getNombreMois());
        }
    }

    /** attenduADate, retardADate, aJour, enRetard : ce qui est dû à ce jour (mois commencés d'une mensuelle). */
    public record TotauxR(long cibles, long attendu, long encaisse, long resteAPercevoir, long soldes, long partiels,
                          long enAttente, long nonPayes, long paiementsEnAttente, long montantEnAttente,
                          int tauxPaiement, long aJour, long enRetard, long attenduADate, long retardADate) {

        static TotauxR de(Suivi.Totaux t) {
            return new TotauxR(t.cibles(), t.attendu(), t.encaisse(), t.resteAPercevoir(), t.soldes(), t.partiels(),
                    t.enAttente(), t.nonPayes(), t.paiementsEnAttente(), t.montantEnAttente(), t.tauxPaiement(),
                    t.aJour(), t.enRetard(), t.attenduADate(), t.retardADate());
        }
    }

    public record FicheCotisationR(CotisationR cotisation, TotauxR totaux) {

        public static FicheCotisationR de(Suivi.FicheCotisation f) {
            return new FicheCotisationR(CotisationR.de(f.cotisation(), f.cible()), TotauxR.de(f.totaux()));
        }
    }

    public record SituationR(String compteId, String matricule, String nom, String prenoms, String etablissement,
                             long verse, long enAttente, long reste, String statut, String statutLibelle,
                             Instant dernierVersement, long retard) {

        public static SituationR de(Suivi.SituationMembre s) {
            return new SituationR(s.compteId(), s.matricule(), s.nom(), s.prenoms(), s.etablissement(), s.verse(),
                    s.enAttente(), s.reste(), s.statut().name(), s.statut().getLibelle(), s.dernierVersement(), s.retard());
        }
    }

    public record PaiementR(String id, String cotisationId, String cotisationLibelle, Long cotisationMontant,
                            String etudiantId, String etudiantNom, String matricule, long montant, String moyen,
                            String moyenLibelle, String numeroPayeur, String reference, String statut,
                            String statutLibelle, Instant declareLe, Instant traiteLe, String traiteParNom,
                            String motifRejet, String numeroRecu) {

        public static PaiementR de(Suivi.PaiementDetaille d) {
            Paiement p = d.paiement();
            return new PaiementR(p.getId(), p.getCotisationId(), d.cotisationLibelle(), d.cotisationMontant(),
                    p.getEtudiantId(), d.etudiantNom(), d.matricule(), p.getMontant(), p.getMoyen().name(),
                    p.getMoyen().getLibelle(), p.getNumeroPayeur(), p.getReference(), p.getStatut().name(),
                    p.getStatut().getLibelle(), p.getDeclareLe(), p.getTraiteLe(), d.traiteParNom(), p.getMotifRejet(),
                    p.getNumeroRecu());
        }

        /** Dans l'espace étudiant : sans le nom de qui a traité. */
        static PaiementR deMien(Paiement p, Cotisation c) {
            return new PaiementR(p.getId(), c.getId(), c.getLibelle(), c.getMontant(), p.getEtudiantId(), null, null,
                    p.getMontant(), p.getMoyen().name(), p.getMoyen().getLibelle(), p.getNumeroPayeur(), p.getReference(),
                    p.getStatut().name(), p.getStatut().getLibelle(), p.getDeclareLe(), p.getTraiteLe(), null,
                    p.getMotifRejet(), p.getNumeroRecu());
        }
    }

    /**
     * Une cotisation vue par l'étudiant. reste : non encore validé ; disponible : ce qu'il peut encore déclarer
     * (ni validé, ni en attente ; 0 si clôturée).
     */
    public record MaCotisationR(CotisationR cotisation, long verse, long enAttente, long reste, long disponible,
                                String statut, String statutLibelle, List<PaiementR> paiements, long duADate,
                                long retard) {

        public static MaCotisationR de(Suivi.MaCotisation m) {
            return new MaCotisationR(CotisationR.de(m.cotisation(), null), m.cumul().valide(), m.cumul().declare(),
                    m.reste(), m.disponible(), m.statut().name(), m.statut().getLibelle(),
                    m.paiements().stream().map(p -> PaiementR.deMien(p, m.cotisation())).toList(), m.duADate(), m.retard());
        }
    }
}
