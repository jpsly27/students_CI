package org.etudiantsci.adapters.driven.impl;

import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.JournalAuditRepository;
import org.etudiantsci.adapters.entities.JournalAuditEntity;
import org.etudiantsci.adapters.utils.AdresseIp;
import org.etudiantsci.adapters.utils.Recherches;
import org.etudiantsci.domain.models.audit.EntreeJournal;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.audit.FiltreJournal;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JournalAuditRepoImpl implements JournalAuditRepo {

    private static final TypeReference<Map<String, Object>> CARTE = new TypeReference<>() {
    };

    private final JournalAuditRepository journalRepository;
    private final ObjectMapper json;
    private final GenerateurIdentifiants identifiants;

    @Override
    public void enregistrer(EvenementAudit evenement) {
        JournalAuditEntity e = new JournalAuditEntity();
        e.setId(evenement.id() != null ? evenement.id() : identifiants.nouveau(TypeIdentifiant.JOURNAL_AUDIT));
        e.setSurvenuLe(evenement.date());
        e.setActeurId(evenement.acteur().id());
        e.setActeurLibelle(evenement.acteur().libelle());
        e.setAction(evenement.action());
        e.setTypeCible(evenement.typeCible());
        e.setIdCible(evenement.idCible());
        e.setLibelleCible(evenement.libelleCible());
        e.setAvant(evenement.avant() == null ? null : json.writeValueAsString(evenement.avant()));
        e.setApres(evenement.apres() == null ? null : json.writeValueAsString(evenement.apres()));
        e.setIp(AdresseIp.requeteCouranteTronquee());
        journalRepository.save(e);
    }

    @Override
    public Page<EntreeJournal> rechercher(FiltreJournal filtre, Pagination pagination) {
        // Bornes toujours renseignées : PostgreSQL ne sait pas typer une date nulle dans « :du is null ».
        Instant du = filtre.du() == null ? Instant.EPOCH : filtre.du().atStartOfDay().toInstant(ZoneOffset.UTC);
        Instant au = filtre.au() == null ? Instant.parse("9999-01-01T00:00:00Z")
                : filtre.au().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        var resultats = journalRepository.rechercher(filtre.action(), du, au, Recherches.motif(filtre.recherche()),
                PageRequest.of(pagination.page(), pagination.taille()));
        return new Page<>(resultats.getContent().stream().map(this::entree).toList(),
                resultats.getTotalElements(), pagination.page(), pagination.taille());
    }

    private EntreeJournal entree(JournalAuditEntity e) {
        EvenementAudit evenement = new EvenementAudit(e.getId(), e.getSurvenuLe(),
                new Acteur(e.getActeurId(), e.getActeurLibelle()), e.getAction(), e.getTypeCible(), e.getIdCible(),
                e.getLibelleCible(), lire(e.getAvant()), lire(e.getApres()));
        return new EntreeJournal(evenement, e.getIp());
    }

    private Map<String, Object> lire(String contenu) {
        return contenu == null ? null : json.readValue(contenu, CARTE);
    }
}
