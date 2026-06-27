# Banking App

This is a Spring Boot banking application with a React frontend. It covers authentication, account management, transfers, transaction history, audit trails, and a few admin controls around simulated external dependencies.

## What Is Implemented

### Authentication and MFA

The backend includes:

1. User registration
2. Username/password login with JWT
3. MFA setup using TOTP
4. MFA verification and disabling
5. MFA-aware login flow

### Account Management

The backend supports:

1. Creating an account
2. Fetching one account by id
3. Fetching the current user's accounts
4. Listing all accounts
5. Depositing money
6. Withdrawing money
7. Deleting an account

### Transfers

The backend supports money transfer between two accounts with:

1. Ownership checks on the source account
2. MFA/TOTP enforcement for high-value transfers
3. Idempotency support through the request header used by the frontend
4. A simulated payment gateway layer with fallback handling
5. Notification dispatch with fallback handling

### History and Audit

The backend also includes:

1. Transaction history rows for deposits, withdrawals, and transfers
2. A ledger table for balance-after tracking
3. Envers-based account revision history

### Admin and Support Features

The backend includes:

1. A toggle to simulate payment gateway / notification failure
2. Idempotency storage
3. Flyway database migrations

## What Is Actually Working

Based on the code and the runtime checks I ran, the project is in this state:

1. Account create, fetch, list, deposit, withdraw, and delete are implemented and wired.
2. Transfer is implemented and updates both balances.
3. Transfer history now records both the debit side and the credit side.
4. Transaction rows now populate the required `transaction_id` column, which was preventing inserts before.
5. The account history endpoints now bind their path variables correctly.

## Current Limitations

1. The backend uses MySQL from `src/main/resources/application.properties`, so local runtime depends on a running MySQL instance with `banking_db` available.
2. Spring Boot will fail to start if port `8080` is already in use.
3. There is only a context-load test in the repo; there are no real integration tests covering transfer, deposit, or withdrawal behavior.
4. The README and code previously overstated some flows as if they were fully verified. They are implemented, but not all of them are covered by automated tests.

## Verified Issues I Found

1. The account history controller had path-variable binding mistakes on the transactions, ledger, and revisions endpoints.
2. Transaction inserts failed because the live database requires a non-null `transaction_id` column.
3. The transfer flow originally wrote only one transaction-history row. It now writes both sides of the transfer.

## Local Run Notes

The backend can be started with:

```bash
./mvnw spring-boot:run
```

If that fails, check these first:

1. MySQL is running on `localhost:3306`
2. `banking_db` exists and matches the Flyway schema
3. Port `8080` is free

## Honest Summary

The application is more than a skeleton. The main banking workflows are present, and the transfer path now persists correctly after the fixes above. That said, the project is not fully production-ready: it lacks meaningful automated tests, depends on local MySQL, and still needs broader end-to-end validation before it can be treated as reliable.