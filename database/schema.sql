-- =====================================================================
-- Zeal Education Manager - Database Schema
-- =====================================================================
-- Author: Zeal Education Manager Dev Team
-- Description: Full relational schema for the Education Management
--              System. Run this script on a fresh MySQL 8.x instance.
-- =====================================================================

DROP DATABASE IF EXISTS zeal_education_manager;
CREATE DATABASE zeal_education_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE zeal_education_manager;

-- ---------------------------------------------------------------------
-- Table: users
-- Stores login accounts for staff/admin who use the system.
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    role          ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF',
    status        ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: courses
-- Master data for courses offered by the institute.
-- ---------------------------------------------------------------------
CREATE TABLE courses (
    course_id     INT AUTO_INCREMENT PRIMARY KEY,
    course_code   VARCHAR(20)  NOT NULL UNIQUE,
    course_name   VARCHAR(150) NOT NULL,
    duration_months INT NOT NULL,
    fees          DECIMAL(10,2) NOT NULL,
    description   TEXT,
    status        ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_course_name (course_name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: faculty
-- Teaching staff records.
-- ---------------------------------------------------------------------
CREATE TABLE faculty (
    faculty_id     INT AUTO_INCREMENT PRIMARY KEY,
    full_name      VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    phone          VARCHAR(15)  NOT NULL,
    qualification  VARCHAR(150),
    specialization VARCHAR(150),
    joining_date   DATE NOT NULL,
    status         ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_faculty_name (full_name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: batches
-- A batch is an instance of a course, run by a faculty member.
-- ---------------------------------------------------------------------
CREATE TABLE batches (
    batch_id      INT AUTO_INCREMENT PRIMARY KEY,
    batch_name    VARCHAR(100) NOT NULL,
    course_id     INT NOT NULL,
    faculty_id    INT NOT NULL,
    start_date    DATE NOT NULL,
    end_date      DATE NOT NULL,
    timing        VARCHAR(50) NOT NULL,
    status        ENUM('UPCOMING', 'ONGOING', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'UPCOMING',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_batch_course  FOREIGN KEY (course_id)  REFERENCES courses(course_id)  ON DELETE RESTRICT,
    CONSTRAINT fk_batch_faculty FOREIGN KEY (faculty_id) REFERENCES faculty(faculty_id) ON DELETE RESTRICT,
    INDEX idx_batch_name (batch_name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: candidates
-- Enrolled students.
-- ---------------------------------------------------------------------
CREATE TABLE candidates (
    candidate_id  INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(15)  NOT NULL,
    dob           DATE NOT NULL,
    gender        ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    address       VARCHAR(255),
    course_id     INT NOT NULL,
    batch_id      INT NULL,
    outstanding_fee DECIMAL(10,2) DEFAULT 0.00,
    installments_paid INT DEFAULT 0,
    discount_given DECIMAL(10,2) DEFAULT 0.00,
    fine_details  VARCHAR(255),
    payment_mode  VARCHAR(50),
    material_issued VARCHAR(255),
    applied_for_certificate BOOLEAN DEFAULT FALSE,
    break_of_student VARCHAR(255),
    hours_worked  INT DEFAULT 0,
    comments_suggestions TEXT,
    status        ENUM('ACTIVE', 'COMPLETED', 'DROPPED') NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_candidate_course FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE RESTRICT,
    CONSTRAINT fk_candidate_batch  FOREIGN KEY (batch_id)  REFERENCES batches(batch_id)  ON DELETE SET NULL,
    INDEX idx_candidate_name (full_name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: exams
-- An exam is scheduled for a specific batch.
-- ---------------------------------------------------------------------
CREATE TABLE exams (
    exam_id       INT AUTO_INCREMENT PRIMARY KEY,
    exam_name     VARCHAR(150) NOT NULL,
    batch_id      INT NOT NULL,
    exam_date     DATE NOT NULL,
    total_marks   INT NOT NULL,
    passing_marks INT NOT NULL,
    status        ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exam_batch FOREIGN KEY (batch_id) REFERENCES batches(batch_id) ON DELETE CASCADE,
    INDEX idx_exam_name (exam_name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: exam_results
-- Junction table: marks scored by a candidate in an exam.
-- ---------------------------------------------------------------------
CREATE TABLE exam_results (
    result_id      INT AUTO_INCREMENT PRIMARY KEY,
    exam_id        INT NOT NULL,
    candidate_id   INT NOT NULL,
    marks_obtained INT NOT NULL,
    result_status  ENUM('PASS', 'FAIL') NOT NULL,
    remarks        VARCHAR(255),
    created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_result_exam      FOREIGN KEY (exam_id)      REFERENCES exams(exam_id)           ON DELETE CASCADE,
    CONSTRAINT fk_result_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(candidate_id)  ON DELETE CASCADE,
    UNIQUE KEY uq_exam_candidate (exam_id, candidate_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table: enquiries
-- Prospective candidate enquiries (pre-admission leads).
-- ---------------------------------------------------------------------
CREATE TABLE enquiries (
    enquiry_id           INT AUTO_INCREMENT PRIMARY KEY,
    full_name            VARCHAR(100) NOT NULL,
    email                VARCHAR(100) NOT NULL,
    phone                VARCHAR(15)  NOT NULL,
    course_interested_id INT NULL,
    message              TEXT,
    follow_up_date       DATE,
    status               ENUM('NEW', 'IN_PROGRESS', 'CONVERTED', 'CLOSED') NOT NULL DEFAULT 'NEW',
    created_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_enquiry_course FOREIGN KEY (course_interested_id) REFERENCES courses(course_id) ON DELETE SET NULL,
    INDEX idx_enquiry_name (full_name)
) ENGINE=InnoDB;

-- =====================================================================
-- Seed Data
-- =====================================================================

-- Default admin login -> username: admin | password: Admin@123
-- (Password hash generated using BCrypt via PasswordUtil.java - see util package)
INSERT INTO users (username, password_hash, full_name, email, role, status)
VALUES ('admin', '$2a$12$cF0neDw5zBpP5gPvAQCyhe1EpwxcLPtWQZq8WG8KfjtAsvlg/FHeq', 'System Administrator', 'admin@zealeducation.com', 'ADMIN', 'ACTIVE');

INSERT INTO courses (course_code, course_name, duration_months, fees, description, status) VALUES
('JAVA101', 'Core Java Programming', 3, 15000.00, 'Fundamentals of Java programming language.', 'ACTIVE'),
('WEB201',  'Full Stack Web Development', 6, 45000.00, 'HTML, CSS, JS, JSP, Servlets and Spring Boot.', 'ACTIVE'),
('DATA301', 'Data Science with Python', 4, 35000.00, 'Python, Pandas, ML fundamentals.', 'ACTIVE');

INSERT INTO faculty (full_name, email, phone, qualification, specialization, joining_date, status) VALUES
('Rohan Mehta', 'rohan.mehta@zealeducation.com', '9876543210', 'M.Tech CSE', 'Java & Backend Systems', '2022-01-15', 'ACTIVE'),
('Priya Sharma', 'priya.sharma@zealeducation.com', '9876543211', 'MCA', 'Full Stack Development', '2021-06-01', 'ACTIVE');
