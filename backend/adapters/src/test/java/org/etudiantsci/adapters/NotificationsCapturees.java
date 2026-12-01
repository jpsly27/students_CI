package org.etudiantsci.adapters;

import org.etudiantsci.domain.models.membres.Etudiant;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remplace l'envoi d'e-mails : garde le dernier lien, code ou matricule envoyé à chaque adresse.
 */
@TestConfiguration(proxyBeanMethods = false)
public class NotificationsCapturees {

    @Bean
    @Primary
    Capture notificationsCapturees() {
        return new Capture();
    }

    public static class Capture implements NotificationsCompte {

        private final Map<String, String> envois = new ConcurrentHashMap<>();

        @Override
        public void lienReinitialisation(Compte compte, String jeton) {
            envois.put("reinitialisation:" + compte.getEmail(), jeton);
        }

        @Override
        public void confirmationEmail(Compte compte, String codeConfirmation) {
            envois.put("confirmation:" + compte.getEmail(), codeConfirmation);
        }

        @Override
        public void codeConnexion(Compte compte, String code) {
            envois.put("code:" + compte.getEmail(), code);
        }

        @Override
        public void adhesionValidee(Compte compte, Etudiant etudiant) {
            envois.put("matricule:" + compte.getEmail(), etudiant.getMatricule());
        }

        @Override
        public void adhesionRefusee(Compte compte, Etudiant etudiant) {
            envois.put("refus:" + compte.getEmail(), etudiant.getMotifRefus());
        }

        @Override
        public void paiementValide(Compte compte, org.etudiantsci.domain.models.cotisations.Cotisation cotisation,
                                   org.etudiantsci.domain.models.cotisations.Paiement paiement, long reste) {
            envois.put("recu:" + compte.getEmail(), paiement.getNumeroRecu() + "|reste=" + reste);
        }

        @Override
        public void paiementRejete(Compte compte, org.etudiantsci.domain.models.cotisations.Cotisation cotisation,
                                   org.etudiantsci.domain.models.cotisations.Paiement paiement) {
            envois.put("paiementRejete:" + compte.getEmail(), paiement.getMotifRejet());
        }

        /** « REC-2026-00001|reste=5000 ». */
        public String recuPour(String email) {
            return envois.get("recu:" + email);
        }

        public String paiementRejetePour(String email) {
            return envois.get("paiementRejete:" + email);
        }

        public String reinitialisationPour(String email) {
            return envois.get("reinitialisation:" + email);
        }

        public String confirmationPour(String email) {
            return envois.get("confirmation:" + email);
        }

        public String codePour(String email) {
            return envois.get("code:" + email);
        }

        public String matriculePour(String email) {
            return envois.get("matricule:" + email);
        }

        public String refusPour(String email) {
            return envois.get("refus:" + email);
        }
    }
}
