-- Student Management System Database Setup
CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

DROP TABLE IF EXISTS students;

CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    age INT,
    course VARCHAR(50),
    marks DOUBLE
);

-- Sample initial records for testing
INSERT INTO students (name, email, age, course, marks) VALUES
('Rahul Sharma', 'rahul@gmail.com', 20, 'Computer Science', 88.5),
('Priya Patel', 'priya@gmail.com', 21, 'Information Technology', 92.0),
('Amit Verma', 'amit@gmail.com', 22, 'Data Science', 84.0);

SELECT * FROM students;
