package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.audit.EntreeJournal;
import org.etudiantsci.domain.models.audit.FiltreJournal;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.securite.ContexteBureau;

/**
 * Consultation du journal des actions sensibles.
 */
public interface JournalPort {

    Page<EntreeJournal> rechercher(ContexteBureau bureau, FiltreJournal filtre, Pagination pagination);
}
