# Banking System API

A secure, scalable, and robust backend RESTful API for a Banking Management System built using **Java** and the **Spring Boot** framework. This application handles core banking operations including user onboarding, account management, secure fund transfers, and transaction history tracking.

## 🚀 Features

* **User Authentication & Authorization:** Secure user registration and login utilizing Spring Security and JWT (JSON Web Tokens).
* **Account Management:** Support for creating and managing multiple account types (Savings, Current) with unique account numbers.
* **Core Banking Transactions:**
    * **Deposit:** Securely add funds to an account.
    * **Withdrawal:** Deduct funds with strict balance validation to prevent overdrafts.
    * **Fund Transfer:** Atomically transfer money between accounts using database transactions to ensure consistency.
* **Transaction History:** Log and retrieve detailed statements of all past financial activities for audit purposes.
* **Data Validation & Error Handling:** Comprehensive request validation and centralized global exception handling for clean API responses.

## 🛠️ Tech Stack

* **Backend:** Java 17+ / Spring Boot
* **Security:** Spring Security, JWT (JSON Web Tokens)
* **Data Access:** Spring Data JPA / Hibernate
* **Database:** MySQL (or PostgreSQL)
* **Build Tool:** Maven (or Gradle)

## 📋 Prerequisites

Before running the project locally, ensure you have the following installed:
* JDK 17 or higher
* Maven 3.6+
* MySQL Server

## ⚙️ Setup and Installation

1. **Clone the Repository:**
   ```bash
   git clone [https://github.com/MustafaGomaa1/Banking.git](https://github.com/MustafaGomaa1/Banking.git)
   cd Banking

```

2. **Configure Database Connection:**
Open `src/main/resources/application.properties` (or `application.yml`) and update the database credentials to match your local setup:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/banking_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password

# JPA Properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

```


3. **Build the Application:**
```bash
mvn clean install

```


4. **Run the Application:**
```bash
mvn spring-boot:run

```


The server will start by default on `http://localhost:8080`.

## 🛣️ API Endpoints (Quick Reference)

### Authentication

* `POST /api/auth/register` - Register a new banking customer.
* `POST /api/auth/login` - Authenticate customer and receive a JWT token.

### Accounts

* `POST /api/accounts` - Create a new bank account (Requires JWT token).
* `GET /api/accounts/{accountNumber}` - Fetch details of a specific account.
* `GET /api/accounts/balance` - Check current balance.

### Transactions

* `POST /api/transactions/deposit` - Deposit money into an account.
* `POST /api/transactions/withdraw` - Withdraw money from an account.
* `POST /api/transactions/transfer` - Transfer funds to another account.
* `GET /api/transactions/history/{accountNumber}` - Retrieve transaction history/statements.

## 🔒 Security Implementation

* **Stateless Authentication:** All protected endpoints require an `Authorization` header with a valid `Bearer <JWT_TOKEN>`.
* **Transactional Integrity:** Financial transfers leverage Spring's `@Transactional` annotation to guarantee ACID compliance—ensuring money is never lost or duplicated during server failures.

## 👥 Contributing

Contributions, issues, and feature requests are welcome! Feel free to check the [issues page](https://www.google.com/search?q=https://github.com/MustafaGomaa1/Banking/issues) if you want to contribute.

## 📄 License

This project is licensed under the MIT License.

```

```
