package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.models.audit.EntreeJournal;
import org.etudiantsci.domain.models.audit.FiltreJournal;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driver.JournalPort;

@DomaineService
public class JournalService implements JournalPort {

    private final JournalAuditRepo journal;

    public JournalService(JournalAuditRepo journal) {
        this.journal = journal;
    }

    @Override
    public Page<EntreeJournal> rechercher(ContexteBureau bureau, FiltreJournal filtre, Pagination pagination) {
        bureau.exiger(Permission.CONSULTER_JOURNAL);
        return journal.rechercher(filtre, pagination);
    }
}
