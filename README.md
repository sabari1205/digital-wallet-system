💳 Digital Wallet System
A feature-rich, multi-user Digital Wallet System built in Core Java. This application features user registration, authentication, wallet balance management, deposit and withdrawal capabilities, peer-to-peer (P2P) fund transfers, transaction history auditing, file-based data persistence, and robust input validation with custom exception handling.

📋 Table of Contents
Features
Architecture & Design Patterns
Object-Oriented Programming (OOP) Principles
Project Directory Structure
Prerequisites
Building & Running the Application
1. Compiling Source Code
2. Running the Interactive Console Application
3. Running the Automated Test Suite
Data Storage & Persistence
Custom Exception Hierarchy
License
✨ Features
👤 User Management & Authentication

New user registration with alphanumeric username validation and password constraints.
Automatic unique User ID generation (USR-XXXXXX).
Secure login session management and logout functionality.
💰 Wallet Operations

Check Balance: Instant real-time view of current available funds.
Add Money (Deposit): Credit wallet balance from various payment sources (Bank Account, Debit Card, UPI, etc.).
Withdraw Money: Debit funds from wallet to target withdrawal methods with overdraft protection.
Peer-to-Peer (P2P) Money Transfer: Atomic fund transfers between registered users with optional transaction notes.
📜 Transaction Auditing & Logs

Detailed timestamped transaction history log for each user.
Support for multiple transaction types: DEPOSIT, WITHDRAWAL, and TRANSFER.
Formatted tabular output displaying date, transaction type, amount, status, and details.
💾 File-Based Persistence

Local CSV file storage under data/users.txt and data/transactions.txt.
Automatic directory and file initialization on startup.
Thread-safe, synchronized data operations.
🏗 Architecture & Design Patterns
The project follows a clean, modular multi-tier architecture:

+-------------------------------------------------------------+
|                      PRESENTATION LAYER                     |
|           Main.java (CLI)  |  TestDriver.java               |
+------------------------------+------------------------------+
                               |
+------------------------------v------------------------------+
|                        SERVICE LAYER                        |
|                     WalletService.java                      |
+------------------------------+------------------------------+
                               |
+------------------------------v------------------------------+
|                      REPOSITORY LAYER                       |
|        DataRepository (Interface) / FileDataRepository       |
+------------------------------+------------------------------+
                               |
+------------------------------v------------------------------+
|                     PERSISTENCE / DATA                      |
|            data/users.txt  |  data/transactions.txt         |
+-------------------------------------------------------------+
Key Design Patterns & Practices
Repository Pattern: Hides persistence mechanics behind the [DataRepository](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/repository/DataRepository.java) interface, allowing seamless replacement of storage mechanisms (e.g., File, In-Memory, SQL Database).
Service Layer Pattern: Encapsulates core business rules within [WalletService](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/service/WalletService.java).
Polymorphic Factory/Parser: Dynamic reconstruction of transaction subclasses from flat CSV files.
🧩 Object-Oriented Programming (OOP) Principles
Principle	Implementation Details
Encapsulation	[User](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/User.java) & [Transaction](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/Transaction.java) classes keep state (balance, password, amount) private. Operations (credit(), debit()) validate logic before modifying internal state.
Inheritance	[DepositTransaction](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/DepositTransaction.java), [WithdrawalTransaction](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/WithdrawalTransaction.java), and [TransferTransaction](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/TransferTransaction.java) extend the abstract base class [Transaction](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/Transaction.java).
Polymorphism	Abstract methods like getTransactionType(), getFormattedDetails(), and toCsv() are overridden by transaction subclasses. Interface polymorphism is used via DataRepository.
Abstraction	[DataRepository](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/repository/DataRepository.java) defines generic storage operations while abstract class [Transaction](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/model/Transaction.java) defines transaction contracts.
📁 Project Directory Structure
Digitalwalletsystem/
├── bin/                          # Compiled Java class files (.class)
├── data/                         # Local flat-file persistence directory
│   ├── users.txt                 # Serialized user records (CSV)
│   └── transactions.txt          # Serialized transaction audit logs (CSV)
├── src/                          # Source code directory
│   └── com/
│       └── digitalwallet/
│           ├── app/              # Application entry points
│           │   ├── Main.java             # Menu-driven CLI Application
│           │   └── TestDriver.java       # Automated Verification Suite
│           ├── exception/        # Custom Exception Classes
│           │   ├── AuthenticationException.java
│           │   ├── InsufficientBalanceException.java
│           │   ├── InvalidAmountException.java
│           │   ├── UserAlreadyExistsException.java
│           │   ├── UserNotFoundException.java
│           │   └── WalletException.java  # Base exception class
│           ├── model/            # Domain Entities & Transaction Hierarchy
│           │   ├── DepositTransaction.java
│           │   ├── Transaction.java      # Abstract parent transaction
│           │   ├── TransferTransaction.java
│           │   ├── User.java             # Account entity
│           │   └── WithdrawalTransaction.java
│           ├── repository/       # Data Access Layer
│           │   ├── DataRepository.java     # Repository Interface
│           │   └── FileDataRepository.java # CSV File Storage Implementation
│           ├── service/          # Business Logic Layer
│           │   └── WalletService.java    # Service coordinator
│           └── util/             # Helper Utilities
│               └── InputValidator.java   # Input & regex validators
└── README.md                     # Project documentation
⚙️ Prerequisites
Java Development Kit (JDK): Version 8 or higher (JDK 11, 17, or 21 recommended).
Command Line Environment: Terminal, PowerShell, or Command Prompt (CMD).
Verify your Java installation:

java -version
javac -version
🚀 Building & Running the Application
1. Compiling Source Code
Compile all .java files from src/ into the bin/ directory.

Windows (Command Prompt / CMD):
cmd /c "dir /s /b src\*.java > sources.txt && javac -d bin @sources.txt && del sources.txt"
Windows (PowerShell):
Get-ChildItem -Recurse -Filter *.java src | Select-Object -ExpandProperty FullName | Out-File -Encoding ascii sources.txt; javac -d bin @sources.txt; Remove-Item sources.txt
Linux / macOS (Bash / Zsh):
javac -d bin $(find src -name "*.java")
2. Running the Interactive Console Application
Launch the menu-driven CLI interface:

java -cp bin com.digitalwallet.app.Main
Sample Menu Interface:
==================================================
          DIGITAL WALLET SYSTEM (CORE JAVA)       
==================================================

--- MAIN MENU ---
1. Register New User
2. User Login
3. Exit Application
Select an option (1-3):
3. Running the Automated Test Suite
The system includes an automated test runner ([TestDriver.java](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/app/TestDriver.java)) that verifies 8 core scenarios:

User registration & initial balance creation.
Multiple account setup.
Fund deposits & balance updating.
Fund withdrawals.
Peer-to-Peer (P2P) transfers between users.
Overdraft protection & InsufficientBalanceException validation.
Transaction history auditing.
Persistence reload and data consistency verification across restart.
To execute the test suite:

java -ea -cp bin com.digitalwallet.app.TestDriver
💾 Data Storage & Persistence
Data is persisted in human-readable CSV format inside the data/ directory.

data/users.txt Format:
userId,username,password,fullName,email,phoneNumber,balance

USR-A1B2C3D4,john_doe,secret123,John Doe,john@example.com,1234567890,500.00
data/transactions.txt Format:
txId,type,username,amount,timestamp,status,description,extraField

TXN-1711223344-101,DEPOSIT,john_doe,500.00,2026-07-28 12:00:00,SUCCESS,Initial Account Balance,REGISTRATION_BONUS
TXN-1711223355-102,TRANSFER,john_doe,150.00,2026-07-28 12:05:00,SUCCESS,Dinner Bill,jane_doe
⚠️ Custom Exception Hierarchy
All custom application exceptions extend [WalletException](file:///c:/Users/DELL/OneDrive/Desktop/Digitalwalletsystem/src/com/digitalwallet/exception/WalletException.java):

WalletException (Checked Exception Base)
 ├── AuthenticationException        # Bad username/password login
 ├── InsufficientBalanceException   # Attempting withdrawal/transfer > balance
 ├── InvalidAmountException         # Zero, negative, or unparseable monetary amounts
 ├── UserAlreadyExistsException     # Duplicate registration attempts
 └── UserNotFoundException          # Operating on non-existent recipient/user
📄 License
This project is open-source and available for educational and personal use.
