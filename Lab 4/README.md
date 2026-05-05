# Lab1 Bank App (JavaFX + JDBC)

Desktop CRUD application for a small banking domain, implemented with JavaFX and JDBC.

## Features
- Master-detail UI: banks -> accounts
- Many-to-many view: account holders for selected account
- Account CRUD (add, update, delete)
- Account search by IBAN, owner, or currency
- SQL-safe operations using `PreparedStatement`

## Project Structure
- `src/main/java/ro/mpp2026/bankapp/Main.java` - application entry point
- `src/main/java/ro/mpp2026/bankapp/ui/BankAppFrame.java` - JavaFX UI
- `src/main/java/ro/mpp2026/bankapp/repo` - repository interfaces and implementations
- `src/main/java/ro/mpp2026/bankapp/db/DatabaseManager.java` - DB connection management
- `src/main/resources/schema_postgres.sql` - schema setup
- `src/main/resources/seed_postgres.sql` - sample data

## Database Setup
1. Create a PostgreSQL database (for example `bankapp`).
2. Execute:
   - `src/main/resources/schema_postgres.sql`
   - `src/main/resources/seed_postgres.sql`

## Configuration
The app reads DB settings from a `.env` file (loaded by `DotEnv`).

Example `.env`:

```env
DB_URL=jdbc:postgresql://localhost:5432/bankapp
DB_USER=postgres
DB_PASS=postgres
```
