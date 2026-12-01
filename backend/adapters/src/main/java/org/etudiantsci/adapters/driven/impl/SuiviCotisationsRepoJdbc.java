package org.etudiantsci.adapters.driven.impl;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.utils.Recherches;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.Cotisation;
import org.etudiantsci.domain.models.cotisations.StatutSituation;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.ports.driven.SuiviCotisationsRepo;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;

/**
 * Membres ciblés (membres actifs, de l'établissement visé s'il y en a un) croisés avec leurs paiements, en une
 * requête. Le statut de chacun suit Cumul.statut : soldé, en attente de validation, partiel, non payé.
 */
@Component
@RequiredArgsConstructor
public class SuiviCotisationsRepoJdbc implements SuiviCotisationsRepo {

    static final String SITUATIONS = """
            with cibles as (
                select e.compte_id, e.matricule, e.nom, e.prenoms,
                       coalesce(t.sigle, t.nom, e.etablissement_autre) as etablissement
                from etudiant e
                join compte c on c.id = e.compte_id
                left join etablissement t on t.id = e.etablissement_id
                where e.statut = 'ACTIF' and c.actif
                  and (cast(:etablissement as text) is null or e.etablissement_id = :etablissement)
            ), cumuls as (
                select etudiant_id,
                       coalesce(sum(montant) filter (where statut = 'VALIDE'), 0) as verse,
                       coalesce(sum(montant) filter (where statut = 'DECLARE'), 0) as en_attente,
                       max(traite_le) filter (where statut = 'VALIDE') as dernier
                from paiement where cotisation_id = :cotisation group by etudiant_id
            ), situations as (
                select ci.*, coalesce(cu.verse, 0) as verse, coalesce(cu.en_attente, 0) as en_attente, cu.dernier,
                       greatest(:montant - coalesce(cu.verse, 0), 0) as reste,
                       case when coalesce(cu.verse, 0) >= :montant then 'SOLDE'
                            when coalesce(cu.en_attente, 0) > 0 then 'EN_ATTENTE'
                            when coalesce(cu.verse, 0) > 0 then 'PARTIEL'
                            else 'NON_PAYE' end as statut
                from cibles ci left join cumuls cu on cu.etudiant_id = ci.compte_id
            )
            """;

    private final NamedParameterJdbcTemplate jdbc;
    private final EntityManager entityManager;

    @Override
    public Suivi.Totaux totaux(Cotisation cotisation) {
        entityManager.flush();
        MapSqlParameterSource params = parametres(cotisation);
        Suivi.Totaux parMembre = jdbc.queryForObject(SITUATIONS + """
                select count(*) as cibles, coalesce(sum(reste), 0) as reste,
                       count(*) filter (where statut = 'SOLDE') as soldes,
                       count(*) filter (where statut = 'PARTIEL') as partiels,
                       count(*) filter (where statut = 'EN_ATTENTE') as en_attente,
                       count(*) filter (where statut = 'NON_PAYE') as non_payes
                from situations
                """, params, (l, n) -> new Suivi.Totaux(l.getLong("cibles"), l.getLong("cibles") * cotisation.getMontant(),
                0, l.getLong("reste"), l.getLong("soldes"), l.getLong("partiels"), l.getLong("en_attente"),
                l.getLong("non_payes"), 0, 0));
        return jdbc.queryForObject("""
                select coalesce(sum(montant) filter (where statut = 'VALIDE'), 0) as encaisse,
                       count(*) filter (where statut = 'DECLARE') as paiements_en_attente,
                       coalesce(sum(montant) filter (where statut = 'DECLARE'), 0) as montant_en_attente
                from paiement where cotisation_id = :cotisation
                """, params, (l, n) -> new Suivi.Totaux(parMembre.cibles(), parMembre.attendu(), l.getLong("encaisse"),
                parMembre.resteAPercevoir(), parMembre.soldes(), parMembre.partiels(), parMembre.enAttente(),
                parMembre.nonPayes(), l.getLong("paiements_en_attente"), l.getLong("montant_en_attente")));
    }

    @Override
    public Page<Suivi.SituationMembre> situations(Cotisation cotisation, Suivi.FiltreSituations filtre,
                                                  Pagination pagination) {
        entityManager.flush();
        String conditions = """
                 where (cast(:statut as text) is null or statut = :statut)
                   and (cast(:recherche as text) is null or lower(nom) like :recherche or lower(prenoms) like :recherche
                        or lower(prenoms || ' ' || nom) like :recherche or lower(matricule) like :recherche)
                """;
        MapSqlParameterSource params = parametres(cotisation)
                .addValue("statut", filtre.statut() == null ? null : filtre.statut().name())
                .addValue("recherche", Recherches.motif(filtre.recherche()))
                .addValue("limite", pagination.taille())
                .addValue("decalage", (long) pagination.page() * pagination.taille());
        List<Suivi.SituationMembre> elements = jdbc.query(SITUATIONS + "select * from situations" + conditions
                + " order by nom, prenoms limit :limite offset :decalage", params, (l, n) -> {
            Timestamp dernier = l.getTimestamp("dernier");
            return new Suivi.SituationMembre(l.getString("compte_id"), l.getString("matricule"), l.getString("nom"),
                    l.getString("prenoms"), l.getString("etablissement"), l.getLong("verse"), l.getLong("en_attente"),
                    l.getLong("reste"), StatutSituation.valueOf(l.getString("statut")),
                    dernier == null ? null : dernier.toInstant());
        });
        Long total = jdbc.queryForObject(SITUATIONS + "select count(*) from situations" + conditions, params, Long.class);
        return new Page<>(elements, total == null ? 0 : total, pagination.page(), pagination.taille());
    }

    private static MapSqlParameterSource parametres(Cotisation cotisation) {
        return new MapSqlParameterSource("cotisation", cotisation.getId())
                .addValue("etablissement", cotisation.getEtablissementId())
                .addValue("montant", cotisation.getMontant());
    }
}
