package org.etudiantsci.domain.ports.driver;

import org.etudiantsci.domain.models.membres.SaisieInscription;
import org.etudiantsci.domain.models.securite.Compte;

/**
 * Inscription d'un étudiant : compte + fiche d'adhérent en attente, lien de confirmation envoyé par e-mail.
 */
public interface InscriptionPort {

    Compte inscrire(SaisieInscription saisie);
}
