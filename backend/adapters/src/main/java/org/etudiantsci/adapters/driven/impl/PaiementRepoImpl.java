package org.etudiantsci.adapters.driven.impl;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.etudiantsci.adapters.driven.repository.PaiementRepository;
import org.etudiantsci.adapters.entities.PaiementEntity;
import org.etudiantsci.adapters.utils.Recherches;
import org.etudiantsci.domain.models.commun.Page;
import org.etudiantsci.domain.models.commun.Pagination;
import org.etudiantsci.domain.models.cotisations.Cumul;
import org.etudiantsci.domain.models.cotisations.Paiement;
import org.etudiantsci.domain.models.cotisations.StatutPaiement;
import org.etudiantsci.domain.models.cotisations.Suivi;
import org.etudiantsci.domain.models.cotisations.TypeMoyen;
import org.etudiantsci.domain.ports.driven.PaiementRepo;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Écritures par JPA (verrou optimiste) ; lectures détaillées en SQL, après avoir envoyé à la base les écritures de
 * la transaction en cours (flush).
 */
@Component
@RequiredArgsConstructor
public class PaiementRepoImpl implements PaiementRepo {

    static final String SELECTION = """
            select p.id, p.cotisation_id, p.etudiant_id, p.montant, p.moyen, p.numero_payeur, p.reference, p.statut,
                   p.declare_le, p.declare_par, p.traite_le, p.traite_par, p.motif_rejet, p.numero_recu, p.version,
                   co.libelle as cotisation_libelle, co.montant as cotisation_montant,
                   e.prenoms || ' ' || e.nom as etudiant_nom, e.matricule, tp.nom as traite_par_nom
            from paiement p
            join cotisation co on co.id = p.cotisation_id
            join etudiant e on e.compte_id = p.etudiant_id
            left join compte tp on tp.id = p.traite_par
            """;

    private static final RowMapper<Suivi.PaiementDetaille> DETAIL = (l, n) -> new Suivi.PaiementDetaille(
            new Paiement(l.getString("id"), l.getString("cotisation_id"), l.getString("etudiant_id"), l.getLong("montant"),
                    TypeMoyen.valueOf(l.getString("moyen")), l.getString("numero_payeur"), l.getString("reference"),
                    StatutPaiement.valueOf(l.getString("statut")), instant(l.getTimestamp("declare_le")),
                    l.getString("declare_par"), instant(l.getTimestamp("traite_le")), l.getString("traite_par"),
                    l.getString("motif_rejet"), l.getString("numero_recu"), l.getLong("version")),
            l.getString("cotisation_libelle"), l.getLong("cotisation_montant"), l.getString("etudiant_nom"),
            l.getString("matricule"), l.getString("traite_par_nom"));

    private final PaiementRepository paiementRepository;
    private final NamedParameterJdbcTemplate jdbc;
    private final EntityManager entityManager;

    @Override
    public Paiement enregistrer(Paiement paiement) {
        PaiementEntity enregistre = paiementRepository.save(PaiementEntity.toEntity(paiement));
        // Vérifie le verrou optimiste tout de suite : un conflit devient un 409, pas une erreur au commit.
        paiementRepository.flush();
        return enregistre.toDomain();
    }

    @Override
    public Optional<Paiement> trouverParId(String id) {
        return id == null ? Optional.empty() : paiementRepository.findById(id).map(PaiementEntity::toDomain);
    }

    @Override
    public Optional<Suivi.PaiementDetaille> detail(String id) {
        entityManager.flush();
        return jdbc.query(SELECTION + " where p.id = :id", new MapSqlParameterSource("id", id), DETAIL).stream().findFirst();
    }

    @Override
    public boolean referenceDeclaree(TypeMoyen moyen, String reference) {
        return paiementRepository.existsByMoyenAndReferenceAndStatutNot(moyen, reference, StatutPaiement.REJETE);
    }

    @Override
    public Cumul cumul(String cotisationId, String etudiantId) {
        entityManager.flush();
        return jdbc.queryForObject("""
                        select coalesce(sum(montant) filter (where statut = 'VALIDE'), 0) as valide,
                               coalesce(sum(montant) filter (where statut = 'DECLARE'), 0) as declare
                        from paiement where cotisation_id = :cotisation and etudiant_id = :etudiant
                        """, new MapSqlParameterSource("cotisation", cotisationId).addValue("etudiant", etudiantId),
                (l, n) -> new Cumul(l.getLong("valide"), l.getLong("declare")));
    }

    @Override
    public List<Suivi.PaiementDetaille> paiementsDe(String cotisationId, String etudiantId) {
        entityManager.flush();
        return jdbc.query(SELECTION + " where p.cotisation_id = :cotisation and p.etudiant_id = :etudiant "
                        + "order by p.declare_le desc",
                new MapSqlParameterSource("cotisation", cotisationId).addValue("etudiant", etudiantId), DETAIL);
    }

    @Override
    public boolean existePour(String cotisationId) {
        return paiementRepository.existsByCotisationIdAndStatutNot(cotisationId, StatutPaiement.REJETE);
    }

    @Override
    public Set<String> cotisationsPayeesPar(String etudiantId) {
        return paiementRepository.cotisationsPayeesPar(etudiantId);
    }

    @Override
    public Page<Suivi.PaiementDetaille> rechercher(Suivi.FiltrePaiements filtre, Pagination pagination) {
        entityManager.flush();
        String conditions = """
                 where (cast(:statut as text) is null or p.statut = :statut)
                   and (cast(:cotisation as text) is null or p.cotisation_id = :cotisation)
                   and (cast(:recherche as text) is null or lower(e.nom) like :recherche or lower(e.prenoms) like :recherche
                        or lower(e.prenoms || ' ' || e.nom) like :recherche or lower(e.matricule) like :recherche
                        or lower(p.reference) like :recherche)
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("statut", filtre.statut() == null ? null : filtre.statut().name())
                .addValue("cotisation", filtre.cotisationId())
                .addValue("recherche", Recherches.motif(filtre.recherche()))
                .addValue("limite", pagination.taille())
                .addValue("decalage", (long) pagination.page() * pagination.taille());
        String ordre = filtre.statut() == StatutPaiement.DECLARE ? " order by p.declare_le asc"
                : " order by coalesce(p.traite_le, p.declare_le) desc";
        List<Suivi.PaiementDetaille> elements = jdbc.query(SELECTION + conditions + ordre
                + " limit :limite offset :decalage", params, DETAIL);
        Long total = jdbc.queryForObject("select count(*) from paiement p join etudiant e on e.compte_id = p.etudiant_id"
                + conditions, params, Long.class);
        return new Page<>(elements, total == null ? 0 : total, pagination.page(), pagination.taille());
    }

    private static Instant instant(Timestamp t) {
        return t == null ? null : t.toInstant();
    }
}
