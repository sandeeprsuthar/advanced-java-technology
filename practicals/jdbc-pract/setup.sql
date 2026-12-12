-- ============================================================
--  JDBC Practicals - Database setup script (MySQL)
--  Author: sandeeprsuthar
--  Run once before the programs:
--     mysql -u root -p < setup.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS ajt_db;
USE ajt_db;

-- Main table used by most programs (P02 also creates it)
CREATE TABLE IF NOT EXISTS student (
    roll_no  INT PRIMARY KEY,
    name     VARCHAR(50) NOT NULL,
    branch   VARCHAR(30),
    marks    DOUBLE
);

-- Used by P09_Transaction (money transfer demo)
CREATE TABLE IF NOT EXISTS account (
    acc_no   INT PRIMARY KEY,
    holder   VARCHAR(50),
    balance  DOUBLE CHECK (balance >= 0)
);

INSERT IGNORE INTO account VALUES (101, 'Amit', 5000), (102, 'Neha', 3000);

-- Used by P14_ImageBlob
CREATE TABLE IF NOT EXISTS photo (
    id     INT PRIMARY KEY,
    name   VARCHAR(100),
    image  LONGBLOB
);

-- Stored procedures used by P08_CallableProcedure
DROP PROCEDURE IF EXISTS get_student;
DROP PROCEDURE IF EXISTS count_by_branch;

DELIMITER //

-- IN parameter -> returns a result set
CREATE PROCEDURE get_student(IN p_roll INT)
BEGIN
    SELECT * FROM student WHERE roll_no = p_roll;
END //

-- IN + OUT parameters
CREATE PROCEDURE count_by_branch(IN p_branch VARCHAR(30), OUT p_count INT)
BEGIN
    SELECT COUNT(*) INTO p_count FROM student WHERE branch = p_branch;
END //

DELIMITER ;

-- ---------- Tables for programs P17 - P26 ----------

-- Used by P19_LoginValidation
CREATE TABLE IF NOT EXISTS users (
    username  VARCHAR(30) PRIMARY KEY,
    password  VARCHAR(64) NOT NULL
);
INSERT IGNORE INTO users VALUES ('admin', 'admin123'), ('sandeep', 'java@123');

-- Used by P20_GeneratedKeys (AUTO_INCREMENT id)
CREATE TABLE IF NOT EXISTS product (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(50),
    price  DOUBLE
);
