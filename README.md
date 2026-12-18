# Banking System API

A RESTful banking backend built with **Java** and **Spring Boot**. It covers user registration and login with JWT, personal account creation, deposits, withdrawals, peer-to-peer transfers, and paginated transaction history. Money operations are designed to be safe under retries and concurrent requests.

## Features

- **Authentication:** register and log in with Spring Security and JWT. A short-lived token is returned in the response body and also set as an `HttpOnly`, `Secure`, `SameSite=Strict` cookie.
- **Accounts:** each user has one account with a balance, currency (`EGP`, `USD`, `ERO`) and status.
- **Transactions:** deposit, withdraw, and transfer to another user by email. Withdrawals and transfers are rejected if the balance is insufficient.
- **Idempotency:** every money operation requires an `idempotencyKey`. Re-sending the same key is rejected, so a client retry can never apply a transaction twice.
- **Concurrency safety:** `@Transactional` services, optimistic locking (`@Version` on `Account`), and `@Retryable` retries on optimistic-lock conflicts.
- **Email notifications:** asynchronous emails on registration and login, sent through Gmail SMTP.
- **Validation and error handling:** Bean Validation on request bodies and a global `@ControllerAdvice` that returns a consistent error object.
- **API docs:** interactive Swagger UI via springdoc-openapi.
- **Tests:** unit tests for the service layer (JUnit 5, Mockito) and repository tests (`@DataJpaTest` on H2).

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 3.5 (Web, Data JPA, Validation, Mail, AOP, Actuator) |
| Security | Spring Security, JWT (jjwt 0.13) |
| Database | MySQL (H2 for repository tests) |
| Resilience | Spring Retry |
| Docs | springdoc-openapi (Swagger UI) |
| Build | Maven (wrapper included) |
| Testing | JUnit 5, Mockito, AssertJ |

## Project Structure

```
src/main/java/com/example/tutorial
├── controller/   # Auth, Account and Wallet REST controllers
├── service/      # AuthService, WalletService, MailService
├── repository/   # Spring Data JPA repositories
├── model/        # Entities (UserModel, Account, Transaction) and enums
├── dto/          # Request/response objects
├── security/     # SecurityConfig, JWT filter and service
└── exception/    # Custom exceptions and global handler
```

## Getting Started

### Prerequisites

- JDK 25
- MySQL running locally
- A Gmail account with an [app password](https://support.google.com/accounts/answer/185833) for sending notification emails

### 1. Clone

```bash
git clone https://github.com/MustafaGomaa1/Banking.git
cd Banking
```

### 2. Set environment variables

Secrets are read from the environment, not stored in the repo.

| Variable | Description |
|---|---|
| `DB_USER` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `Email` | Gmail address used as the sender |
| `Email_KEY` | Gmail app password |
| `App_Key` | Base64-encoded secret used to sign JWTs (at least 256 bits) |

Example (Linux/macOS):

```bash
export DB_USER=root
export DB_PASSWORD=your_password
export Email=you@gmail.com
export Email_KEY=your_app_password
export App_Key=$(openssl rand -base64 32)
```

The database `tutorial` is created automatically on first run (`createDatabaseIfNotExist=true`), and the schema is managed by Hibernate (`ddl-auto=update`).

### 3. Run

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080` and Swagger UI is at `http://localhost:8080/swagger-ui.html`.

## API Reference

All endpoints except `/api/v1/auth/**` and the Swagger/OpenAPI paths require authentication.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/auth/register` | Create a user and receive a JWT |
| POST | `/api/v1/auth/login` | Log in and receive a JWT |

Send the token on protected requests as a bearer header:

```
Authorization: Bearer <token>
```

### Accounts

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/accounts` | Create the current user's account |
| GET | `/api/accounts/details` | Name, balance, currency and status of the current user's account |

### Transactions

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/transactions/deposit` | Add funds to your account |
| POST | `/api/transactions/withdrawal` | Withdraw funds from your account |
| POST | `/api/transactions/transfer` | Transfer funds to another user by email |
| GET | `/api/transactions/history/sender?pageNo=0&pageSize=10` | Paginated transactions you sent |

### Example requests

**Register**

```json
POST /api/v1/auth/register
{
  "username": "mustafa",
  "fullName": "Mustafa Gomaa",
  "email": "mustafa@example.com",
  "password": "StrongPassword123"
}
```

**Create an account**

```json
POST /api/accounts
{
  "balance": 1000,
  "currency": "EGP",
  "type": "DEPOSIT",
  "status": "SUCCESS"
}
```

**Transfer**

```json
POST /api/transactions/transfer
{
  "receiverEmail": "friend@example.com",
  "amount": 200.00,
  "idempotencyKey": "3f6c1a52-8d0b-4c1e-9f55-0a7b9e2d4c11"
}
```

Use a new unique `idempotencyKey` (for example a UUID) for each logical operation, and reuse it only when retrying the same request. The minimum amount is 1.00.

### Error format

Errors are returned as a JSON object:

```json
{
  "createAt": "2026-12-18T10:15:30Z",
  "message": "Account not found",
  "statusCode": 404
}
```

## Testing

```bash
./mvnw test
```

- `WalletServiceTest` covers account creation and details, transfers (including exact balance, insufficient funds and unknown receiver), deposits, withdrawals, duplicate idempotency keys, and history mapping.
- `AuthServiceTest` covers registration and login.
- `UserRepositoryTest` runs against an in-memory H2 database.

Note: `TutorialApplicationTests` loads the full application context, so it needs the environment variables above and a reachable MySQL instance.

## Roadmap

- Controller tests with `@WebMvcTest` (validation, auth and error mapping)
- Test profile with H2 so the full context loads without MySQL
- Integration tests for transfers and rollback behavior
- Transaction history that includes deposits and received transfers
- Dockerfile and `docker-compose` for the app and database

## License

This project is licensed under the MIT License.
