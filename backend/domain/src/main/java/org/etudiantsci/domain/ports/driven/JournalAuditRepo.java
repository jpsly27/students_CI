package org.etudiantsci.domain.ports.driven;

import org.etudiantsci.domain.models.audit.EntreeJournal;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.audit.FiltreJournal;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;

/**
 * Journal en ajout seul : aucune méthode de modification ni de suppression.
 */
public interface JournalAuditRepo {

    void enregistrer(EvenementAudit evenement);

    Page<EntreeJournal> rechercher(FiltreJournal filtre, Pagination pagination);
}
