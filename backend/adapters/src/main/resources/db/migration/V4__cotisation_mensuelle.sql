-- Cotisation mensuelle (décision du président, 03/12/2026) : une seule cotisation pour l'année, payée mois par mois.
-- montant = mensualite × nombre_mois ; échéance = fin du dernier mois ; plusieurs mois par transfert.
ALTER TABLE cotisation DROP CONSTRAINT cotisation_type_check;
ALTER TABLE cotisation ADD CONSTRAINT cotisation_type_check CHECK (type IN ('ANNUELLE', 'MENSUELLE', 'PONCTUELLE'));

ALTER TABLE cotisation
    ADD COLUMN mensualite   bigint CHECK (mensualite > 0),
    -- premier jour du premier mois
    ADD COLUMN premier_mois date CHECK (extract(day FROM premier_mois) = 1),
    ADD COLUMN nombre_mois  integer CHECK (nombre_mois BETWEEN 1 AND 12);

ALTER TABLE cotisation ADD CONSTRAINT ck_cotisation_mensuelle CHECK (
    (type = 'MENSUELLE' AND mensualite IS NOT NULL AND premier_mois IS NOT NULL AND nombre_mois IS NOT NULL
        AND montant = mensualite * nombre_mois AND versements_multiples)
    OR (type <> 'MENSUELLE' AND mensualite IS NULL AND premier_mois IS NULL AND nombre_mois IS NULL));
