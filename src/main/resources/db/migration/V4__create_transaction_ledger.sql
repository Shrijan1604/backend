CREATE TABLE IF NOT EXISTS transaction_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id BIGINT NOT NULL,
    counterparty_account_id BIGINT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    transaction_type VARCHAR(50) NOT NULL,
    balance_after DECIMAL(19, 2) NOT NULL,
    reference VARCHAR(100) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL,
    INDEX idx_ledger_account_id (account_id),
    INDEX idx_ledger_created_at (created_at),
    CONSTRAINT fk_ledger_account FOREIGN KEY (account_id) REFERENCES accounts (id)
);
