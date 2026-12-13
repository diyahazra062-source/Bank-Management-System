# 🏦 Bank Management System

A console-based **Bank Management System** developed using Java, JDBC, and MySQL. The application allows users to manage bank accounts and perform basic banking operations through a menu-driven interface.

## 🚀 Features

- **Account Creation:** Create a new bank account.
- **User Login:** Authenticate users to access their accounts.
- **Balance Enquiry:** Check the current account balance.
- **Deposit Money:** Add money to an account.
- **Withdraw Money:** Withdraw money from an account.
- **Fund Transfer:** Transfer money between accounts.
- **Transaction History:** View previous transaction records.
- **Account Details:** Retrieve customer account information.
- **Account Management:** Manage account-related information.
- **Password Security:** Store passwords using BCrypt hashing.

## 🛠️ Technologies Used

- **Programming Language:** Java 17
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **Concepts:** Object-Oriented Programming (OOP), SQL, Exception Handling
- **Security:** BCrypt Password Hashing
- **IDE:** Visual Studio Code
- **Version Control:** Git and GitHub

## 🏗️ Project Architecture

The project follows a layered architecture to separate application responsibilities.

| Package | Responsibility |
|---|---|
| Dashboard | Handles menu display and user input |
| Service | Manages banking business logic |
| DAO | Performs database operations |
| Model | Represents account and transaction data |
| Util | Contains utility classes for database connection, password hashing, and other operations |

## 🗄️ Database

**Database Name:** `bank_management`

The application uses two main tables:

- `accounts` – Stores customer account details, email, password hash, and balance.
- `transactions` – Stores transaction details, including account ID, transaction type, amount, and date.

## ⚙️ Setup and Installation

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Open the Project

Open the project folder in Visual Studio Code.

### 3. Create the MySQL Database

```sql
CREATE DATABASE bank_management;
```

Create the required `accounts` and `transactions` tables according to the project schema.

### 4. Configure Database Environment Variables

Set the following environment variables:

```text
DB_URL=jdbc:mysql://localhost:3306/bank_management
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
```

Replace the password with your own MySQL password. Do not upload your actual password to GitHub.

### 5. Compile and Run

Make sure Java 17 and the required JAR dependencies are available.

Compile:

```powershell
javac -encoding UTF-8 -cp "External Dependency/*" -d out (Get-Content sources.txt)
```

Run:

```powershell
java -cp "out;External Dependency/*" Main
```

## 🔐 Security

- BCrypt is used for password hashing.
- PreparedStatement is used for parameterized SQL queries.
- Database credentials are configured through environment variables.

## 📚 Key Learning Outcomes

- Practical implementation of Java and OOP concepts.
- Connecting Java applications with MySQL using JDBC.
- Performing CRUD operations using SQL.
- Understanding DAO-based application architecture.
- Handling exceptions and database operations.
- Implementing password hashing.

## 👩‍💻 Project Information

**Project:** Bank Management System  
**Category:** Java Development Project  
**Technologies:** Java, JDBC, MySQL, OOP, SQL

