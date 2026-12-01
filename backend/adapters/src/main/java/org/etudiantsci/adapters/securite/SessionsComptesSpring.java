package org.etudiantsci.adapters.securite;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.ports.driven.SessionsComptes;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.stereotype.Component;

/**
 * Sessions stockées en base par Spring Session, retrouvées par le nom du compte connecté (son adresse e-mail,
 * {@link CompteConnecte#getName()}).
 */
@Component
@RequiredArgsConstructor
public class SessionsComptesSpring implements SessionsComptes {

    private final FindByIndexNameSessionRepository<?> sessions;

    @Override
    public void fermerToutes(Compte compte) {
        sessions.findByPrincipalName(compte.getEmail()).keySet().forEach(sessions::deleteById);
    }
}
