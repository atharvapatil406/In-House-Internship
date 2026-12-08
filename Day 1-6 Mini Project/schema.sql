-- Online Student Course Registration & Management System Schema
CREATE DATABASE IF NOT EXISTS courseregdb;
USE courseregdb;

DROP TABLE IF EXISTS registrations;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'STUDENT'
);

CREATE TABLE courses (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    instructor VARCHAR(100) NOT NULL,
    duration VARCHAR(50) NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL
);

CREATE TABLE registrations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_student_course (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);

-- Seed Admin and Sample Student Accounts (SHA-256 hashed passwords)
-- Admin Login: admin@college.edu / admin123
-- Student Login: rahul@college.edu / student123
INSERT INTO students (name, email, password, mobile, role) VALUES
('System Admin', 'admin@college.edu', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', '9999999999', 'ADMIN'),
('Rahul Sharma', 'rahul@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549063afcbc4db1a1cbc645853', '9876543210', 'STUDENT'),
('Priya Patel', 'priya@college.edu', '703b0a3d6ad75b649a28adde7d83c6251da457549063afcbc4db1a1cbc645853', '9876543211', 'STUDENT');

INSERT INTO courses (name, instructor, duration, total_seats, available_seats) VALUES
('Enterprise Java & Servlets', 'Dr. A. K. Verma', '8 Weeks', 40, 38),
('Database Management Systems', 'Prof. Sneha Nair', '6 Weeks', 50, 49),
('Full Stack Web Development', 'Prof. R. Deshmukh', '10 Weeks', 35, 35),
('Cloud Computing & DevOps', 'Dr. M. Kulkarni', '8 Weeks', 25, 25),
('Data Structures & Algorithms', 'Prof. K. Iyer', '12 Weeks', 30, 0);

INSERT INTO registrations (student_id, course_id) VALUES (2, 1), (2, 2);

SELECT * FROM students;
SELECT * FROM courses;
SELECT * FROM registrations;
