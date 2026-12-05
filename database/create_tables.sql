-- Academic ERP | Use Case 5.1: Student Domain CRUD
CREATE DATABASE IF NOT EXISTS academic_erp;
USE academic_erp;

CREATE TABLE domains (
    domain_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    program VARCHAR(100) NOT NULL,
    batch INT NOT NULL,
    capacity INT NOT NULL,
    qualification VARCHAR(255) NOT NULL
);

CREATE TABLE students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    roll_number VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150) NOT NULL UNIQUE,
    photograph_path VARCHAR(255),
    cgpa DECIMAL(4,2),
    total_credits INT,
    graduation_year INT,
    domain BIGINT NOT NULL
);

CREATE TABLE departments (
    department_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    capacity INT NOT NULL
);

CREATE TABLE employees (
    employee_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    email VARCHAR(150) NOT NULL UNIQUE,
    title VARCHAR(100),
    photograph_path VARCHAR(255),
    department BIGINT NOT NULL
);
