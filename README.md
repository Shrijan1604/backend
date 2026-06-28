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

