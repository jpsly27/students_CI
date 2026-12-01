package org.etudiantsci.domain.models.commun;

/**
 * Page demandée (0 = première), taille bornée pour éviter les listes démesurées.
 */
public record Pagination(int page, int taille) {

    public static final int TAILLE_MAX = 100;

    public Pagination {
        page = Math.max(page, 0);
        taille = taille <= 0 ? 20 : Math.min(taille, TAILLE_MAX);
    }
}
