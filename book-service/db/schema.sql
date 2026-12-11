CREATE DATABASE IF NOT EXISTS book_db;
USE book_db;

CREATE TABLE IF NOT EXISTS categories (
                                          id   BIGINT       NOT NULL AUTO_INCREMENT,
                                          name VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_category_name UNIQUE (name)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS books (
                                     id          BIGINT       NOT NULL AUTO_INCREMENT,
                                     title       VARCHAR(200) NOT NULL,
    author      VARCHAR(150) NOT NULL,
    isbn        VARCHAR(20)  NOT NULL,
    category_id BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_book_isbn UNIQUE (isbn),
    CONSTRAINT fk_book_category FOREIGN KEY (category_id) REFERENCES categories (id)
    ) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS book_copies (
                                           id      BIGINT      NOT NULL AUTO_INCREMENT,
                                           book_id BIGINT      NOT NULL,
                                           status  VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_copy_book FOREIGN KEY (book_id) REFERENCES books (id),
    CONSTRAINT chk_copy_status CHECK (status IN ('AVAILABLE', 'BORROWED')),
    INDEX idx_copy_book_status (book_id, status)
    ) ENGINE=InnoDB;
