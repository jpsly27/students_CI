package org.etudiantsci.domain.models.securite;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

/**
 * Compte de connexion d'une personne : un étudiant (avec son adhésion, voir Etudiant), un membre du bureau, ou les
 * deux à la fois (le président est aussi un étudiant qui paie ses cotisations). Le rôle au bureau donne accès au
 * portail d'administration, après un code reçu par e-mail.
 */
public class Compte {

    private final String id;
    private final String email;
    private String motDePasseHache;
    private String nom;
    private RoleBureau roleBureau;
    private boolean actif;
    private int echecsConnexion;
    private Instant verrouilleJusqua;
    private Instant derniereConnexion;
    private final Instant creeLe;
    /** Adresse confirmée par le lien reçu à l'inscription ; null sinon. */
    private Instant emailConfirmeLe;

    public Compte(String id, String email, String motDePasseHache, String nom, RoleBureau roleBureau, boolean actif,
                  int echecsConnexion, Instant verrouilleJusqua, Instant derniereConnexion, Instant creeLe,
                  Instant emailConfirmeLe) {
        this.id = id;
        this.email = email;
        this.motDePasseHache = motDePasseHache;
        this.nom = nom;
        this.roleBureau = roleBureau;
        this.actif = actif;
        this.echecsConnexion = echecsConnexion;
        this.verrouilleJusqua = verrouilleJusqua;
        this.derniereConnexion = derniereConnexion;
        this.creeLe = creeLe;
        this.emailConfirmeLe = emailConfirmeLe;
    }

    public static Compte creer(String id, String email, String motDePasseHache, String nom, Instant maintenant) {
        return new Compte(id, normaliserEmail(email), motDePasseHache, nom.strip(), null, true, 0, null, null,
                maintenant, null);
    }

    public static String normaliserEmail(String email) {
        return email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
    }

    public boolean isEmailConfirme() {
        return emailConfirmeLe != null;
    }

    /** Compte créé par l'administration ou pour les essais : adresse réputée confirmée. */
    public Compte avecEmailConfirme(Instant maintenant) {
        confirmerEmail(maintenant);
        return this;
    }

    /** Sans effet si l'adresse est déjà confirmée. */
    public void confirmerEmail(Instant maintenant) {
        if (emailConfirmeLe == null) {
            emailConfirmeLe = maintenant;
        }
    }

    public boolean isMembreBureau() {
        return roleBureau != null;
    }

    public void attribuerRole(RoleBureau role) {
        this.roleBureau = role;
    }

    public void retirerRole() {
        this.roleBureau = null;
    }

    public void renommer(String nouveauNom) {
        this.nom = nouveauNom.strip();
    }

    /**
     * Au moins un appareil a été bloqué récemment pour ce compte (indication pour le bureau). Ne bloque pas la
     * connexion : le verrouillage se fait par appareil (VerrouConnexion).
     */
    public boolean estVerrouille(Instant maintenant) {
        return verrouilleJusqua != null && verrouilleJusqua.isAfter(maintenant);
    }

    /** Compte un échec, tous appareils confondus. */
    public void enregistrerEchec(Instant maintenant) {
        echecsConnexion++;
        Duration duree = PolitiqueVerrouillage.apresEchecs(echecsConnexion);
        if (duree != null) {
            verrouilleJusqua = maintenant.plus(duree);
        }
    }

    public void enregistrerConnexion(Instant maintenant) {
        deverrouiller();
        derniereConnexion = maintenant;
    }

    public void changerMotDePasse(String nouveauHache) {
        motDePasseHache = nouveauHache;
        deverrouiller();
    }

    public void deverrouiller() {
        echecsConnexion = 0;
        verrouilleJusqua = null;
    }

    public void desactiver() {
        actif = false;
    }

    public void reactiver() {
        actif = true;
        deverrouiller();
    }

    public String getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasseHache() {
        return motDePasseHache;
    }

    public String getNom() {
        return nom;
    }

    public RoleBureau getRoleBureau() {
        return roleBureau;
    }

    public boolean isActif() {
        return actif;
    }

    public int getEchecsConnexion() {
        return echecsConnexion;
    }

    public Instant getVerrouilleJusqua() {
        return verrouilleJusqua;
    }

    public Instant getDerniereConnexion() {
        return derniereConnexion;
    }

    public Instant getCreeLe() {
        return creeLe;
    }

    public Instant getEmailConfirmeLe() {
        return emailConfirmeLe;
    }
}
