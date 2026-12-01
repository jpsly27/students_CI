package org.etudiantsci.domain.models.commun;

/**
 * Préfixe de l'identifiant technique de chaque type d'enregistrement. Un type « nommé » reprend les 3 premières
 * lettres de son nom (CPT-KOU-7K2) ; les autres n'ont qu'une partie aléatoire plus longue (JOU-7KQ2M9XA).
 * Le matricule de l'étudiant est autre chose : un numéro d'adhésion lisible (voir Matricule).
 */
public enum TypeIdentifiant {

    COMPTE("CPT", true),
    ETABLISSEMENT("ETA", true),
    JETON_REINITIALISATION("JET", false),
    CODE_CONNEXION("COD", false),
    JOURNAL_AUDIT("JOU", false),
    COTISATION("COT", true),
    PAIEMENT("PAI", false);

    private final String prefixe;
    private final boolean nomme;

    TypeIdentifiant(String prefixe, boolean nomme) {
        this.prefixe = prefixe;
        this.nomme = nomme;
    }

    public String getPrefixe() {
        return prefixe;
    }

    public boolean isNomme() {
        return nomme;
    }
}
