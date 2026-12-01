package org.etudiantsci.domain.models;

import org.etudiantsci.domain.exceptions.DonneesInvalidesException;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.NiveauEtudes;
import org.etudiantsci.domain.models.membres.SaisieIdentite;
import org.etudiantsci.domain.models.membres.SaisieProfil;
import org.etudiantsci.domain.models.membres.Sexe;
import org.etudiantsci.domain.models.membres.StatutAdhesion;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EtudiantTest {

    private static final Instant MAINTENANT = Instant.parse("2026-12-01T10:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.of(2026, 12, 1);

    private static Etudiant inscrit() {
        return Etudiant.inscrire("CPT-KON-2AB", new SaisieIdentite(" KONÉ ", "Awa  Mariam", Sexe.F, LocalDate.of(2003, 5, 14)),
                new SaisieProfil("77 123 45 67", "ETA-UCAD", "ignoré", "Économie", NiveauEtudes.LICENCE_3, "Dakar", null, null),
                MAINTENANT);
    }

    @Test
    void l_inscription_nettoie_la_saisie_et_attend_la_validation() {
        Etudiant etudiant = inscrit();

        assertThat(etudiant.getStatut()).isEqualTo(StatutAdhesion.EN_ATTENTE);
        assertThat(etudiant.getMatricule()).isNull();
        assertThat(etudiant.nomComplet()).isEqualTo("Awa Mariam KONÉ");
        assertThat(etudiant.getTelephone()).isEqualTo("771234567");
        assertThat(etudiant.getEtablissementAutre()).as("ignoré quand un établissement de la liste est choisi").isNull();
    }

    @Test
    void le_matricule_est_attribue_une_seule_fois() {
        Etudiant etudiant = inscrit();
        etudiant.refuser("Pièce illisible");
        etudiant.activer("AEIS-26-00001-B", MAINTENANT);

        assertThat(etudiant.getStatut()).isEqualTo(StatutAdhesion.ACTIF);
        assertThat(etudiant.getMotifRefus()).isNull();
        assertThat(etudiant.aBesoinDUnMatricule()).isFalse();
        assertThatThrownBy(() -> etudiant.activer("AEIS-26-00002-C", MAINTENANT))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("déjà membre");
        assertThatThrownBy(() -> etudiant.refuser("Trop tard")).isInstanceOf(RegleMetierException.class);
        assertThat(etudiant.getMatricule()).isEqualTo("AEIS-26-00001-B");
    }

    @Test
    void l_identite_refuse_les_dates_de_naissance_invraisemblables() {
        Erreurs erreurs = new Erreurs();
        new SaisieIdentite("KONÉ", "Awa", Sexe.F, AUJOURDHUI.minusYears(10)).verifier(erreurs, AUJOURDHUI);

        assertThatThrownBy(erreurs::verifier).isInstanceOf(DonneesInvalidesException.class)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails()).containsKey("dateNaissance"));
    }

    @Test
    void le_profil_exige_un_etablissement_de_la_liste_ou_saisi_en_clair() {
        Erreurs sansEtablissement = new Erreurs();
        new SaisieProfil("771234567", null, " ", "Droit", NiveauEtudes.MASTER_1, "Dakar", null, null)
                .verifier(sansEtablissement, false);
        assertThatThrownBy(sansEtablissement::verifier)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails()).containsKey("etablissementAutre"));

        Erreurs inconnu = new Erreurs();
        new SaisieProfil("771234567", "ETA-INCONNU", null, "Droit", NiveauEtudes.MASTER_1, "Dakar", null, null)
                .verifier(inconnu, false);
        assertThatThrownBy(inconnu::verifier)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails()).containsKey("etablissementId"));
    }

    @Test
    void le_contact_d_urgence_est_complet_ou_absent() {
        Erreurs erreurs = new Erreurs();
        new SaisieProfil("771234567", "ETA-UCAD", null, "Droit", NiveauEtudes.MASTER_1, "Dakar", "Maman", null)
                .verifier(erreurs, true);

        assertThatThrownBy(erreurs::verifier)
                .satisfies(e -> assertThat(((DonneesInvalidesException) e).getDetails()).containsKey("contactUrgenceTelephone"));
    }
}
