-- Bureau annoncé par le président (03/12/2026) : président, vice-président, trésorière, trésorière adjointe.
ALTER TABLE compte DROP CONSTRAINT compte_role_bureau_check;
ALTER TABLE compte ADD CONSTRAINT compte_role_bureau_check
    CHECK (role_bureau IN ('PRESIDENT', 'VICE_PRESIDENT', 'TRESORIER', 'TRESORIER_ADJOINT', 'SECRETARIAT', 'MEMBRE'));
