-- ================================================
--   JAVA LAB MANAGEMENT SYSTEM - DATABASE SETUP
--   Run this file once in MySQL before starting
-- ================================================

CREATE DATABASE IF NOT EXISTS java_lab_db;
USE java_lab_db;

-- Table 1: Students
CREATE TABLE IF NOT EXISTS students (
    roll_no     VARCHAR(20) PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    class       VARCHAR(30),
    email       VARCHAR(100)
);

-- Table 2: Attendance
CREATE TABLE IF NOT EXISTS attendance (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    roll_no     VARCHAR(20),
    date        DATE NOT NULL,
    status      ENUM('P', 'A') NOT NULL,
    FOREIGN KEY (roll_no) REFERENCES students(roll_no) ON DELETE CASCADE
);

-- Table 3: Practicals
CREATE TABLE IF NOT EXISTS practicals (
    practical_id    INT AUTO_INCREMENT PRIMARY KEY,
    title           VARCHAR(100) NOT NULL,
    max_marks       INT NOT NULL,
    lab_date        DATE
);

-- Table 4: Submissions (links students to practicals)
CREATE TABLE IF NOT EXISTS submissions (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    roll_no         VARCHAR(20),
    practical_id    INT,
    submitted       ENUM('Y', 'N') DEFAULT 'N',
    marks_obtained  INT DEFAULT 0,
    FOREIGN KEY (roll_no) REFERENCES students(roll_no) ON DELETE CASCADE,
    FOREIGN KEY (practical_id) REFERENCES practicals(practical_id) ON DELETE CASCADE
);

-- ================================================
--   SAMPLE DATA (optional, for testing)
-- ================================================

INSERT INTO students VALUES
('101', 'Amit Sharma',   'B.Tech CS-A', 'amit@example.com'),
('102', 'Priya Singh',   'B.Tech CS-A', 'priya@example.com'),
('103', 'Rahul Verma',   'B.Tech CS-A', 'rahul@example.com'),
('104', 'Neha Gupta',    'B.Tech CS-A', 'neha@example.com'),
('105', 'Rohan Mehta',   'B.Tech CS-A', 'rohan@example.com');

INSERT INTO practicals (title, max_marks, lab_date) VALUES
('Hello World & Basic I/O',     10, '2025-01-10'),
('Loops and Conditionals',      10, '2025-01-17'),
('Arrays and Strings',          10, '2025-01-24'),
('OOP - Classes and Objects',   10, '2025-01-31'),
('Inheritance & Polymorphism',  10, '2025-02-07');
