package org.etudiantsci.domain.models.membres;

import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.commun.Erreurs;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Fiche d'adhérent d'un étudiant, liée à son compte (même identifiant). Le matricule est attribué à la validation
 * de l'adhésion et ne change plus jamais, même si l'étudiant quitte l'association.
 */
public class Etudiant {

    private final String compteId;
    private String matricule;
    private StatutAdhesion statut;
    private String nom;
    private String prenoms;
    private Sexe sexe;
    private LocalDate dateNaissance;
    private String telephone;
    private String etablissementId;
    private String etablissementAutre;
    private String filiere;
    private NiveauEtudes niveau;
    private String ville;
    private String contactUrgenceNom;
    private String contactUrgenceTelephone;
    private String motifRefus;
    private final Instant consentementLe;
    private Instant adhesionLe;
    private final Instant creeLe;

    public Etudiant(String compteId, String matricule, StatutAdhesion statut, String nom, String prenoms, Sexe sexe,
                    LocalDate dateNaissance, String telephone, String etablissementId, String etablissementAutre,
                    String filiere, NiveauEtudes niveau, String ville, String contactUrgenceNom,
                    String contactUrgenceTelephone, String motifRefus, Instant consentementLe, Instant adhesionLe,
                    Instant creeLe) {
        this.compteId = compteId;
        this.matricule = matricule;
        this.statut = statut;
        this.nom = nom;
        this.prenoms = prenoms;
        this.sexe = sexe;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.etablissementId = etablissementId;
        this.etablissementAutre = etablissementAutre;
        this.filiere = filiere;
        this.niveau = niveau;
        this.ville = ville;
        this.contactUrgenceNom = contactUrgenceNom;
        this.contactUrgenceTelephone = contactUrgenceTelephone;
        this.motifRefus = motifRefus;
        this.consentementLe = consentementLe;
        this.adhesionLe = adhesionLe;
        this.creeLe = creeLe;
    }

    public static Etudiant inscrire(String compteId, SaisieIdentite identite, SaisieProfil profil, Instant maintenant) {
        Etudiant etudiant = new Etudiant(compteId, null, StatutAdhesion.EN_ATTENTE, null, null, null, null, null, null,
                null, null, null, null, null, null, null, maintenant, null, maintenant);
        etudiant.corrigerIdentite(identite);
        etudiant.modifierProfil(profil);
        return etudiant;
    }

    public void corrigerIdentite(SaisieIdentite identite) {
        this.nom = Erreurs.nettoyer(identite.nom());
        this.prenoms = Erreurs.nettoyer(identite.prenoms());
        this.sexe = identite.sexe();
        this.dateNaissance = identite.dateNaissance();
    }

    public void modifierProfil(SaisieProfil profil) {
        this.telephone = Erreurs.chiffres(Erreurs.nettoyer(profil.telephone()));
        this.etablissementId = Erreurs.nettoyer(profil.etablissementId());
        this.etablissementAutre = etablissementId == null ? Erreurs.nettoyer(profil.etablissementAutre()) : null;
        this.filiere = Erreurs.nettoyer(profil.filiere());
        this.niveau = profil.niveau();
        this.ville = Erreurs.nettoyer(profil.ville());
        this.contactUrgenceNom = Erreurs.nettoyer(profil.contactUrgenceNom());
        this.contactUrgenceTelephone = Erreurs.chiffres(Erreurs.nettoyer(profil.contactUrgenceTelephone()));
    }

    /**
     * Adhésion validée. matriculeNeuf n'est utilisé que si l'étudiant n'a pas encore de matricule : une adhésion
     * refusée puis validée garde le sien s'il en avait déjà un.
     */
    public void activer(String matriculeNeuf, Instant maintenant) {
        if (statut == StatutAdhesion.ACTIF) {
            throw new RegleMetierException("DEJA_MEMBRE", "Cet étudiant est déjà membre.");
        }
        if (matricule == null) {
            matricule = matriculeNeuf;
        }
        statut = StatutAdhesion.ACTIF;
        motifRefus = null;
        adhesionLe = maintenant;
    }

    public boolean aBesoinDUnMatricule() {
        return matricule == null;
    }

    public void refuser(String motif) {
        if (statut == StatutAdhesion.ACTIF) {
            throw new RegleMetierException("DEJA_MEMBRE",
                    "Cet étudiant est déjà membre : désactivez son compte plutôt que de refuser son adhésion.");
        }
        statut = StatutAdhesion.REFUSE;
        motifRefus = motif.strip();
    }

    /** « Jean-Marc KOUASSI » : prénoms puis nom. */
    public String nomComplet() {
        return prenoms + " " + nom;
    }

    public String getCompteId() {
        return compteId;
    }

    public String getMatricule() {
        return matricule;
    }

    public StatutAdhesion getStatut() {
        return statut;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenoms() {
        return prenoms;
    }

    public Sexe getSexe() {
        return sexe;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getEtablissementId() {
        return etablissementId;
    }

    public String getEtablissementAutre() {
        return etablissementAutre;
    }

    public String getFiliere() {
        return filiere;
    }

    public NiveauEtudes getNiveau() {
        return niveau;
    }

    public String getVille() {
        return ville;
    }

    public String getContactUrgenceNom() {
        return contactUrgenceNom;
    }

    public String getContactUrgenceTelephone() {
        return contactUrgenceTelephone;
    }

    public String getMotifRefus() {
        return motifRefus;
    }

    public Instant getConsentementLe() {
        return consentementLe;
    }

    public Instant getAdhesionLe() {
        return adhesionLe;
    }

    public Instant getCreeLe() {
        return creeLe;
    }
}
