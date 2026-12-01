package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.RessourceIntrouvableException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.membres.SaisieProfil;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driver.EspaceEtudiantPort;

import java.time.Clock;

@DomaineService
public class EspaceEtudiantService implements EspaceEtudiantPort {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final EtablissementRepo etablissementRepo;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public EspaceEtudiantService(CompteRepo compteRepo, EtudiantRepo etudiantRepo, EtablissementRepo etablissementRepo,
                                 JournalAuditRepo journal, Clock horloge) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.etablissementRepo = etablissementRepo;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public FicheEtudiant fiche(ContexteEtudiant contexte) {
        return Fiches.de(etudiant(contexte), compte(contexte), etablissementRepo);
    }

    @Override
    public FicheEtudiant modifierProfil(ContexteEtudiant contexte, SaisieProfil saisie) {
        Erreurs erreurs = new Erreurs();
        saisie.verifier(erreurs, !Erreurs.estVide(saisie.etablissementId())
                && etablissementRepo.trouverParId(saisie.etablissementId().strip()).filter(e -> e.actif()).isPresent());
        erreurs.verifier();
        Etudiant etudiant = etudiant(contexte);
        etudiant.modifierProfil(saisie);
        etudiantRepo.enregistrer(etudiant);
        journal.enregistrer(EvenementAudit.de(horloge.instant(), contexte.acteur(), ActionAudit.PROFIL_MODIFIE,
                "etudiant", etudiant.getCompteId(), etudiant.nomComplet(), null, null));
        return Fiches.de(etudiant, compte(contexte), etablissementRepo);
    }

    private Etudiant etudiant(ContexteEtudiant contexte) {
        return etudiantRepo.trouverParCompte(contexte.compteId())
                .orElseThrow(() -> new RessourceIntrouvableException("Fiche d'étudiant introuvable."));
    }

    private Compte compte(ContexteEtudiant contexte) {
        return compteRepo.trouverParId(contexte.compteId())
                .orElseThrow(() -> new RessourceIntrouvableException("Compte introuvable."));
    }
}
