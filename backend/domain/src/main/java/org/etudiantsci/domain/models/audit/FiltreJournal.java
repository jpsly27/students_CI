package org.etudiantsci.domain.models.audit;

import java.time.LocalDate;

/**
 * Filtres du journal. recherche porte sur l'auteur et la cible ; les dates sont incluses.
 */
public record FiltreJournal(ActionAudit action, String recherche, LocalDate du, LocalDate au) {
}
