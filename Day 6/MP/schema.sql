-- Bank Account Management System Database Schema
CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    account_id INT PRIMARY KEY AUTO_INCREMENT,
    account_holder VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    balance DECIMAL(12,2) DEFAULT 0.00,
    account_type VARCHAR(20), -- Savings / Current
    created_date DATE
);

CREATE TABLE transactions (
    txn_id INT PRIMARY KEY AUTO_INCREMENT,
    account_id INT,
    txn_type VARCHAR(10), -- DEBIT / CREDIT
    amount DECIMAL(12,2),
    txn_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    description VARCHAR(200),
    FOREIGN KEY (account_id) REFERENCES accounts(account_id) ON DELETE CASCADE
);

-- Seed initial sample accounts for immediate testing
INSERT INTO accounts (account_id, account_holder, email, balance, account_type, created_date) VALUES
(1001, 'Rahul Sharma', 'rahul@bank.com', 25000.00, 'Savings', '2026-01-15'),
(1002, 'Priya Patel', 'priya@bank.com', 50000.00, 'Current', '2026-02-10'),
(1003, 'Amit Verma', 'amit@bank.com', 12000.50, 'Savings', '2026-03-05');

INSERT INTO transactions (account_id, txn_type, amount, description) VALUES
(1001, 'CREDIT', 25000.00, 'Initial Account Opening Deposit'),
(1002, 'CREDIT', 50000.00, 'Initial Account Opening Deposit'),
(1003, 'CREDIT', 12000.50, 'Initial Account Opening Deposit');

SELECT * FROM accounts;
SELECT * FROM transactions;
