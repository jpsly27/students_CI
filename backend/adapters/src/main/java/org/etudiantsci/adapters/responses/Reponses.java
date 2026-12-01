package org.etudiantsci.adapters.responses;

import org.etudiantsci.domain.models.audit.EntreeJournal;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.membres.Etablissement;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.EtudiantResume;
import org.etudiantsci.domain.models.membres.FicheEtudiant;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.MembreBureau;
import org.etudiantsci.domain.models.securite.Permission;
import org.etudiantsci.domain.models.securite.ProfilConnecte;
import org.etudiantsci.domain.models.securite.RoleBureau;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Réponses JSON de l'API. Les valeurs d'énumération sont accompagnées de leur libellé français, prêt à afficher.
 */
public final class Reponses {

    private Reponses() {
    }

    public record CodeLibelle(String code, String libelle) {
    }

    public record PageR<T>(List<T> elements, long total, int page, int taille) {

        public static <D, T> PageR<T> de(Page<D> page, Function<D, T> conversion) {
            return new PageR<>(page.elements().stream().map(conversion).toList(), page.total(), page.page(), page.taille());
        }
    }

    // ----- Personne connectée

    public record CompteR(String id, String nom, String email, boolean emailConfirme) {

        static CompteR de(Compte c) {
            return new CompteR(c.getId(), c.getNom(), c.getEmail(), c.isEmailConfirme());
        }
    }

    public record BureauR(String role, String libelle, List<Permission> permissions) {

        static BureauR de(RoleBureau role) {
            return role == null ? null
                    : new BureauR(role.name(), role.getLibelle(), role.getPermissions().stream().sorted().toList());
        }
    }

    /**
     * @param etudiant null pour un compte d'administration sans fiche
     * @param bureau   null hors du bureau, ou tant que le code de connexion n'a pas été saisi
     */
    public record Moi(CompteR compte, FicheR etudiant, BureauR bureau) {

        public static Moi de(ProfilConnecte profil) {
            return new Moi(CompteR.de(profil.compte()), profil.fiche() == null ? null : FicheR.de(profil.fiche()),
                    BureauR.de(profil.role()));
        }
    }

    /** etape : CONNECTE (moi renseigné) ou CODE_REQUIS (code envoyé à emailMasque). */
    public record Connexion(String etape, String emailMasque, Moi moi) {

        public static Connexion connecte(Moi moi) {
            return new Connexion("CONNECTE", null, moi);
        }

        public static Connexion codeRequis(String emailMasque) {
            return new Connexion("CODE_REQUIS", emailMasque, null);
        }
    }

    // ----- Étudiants

    public record FicheR(String compteId, String matricule, String statut, String statutLibelle, String motifRefus,
                         String nom, String prenoms, String sexe, LocalDate dateNaissance, String telephone,
                         String email, boolean emailConfirme, boolean compteActif, String etablissementId,
                         String etablissementAutre, String etablissement, String filiere, String niveau,
                         String niveauLibelle, String ville, String contactUrgenceNom, String contactUrgenceTelephone,
                         Instant adhesionLe, Instant creeLe, Instant derniereConnexion, String roleBureau) {

        public static FicheR de(FicheEtudiant fiche) {
            Etudiant e = fiche.etudiant();
            Compte c = fiche.compte();
            return new FicheR(e.getCompteId(), e.getMatricule(), e.getStatut().name(), e.getStatut().getLibelle(),
                    e.getMotifRefus(), e.getNom(), e.getPrenoms(), e.getSexe().name(), e.getDateNaissance(),
                    e.getTelephone(), c.getEmail(), c.isEmailConfirme(), c.isActif(), e.getEtablissementId(),
                    e.getEtablissementAutre(), fiche.etablissement(), e.getFiliere(), e.getNiveau().name(),
                    e.getNiveau().getLibelle(), e.getVille(), e.getContactUrgenceNom(), e.getContactUrgenceTelephone(),
                    e.getAdhesionLe(), e.getCreeLe(), c.getDerniereConnexion(),
                    c.getRoleBureau() == null ? null : c.getRoleBureau().name());
        }
    }

    public record ResumeR(String compteId, String matricule, String nom, String prenoms, String email, String telephone,
                          String etablissement, String ville, String niveauLibelle, String statut, String statutLibelle,
                          boolean emailConfirme, boolean compteActif, Instant creeLe) {

        public static ResumeR de(EtudiantResume r) {
            return new ResumeR(r.compteId(), r.matricule(), r.nom(), r.prenoms(), r.email(), r.telephone(),
                    r.etablissement(), r.ville(), r.niveau().getLibelle(), r.statut().name(), r.statut().getLibelle(),
                    r.emailConfirme(), r.compteActif(), r.creeLe());
        }
    }

    public record EtablissementR(String id, String nom, String sigle, String ville, String libelle) {

        public static EtablissementR de(Etablissement e) {
            return new EtablissementR(e.id(), e.nom(), e.sigle(), e.ville(), e.libelle());
        }
    }

    // ----- Bureau et journal

    public record MembreBureauR(String compteId, String nom, String email, String matricule, String role,
                                String roleLibelle, boolean actif, Instant derniereConnexion) {

        public static MembreBureauR de(MembreBureau m) {
            return new MembreBureauR(m.compteId(), m.nom(), m.email(), m.matricule(), m.role().name(),
                    m.role().getLibelle(), m.actif(), m.derniereConnexion());
        }
    }

    public record EntreeJournalR(String id, Instant date, String acteur, String action, String actionLibelle,
                                 String typeCible, String idCible, String libelleCible, Map<String, Object> avant,
                                 Map<String, Object> apres, String ip) {

        public static EntreeJournalR de(EntreeJournal entree) {
            var e = entree.evenement();
            return new EntreeJournalR(e.id(), e.date(), e.acteur().libelle(), e.action().name(), e.action().getLibelle(),
                    e.typeCible(), e.idCible(), e.libelleCible(), e.avant(), e.apres(), entree.ip());
        }
    }
}
