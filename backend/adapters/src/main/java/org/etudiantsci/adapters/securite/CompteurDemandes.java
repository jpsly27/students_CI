package org.etudiantsci.adapters.securite;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Compteurs à fenêtre fixe, en mémoire : « au plus N demandes par clé et par période ». Une instance unique de
 * l'API suffit pour la phase de test ; plusieurs instances auraient chacune leurs compteurs (limite multipliée).
 */
public class CompteurDemandes {

    private static final int CLES_MAX = 100_000;

    private final Clock horloge;
    private final Map<String, Fenetre> fenetres = new ConcurrentHashMap<>();

    public CompteurDemandes(Clock horloge) {
        this.horloge = horloge;
    }

    private record Fenetre(Instant fin, int demandes) {
    }

    /**
     * Compte une demande pour cette clé ; renvoie le nombre de secondes à attendre si la limite est déjà atteinte
     * (la demande n'est alors pas comptée), 0 sinon.
     */
    public long consommer(String cle, int limite, Duration periode) {
        Instant maintenant = horloge.instant();
        if (fenetres.size() > CLES_MAX) {
            fenetres.values().removeIf(f -> !f.fin().isAfter(maintenant));
        }
        long[] attente = {0};
        fenetres.compute(cle, (k, f) -> {
            if (f == null || !f.fin().isAfter(maintenant)) {
                return new Fenetre(maintenant.plus(periode), 1);
            }
            if (f.demandes() >= limite) {
                attente[0] = Math.max(1, Duration.between(maintenant, f.fin()).toSeconds());
                return f;
            }
            return new Fenetre(f.fin(), f.demandes() + 1);
        });
        return attente[0];
    }

    public void vider() {
        fenetres.clear();
    }
}
