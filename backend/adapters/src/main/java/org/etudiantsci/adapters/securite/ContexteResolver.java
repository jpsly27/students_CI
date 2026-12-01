package org.etudiantsci.adapters.securite;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.domain.models.securite.ContexteBureau;
import org.etudiantsci.domain.models.securite.ContexteEtudiant;
import org.etudiantsci.domain.ports.driver.AccesPort;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Injecte ContexteEtudiant ou ContexteBureau dans les contrôleurs, relus en base à chaque requête : le compte ne
 * vient jamais d'un paramètre de la requête.
 */
@Component
@RequiredArgsConstructor
public class ContexteResolver implements HandlerMethodArgumentResolver {

    private final AccesPort acces;

    @Override
    public boolean supportsParameter(MethodParameter parametre) {
        return parametre.getParameterType() == ContexteEtudiant.class || parametre.getParameterType() == ContexteBureau.class;
    }

    @Override
    public Object resolveArgument(MethodParameter parametre, ModelAndViewContainer mavContainer,
                                  NativeWebRequest requete, WebDataBinderFactory binderFactory) {
        CompteConnecte connecte = SessionsAuthentification.compteConnecte();
        if (connecte == null) {
            throw new AuthenticationCredentialsNotFoundException("Non connecté");
        }
        return parametre.getParameterType() == ContexteEtudiant.class
                ? acces.contexteEtudiant(connecte.id())
                : acces.contexteBureau(connecte.id());
    }
}
