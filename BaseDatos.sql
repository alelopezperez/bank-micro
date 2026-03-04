-- ============================================================
-- BaseDatos.sql
-- Banking Microservices - Database Schema and Sample Data
-- ============================================================

-- ============================================================
-- CLIENT SERVICE DATABASE (clientdb)
-- ============================================================

-- Clients table (extends Person)
CREATE TABLE IF NOT EXISTS clients (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL,
    gender          VARCHAR(20)  NOT NULL,
    age             INTEGER      NOT NULL,
    identification  VARCHAR(50)  NOT NULL UNIQUE,
    address         VARCHAR(200) NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    client_id       VARCHAR(50)  NOT NULL UNIQUE,
    password        VARCHAR(100) NOT NULL,
    status          BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Sample data: clients
INSERT INTO clients (name, gender, age, identification, address, phone, client_id, password, status)
VALUES
    ('Jose Lema',         'Male',   35, 'ID001', 'Otavalo sn y principal', '098254785', 'JL001', '1234', TRUE),
    ('Marianela Montalvo','Female', 28, 'ID002', 'Amazonas y NNUU',        '097548965', 'MM001', '5678', TRUE),
    ('Juan Osorio',       'Male',   40, 'ID003', '13 junio y Equinoccial', '098874587', 'JO001', '1245', TRUE);


-- ============================================================
-- ACCOUNT SERVICE DATABASE (accountdb)
-- ============================================================

-- Accounts table
CREATE TABLE IF NOT EXISTS accounts (
    id              BIGSERIAL PRIMARY KEY,
    account_number  VARCHAR(20)      NOT NULL UNIQUE,
    account_type    VARCHAR(20)      NOT NULL,
    initial_balance NUMERIC(15, 2)   NOT NULL DEFAULT 0,
    current_balance NUMERIC(15, 2)   NOT NULL DEFAULT 0,
    status          BOOLEAN          NOT NULL DEFAULT TRUE,
    client_id       VARCHAR(50)      NOT NULL
);

-- Movements table
CREATE TABLE IF NOT EXISTS movements (
    id              BIGSERIAL PRIMARY KEY,
    date            DATE             NOT NULL,
    movement_type   VARCHAR(20)      NOT NULL,
    value           NUMERIC(15, 2)   NOT NULL,
    balance         NUMERIC(15, 2)   NOT NULL,
    account_id      BIGINT           NOT NULL REFERENCES accounts(id) ON DELETE CASCADE
);

-- Sample data: accounts
INSERT INTO accounts (account_number, account_type, initial_balance, current_balance, status, client_id)
VALUES
    ('478758', 'Savings',  2000.00, 2000.00, TRUE, 'JL001'),
    ('225487', 'Checking',  100.00,  100.00, TRUE, 'MM001'),
    ('495878', 'Savings',     0.00,    0.00, TRUE, 'JO001'),
    ('496825', 'Savings',   540.00,  540.00, TRUE, 'MM001'),
    ('585545', 'Checking', 1000.00, 1000.00, TRUE, 'JL001');

-- Sample data: movements based on the use cases
INSERT INTO movements (date, movement_type, value, balance, account_id)
VALUES
    ('2022-02-08', 'WITHDRAWAL', -575.00, 1425.00, (SELECT id FROM accounts WHERE account_number = '478758')),
    ('2022-02-10', 'DEPOSIT',    600.00,   700.00, (SELECT id FROM accounts WHERE account_number = '225487')),
    ('2022-02-09', 'DEPOSIT',    150.00,   150.00, (SELECT id FROM accounts WHERE account_number = '495878')),
    ('2022-02-08', 'WITHDRAWAL', -540.00,    0.00, (SELECT id FROM accounts WHERE account_number = '496825'));

-- Update account current balances after movements
UPDATE accounts SET current_balance = 1425.00 WHERE account_number = '478758';
UPDATE accounts SET current_balance = 700.00  WHERE account_number = '225487';
UPDATE accounts SET current_balance = 150.00  WHERE account_number = '495878';
UPDATE accounts SET current_balance = 0.00    WHERE account_number = '496825';
