DROP TABLE IF EXISTS account_holders;
DROP TABLE IF EXISTS holders;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS banks;

CREATE TABLE banks (
    id SERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE accounts (
    id SERIAL PRIMARY KEY,
    bank_id INT NOT NULL REFERENCES banks(id) ON DELETE CASCADE,
    iban VARCHAR(34) NOT NULL UNIQUE,
    owner_name VARCHAR(120) NOT NULL,
    balance NUMERIC(18, 2) NOT NULL DEFAULT 0 CHECK (balance >= 0),
    currency CHAR(3) NOT NULL
);

CREATE TABLE holders (
    id SERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(180) UNIQUE
);

CREATE TABLE account_holders (
    account_id INT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    holder_id INT NOT NULL REFERENCES holders(id) ON DELETE CASCADE,
    role_name VARCHAR(40) NOT NULL DEFAULT 'CO_OWNER',
    PRIMARY KEY (account_id, holder_id)
);
