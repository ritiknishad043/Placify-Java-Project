CREATE DATABASE IF NOT EXISTS placify_console;
USE placify_console;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS activity_log, applications, jobs, recruiters, students, companies, users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'RECRUITER') NOT NULL
);

CREATE TABLE companies (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    location VARCHAR(100),
    description VARCHAR(255)
);

CREATE TABLE students (
    user_id INT PRIMARY KEY,
    branch VARCHAR(100),
    cgpa DECIMAL(4,2),
    skills TEXT,
    phone VARCHAR(15),
    batch INT,
    resume_url VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CHECK (cgpa >= 0 AND cgpa <= 10)
);

CREATE TABLE recruiters (
    user_id INT PRIMARY KEY,
    company_id INT NOT NULL,
    designation VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id)
);

CREATE TABLE jobs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    recruiter_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    location VARCHAR(100) NOT NULL DEFAULT 'Remote',
    job_type VARCHAR(30) NOT NULL DEFAULT 'Internship',
    stipend DOUBLE,
    openings INT NOT NULL,
    min_cgpa DECIMAL(4,2),
    deadline DATE NOT NULL,
    FOREIGN KEY (recruiter_id) REFERENCES recruiters(user_id),
    CHECK (stipend >= 0),
    CHECK (openings >= 0),
    CHECK (min_cgpa >= 0 AND min_cgpa <= 10)
);

CREATE TABLE applications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    job_id INT NOT NULL,
    applied_date DATE NOT NULL,
    status ENUM('APPLIED', 'SHORTLISTED', 'REJECTED') DEFAULT 'APPLIED',
    FOREIGN KEY (student_id) REFERENCES students(user_id),
    FOREIGN KEY (job_id) REFERENCES jobs(id),
    UNIQUE (student_id, job_id)
);

CREATE TABLE activity_log (
    id INT PRIMARY KEY AUTO_INCREMENT,
    message VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
