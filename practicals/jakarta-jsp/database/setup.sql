-- ============================================================
--  AJT Unit 7 - Server Pages (JSP) and Standard Tag Library (JSTL)
--  Author: sandeeprsuthar
--  Run once:   mysql -u root -p < setup.sql
--  (or open this file in MySQL Workbench and click Execute)
-- ============================================================

CREATE DATABASE IF NOT EXISTS ajt_unit7;
USE ajt_unit7;

-- J11: JSTL SQL tags (query, update, param, transaction)
CREATE TABLE IF NOT EXISTS product (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(80)   NOT NULL,
    category  VARCHAR(30)   NOT NULL,
    price     DECIMAL(10,2) NOT NULL,
    stock     INT           NOT NULL
);

INSERT IGNORE INTO product (id, name, category, price, stock) VALUES
(1, 'Java: The Complete Reference', 'Books',       899.00, 25),
(2, 'Head First Servlets and JSP',  'Books',       749.00, 10),
(3, 'Wireless Keyboard',            'Electronics', 1299.00, 8),
(4, 'USB-C Hub',                    'Electronics', 1599.00, 0),
(5, 'Lab Coat (Medium)',            'Apparel',     450.00, 40);

CREATE TABLE IF NOT EXISTS product_order (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL,
    customer    VARCHAR(60) NOT NULL,
    ordered_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES product(id)
);

-- J13: MVC profile editor (lab experiment 10). password = SHA-256 of salt + password
CREATE TABLE IF NOT EXISTS user_profile (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(40)  NOT NULL UNIQUE,
    salt          VARCHAR(32)  NOT NULL,
    password_hash CHAR(64)     NOT NULL,
    full_name     VARCHAR(60)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    phone         VARCHAR(10),
    city          VARCHAR(40),
    bio           VARCHAR(300),
    updated_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Demo logins:  sandeep / java123   |   priya / priya123
INSERT IGNORE INTO user_profile (username, salt, password_hash, full_name, email, phone, city, bio) VALUES
('sandeep', 'u7s001', SHA2(CONCAT('u7s001', 'java123'),  256), 'Sandeep R. Suthar', 'sandeep@ddu.ac.in', '9876543210', 'Nadiad', 'B.Tech IT student who enjoys Java and web development.'),
('priya',   'u7s002', SHA2(CONCAT('u7s002', 'priya123'), 256), 'Priya Mehta',       'priya@ddu.ac.in',   '9898989898', 'Anand',  'Interested in data science.');

-- J14: student result portal
CREATE TABLE IF NOT EXISTS result_student (
    enrollment  VARCHAR(15) PRIMARY KEY,
    name        VARCHAR(60) NOT NULL,
    branch      VARCHAR(10) NOT NULL,
    semester    INT         NOT NULL
);

CREATE TABLE IF NOT EXISTS subject (
    code     VARCHAR(10) PRIMARY KEY,
    name     VARCHAR(60) NOT NULL,
    credits  INT         NOT NULL
);

CREATE TABLE IF NOT EXISTS mark (
    enrollment    VARCHAR(15) NOT NULL,
    subject_code  VARCHAR(10) NOT NULL,
    internal      INT NOT NULL,      -- out of 40
    external      INT NOT NULL,      -- out of 60
    PRIMARY KEY (enrollment, subject_code),
    FOREIGN KEY (enrollment) REFERENCES result_student(enrollment),
    FOREIGN KEY (subject_code) REFERENCES subject(code)
);

INSERT IGNORE INTO result_student VALUES
('22IT001', 'Sandeep R. Suthar', 'IT', 5),
('22IT002', 'Priya Mehta',       'IT', 5),
('22IT003', 'Karan Patel',       'IT', 5),
('22IT004', 'Sneha Joshi',       'IT', 5);

INSERT IGNORE INTO subject VALUES
('IT501', 'Advanced Java Technology', 5),
('IT502', 'Database Management Systems', 4),
('IT503', 'Computer Networks', 4),
('IT504', 'Software Engineering', 3),
('IT505', 'Design and Analysis of Algorithms', 4);

INSERT IGNORE INTO mark VALUES
('22IT001','IT501',36,52), ('22IT001','IT502',32,47), ('22IT001','IT503',30,41), ('22IT001','IT504',35,50), ('22IT001','IT505',28,39),
('22IT002','IT501',39,57), ('22IT002','IT502',37,55), ('22IT002','IT503',36,52), ('22IT002','IT504',38,56), ('22IT002','IT505',35,51),
('22IT003','IT501',22,25), ('22IT003','IT502',18,20), ('22IT003','IT503',25,31), ('22IT003','IT504',27,33), ('22IT003','IT505',15,12),
('22IT004','IT501',34,49), ('22IT004','IT502',36,51), ('22IT004','IT503',33,45), ('22IT004','IT504',30,44), ('22IT004','IT505',31,46);
