package org.etudiantsci.adapters.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.securite.CodeConnexion;

import java.time.Instant;

@Entity
@Table(name = "code_connexion")
@Getter
@Setter
@NoArgsConstructor
public class CodeConnexionEntity {

    @Id
    private String id;
    private String compteId;
    private String codeHache;
    private Instant creeLe;
    private Instant expireLe;
    private int essais;
    private Instant utiliseLe;

    public static CodeConnexionEntity toEntity(CodeConnexion c) {
        CodeConnexionEntity e = new CodeConnexionEntity();
        e.id = c.id();
        e.compteId = c.compteId();
        e.codeHache = c.codeHache();
        e.creeLe = c.creeLe();
        e.expireLe = c.expireLe();
        e.essais = c.essais();
        e.utiliseLe = c.utiliseLe();
        return e;
    }

    public CodeConnexion toDomain() {
        return new CodeConnexion(id, compteId, codeHache, creeLe, expireLe, essais, utiliseLe);
    }
}
