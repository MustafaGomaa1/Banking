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
