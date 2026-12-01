package org.etudiantsci.domain.models.cotisations;

import org.etudiantsci.domain.models.commun.Erreurs;

/**
 * Un moyen de paiement d'une cotisation : un lien de paiement (Wave) que le portail ouvre, ou un numéro / code
 * marchand avec ses instructions (Orange Money, Free Money), ou les deux.
 *
 * @param lien https uniquement (jamais javascript: ni http:)
 */
public record MoyenPaiement(TypeMoyen type, String lien, String numero, String instructions) {

    public static final int MAX_PAR_COTISATION = 4;

    public MoyenPaiement {
        lien = Erreurs.nettoyer(lien);
        numero = Erreurs.nettoyer(numero);
        instructions = Erreurs.nettoyer(instructions);
    }

    /** prefixe : « moyens.0 » pour les erreurs du premier moyen. */
    public void verifier(Erreurs erreurs, String prefixe) {
        erreurs.obligatoire(type, prefixe + ".type")
                .longueurMax(lien, prefixe + ".lien", 500)
                .longueurMax(numero, prefixe + ".numero", 40)
                .longueurMax(instructions, prefixe + ".instructions", 300)
                .si(lien != null && !lien.matches("(?i)^https://[^\\s]+$"), prefixe + ".lien",
                        "Lien attendu en https://, par exemple celui de votre compte Wave Business.")
                .si(lien == null && numero == null, prefixe + ".numero",
                        "Indiquez un lien de paiement ou un numéro / code marchand.");
    }
}
