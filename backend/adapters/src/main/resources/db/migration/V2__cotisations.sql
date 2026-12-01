-- Phase 2 « Cotisations » : cotisations, moyens de paiement mobile money, paiements déclarés puis validés.

CREATE TABLE cotisation (
    id                   text PRIMARY KEY,
    libelle              text        NOT NULL,
    description          text,
    montant              bigint      NOT NULL CHECK (montant > 0),
    echeance             date        NOT NULL,
    type                 text        NOT NULL CHECK (type IN ('ANNUELLE', 'PONCTUELLE')),
    versements_multiples boolean     NOT NULL,
    -- null : tous les membres ; sinon les membres de cet établissement
    etablissement_id     text REFERENCES etablissement (id),
    -- [{type, lien, numero, instructions}] : 1 à 4 moyens, liens en https seulement (vérifié par l'application)
    moyens               jsonb       NOT NULL,
    statut               text        NOT NULL CHECK (statut IN ('OUVERTE', 'CLOTUREE')),
    cree_le              timestamptz NOT NULL,
    cree_par             text        NOT NULL REFERENCES compte (id),
    cloturee_le          timestamptz
);
CREATE INDEX ix_cotisation_statut ON cotisation (statut, cree_le DESC);

-- Numéros des reçus (REC-AAAA-NNNNN) : jamais réutilisés.
CREATE SEQUENCE recu_seq START WITH 1;

CREATE TABLE paiement (
    id             text PRIMARY KEY,
    cotisation_id  text        NOT NULL REFERENCES cotisation (id),
    etudiant_id    text        NOT NULL REFERENCES etudiant (compte_id),
    montant        bigint      NOT NULL CHECK (montant > 0),
    moyen          text        NOT NULL CHECK (moyen IN ('WAVE', 'ORANGE_MONEY', 'FREE_MONEY', 'AUTRE')),
    numero_payeur  text        NOT NULL,
    -- identifiant de la transaction (SMS de l'opérateur), sans espaces, en majuscules
    reference      text        NOT NULL,
    statut         text        NOT NULL CHECK (statut IN ('DECLARE', 'VALIDE', 'REJETE')),
    declare_le     timestamptz NOT NULL,
    declare_par    text REFERENCES compte (id),
    traite_le      timestamptz,
    traite_par     text REFERENCES compte (id),
    motif_rejet    text,
    numero_recu    text UNIQUE,
    version        bigint      NOT NULL DEFAULT 0,
    CONSTRAINT ck_paiement_valide_recu CHECK (statut <> 'VALIDE' OR numero_recu IS NOT NULL),
    CONSTRAINT ck_paiement_rejete_motif CHECK (statut <> 'REJETE' OR motif_rejet IS NOT NULL)
);
-- Un même identifiant de transaction ne peut servir qu'une fois (hors paiements rejetés).
CREATE UNIQUE INDEX ux_paiement_reference ON paiement (moyen, reference) WHERE statut <> 'REJETE';
CREATE INDEX ix_paiement_cotisation ON paiement (cotisation_id, etudiant_id);
CREATE INDEX ix_paiement_etudiant ON paiement (etudiant_id);
CREATE INDEX ix_paiement_statut ON paiement (statut, declare_le);
