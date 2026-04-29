-- =====================================================================
-- Exam Hall Seating Arrangement System - MySQL Schema
-- Run once before starting the Java application:
--     mysql -u root -p < schema.sql
-- =====================================================================

DROP DATABASE IF EXISTS seating_db;
CREATE DATABASE seating_db;
USE seating_db;

-- ---------------------------------------------------------------------
-- Student
-- ---------------------------------------------------------------------
CREATE TABLE student (
    student_id  INT AUTO_INCREMENT PRIMARY KEY,
    roll_no     VARCHAR(20) NOT NULL UNIQUE,
    name        VARCHAR(80) NOT NULL,
    department  VARCHAR(60) NOT NULL,
    semester    INT,
    email       VARCHAR(100)
);

-- ---------------------------------------------------------------------
-- Exam hall
-- ---------------------------------------------------------------------
CREATE TABLE exam_hall (
    hall_id    INT AUTO_INCREMENT PRIMARY KEY,
    hall_name  VARCHAR(60) NOT NULL UNIQUE,
    location   VARCHAR(100),
    capacity   INT NOT NULL CHECK (capacity > 0)
);

-- ---------------------------------------------------------------------
-- Seating allocation
-- ---------------------------------------------------------------------
CREATE TABLE seating_allocation (
    seat_id      INT AUTO_INCREMENT PRIMARY KEY,
    student_id   INT NOT NULL,
    hall_id      INT NOT NULL,
    seat_number  INT NOT NULL,
    exam_date    DATE NOT NULL,
    UNIQUE KEY uniq_seat (hall_id, seat_number, exam_date),
    UNIQUE KEY uniq_student_exam (student_id, exam_date),
    FOREIGN KEY (student_id) REFERENCES student(student_id)   ON DELETE CASCADE,
    FOREIGN KEY (hall_id)    REFERENCES exam_hall(hall_id)    ON DELETE CASCADE
);

-- ---------------------------------------------------------------------
-- Sample data
-- ---------------------------------------------------------------------
INSERT INTO exam_hall (hall_name, location, capacity) VALUES
    ('Hall A', 'Block 1, Floor 1', 30),
    ('Hall B', 'Block 1, Floor 2', 40),
    ('Hall C', 'Block 2, Floor 1', 25);

INSERT INTO student (roll_no, name, department, semester, email) VALUES
    ('CSE001', 'Aarav Sharma',  'CSE',  4, 'aarav@uni.edu'),
    ('CSE002', 'Diya Patel',    'CSE',  4, 'diya@uni.edu'),
    ('CSE003', 'Rohan Mehta',   'CSE',  4, 'rohan@uni.edu'),
    ('ECE001', 'Isha Verma',    'ECE',  4, 'isha@uni.edu'),
    ('ECE002', 'Kabir Singh',   'ECE',  4, 'kabir@uni.edu'),
    ('ECE003', 'Meera Iyer',    'ECE',  4, 'meera@uni.edu'),
    ('MEC001', 'Arjun Nair',    'MECH', 4, 'arjun@uni.edu'),
    ('MEC002', 'Sara Khan',     'MECH', 4, 'sara@uni.edu'),
    ('CIV001', 'Ved Reddy',     'CIVIL',4, 'ved@uni.edu'),
    ('CIV002', 'Tara Joshi',    'CIVIL',4, 'tara@uni.edu');
