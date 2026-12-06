-- Step 2: Create Database and Table
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

DROP TABLE IF EXISTS students;
CREATE TABLE students (
    id INT PRIMARY KEY,
    name VARCHAR(50),
    age INT,
    email VARCHAR(100)
);

-- Insert Sample Records
INSERT INTO students VALUES
(1, 'Rahul', 20, 'rahul@gmail.com'),
(2, 'Priya', 21, 'priya@gmail.com'),
(3, 'Amit', 22, 'amit@gmail.com');

SELECT * FROM students;

-- Step 8 (Practical 5): Stored Procedure for CallableStatement
DROP PROCEDURE IF EXISTS getStudent;
DELIMITER //
CREATE PROCEDURE getStudent()
BEGIN
    SELECT * FROM students;
END //
DELIMITER ;
