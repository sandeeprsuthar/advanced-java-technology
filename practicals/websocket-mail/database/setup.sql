-- =====================================================================
-- AJT Unit 8 - Jakarta EE WebSocket and Jakarta Mail API
-- Author: sandeeprsuthar
-- Run:  mysql -u root -p < database/setup.sql      (safe to run again; it recreates the tables)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS ajt_unit8 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ajt_unit8;

DROP TABLE IF EXISTS user_token;
DROP TABLE IF EXISTS app_user;
DROP TABLE IF EXISTS mail_log;
DROP TABLE IF EXISTS poll_option;
DROP TABLE IF EXISTS poll;
DROP TABLE IF EXISTS chat_message;

-- W03: group chat history (lab experiment 11)
CREATE TABLE chat_message (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    room     VARCHAR(30)  NOT NULL,
    username VARCHAR(20)  NOT NULL,
    message  VARCHAR(500) NOT NULL,
    sent_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_room (room, id)
);

INSERT INTO chat_message (room, username, message) VALUES
 ('general',   'sandeep', 'Welcome to the AJT group chat!'),
 ('general',   'priya',   'Hi everyone, is the lab tomorrow at 10?'),
 ('java',      'sandeep', 'Tip: Tomcat 10+ needs jakarta.* imports, not javax.*'),
 ('placement', 'tpo',     'Resume submission for campus drive closes on Friday.');

-- W04: live classroom poll
CREATE TABLE poll (
    id       INT PRIMARY KEY,
    question VARCHAR(200) NOT NULL
);
CREATE TABLE poll_option (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    poll_id INT NOT NULL,
    label   VARCHAR(100) NOT NULL,
    votes   INT NOT NULL DEFAULT 0,
    FOREIGN KEY (poll_id) REFERENCES poll(id)
);
INSERT INTO poll VALUES (1, 'Which topic should we revise before the AJT exam?');
INSERT INTO poll_option (poll_id, label) VALUES
 (1, 'Servlets and filters'), (1, 'JSP and JSTL'), (1, 'WebSocket'), (1, 'Jakarta Mail'), (1, 'Design patterns');

-- Every e-mail the app sends (or would send in console mode) - shown at /mail/outbox
CREATE TABLE mail_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    to_addr     VARCHAR(500) NOT NULL,
    cc          VARCHAR(500),
    bcc         VARCHAR(500),
    subject     VARCHAR(200) NOT NULL,
    attachments VARCHAR(300),
    mode        VARCHAR(10)  NOT NULL,          -- CONSOLE or SMTP
    status      VARCHAR(10)  NOT NULL,          -- SENT, LOGGED or FAILED
    error       VARCHAR(500),
    raw_eml     MEDIUMTEXT,                     -- the full MIME message (.eml)
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- M03/M04: users who register with e-mail verification (lab experiment 12)
CREATE TABLE app_user (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(60)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(120) NOT NULL,        -- PBKDF2: iterations:salt:hash
    verified      TINYINT(1)   NOT NULL DEFAULT 0,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Verification links and OTPs. Only a SHA-256 hash is stored, never the token itself.
CREATE TABLE user_token (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT         NOT NULL,
    purpose    VARCHAR(10) NOT NULL,            -- VERIFY or RESET
    token_hash CHAR(64)    NOT NULL,
    expires_at DATETIME    NOT NULL,
    attempts   INT         NOT NULL DEFAULT 0,
    used       TINYINT(1)  NOT NULL DEFAULT 0,
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES app_user(id) ON DELETE CASCADE,
    INDEX idx_token (token_hash)
);

-- Demo account (already verified):  sandeep@example.com / Java@123
INSERT INTO app_user (full_name, email, password_hash, verified) VALUES
 ('Sandeep Suthar', 'sandeep@example.com', '65536:SU2Am/EjEDAnKiZDNHcznA==:jvT00Y/XJ1NJ8nuZ1bxafZsUw9P2oRUdQ4lEZAThmY4=', 1);
