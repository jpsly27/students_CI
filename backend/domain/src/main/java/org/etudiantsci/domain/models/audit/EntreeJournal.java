package org.etudiantsci.domain.models.audit;

/**
 * Événement tel que relu depuis le journal, avec l'adresse IP tronquée (« 41.82.x.x »).
 */
public record EntreeJournal(EvenementAudit evenement, String ip) {
}
