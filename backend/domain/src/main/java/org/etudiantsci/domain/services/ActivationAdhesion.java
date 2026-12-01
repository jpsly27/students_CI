package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Valeurs;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.Matricule;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.etudiantsci.domain.ports.driven.ParametresAssociation;
import org.etudiantsci.domain.ports.driven.SequenceMatricules;

import java.time.Instant;
import java.time.ZoneOffset;

/**
 * Validation d'une adhésion : attribution du matricule (une seule fois dans la vie de l'étudiant), journal et
 * e-mail. Appelée par le bureau, ou à la confirmation de l'adresse e-mail quand l'association n'exige pas de
 * validation.
 */
@DomaineService
public class ActivationAdhesion {

    private final EtudiantRepo etudiantRepo;
    private final SequenceMatricules sequence;
    private final ParametresAssociation association;
    private final NotificationsCompte notifications;
    private final JournalAuditRepo journal;

    public ActivationAdhesion(EtudiantRepo etudiantRepo, SequenceMatricules sequence, ParametresAssociation association,
                              NotificationsCompte notifications, JournalAuditRepo journal) {
        this.etudiantRepo = etudiantRepo;
        this.sequence = sequence;
        this.association = association;
        this.notifications = notifications;
        this.journal = journal;
    }

    public Etudiant activer(Etudiant etudiant, Compte compte, Acteur acteur, Instant maintenant) {
        String matriculeNeuf = etudiant.aBesoinDUnMatricule()
                ? Matricule.composer(association.parametres().sigle(),
                maintenant.atZone(ZoneOffset.UTC).getYear(), sequence.suivant())
                : null;
        String statutAvant = etudiant.getStatut().name();
        etudiant.activer(matriculeNeuf, maintenant);
        Etudiant enregistre = etudiantRepo.enregistrer(etudiant);
        journal.enregistrer(EvenementAudit.de(maintenant, acteur, ActionAudit.ADHESION_VALIDEE, "etudiant",
                etudiant.getCompteId(), etudiant.nomComplet(), Valeurs.de("statut", statutAvant),
                Valeurs.de("statut", etudiant.getStatut().name(), "matricule", etudiant.getMatricule())));
        notifications.adhesionValidee(compte, enregistre);
        return enregistre;
    }
}
