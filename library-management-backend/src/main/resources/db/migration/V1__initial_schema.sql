-- ======================================
-- V1: Initial Schema
-- ======================================

-- Books table
CREATE TABLE IF NOT EXISTS books (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(255)        NOT NULL,
    author      VARCHAR(255)        NOT NULL,
    isbn        VARCHAR(20)         NOT NULL UNIQUE,
    category    VARCHAR(100),
    total_copies      INT           NOT NULL DEFAULT 1,
    available_copies  INT           NOT NULL DEFAULT 1,
    shelf_location    VARCHAR(50),
    deleted     BOOLEAN             NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_books_title  (title),
    INDEX idx_books_author (author),
    INDEX idx_books_isbn   (isbn),
    INDEX idx_books_category (category),
    INDEX idx_books_deleted  (deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Members table
CREATE TABLE IF NOT EXISTS members (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(255)        NOT NULL,
    email       VARCHAR(255)        NOT NULL UNIQUE,
    phone       VARCHAR(20),
    status      ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_members_email  (email),
    INDEX idx_members_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Transactions (issue/return) table
CREATE TABLE IF NOT EXISTS transactions (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id     BIGINT              NOT NULL,
    member_id   BIGINT              NOT NULL,
    issued_at   TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date    TIMESTAMP           NOT NULL,
    returned_at TIMESTAMP           NULL,
    status      ENUM('ISSUED','RETURNED','OVERDUE') NOT NULL DEFAULT 'ISSUED',
    created_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_transactions_book   FOREIGN KEY (book_id)   REFERENCES books(id),
    CONSTRAINT fk_transactions_member FOREIGN KEY (member_id) REFERENCES members(id),

    INDEX idx_transactions_book_id   (book_id),
    INDEX idx_transactions_member_id (member_id),
    INDEX idx_transactions_status    (status),
    INDEX idx_transactions_due_date  (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
