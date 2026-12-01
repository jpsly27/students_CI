package org.etudiantsci.domain.services;

import org.etudiantsci.domain.ddd.DomaineService;
import org.etudiantsci.domain.exceptions.AccesRefuseException;
import org.etudiantsci.domain.exceptions.CodeInvalideException;
import org.etudiantsci.domain.exceptions.CompteVerrouilleException;
import org.etudiantsci.domain.exceptions.DonneesInvalidesException;
import org.etudiantsci.domain.exceptions.IdentifiantsInvalidesException;
import org.etudiantsci.domain.exceptions.RegleMetierException;
import org.etudiantsci.domain.models.audit.ActionAudit;
import org.etudiantsci.domain.models.audit.EvenementAudit;
import org.etudiantsci.domain.models.commun.Erreurs;
import org.etudiantsci.domain.models.commun.TypeIdentifiant;
import org.etudiantsci.domain.models.commun.Valeurs;
import org.etudiantsci.domain.models.membres.Matricule;
import org.etudiantsci.domain.models.securite.Acteur;
import org.etudiantsci.domain.models.securite.CodeConnexion;
import org.etudiantsci.domain.models.securite.Compte;
import org.etudiantsci.domain.models.securite.JetonReinitialisation;
import org.etudiantsci.domain.models.securite.PolitiqueMotDePasse;
import org.etudiantsci.domain.models.securite.ResultatConnexion;
import org.etudiantsci.domain.models.securite.VerrouConnexion;
import org.etudiantsci.domain.ports.driven.CodeConnexionRepo;
import org.etudiantsci.domain.ports.driven.CompteRepo;
import org.etudiantsci.domain.ports.driven.EtudiantRepo;
import org.etudiantsci.domain.ports.driven.GenerateurIdentifiants;
import org.etudiantsci.domain.ports.driven.HacheurMotDePasse;
import org.etudiantsci.domain.ports.driven.JetonReinitialisationRepo;
import org.etudiantsci.domain.ports.driven.JournalAuditRepo;
import org.etudiantsci.domain.ports.driven.NotificationsCompte;
import org.etudiantsci.domain.ports.driven.SessionsComptes;
import org.etudiantsci.domain.ports.driven.VerrousConnexionRepo;
import org.etudiantsci.domain.ports.driver.AuthentificationPort;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Connexions, code du bureau et mots de passe.
 * <p>
 * L'identifiant est une adresse e-mail (avec « @ ») ou un matricule. Chaque échec est compté pour l'identifiant
 * saisi ET l'origine (IP) de la tentative : le verrouillage progressif ne bloque que cette origine et s'applique de
 * la même façon aux identifiants inconnus (la réponse ne révèle pas quels comptes existent). Chaque échec sur un
 * compte existant est journalisé.
 * <p>
 * Les membres du bureau reçoivent ensuite un code à 6 chiffres par e-mail : la session n'est ouverte qu'avec lui.
 */
@DomaineService
public class AuthentificationService implements AuthentificationPort {

    static final Duration VALIDITE_LIEN = Duration.ofMinutes(30);
    static final int LIENS_PAR_HEURE = 3;
    static final int CODES_PAR_HEURE = 5;
    /** Les échecs plus anciens sont oubliés. */
    static final Duration MEMOIRE_ECHECS = Duration.ofDays(1);

    private final CompteRepo compteRepo;
    private final EtudiantRepo etudiantRepo;
    private final JetonReinitialisationRepo jetonRepo;
    private final CodeConnexionRepo codeRepo;
    private final HacheurMotDePasse hacheur;
    private final NotificationsCompte notifications;
    private final JournalAuditRepo journal;
    private final GenerateurIdentifiants identifiants;
    private final VerrousConnexionRepo verrous;
    private final SessionsComptes sessions;
    private final Clock horloge;
    private final SecureRandom aleatoire = new SecureRandom();
    private volatile String hacheLeurre;

    public AuthentificationService(CompteRepo compteRepo, EtudiantRepo etudiantRepo,
                                   JetonReinitialisationRepo jetonRepo, CodeConnexionRepo codeRepo,
                                   HacheurMotDePasse hacheur, NotificationsCompte notifications,
                                   JournalAuditRepo journal, GenerateurIdentifiants identifiants,
                                   VerrousConnexionRepo verrous, SessionsComptes sessions, Clock horloge) {
        this.compteRepo = compteRepo;
        this.etudiantRepo = etudiantRepo;
        this.jetonRepo = jetonRepo;
        this.codeRepo = codeRepo;
        this.hacheur = hacheur;
        this.notifications = notifications;
        this.journal = journal;
        this.identifiants = identifiants;
        this.verrous = verrous;
        this.sessions = sessions;
        this.horloge = horloge;
    }

    @Override
    public ResultatConnexion connecter(String identifiant, String motDePasse, String origine) {
        Compte compte = verifierIdentifiants(identifiant, motDePasse, origine);
        exigerActif(compte);
        Instant maintenant = horloge.instant();
        if (compte.isMembreBureau()) {
            envoyerCode(compte, maintenant);
            return new ResultatConnexion.CodeRequis(compte.getId(), ResultatConnexion.masquer(compte.getEmail()));
        }
        ouvrir(compte, maintenant);
        return new ResultatConnexion.Connecte(compte);
    }

    @Override
    public Compte verifierCode(String compteId, String code) {
        Instant maintenant = horloge.instant();
        RegleMetierException expire = new RegleMetierException("CODE_EXPIRE",
                "Ce code n'est plus valable : reconnectez-vous pour en recevoir un nouveau.");
        Compte compte = compteRepo.trouverParId(compteId).filter(Compte::isMembreBureau).orElseThrow(() -> expire);
        exigerActif(compte);
        CodeConnexion attendu = codeRepo.dernierNonUtilise(compteId)
                .filter(c -> c.estValide(maintenant))
                .orElseThrow(() -> expire);
        if (!attendu.correspond(code)) {
            CodeConnexion apres = attendu.apresEchec();
            codeRepo.enregistrer(apres);
            tracer(maintenant, Acteur.de(compte), ActionAudit.CODE_CONNEXION_ECHOUE, compte,
                    Valeurs.de("essaisRestants", apres.essaisRestants()));
            throw new CodeInvalideException(apres.essaisRestants());
        }
        codeRepo.enregistrer(attendu.utilise(maintenant));
        ouvrir(compte, maintenant);
        return compte;
    }

    @Override
    public void renvoyerCode(String compteId) {
        Compte compte = compteRepo.trouverParId(compteId)
                .filter(Compte::isMembreBureau)
                .orElseThrow(() -> new RegleMetierException("CODE_EXPIRE",
                        "Reconnectez-vous pour recevoir un nouveau code."));
        exigerActif(compte);
        envoyerCode(compte, horloge.instant());
    }

    @Override
    public void demanderReinitialisation(String identifiant) {
        trouverCompte(identifiant)
                .filter(Compte::isActif)
                .ifPresent(this::envoyerLien);
    }

    @Override
    public void reinitialiserMotDePasse(String jeton, String nouveauMotDePasse) {
        Erreurs erreurs = new Erreurs();
        PolitiqueMotDePasse.verifier(nouveauMotDePasse, "motDePasse", erreurs);
        erreurs.verifier();

        Instant maintenant = horloge.instant();
        RegleMetierException lienInvalide = new RegleMetierException("LIEN_INVALIDE",
                "Ce lien n'est plus valide. Demandez un nouveau lien de réinitialisation.");
        JetonReinitialisation lien = jetonRepo.trouverParHache(JetonReinitialisation.empreinte(jeton))
                .filter(j -> j.estValide(maintenant))
                .orElseThrow(() -> lienInvalide);
        Compte compte = compteRepo.trouverParId(lien.compteId())
                .filter(Compte::isActif)
                .orElseThrow(() -> lienInvalide);

        compte.changerMotDePasse(hacheur.hacher(nouveauMotDePasse));
        compteRepo.enregistrer(compte);
        jetonRepo.enregistrer(lien.utilise(maintenant));
        // Les autres liens tombent, chaque appareil est libéré et toute session ouverte (volée ou oubliée) est fermée.
        jetonRepo.invaliderPour(compte.getId(), maintenant);
        libererAppareils(compte);
        sessions.fermerToutes(compte);
        tracer(maintenant, Acteur.de(compte), ActionAudit.MOT_DE_PASSE_REINITIALISE, compte, null);
    }

    @Override
    public void changerMotDePasse(String compteId, String actuel, String nouveau) {
        Compte compte = compteRepo.trouverParId(compteId).orElseThrow(IdentifiantsInvalidesException::new);
        exigerActif(compte);
        if (!hacheur.correspond(actuel == null ? "" : actuel, compte.getMotDePasseHache())) {
            throw DonneesInvalidesException.champ("actuel", "Mot de passe actuel incorrect.");
        }
        Erreurs erreurs = new Erreurs();
        PolitiqueMotDePasse.verifier(nouveau, "nouveau", erreurs);
        erreurs.si(nouveau != null && nouveau.equals(actuel), "nouveau", "Choisissez un mot de passe différent de l'actuel.");
        erreurs.verifier();
        compte.changerMotDePasse(hacheur.hacher(nouveau));
        compteRepo.enregistrer(compte);
        jetonRepo.invaliderPour(compte.getId(), horloge.instant());
        tracer(horloge.instant(), Acteur.de(compte), ActionAudit.MOT_DE_PASSE_MODIFIE, compte, null);
    }

    private void ouvrir(Compte compte, Instant maintenant) {
        compte.enregistrerConnexion(maintenant);
        compteRepo.enregistrer(compte);
        tracer(maintenant, Acteur.de(compte), ActionAudit.CONNEXION, compte,
                compte.isMembreBureau() ? Valeurs.de("role", compte.getRoleBureau().name()) : null);
    }

    private void envoyerCode(Compte compte, Instant maintenant) {
        if (codeRepo.envoyesDepuis(compte.getId(), maintenant.minus(Duration.ofHours(1))) >= CODES_PAR_HEURE) {
            throw new RegleMetierException("TROP_DE_CODES",
                    "Trop de codes envoyés à ce compte en une heure. Réessayez plus tard.");
        }
        String code = "%06d".formatted(aleatoire.nextInt(1_000_000));
        codeRepo.invaliderPour(compte.getId(), maintenant);
        codeRepo.enregistrer(CodeConnexion.nouveau(identifiants.nouveau(TypeIdentifiant.CODE_CONNEXION),
                compte.getId(), code, maintenant));
        notifications.codeConnexion(compte, code);
    }

    private void envoyerLien(Compte compte) {
        Instant maintenant = horloge.instant();
        // Pas d'annulation des liens précédents (des demandes en boucle empêcheraient sinon le titulaire de s'en
        // servir) et pas plus de LIENS_PAR_HEURE e-mails par heure : au-delà, la demande est ignorée sans le dire.
        if (jetonRepo.envoyesDepuis(compte.getId(), maintenant.minus(Duration.ofHours(1)), VALIDITE_LIEN)
                >= LIENS_PAR_HEURE) {
            return;
        }
        byte[] octets = new byte[32];
        aleatoire.nextBytes(octets);
        String jeton = Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
        jetonRepo.enregistrer(new JetonReinitialisation(identifiants.nouveau(TypeIdentifiant.JETON_REINITIALISATION),
                compte.getId(), JetonReinitialisation.empreinte(jeton), maintenant.plus(VALIDITE_LIEN), null));
        notifications.lienReinitialisation(compte, jeton);
        tracer(maintenant, Acteur.de(compte), ActionAudit.REINITIALISATION_DEMANDEE, compte, null);
    }

    /** « @ » : adresse e-mail ; sinon matricule (saisie remise en forme). */
    static String normaliserIdentifiant(String identifiant) {
        String saisi = identifiant == null ? "" : identifiant.strip();
        return saisi.contains("@") ? Compte.normaliserEmail(saisi) : Matricule.normaliser(saisi);
    }

    private Optional<Compte> trouverCompte(String identifiant) {
        String normalise = normaliserIdentifiant(identifiant);
        if (normalise.contains("@")) {
            return compteRepo.trouverParEmail(normalise);
        }
        if (!Matricule.estValide(normalise)) {
            return Optional.empty();
        }
        return etudiantRepo.trouverParMatricule(normalise).flatMap(e -> compteRepo.trouverParId(e.getCompteId()));
    }

    /**
     * Vérifie identifiant et mot de passe. Une origine verrouillée est refusée avant tout calcul, que le compte existe
     * ou non ; un échec est compté pour l'identifiant et l'origine, et sur le compte s'il existe.
     */
    private Compte verifierIdentifiants(String identifiant, String motDePasse, String origine) {
        Instant maintenant = horloge.instant();
        String saisi = motDePasse == null ? "" : motDePasse;
        String normalise = normaliserIdentifiant(identifiant);
        String cle = VerrouConnexion.cle(normalise, origine);
        VerrouConnexion verrou = verrous.trouver(cle)
                .orElseGet(() -> VerrouConnexion.nouveau(cle, VerrouConnexion.empreinteIdentifiant(normalise)));
        if (verrou.estVerrouille(maintenant)) {
            throw new CompteVerrouilleException(verrou.verrouilleJusqua());
        }
        Optional<Compte> trouve = trouverCompte(normalise);
        if (trouve.isEmpty()) {
            // Même coût de calcul qu'un compte existant : la durée de réponse ne révèle pas les comptes connus.
            hacheur.correspond(saisi, hacheLeurre());
            throw echec(verrou, null, maintenant);
        }
        Compte compte = trouve.get();
        if (!hacheur.correspond(saisi, compte.getMotDePasseHache())) {
            throw echec(verrou, compte, maintenant);
        }
        if (verrou.echecs() > 0) {
            verrous.supprimer(cle);
        }
        return compte;
    }

    /** Compte l'échec ; renvoie l'erreur à lever : verrouillage si cet échec le déclenche, identifiants invalides sinon. */
    private RuntimeException echec(VerrouConnexion verrou, Compte compte, Instant maintenant) {
        VerrouConnexion apres = verrou.apresEchec(maintenant);
        verrous.purger(maintenant.minus(MEMOIRE_ECHECS));
        verrous.enregistrer(apres);
        if (compte != null) {
            compte.enregistrerEchec(maintenant);
            compteRepo.enregistrer(compte);
            tracer(maintenant, Acteur.de(compte), ActionAudit.CONNEXION_ECHOUEE, compte,
                    Valeurs.de("echecsConsecutifs", apres.echecs()));
            if (apres.estVerrouille(maintenant)) {
                tracer(maintenant, Acteur.SYSTEME, ActionAudit.COMPTE_VERROUILLE, compte,
                        Valeurs.de("echecsConsecutifs", apres.echecs(), "jusqua", apres.verrouilleJusqua()));
            }
        }
        return apres.estVerrouille(maintenant)
                ? new CompteVerrouilleException(apres.verrouilleJusqua())
                : new IdentifiantsInvalidesException();
    }

    /** Libère les appareils bloqués pour l'adresse e-mail et pour le matricule du compte. */
    private void libererAppareils(Compte compte) {
        verrous.supprimerPourIdentifiant(VerrouConnexion.empreinteIdentifiant(compte.getEmail()));
        etudiantRepo.trouverParCompte(compte.getId())
                .filter(e -> e.getMatricule() != null)
                .ifPresent(e -> verrous.supprimerPourIdentifiant(VerrouConnexion.empreinteIdentifiant(e.getMatricule())));
    }

    private static void exigerActif(Compte compte) {
        if (!compte.isActif()) {
            throw new AccesRefuseException("COMPTE_DESACTIVE",
                    "Ce compte est désactivé. Contactez le bureau de l'association.");
        }
    }

    private String hacheLeurre() {
        if (hacheLeurre == null) {
            hacheLeurre = hacheur.hacher("leurre-" + UUID.randomUUID());
        }
        return hacheLeurre;
    }

    private void tracer(Instant date, Acteur acteur, ActionAudit action, Compte cible, Map<String, Object> details) {
        journal.enregistrer(EvenementAudit.de(date, acteur, action, "compte", cible.getId(), cible.getEmail(), null,
                details));
    }
}
