package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.models.membres.Etablissement;
import org.etudiantsci.domain.models.membres.ParametresAdhesion;
import org.etudiantsci.domain.ports.driven.EtablissementRepo;
import org.etudiantsci.domain.ports.driven.ParametresAssociation;
import org.etudiantsci.domain.ports.driver.ReferentielsPort;

import java.util.List;

@DomaineService
public class ReferentielsService implements ReferentielsPort {

    private final EtablissementRepo etablissementRepo;
    private final ParametresAssociation association;

    public ReferentielsService(EtablissementRepo etablissementRepo, ParametresAssociation association) {
        this.etablissementRepo = etablissementRepo;
        this.association = association;
    }

    @Override
    public List<Etablissement> etablissements() {
        return etablissementRepo.actifs();
    }

    @Override
    public ParametresAdhesion parametres() {
        return association.parametres();
    }
}
