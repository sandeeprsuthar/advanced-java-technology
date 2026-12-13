-- ============================================================
--  AJT Unit 5 - MVC and Jakarta EE components
--  Author: sandeeprsuthar
--  Run once:   mysql -u root -p < setup.sql
--  (or open this file in MySQL Workbench and click Execute)
-- ============================================================

CREATE DATABASE IF NOT EXISTS ajt_unit5;
USE ajt_unit5;

-- P03, P04: student records (MVC + DAO)
CREATE TABLE IF NOT EXISTS student (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    roll_no     VARCHAR(20)  NOT NULL UNIQUE,
    name        VARCHAR(60)  NOT NULL,
    email       VARCHAR(100) NOT NULL,
    branch      VARCHAR(10)  NOT NULL,
    cgpa        DECIMAL(4,2) NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT IGNORE INTO student (roll_no, name, email, branch, cgpa) VALUES
('22IT001', 'Rahul Shah',   'rahul@ddu.ac.in',  'IT', 8.45),
('22IT002', 'Priya Mehta',  'priya@ddu.ac.in',  'IT', 9.12),
('22CE014', 'Karan Patel',  'karan@ddu.ac.in',  'CE', 7.30),
('22EC021', 'Sneha Joshi',  'sneha@ddu.ac.in',  'EC', 8.90),
('22IT033', 'Vikram Desai', 'vikram@ddu.ac.in', 'IT', 6.85);

-- P05: product catalogue (Front Controller + Command)
CREATE TABLE IF NOT EXISTS product (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL,
    category    VARCHAR(30)  NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    stock       INT NOT NULL,
    description VARCHAR(255)
);

INSERT IGNORE INTO product (id, name, category, price, stock, description) VALUES
(1, 'Laptop 14 inch',                   'Electronics', 54999.00,  12, 'Core i5, 16 GB RAM, 512 GB SSD'),
(2, 'Wireless Mouse',                   'Electronics',   599.00, 140, '2.4 GHz, silent clicks'),
(3, 'Head First Servlets and JSP',      'Books',         899.00,  25, 'Bryan Basham, Kathy Sierra, Bert Bates'),
(4, 'Head First Design Patterns',       'Books',        1099.00,   0, 'Eric Freeman, Elisabeth Robson'),
(5, 'Engineering Notebook (pack of 5)', 'Stationery',    250.00, 300, 'A4, 200 pages each');

-- P07, P08: users for login (password = SHA-256 of salt + password)
CREATE TABLE IF NOT EXISTS app_user (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(40)  NOT NULL UNIQUE,
    salt          VARCHAR(32)  NOT NULL,
    password_hash CHAR(64)     NOT NULL,
    full_name     VARCHAR(60)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL DEFAULT 'USER'
);

-- Demo logins:  admin / admin123   |   sandeep / java123   |   l1agent / agent123
INSERT IGNORE INTO app_user (username, salt, password_hash, full_name, email, role) VALUES
('admin',   's4lt01', SHA2(CONCAT('s4lt01', 'admin123'), 256), 'System Admin',       'admin@ddu.ac.in',   'ADMIN'),
('sandeep', 's4lt02', SHA2(CONCAT('s4lt02', 'java123'),  256), 'Sandeep R. Suthar',  'sandeep@ddu.ac.in', 'USER'),
('l1agent', 's4lt03', SHA2(CONCAT('s4lt03', 'agent123'), 256), 'Level-1 Support',    'support@ddu.ac.in', 'AGENT');

-- P06: comment wall (Decorator - input sanitising)
CREATE TABLE IF NOT EXISTS wall_post (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    author     VARCHAR(60)  NOT NULL,
    message    VARCHAR(500) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- P08: help-desk tickets (MVC + Chain of Responsibility)
CREATE TABLE IF NOT EXISTS ticket (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(120) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    category    VARCHAR(20)  NOT NULL,
    priority    VARCHAR(10)  NOT NULL,
    status      VARCHAR(15)  NOT NULL DEFAULT 'OPEN',
    raised_by   VARCHAR(40)  NOT NULL,
    assigned_to VARCHAR(60),
    sla_hours   INT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
