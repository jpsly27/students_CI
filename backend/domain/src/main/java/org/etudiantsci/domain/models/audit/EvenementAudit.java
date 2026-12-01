package org.etudiantsci.domain.models.audit;

import org.etudiantsci.domain.models.securite.Acteur;

import java.time.Instant;
import java.util.Map;

/**
 * Entrée du journal d'audit : qui, quand, quoi, sur quelle cible, avec l'état avant et après.
 * L'identifiant (JOU-…) est attribué à l'enregistrement par le journal.
 */
public record EvenementAudit(String id, Instant date, Acteur acteur, ActionAudit action,
                             String typeCible, String idCible, String libelleCible,
                             Map<String, Object> avant, Map<String, Object> apres) {

    public static EvenementAudit de(Instant date, Acteur acteur, ActionAudit action,
                                    String typeCible, Object idCible, String libelleCible,
                                    Map<String, Object> avant, Map<String, Object> apres) {
        return new EvenementAudit(null, date, acteur, action, typeCible,
                idCible == null ? null : idCible.toString(), libelleCible, avant, apres);
    }
}
