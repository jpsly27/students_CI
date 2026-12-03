package org.etudiantsci.adapters.request;

import io.swagger.v3.oas.annotations.media.Schema;
import org.etudiantsci.domain.models.cotisations.MoyenPaiement;
import org.etudiantsci.domain.models.cotisations.SaisieCotisation;
import org.etudiantsci.domain.models.cotisations.SaisieDeclaration;
import org.etudiantsci.domain.models.cotisations.TypeCotisation;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Corps des requêtes sur les cotisations et les paiements. Les règles sont vérifiées par le domaine (erreurs par
 * champ : « montant », « moyens.0.lien »…).
 */
public final class RequetesCotisations {

    private RequetesCotisations() {
    }

    public record Moyen(TypeMoyen type,
                        @Schema(example = "https://pay.wave.com/m/M_XXXXXXXX/c/sn/") String lien,
                        @Schema(example = "#144#391*XXXXXX#") String numero,
                        String instructions) {

        MoyenPaiement toDomaine() {
            return new MoyenPaiement(type, lien, numero, instructions);
        }
    }

    public record Cotisation(@Schema(example = "Cotisation annuelle 2026-2027") String libelle,
                             String description,
                             @Schema(example = "10000", description = "FCFA par membre") Long montant,
                             @Schema(example = "2027-01-31") LocalDate echeance,
                             TypeCotisation type,
                             @Schema(description = "Paiement possible en plusieurs fois") Boolean versementsMultiples,
                             @Schema(description = "Vide : tous les membres") String etablissementId,
                             List<Moyen> moyens,
                             @Schema(example = "2000", description = "Cotisation MENSUELLE : FCFA par mois") Long mensualite,
                             @Schema(type = "string", example = "2026-10", description = "Cotisation MENSUELLE : premier mois")
                             YearMonth premierMois,
                             @Schema(example = "10", description = "Cotisation MENSUELLE : nombre de mois (1 à 12)")
                             Integer nombreMois) {

        public SaisieCotisation toSaisie() {
            return new SaisieCotisation(libelle, description, montant, echeance, type, versementsMultiples,
                    etablissementId, moyens == null ? null : moyens.stream().map(m -> m == null ? null : m.toDomaine()).toList(),
                    mensualite, premierMois, nombreMois);
        }
    }

    public record Declaration(@Schema(example = "5000") Long montant,
                              TypeMoyen moyen,
                              @Schema(example = "77 123 45 67") String numeroPayeur,
                              @Schema(example = "T_8F3K2M9QXA", description = "Identifiant de la transaction (SMS)") String reference) {

        public SaisieDeclaration toSaisie() {
            return new SaisieDeclaration(montant, moyen, numeroPayeur, reference);
        }
    }

    public record Rejet(@Schema(example = "Transaction introuvable dans le relevé Wave du 1er décembre.") String motif) {
    }
}
