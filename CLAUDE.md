# Portail des étudiants ivoiriens au Sénégal (nom de code etudiants-ci)

Portail de l'association des étudiants ivoiriens au Sénégal : inscription des étudiants, matricule unique de membre,
portail du bureau (validation des adhésions, rôles, journal). Phases suivantes : cotisations payées par lien mobile
money sans agrégateur (déclaration + validation du trésorier), annonces, dashboard.

## Sources de vérité

- Cahier des charges (Claude Doc) : https://claude.ai/artifact/RjP1XhkmQBo5d3pqdzygsv — sections, schéma du parcours
  de paiement, planning en 5 phases, 7 questions ouvertes au président (sigle, validation par le bureau, compte Wave
  Business, liste existante, types de cotisations, composition du bureau, effectif).
- Demande du porteur (01/12/2026) : clic admin sur une cotisation → fiche détail (attendu, encaissé, reste à
  percevoir, versé et reste à payer par étudiant, historique des versements). À faire en phase 2.

## Stack

- Backend : Java 17, Spring Boot 4.1, Maven `domain` + `adapters`, architecture hexagonale (mêmes conventions que
  mon-resto et Kora RH). PostgreSQL 16, schéma par Flyway uniquement (`ddl-auto=validate`). Tests JUnit 5,
  Testcontainers, ArchUnit.
- Frontend : Next.js 16 (App Router, TypeScript) + Tailwind CSS 4. API appelée en même origine via `/api/*`
  (réécriture dans `next.config.ts` vers `API_URL`, par défaut `http://localhost:8085`).
- Ports locaux (pour cohabiter avec mon-resto) : API 8085, front 3001, PostgreSQL 5435, Mailpit 8026 (SMTP 1026).

## Architecture backend

- `backend/domain` : Java pur. `models` (commun, audit, securite, membres), `ports/driver`, `ports/driven`,
  `services` (`@DomaineService`, chaque appel = une transaction via `TransactionsDomaineConfig` ; un
  `EchecAuthentificationException` ne rollback pas : compteurs d'échecs et essais de code enregistrés).
- `backend/adapters` : `driver/controllers` (REST `/api/v1`), `entities` (JPA, `toDomain()` / `toEntity()`),
  `driven/repository`, `driven/impl`, `securite`, `config`.
- Erreurs : `DomaineException` (code stable + message français) → `{code, message, details}` (400, 401, 403, 404, 409,
  422, 423, 429).
- Identifiants techniques courts (`CPT-KOU-7K2`, `JOU-7KQ2M9XA`) via `GenerateurIdentifiants` ; tout nouveau type
  ajoute son préfixe dans `TypeIdentifiant` et sa table dans `GenerateurIdentifiantsJdbc`.
- Journal d'audit en ajout seul (déclencheur SQL) : toute action sensible l'alimente depuis le service.

## Règles métier du socle (phase 1)

- Un compte par personne (`Compte`) ; fiche d'adhérent `Etudiant` (même id) ; un membre du bureau est un compte avec
  `role_bureau` (PRESIDENT, VICE_PRESIDENT, TRESORIER, TRESORIER_ADJOINT, SECRETARIAT, MEMBRE → permissions dans `RoleBureau` ; le vice-président a tout sauf GERER_BUREAU, l'adjoint a les droits du trésorier). Un compte
  d'administration peut exister sans fiche (amorçage `ADMIN_EMAIL`).
- Matricule `SIGLE-AA-NNNNN-C` (`Matricule`) : séquence PostgreSQL `matricule_seq`, lettre de contrôle (pondération
  1..7, modulo 23), attribué une seule fois à la validation de l'adhésion, jamais modifié (déclencheur SQL). Le sigle
  vient de `app.association.sigle` (`AMIMED`, confirmé par le président) : ne plus le changer une fois des matricules attribués.
- `app.adhesion.validation-bureau` (défaut true) : le bureau valide chaque adhésion ; false = matricule dès l'adresse
  e-mail confirmée. Pas de validation ni de rôle au bureau sans adresse confirmée.
- Connexion par e-mail OU matricule. Verrouillage progressif par identifiant + IP (5 échecs → 15 min). Bureau :
  code à 6 chiffres par e-mail (10 min, 5 essais, 5 codes/heure) avant d'ouvrir la session ; autorités de session
  ETUDIANT (fiche) et BUREAU (rôle + code). Rôle et état du compte relus à chaque requête (`AccesPort`).
- Bureau : seul le président gère les rôles ; personne ne modifie son propre rôle ; il reste toujours un président
  actif ; un membre du bureau ne peut pas être désactivé avant le retrait de son rôle.
- `IsolationApiTest` vérifie que toute route `/api/v1/admin/**` exige la session du bureau et `/api/v1/espace/**`
  une session étudiante : toute nouvelle route y est soumise automatiquement.

## Commandes

- Base locale : `docker compose up -d` (racine). E-mails sur http://localhost:8026.
- Backend : `cd backend && mvn verify` ; lancer : `mvn -pl adapters -am spring-boot:run` (8085, Swagger sur
  `/api/v1/docs/ui`). Profil dev par défaut : comptes de démonstration (`application-dev.properties`, mot de passe
  commun) ; le code de connexion du bureau s'affiche dans les journaux et Mailpit.
- Frontend : `cd frontend && npm run dev` (3001), `npm run lint`, `npm run build`.

## Interface

- Français, vouvoiement, verbes d'action. Mobile d'abord (barre d'onglets en bas sous 1024 px).
- Couleurs du drapeau : vert `--primaire` pour les actions, orange en accent ; tokens dans `src/app/globals.css`.
- Chaque statut : un mot, une icône, une couleur (`BadgeStatut`).

## Méthode

- Phase par phase (planning du cahier des charges), validation du président avant la suivante.
- Les questions ouvertes du cahier ne se tranchent pas seul : appliquer le réglage provisoire et le signaler.
- Chaque fonctionnalité vient avec ses tests (règles métier, permissions, API).

## Réponses du président (03/12/2026)

- Sigle **AMIMED** (préfixe des matricules) ; nom de domaine pas encore choisi ; nom complet derrière le sigle à confirmer.
- Matricule attribué **après validation** par le bureau (`app.adhesion.validation-bureau=true`).
- Bureau : président, vice-président, trésorière, trésorière adjointe.
- Cotisations **mensuelles**, et paiement en plusieurs tranches possible pour les grands événements (cotisations
  ponctuelles avec `versementsMultiples`).
- Environ 300 étudiants (l'offre gratuite de Brevo plafonne à 300 e-mails par jour : à surveiller pour les relances).
- Questions 3 (compte Wave Business au nom de l'association) et 4 (liste de membres existante) : réponses à confirmer.
