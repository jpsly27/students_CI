package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.CotisationRepository;
import org.etudiantsci.adapters.entities.CotisationEntity;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.MoyenPaiement;
import org.etudiantsci.domain.models.cotisations.StatutCotisation;
import org.etudiantsci.domain.ports.driven.CotisationRepo;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CotisationRepoImpl implements CotisationRepo {

    private static final TypeReference<List<MoyenPaiement>> MOYENS = new TypeReference<>() {
    };

    private final CotisationRepository cotisationRepository;
    private final ObjectMapper json;

    @Override
    public Cotisation enregistrer(Cotisation c) {
        CotisationEntity e = new CotisationEntity();
        e.setId(c.getId());
        e.setLibelle(c.getLibelle());
        e.setDescription(c.getDescription());
        e.setMontant(c.getMontant());
        e.setEcheance(c.getEcheance());
        e.setType(c.getType());
        e.setVersementsMultiples(c.isVersementsMultiples());
        e.setEtablissementId(c.getEtablissementId());
        e.setMoyens(json.writeValueAsString(c.getMoyens()));
        e.setStatut(c.getStatut());
        e.setCreeLe(c.getCreeLe());
        e.setCreePar(c.getCreePar());
        e.setClotureeLe(c.getClotureeLe());
        e.setMensualite(c.getMensualite());
        e.setPremierMois(c.getPremierMois() == null ? null : c.getPremierMois().atDay(1));
        e.setNombreMois(c.getNombreMois());
        return domaine(cotisationRepository.save(e));
    }

    @Override
    public Optional<Cotisation> trouverParId(String id) {
        return id == null ? Optional.empty() : cotisationRepository.findById(id).map(this::domaine);
    }

    @Override
    public List<Cotisation> lister(StatutCotisation statut) {
        return (statut == null ? cotisationRepository.findAllByOrderByCreeLeDesc()
                : cotisationRepository.findByStatutOrderByCreeLeDesc(statut)).stream().map(this::domaine).toList();
    }

    private Cotisation domaine(CotisationEntity e) {
        return new Cotisation(e.getId(), e.getLibelle(), e.getDescription(), e.getMontant(), e.getEcheance(), e.getType(),
                e.isVersementsMultiples(), e.getEtablissementId(), json.readValue(e.getMoyens(), MOYENS), e.getStatut(),
                e.getCreeLe(), e.getCreePar(), e.getClotureeLe(), e.getMensualite(),
                e.getPremierMois() == null ? null : YearMonth.from(e.getPremierMois()), e.getNombreMois());
    }
}
