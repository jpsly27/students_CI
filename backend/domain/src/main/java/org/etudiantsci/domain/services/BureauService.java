package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.exceptions.RessourceIntrouvableException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.commun.Valeurs;
import org.etudiantsci.domain.models.membres.Matricule;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.MembreBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.models.securite.RoleBureau;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.HacheurMotDePasse;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driver.BureauPort;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

/**
 * Rôles du bureau. Règles : seul un président les gère ; personne ne touche à son propre rôle ; il reste toujours au
 * moins un président actif ; le titulaire doit avoir confirmé son adresse e-mail (son code de connexion y part).
 * Un nouveau rôle prend effet à la prochaine connexion (code compris) ; un rôle retiré ou changé, dès la requête
 * suivante.
 */
@DomaineService
public class BureauService implements BureauPort {

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final HacheurMotDePasse hacheur;
    private final GenerateurIdentifiants identifiants;
    private final JournalAuditRepo journal;
    private final Clock horloge;

    public BureauService(CompteRepo compteRepo, EtudiantRepo etudiantRepo, HacheurMotDePasse hacheur,
                         GenerateurIdentifiants identifiants, JournalAuditRepo journal, Clock horloge) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.hacheur = hacheur;
        this.identifiants = identifiants;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Override
    public List<MembreBureau> membres(ContexteBureau bureau) {
        return compteRepo.membresDuBureau();
    }

    @Override
    public MembreBureau attribuer(ContexteBureau bureau, String identifiant, RoleBureau role) {
        bureau.exiger(Permission.GERER_BUREAU);
        new Erreurs().obligatoire(identifiant, "identifiant", 254).obligatoire(role, "role").verifier();
        String saisi = identifiant.strip();
        Compte compte = (saisi.contains("@")
                ? compteRepo.trouverParEmail(Compte.normaliserEmail(saisi))
                : etudiantRepo.trouverParMatricule(Matricule.normaliser(saisi))
                .flatMap(e -> compteRepo.trouverParId(e.getCompteId())))
                .orElseThrow(() -> new RessourceIntrouvableException("COMPTE_INTROUVABLE",
                        "Aucun compte avec cette adresse e-mail ou ce matricule.", java.util.Map.of()));
        return appliquer(bureau, compte, role);
    }

    @Override
    public MembreBureau changerRole(ContexteBureau bureau, String compteId, RoleBureau role) {
        bureau.exiger(Permission.GERER_BUREAU);
        new Erreurs().obligatoire(role, "role").verifier();
        return appliquer(bureau, membre(compteId), role);
    }

    @Override
    public void retirer(ContexteBureau bureau, String compteId) {
        bureau.exiger(Permission.GERER_BUREAU);
        Compte compte = membre(compteId);
        exigerAutrui(bureau, compte);
        garderUnPresident(compte, null);
        RoleBureau avant = compte.getRoleBureau();
        compte.retirerRole();
        compteRepo.enregistrer(compte);
        tracer(bureau.acteur(), ActionAudit.ROLE_BUREAU_RETIRE, compte, avant, null);
    }

    @Override
    public boolean amorcerAdministrateur(String email, String nom, String motDePasse) {
        String adresse = Compte.normaliserEmail(email);
        if (compteRepo.emailExiste(adresse)) {
            return false;
        }
        Instant maintenant = horloge.instant();
        Compte compte = Compte.creer(identifiants.nouveau(TypeIdentifiant.COMPTE, nom), adresse,
                hacheur.hacher(motDePasse), nom, maintenant).avecEmailConfirme(maintenant);
        compte.attribuerRole(RoleBureau.PRESIDENT);
        compteRepo.enregistrer(compte);
        tracer(Acteur.SYSTEME, ActionAudit.ADMINISTRATEUR_CREE, compte, null, RoleBureau.PRESIDENT);
        return true;
    }

    private MembreBureau appliquer(ContexteBureau bureau, Compte compte, RoleBureau role) {
        exigerAutrui(bureau, compte);
        if (!compte.isActif()) {
            throw new RegleMetierException("COMPTE_DESACTIVE", "Ce compte est désactivé.");
        }
        if (!compte.isEmailConfirme()) {
            throw new RegleMetierException("EMAIL_NON_CONFIRME",
                    "Ce compte doit d'abord confirmer son adresse e-mail : le code de connexion du bureau y est envoyé.");
        }
        garderUnPresident(compte, role);
        RoleBureau avant = compte.getRoleBureau();
        if (avant == role) {
            return resume(compte);
        }
        compte.attribuerRole(role);
        compteRepo.enregistrer(compte);
        tracer(bureau.acteur(), ActionAudit.ROLE_BUREAU_ATTRIBUE, compte, avant, role);
        return resume(compte);
    }

    private static void exigerAutrui(ContexteBureau bureau, Compte compte) {
        if (bureau.compteId().equals(compte.getId())) {
            throw new RegleMetierException("PROPRE_ROLE",
                    "Vous ne pouvez pas modifier votre propre rôle : un autre président doit le faire.");
        }
    }

    /** Un président qui perd ce rôle ne doit pas être le dernier président actif. */
    private void garderUnPresident(Compte compte, RoleBureau nouveau) {
        if (compte.getRoleBureau() == RoleBureau.PRESIDENT && nouveau != RoleBureau.PRESIDENT
                && compte.isActif() && compteRepo.compterActifsAvecRole(RoleBureau.PRESIDENT) <= 1) {
            throw new RegleMetierException("DERNIER_PRESIDENT", "L'association doit garder au moins un président.");
        }
    }

    private Compte membre(String compteId) {
        return compteRepo.trouverParId(compteId)
                .filter(Compte::isMembreBureau)
                .orElseThrow(() -> new RessourceIntrouvableException("Membre du bureau introuvable."));
    }

    private MembreBureau resume(Compte compte) {
        String matricule = etudiantRepo.trouverParCompte(compte.getId()).map(e -> e.getMatricule()).orElse(null);
        return new MembreBureau(compte.getId(), compte.getNom(), compte.getEmail(), matricule, compte.getRoleBureau(),
                compte.isActif(), compte.getDerniereConnexion());
    }

    private void tracer(Acteur acteur, ActionAudit action, Compte cible, RoleBureau avant, RoleBureau apres) {
        journal.enregistrer(EvenementAudit.de(horloge.instant(), acteur, action, "compte", cible.getId(), cible.getNom(),
                avant == null ? null : Valeurs.de("role", avant.name()),
                apres == null ? null : Valeurs.de("role", apres.name())));
    }
}
