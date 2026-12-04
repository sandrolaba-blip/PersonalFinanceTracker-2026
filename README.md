# Personal Finance Tracker

A Java desktop application built with **Java Swing**, **SQLite**, and **JDBC**. This Maven project is ready to open in Visual Studio Code.

## Requirements
- JDK 17 or newer
- Visual Studio Code
- VS Code extension: **Extension Pack for Java**
- Maven

## Open and run in VS Code
1. Extract the ZIP file.
2. In VS Code, choose **File → Open Folder** and open the `PersonalFinanceTracker` folder (the one containing `pom.xml`).
3. Allow VS Code to import the Maven project if prompted.
4. Open a terminal in VS Code and run:

   ```bash
   mvn clean compile exec:java
   ```

The first run downloads the SQLite JDBC dependency. The application creates `finance_tracker.db` in the project folder and initializes the tables and starter categories.

## Current functionality
- Redesigned desktop interface with a dark navigation sidebar, dashboard cards, clearer typography, and cleaner transaction tables
- Dashboard totals for income, expenses, and net balance
- Add income and expense transactions
- View transaction history
- Delete a selected transaction
- SQLite database with primary and foreign keys
- Starter categories for common spending types

## Database structure
- `users`: local user profile record
- `categories`: transaction categories
- `transactions`: income/expense records linked to a category and user
- `savings_goals`: savings target, current saved amount, and target date

## Planned improvements
Editing transactions, category management, monthly charts, savings-goal screens, and transaction search.
