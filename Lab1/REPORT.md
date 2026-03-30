# Lab 1 Report

## Design decisions
I implemented the app as a JavaFX interface with clear separation between UI and data access.
`BankAppFrame` contains only interaction logic, while JDBC logic is in repositories (`BankRepository`, `AccountRepository`) and connection setup is centralized in `DatabaseManager`.

The data model includes:
- 1-N relation: `banks` -> `accounts`
- M-N relation: `accounts` <-> `holders` through `account_holders`

## Challenges and solutions
1. **Resource and query safety**
   - Problem: avoid leaks and SQL injection.
   - Solution: all DB operations use try-with-resources and `PreparedStatement` with parameters.

2. **UI synchronization in master-detail flow**
   - Problem: child records and M-N details must update when selection changes.
   - Solution: selection listeners reload accounts on bank selection, then reload holders on account selection.

3. **Usability improvement**
   - Added a minimal search field for accounts (IBAN/owner/currency), useful when a bank has many records.

## What I learned
- How to build a desktop CRUD app with low-level JDBC (without ORM).
- How to model and query both 1-N and M-N relations in PostgreSQL.
- How to structure desktop code cleanly by separating UI and persistence.
