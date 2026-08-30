# ATM Interface — Java Console Application

A console-based ATM simulation built in Java using Object-Oriented Design. Users authenticate with a User ID and PIN, then perform standard banking operations — withdraw, deposit, transfer, and view transaction history — all backed by clean, encapsulated classes.

## Features

- 🔐 **Secure Login** — Authenticate with User ID + PIN; access is denied after 3 incorrect attempts
- 💰 **Withdraw** — Validates sufficient balance before allowing withdrawal
- 💵 **Deposit** — Instantly updates account balance
- 🔁 **Transfer** — Move funds between accounts, with balance validation on both ends
- 📜 **Transaction History** — Every action is logged and viewable during the session
- 🧱 **Object-Oriented Design** — Fully encapsulated, multi-class architecture

## Tech Stack

- **Language:** Java (JDK 17+)
- **Paradigm:** Object-Oriented Programming (encapsulation, single-responsibility classes)
- **Interface:** Console / CLI
- **Data Structures:** `ArrayList` for transaction logs, `HashMap` for the account directory

## Project Structure

```
atm-interface/
├── Main.java          # Entry point — sets up the Bank and starts the ATM session
├── ATM.java            # Front end: login flow, menu loop, input handling
├── Bank.java           # Manages the account directory; handles authentication & transfers
├── Account.java        # Encapsulated account model: balance, PIN, own transaction history
├── Transaction.java    # Immutable record of a single transaction
└── README.md
```

### Class Overview

| Class | Responsibility |
|---|---|
| `Main` | Application entry point; seeds sample accounts and launches the ATM |
| `ATM` | Handles the console UI — login attempts, menu display, and dispatching user choices |
| `Bank` | Owns the collection of `Account`s; authenticates logins and coordinates transfers |
| `Account` | Encapsulated account data (balance, PIN, holder name) with `deposit()` / `withdraw()` and its own transaction log |
| `Transaction` | Immutable value object representing one transaction (type, amount, balance after, timestamp) |

## Getting Started

### Prerequisites

- [JDK 17](https://adoptium.net/) or later installed
- A terminal / command prompt

### Clone the repository

```bash
git clone https://github.com/<your-username>/atm-interface.git
cd atm-interface
```

### Compile

```bash
javac *.java
```

### Run

```bash
java Main
```

## Demo Credentials

The app seeds two sample accounts so you can test transfers between them:

| User ID | PIN | Account Holder | Starting Balance |
|---|---|---|---|
| `1001` | `1234` | John Doe | $1000.00 |
| `1002` | `5678` | Jane Smith | $500.00 |

## Sample Session

```
=====================================
      WELCOME TO JAVA CONSOLE ATM
=====================================

Enter User ID: 1001
Enter PIN: 1234

Login successful. Welcome, John Doe!

----------- MAIN MENU -----------
Account: 1001   Balance: $1000.00
1. Transaction History
2. Withdraw
3. Deposit
4. Transfer
5. Quit
Choose an option: 2
Enter amount to withdraw: 200
Withdrawal successful. New balance: $800.00
```

## How It Works

- **Login:** `ATM.login()` prompts for a User ID and PIN and checks them against `Bank.authenticate()`. Three incorrect attempts locks the user out for the session.
- **Menu:** After login, `ATM.runMenu()` displays a numbered menu and dispatches to the corresponding handler using a `switch` statement.
- **Balance validation:** `Account.withdraw()` and `Bank.transfer()` both check funds before mutating any balance, returning `false` (→ `"Insufficient Funds"`) if the check fails.
- **Transaction logging:** Every deposit, withdrawal, and transfer appends a `Transaction` object to the account's private `ArrayList<Transaction>`, exposed read-only via `getHistory()`.

## Possible Enhancements

- Persist accounts and history to a file or database between runs
- Support multiple simultaneous users / concurrent sessions
- Add PIN change and account creation features
- Unit tests with JUnit

## License

This project is open source and available for personal or educational use.
