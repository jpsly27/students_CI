package org.etudiantsci.adapters.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.membres.Etablissement;

@Entity
@Table(name = "etablissement")
@Getter
@Setter
@NoArgsConstructor
public class EtablissementEntity {

    @Id
    private String id;
    private String nom;
    private String sigle;
    private String ville;
    private boolean actif;
    private int position;

    public Etablissement toDomain() {
        return new Etablissement(id, nom, sigle, ville, actif, position);
    }
}
