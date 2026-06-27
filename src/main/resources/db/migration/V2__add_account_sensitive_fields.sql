ALTER TABLE accounts
    ADD COLUMN account_number_encrypted VARCHAR(512) NULL,
    ADD COLUMN ssn_encrypted VARCHAR(512) NULL;
