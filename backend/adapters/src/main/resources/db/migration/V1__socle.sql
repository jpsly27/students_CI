-- Phase 1 « Socle » : comptes, bureau, étudiants et matricules, établissements, sécurité des connexions, journal
-- d'audit, sessions. Identifiants courts générés par l'application (CPT-KOU-7K2) ; dates en timestamptz (UTC).

-- Compte de connexion : un étudiant, un membre du bureau, ou les deux.
CREATE TABLE compte (
    id                 text PRIMARY KEY,
    email              text        NOT NULL,
    mot_de_passe       text        NOT NULL,
    nom                text        NOT NULL,
    role_bureau        text CHECK (role_bureau IN ('PRESIDENT', 'TRESORIER', 'SECRETARIAT', 'MEMBRE')),
    actif              boolean     NOT NULL DEFAULT true,
    echecs_connexion   integer     NOT NULL DEFAULT 0,
    verrouille_jusqua  timestamptz,
    derniere_connexion timestamptz,
    cree_le            timestamptz NOT NULL,
    email_confirme_le  timestamptz,
    -- Le code de connexion du bureau part par e-mail : pas de rôle sans adresse confirmée.
    CONSTRAINT ck_compte_bureau_email CHECK (role_bureau IS NULL OR email_confirme_le IS NOT NULL)
);
CREATE UNIQUE INDEX ux_compte_email ON compte (lower(email));
CREATE INDEX ix_compte_role ON compte (role_bureau) WHERE role_bureau IS NOT NULL;

-- Universités et écoles proposées à l'inscription (gestion par le bureau : phase suivante).
CREATE TABLE etablissement (
    id       text PRIMARY KEY,
    nom      text    NOT NULL,
    sigle    text,
    ville    text,
    actif    boolean NOT NULL DEFAULT true,
    position integer NOT NULL
);

-- Numéros d'ordre des matricules : jamais réutilisés (une transaction annulée laisse un trou, jamais un doublon).
CREATE SEQUENCE matricule_seq START WITH 1 MAXVALUE 99999 NO CYCLE;

-- Fiche d'adhérent, une par compte étudiant.
CREATE TABLE etudiant (
    compte_id                 text PRIMARY KEY REFERENCES compte (id),
    matricule                 text UNIQUE,
    statut                    text        NOT NULL CHECK (statut IN ('EN_ATTENTE', 'ACTIF', 'REFUSE')),
    nom                       text        NOT NULL,
    prenoms                   text        NOT NULL,
    sexe                      text        NOT NULL CHECK (sexe IN ('F', 'M')),
    date_naissance            date        NOT NULL,
    telephone                 text        NOT NULL,
    etablissement_id          text REFERENCES etablissement (id),
    etablissement_autre       text,
    filiere                   text        NOT NULL,
    niveau                    text        NOT NULL,
    ville                     text        NOT NULL,
    contact_urgence_nom       text,
    contact_urgence_telephone text,
    motif_refus               text,
    consentement_le           timestamptz NOT NULL,
    adhesion_le               timestamptz,
    cree_le                   timestamptz NOT NULL,
    CONSTRAINT ck_etudiant_etablissement CHECK (etablissement_id IS NOT NULL OR etablissement_autre IS NOT NULL),
    CONSTRAINT ck_etudiant_membre_matricule CHECK (statut <> 'ACTIF' OR matricule IS NOT NULL)
);
CREATE INDEX ix_etudiant_statut ON etudiant (statut, cree_le DESC);
CREATE INDEX ix_etudiant_etablissement ON etudiant (etablissement_id);

-- Un matricule attribué ne change plus jamais, même par erreur de l'application.
CREATE FUNCTION etudiant_matricule_fige() RETURNS trigger AS
$$
BEGIN
    IF OLD.matricule IS NOT NULL AND NEW.matricule IS DISTINCT FROM OLD.matricule THEN
        RAISE EXCEPTION 'Un matricule attribué ne change jamais';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_etudiant_matricule_fige
    BEFORE UPDATE ON etudiant
    FOR EACH ROW EXECUTE FUNCTION etudiant_matricule_fige();

-- Liens de mot de passe oublié : empreinte SHA-256 seulement, 30 minutes, usage unique.
CREATE TABLE jeton_reinitialisation (
    id          text PRIMARY KEY,
    compte_id   text        NOT NULL REFERENCES compte (id),
    jeton_hache text        NOT NULL UNIQUE,
    expire_le   timestamptz NOT NULL,
    utilise_le  timestamptz
);
CREATE INDEX ix_jeton_compte ON jeton_reinitialisation (compte_id);

-- Codes de connexion du bureau (double authentification par e-mail) : empreinte seulement, 10 minutes, 5 essais.
CREATE TABLE code_connexion (
    id         text PRIMARY KEY,
    compte_id  text        NOT NULL REFERENCES compte (id),
    code_hache text        NOT NULL,
    cree_le    timestamptz NOT NULL,
    expire_le  timestamptz NOT NULL,
    essais     integer     NOT NULL DEFAULT 0 CHECK (essais >= 0),
    utilise_le timestamptz
);
CREATE INDEX ix_code_connexion_compte ON code_connexion (compte_id, cree_le DESC);

-- Échecs de connexion par identifiant (e-mail ou matricule) ET origine (IP) : le verrouillage ne bloque que
-- l'appareil fautif. Seules des empreintes SHA-256 sont stockées.
CREATE TABLE verrou_connexion (
    cle                   text PRIMARY KEY,
    empreinte_identifiant text        NOT NULL,
    echecs                integer     NOT NULL CHECK (echecs >= 0),
    verrouille_jusqua     timestamptz,
    maj_le                timestamptz NOT NULL
);
CREATE INDEX ix_verrou_connexion_identifiant ON verrou_connexion (empreinte_identifiant);
CREATE INDEX ix_verrou_connexion_maj ON verrou_connexion (maj_le);

-- Journal d'audit : pas de clé étrangère, l'historique survit à tout.
CREATE TABLE journal_audit (
    id             text PRIMARY KEY,
    survenu_le     timestamptz NOT NULL,
    acteur_id      text,
    acteur_libelle text        NOT NULL,
    action         text        NOT NULL,
    type_cible     text,
    id_cible       text,
    libelle_cible  text,
    avant          jsonb,
    apres          jsonb,
    ip             text
);
CREATE INDEX ix_journal_date ON journal_audit (survenu_le DESC);
CREATE INDEX ix_journal_action ON journal_audit (action, survenu_le DESC);
CREATE INDEX ix_journal_cible ON journal_audit (id_cible, survenu_le DESC);

-- Le journal n'est pas modifiable par l'application : ajout seul.
CREATE FUNCTION journal_audit_ajout_seul() RETURNS trigger AS
$$
BEGIN
    RAISE EXCEPTION 'Le journal d''audit est en ajout seul';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER tr_journal_audit_ajout_seul
    BEFORE UPDATE OR DELETE ON journal_audit
    FOR EACH ROW EXECUTE FUNCTION journal_audit_ajout_seul();

-- Sessions HTTP partagées entre instances (Spring Session JDBC).
CREATE TABLE spring_session (
    primary_id            char(36) NOT NULL,
    session_id            char(36) NOT NULL,
    creation_time         bigint   NOT NULL,
    last_access_time      bigint   NOT NULL,
    max_inactive_interval int      NOT NULL,
    expiry_time           bigint   NOT NULL,
    principal_name        varchar(100),
    CONSTRAINT spring_session_pk PRIMARY KEY (primary_id)
);
CREATE UNIQUE INDEX spring_session_ix1 ON spring_session (session_id);
CREATE INDEX spring_session_ix2 ON spring_session (expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session (principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id char(36)     NOT NULL,
    attribute_name     varchar(200) NOT NULL,
    attribute_bytes    bytea        NOT NULL,
    CONSTRAINT spring_session_attributes_pk PRIMARY KEY (session_primary_id, attribute_name),
    CONSTRAINT spring_session_attributes_fk FOREIGN KEY (session_primary_id)
        REFERENCES spring_session (primary_id) ON DELETE CASCADE
);

-- Liste de départ des établissements, à compléter avec le bureau. Un établissement absent se saisit en clair.
INSERT INTO etablissement (id, nom, sigle, ville, position) VALUES
    ('ETA-UCAD', 'Université Cheikh Anta Diop', 'UCAD', 'Dakar', 1),
    ('ETA-UGB', 'Université Gaston Berger', 'UGB', 'Saint-Louis', 2),
    ('ETA-UIDT', 'Université Iba Der Thiam', 'UIDT', 'Thiès', 3),
    ('ETA-UASZ', 'Université Assane Seck', 'UASZ', 'Ziguinchor', 4),
    ('ETA-UADB', 'Université Alioune Diop', 'UADB', 'Bambey', 5),
    ('ETA-USSEIN', 'Université du Sine Saloum El Hadji Ibrahima Niass', 'USSEIN', 'Kaolack', 6),
    ('ETA-UAM', 'Université Amadou Mahtar Mbow', 'UAM', 'Diamniadio', 7),
    ('ETA-UNCHK', 'Université numérique Cheikh Hamidou Kane', 'UN-CHK', 'Dakar', 8),
    ('ETA-ESP', 'École supérieure polytechnique', 'ESP', 'Dakar', 9),
    ('ETA-ISM', 'Institut supérieur de management', 'ISM', 'Dakar', 10),
    ('ETA-SUPDECO', 'Sup de Co Dakar', NULL, 'Dakar', 11),
    ('ETA-IAM', 'Institut africain de management', 'IAM', 'Dakar', 12);
