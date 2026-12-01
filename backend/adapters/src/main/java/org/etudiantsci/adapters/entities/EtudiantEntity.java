package org.etudiantsci.adapters.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.membres.NiveauEtudes;
import org.etudiantsci.domain.models.membres.Sexe;
import org.etudiantsci.domain.models.membres.StatutAdhesion;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "etudiant")
@Getter
@Setter
@NoArgsConstructor
public class EtudiantEntity {

    @Id
    private String compteId;
    private String matricule;
    @Enumerated(EnumType.STRING)
    private StatutAdhesion statut;
    private String nom;
    private String prenoms;
    @Enumerated(EnumType.STRING)
    private Sexe sexe;
    private LocalDate dateNaissance;
    private String telephone;
    private String etablissementId;
    private String etablissementAutre;
    private String filiere;
    @Enumerated(EnumType.STRING)
    private NiveauEtudes niveau;
    private String ville;
    private String contactUrgenceNom;
    private String contactUrgenceTelephone;
    private String motifRefus;
    private Instant consentementLe;
    private Instant adhesionLe;
    private Instant creeLe;

    public static EtudiantEntity toEntity(Etudiant d) {
        EtudiantEntity e = new EtudiantEntity();
        e.compteId = d.getCompteId();
        e.matricule = d.getMatricule();
        e.statut = d.getStatut();
        e.nom = d.getNom();
        e.prenoms = d.getPrenoms();
        e.sexe = d.getSexe();
        e.dateNaissance = d.getDateNaissance();
        e.telephone = d.getTelephone();
        e.etablissementId = d.getEtablissementId();
        e.etablissementAutre = d.getEtablissementAutre();
        e.filiere = d.getFiliere();
        e.niveau = d.getNiveau();
        e.ville = d.getVille();
        e.contactUrgenceNom = d.getContactUrgenceNom();
        e.contactUrgenceTelephone = d.getContactUrgenceTelephone();
        e.motifRefus = d.getMotifRefus();
        e.consentementLe = d.getConsentementLe();
        e.adhesionLe = d.getAdhesionLe();
        e.creeLe = d.getCreeLe();
        return e;
    }

    public Etudiant toDomain() {
        return new Etudiant(compteId, matricule, statut, nom, prenoms, sexe, dateNaissance, telephone, etablissementId,
                etablissementAutre, filiere, niveau, ville, contactUrgenceNom, contactUrgenceTelephone, motifRefus,
                consentementLe, adhesionLe, creeLe);
    }
}
