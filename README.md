# Portail des étudiants ivoiriens au Sénégal

Inscription des étudiants, matricule unique de membre et portail du bureau de l'association.

## Démarrer en local

Prérequis : Java 17, Maven, Node 20+, Docker.

```bash
docker compose up -d                                  # PostgreSQL (5435) et Mailpit (http://localhost:8026)
cd backend && mvn -pl adapters -am spring-boot:run    # API sur http://localhost:8085
cd frontend && npm install && npm run dev             # Portail sur http://localhost:3001
```

Comptes de démonstration (profil dev, mot de passe `Etudiant-2026!`) :

| Compte | Rôle |
| --- | --- |
| president@etudiants-ci.local | Président (code de connexion dans Mailpit) |
| tresorier@etudiants-ci.local | Trésorier |
| awa@etudiants-ci.local | Membre avec matricule |
| yao@etudiants-ci.local | Adhésion à valider |
| ines@etudiants-ci.local | Adresse e-mail à confirmer |

Documentation de l'API : http://localhost:8085/api/v1/docs/ui

## Tests

```bash
cd backend && mvn verify      # Testcontainers : Docker doit tourner
cd frontend && npm run lint && npm run build
```

## Production (variables)

`SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_URL`, `APP_SECRET` (32 caractères au moins),
`ASSOCIATION_SIGLE`, `ADMIN_EMAIL`, `ADMIN_MOT_DE_PASSE`, et pour les e-mails `BREVO_API_KEY` + `MAIL_FROM`.
