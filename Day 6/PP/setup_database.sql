-- Advanced JDBC Concepts Database Setup
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

-- Table 1: products (for Section 1: JDBC Data Types - BigDecimal, Date, Timestamp, Boolean, etc.)
DROP TABLE IF EXISTS products;
CREATE TABLE products (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    in_stock BOOLEAN DEFAULT TRUE,
    created_date DATE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table 2: students (for Section 2, 3, 6: Queries, Updatable ResultSets, Batch Processing & DAO)
DROP TABLE IF EXISTS students;
CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    course VARCHAR(50),
    marks DOUBLE
);

INSERT INTO students (id, name, email, age, course, marks) VALUES
(101, 'Rahul Sharma', 'rahul@mail.com', 20, 'Computer Science', 88.5),
(102, 'Priya Patel', 'priya@mail.com', 21, 'Information Technology', 92.0),
(103, 'Amit Verma', 'amit@mail.com', 22, 'Data Science', 84.0),
(104, 'Sneha Nair', 'sneha@mail.com', 20, 'AI & ML', 90.0);

-- Table 3: accounts (for Section 5: Transaction Management - Commit, Rollback, Savepoints)
DROP TABLE IF EXISTS accounts;
CREATE TABLE accounts (
    id INT PRIMARY KEY,
    account_holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL
);

INSERT INTO accounts (id, account_holder, balance) VALUES
(1, 'Account A (Sender)', 20000.00),
(2, 'Account B (Receiver)', 10000.00);

SELECT * FROM students;
SELECT * FROM accounts;
