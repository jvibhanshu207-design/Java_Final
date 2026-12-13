-- ============================================================
--  Smart Library Management System -- MySQL Database Schema
--  Run this file first: mysql -u root -p < database/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS smart_library;
USE smart_library;

-- ── 1. USERS  (Admin + Librarian credentials) ─────────────────
CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(100) NOT NULL,
    role        ENUM('ADMIN','LIBRARIAN') NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ── 2. STUDENTS ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS students (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    student_id    VARCHAR(20)  NOT NULL UNIQUE,   -- e.g. STU001
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    phone         VARCHAR(15),
    password      VARCHAR(100) NOT NULL,
    books_issued  INT DEFAULT 0,                  -- current borrow count
    registered_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ── 3. BOOKS ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS books (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    book_id          VARCHAR(20)  NOT NULL UNIQUE,  -- e.g. BK001
    title            VARCHAR(200) NOT NULL,
    author           VARCHAR(100) NOT NULL,
    isbn             VARCHAR(20)  NOT NULL UNIQUE,
    category         VARCHAR(50)  NOT NULL,
    total_copies     INT DEFAULT 1,
    available_copies INT DEFAULT 1,
    times_borrowed   INT DEFAULT 0,                 -- for popularity tracking
    added_at         DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ── 4. ISSUE RECORDS ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS issue_records (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    record_id   VARCHAR(20) NOT NULL UNIQUE,         -- e.g. IR001
    student_id  VARCHAR(20) NOT NULL,
    book_id     VARCHAR(20) NOT NULL,
    issue_date  DATE NOT NULL,
    due_date    DATE NOT NULL,                       -- issue_date + 14 days
    return_date DATE,                                -- NULL until returned
    status      ENUM('ISSUED','RETURNED','OVERDUE') DEFAULT 'ISSUED',
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (book_id)    REFERENCES books(book_id)
);

-- ── 5. RESERVATIONS ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS reservations (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    reservation_id   VARCHAR(20) NOT NULL UNIQUE,    -- e.g. RES001
    student_id       VARCHAR(20) NOT NULL,
    book_id          VARCHAR(20) NOT NULL,
    reserved_at      DATETIME DEFAULT CURRENT_TIMESTAMP,
    status           ENUM('WAITING','FULFILLED','CANCELLED') DEFAULT 'WAITING',
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (book_id)    REFERENCES books(book_id)
);

-- ── 6. FINE PAYMENTS ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS fine_payments (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    record_id    VARCHAR(20) NOT NULL,               -- issue record ID
    student_id   VARCHAR(20) NOT NULL,
    days_overdue INT NOT NULL,
    fine_amount  DECIMAL(10,2) NOT NULL,
    paid         BOOLEAN DEFAULT FALSE,
    paid_at      DATETIME,
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);

-- ── 7. AUDIT LOGS ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_logs (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    actor     VARCHAR(100) NOT NULL,                 -- who performed the action
    action    VARCHAR(200) NOT NULL,                 -- what was done
    target    VARCHAR(200),                          -- what it affected
    logged_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ── SEED: Default Admin & Librarian accounts ─────────────────
INSERT IGNORE INTO users (username, password, role) VALUES
    ('admin',     'admin123',  'ADMIN'),
    ('librarian', 'lib123',    'LIBRARIAN');

-- ── SEED: Sample Books ────────────────────────────────────────
INSERT IGNORE INTO books (book_id, title, author, isbn, category, total_copies, available_copies) VALUES
    ('BK001', 'Introduction to Java',         'Herbert Schildt',      '9780071606301', 'Programming', 3, 3),
    ('BK002', 'Clean Code',                   'Robert C. Martin',     '9780132350884', 'Programming', 2, 2),
    ('BK003', 'The Alchemist',                'Paulo Coelho',         '9780061122415', 'Fiction',     2, 2),
    ('BK004', 'Data Structures & Algorithms', 'Narasimha Karumanchi', '9788192107554', 'CS Theory',   2, 2),
    ('BK005', 'Operating System Concepts',    'Abraham Silberschatz', '9781118063330', 'CS Theory',   1, 1);
