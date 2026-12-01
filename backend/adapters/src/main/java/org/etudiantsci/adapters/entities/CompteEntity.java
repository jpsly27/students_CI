package org.etudiantsci.adapters.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.RoleBureau;

import java.time.Instant;

@Entity
@Table(name = "compte")
@Getter
@Setter
@NoArgsConstructor
public class CompteEntity {

    @Id
    private String id;
    private String email;
    private String motDePasse;
    private String nom;
    @Enumerated(EnumType.STRING)
    private RoleBureau roleBureau;
    private boolean actif;
    private int echecsConnexion;
    private Instant verrouilleJusqua;
    private Instant derniereConnexion;
    private Instant creeLe;
    private Instant emailConfirmeLe;

    public static CompteEntity toEntity(Compte c) {
        CompteEntity e = new CompteEntity();
        e.id = c.getId();
        e.email = c.getEmail();
        e.motDePasse = c.getMotDePasseHache();
        e.nom = c.getNom();
        e.roleBureau = c.getRoleBureau();
        e.actif = c.isActif();
        e.echecsConnexion = c.getEchecsConnexion();
        e.verrouilleJusqua = c.getVerrouilleJusqua();
        e.derniereConnexion = c.getDerniereConnexion();
        e.creeLe = c.getCreeLe();
        e.emailConfirmeLe = c.getEmailConfirmeLe();
        return e;
    }

    public Compte toDomain() {
        return new Compte(id, email, motDePasse, nom, roleBureau, actif, echecsConnexion, verrouilleJusqua,
                derniereConnexion, creeLe, emailConfirmeLe);
    }
}
