-- ============================================================
--  AJT Unit 6 - Servlets
--  Author: sandeeprsuthar
--  Run once:   mysql -u root -p < setup.sql
--  (or open this file in MySQL Workbench and click Execute)
-- ============================================================

CREATE DATABASE IF NOT EXISTS ajt_unit6;
USE ajt_unit6;

-- S06 registration, S07 login, S12 CSV export, S17 REST API
-- password = PBKDF2WithHmacSHA256, stored as  iterations:base64(salt):base64(hash)
CREATE TABLE IF NOT EXISTS student_account (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    enrollment    VARCHAR(15)  NOT NULL UNIQUE,
    full_name     VARCHAR(60)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    mobile        VARCHAR(10)  NOT NULL,
    gender        VARCHAR(10)  NOT NULL,
    branch        VARCHAR(10)  NOT NULL,
    semester      INT          NOT NULL,
    dob           DATE         NOT NULL,
    skills        VARCHAR(200),
    role          VARCHAR(10)  NOT NULL DEFAULT 'STUDENT',
    password_hash VARCHAR(120) NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Demo logins:  22IT001 / Student@123  (student)   |   ADMIN001 / Admin@123  (admin)
INSERT IGNORE INTO student_account (enrollment, full_name, email, mobile, gender, branch, semester, dob, skills, role, password_hash) VALUES
('22IT001',  'Sandeep R. Suthar', 'sandeep@ddu.ac.in', '9876543210', 'Male',   'IT', 5, '2004-08-15', 'Java,SQL,Git', 'STUDENT',
 '65536:YWp0LWRlbW8tc2FsdC0wMQ==:CLwdqNQQRbQfLCOVuHuAiTnreVnCVDxd2sWjVrLpQIs='),
('22IT002',  'Priya Mehta',       'priya@ddu.ac.in',   '9898989898', 'Female', 'IT', 5, '2004-02-11', 'Python,ML', 'STUDENT',
 '65536:YWp0LWRlbW8tc2FsdC0wMQ==:CLwdqNQQRbQfLCOVuHuAiTnreVnCVDxd2sWjVrLpQIs='),
('ADMIN001', 'Lab Administrator', 'admin@ddu.ac.in',   '9000000001', 'Other',  'IT', 1, '1990-01-01', '', 'ADMIN',
 '65536:YWp0LWRlbW8tc2FsdC0wMQ==:/pabRPLyNAraN97Z5dp+gIY0dSfo4WLX/sluiS9KVaQ=');

-- S15 file upload metadata (files themselves are stored on disk)
CREATE TABLE IF NOT EXISTS uploaded_file (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    original_name VARCHAR(200) NOT NULL,
    stored_name   VARCHAR(80)  NOT NULL,
    content_type  VARCHAR(100) NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    uploaded_by   VARCHAR(60)  NOT NULL,
    uploaded_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- S16 shopping cart and orders
CREATE TABLE IF NOT EXISTS product (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    name   VARCHAR(80)   NOT NULL,
    price  DECIMAL(10,2) NOT NULL,
    stock  INT           NOT NULL
);

INSERT IGNORE INTO product (id, name, price, stock) VALUES
(1, 'Java Programming Textbook', 650.00, 20),
(2, 'Scientific Calculator',     899.00, 15),
(3, 'USB Pen Drive 64 GB',       499.00, 40),
(4, 'Lab Record Notebook',        80.00, 200),
(5, 'Engineering Drawing Kit',   350.00, 3);

CREATE TABLE IF NOT EXISTS customer_order (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    customer    VARCHAR(60)   NOT NULL,
    total       DECIMAL(10,2) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_item (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    order_id    INT           NOT NULL,
    product_id  INT           NOT NULL,
    quantity    INT           NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES customer_order(id),
    FOREIGN KEY (product_id) REFERENCES product(id)
);
