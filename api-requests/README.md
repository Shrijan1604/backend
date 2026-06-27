# API Test Requests

Base URL:

```text
http://localhost:8080
```

Public endpoints:

```bash
curl -X POST http://localhost:8080/api/users/create \
  -H "Content-Type: application/json" \
  -d @api-requests/create-account.json
```

```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d @api-requests/login.json
```

Copy `accessToken` from the login response, then use it for protected endpoints:

```bash
TOKEN="PASTE_ACCESS_TOKEN_HERE"
```

```bash
curl http://localhost:8080/api/users/user/balanceInquiry/REPLACE_WITH_ACCOUNT_NUMBER \
  -H "Authorization: Bearer $TOKEN"
```

```bash
curl http://localhost:8080/api/users/user/nameInquiry/REPLACE_WITH_ACCOUNT_NUMBER \
  -H "Authorization: Bearer $TOKEN"
```

```bash
curl -X POST http://localhost:8080/api/users/user/credit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @api-requests/credit-account.json
```

```bash
curl -X POST http://localhost:8080/api/users/user/debit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @api-requests/debit-account.json
```

```bash
curl -X POST http://localhost:8080/api/users/user/transfer \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d @api-requests/transfer.json
```

```bash
curl "http://localhost:8080/api/statements/REPLACE_WITH_ACCOUNT_NUMBER?startDate=2026-01-01&endDate=2026-12-31" \
  -H "Authorization: Bearer $TOKEN"
```
