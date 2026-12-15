ALTER TABLE declarations
    ADD COLUMN date_naissance date,
    ADD COLUMN hopital varchar(200),
    ADD COLUMN statut varchar(20) NOT NULL DEFAULT 'NOUVEAU'
        CHECK (statut IN ('NOUVEAU','EN_COURS','VALIDE','REJETE'));
