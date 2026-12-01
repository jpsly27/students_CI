package org.etudiantsci.adapters.config;

import org.etudiantsci.domain.models.membres.ParametresAdhesion;
import org.etudiantsci.domain.ports.driven.ParametresAssociation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Réglages de l'association : app.association.nom, app.association.sigle (préfixe des matricules, 2 à 8 lettres) et
 * app.adhesion.validation-bureau. Le sigle ne doit plus changer une fois des matricules attribués : les anciens
 * garderaient l'ancien préfixe.
 */
@Component
public class ParametresAssociationConfig implements ParametresAssociation {

    private final ParametresAdhesion parametres;

    public ParametresAssociationConfig(@Value("${app.association.nom}") String nom,
                                       @Value("${app.association.sigle}") String sigle,
                                       @Value("${app.adhesion.validation-bureau:true}") boolean validationBureau) {
        String prefixe = sigle == null ? "" : sigle.strip().toUpperCase(Locale.ROOT);
        if (!prefixe.matches("[A-Z]{2,8}")) {
            throw new IllegalStateException("app.association.sigle (variable ASSOCIATION_SIGLE) doit contenir 2 à 8 "
                    + "lettres sans accent : c'est le préfixe des matricules.");
        }
        this.parametres = new ParametresAdhesion(nom.strip(), prefixe, validationBureau);
    }

    @Override
    public ParametresAdhesion parametres() {
        return parametres;
    }
}
