package org.etudiantsci.adapters.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.etudiantsci.domain.models.securite.JetonReinitialisation;

import java.time.Instant;

@Entity
@Table(name = "jeton_reinitialisation")
@Getter
@Setter
@NoArgsConstructor
public class JetonReinitialisationEntity {

    @Id
    private String id;
    private String compteId;
    private String jetonHache;
    private Instant expireLe;
    private Instant utiliseLe;

    public static JetonReinitialisationEntity toEntity(JetonReinitialisation j) {
        JetonReinitialisationEntity e = new JetonReinitialisationEntity();
        e.id = j.id();
        e.compteId = j.compteId();
        e.jetonHache = j.jetonHache();
        e.expireLe = j.expireLe();
        e.utiliseLe = j.utiliseLe();
        return e;
    }

    public JetonReinitialisation toDomain() {
        return new JetonReinitialisation(id, compteId, jetonHache, expireLe, utiliseLe);
    }
}
