CREATE TABLE IF NOT EXISTS revinfo (
    rev INT NOT NULL AUTO_INCREMENT,
    revtstmp BIGINT,
    PRIMARY KEY (rev)
);

CREATE TABLE IF NOT EXISTS accounts_aud (
    id BIGINT NOT NULL,
    rev INT NOT NULL,
    revtype TINYINT,
    account_holder_name VARCHAR(100),
    balance DOUBLE,
    user_id BIGINT,
    account_number_encrypted VARCHAR(512),
    ssn_encrypted VARCHAR(512),
    PRIMARY KEY (id, rev),
    CONSTRAINT fk_accounts_aud_rev FOREIGN KEY (rev) REFERENCES revinfo (rev)
);
