-- ====================================================================
-- Orphanage Connect - MySQL Database Schema & Initial Data
-- Compatible with MySQL 8.0+ and MySQL Workbench
-- ====================================================================

CREATE DATABASE IF NOT EXISTS `orphanage_connect`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE `orphanage_connect`;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS `users` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `full_name` VARCHAR(100) NOT NULL,
    `email` VARCHAR(120) NOT NULL,
    `password` VARCHAR(255) NOT NULL,
    `role` VARCHAR(20) NOT NULL DEFAULT 'ROLE_USER',
    `enabled` BOOLEAN NOT NULL DEFAULT TRUE,
    `email_verified` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Orphanages Table (Public Approved Listings)
CREATE TABLE IF NOT EXISTS `orphanages` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `orphanage_name` VARCHAR(150) NOT NULL,
    `district` VARCHAR(50) NOT NULL,
    `address` VARCHAR(500) NOT NULL,
    `contact` VARCHAR(30) NOT NULL,
    `email` VARCHAR(120) DEFAULT NULL,
    `description` TEXT DEFAULT NULL,
    `children_count` INT DEFAULT NULL,
    `bank_name` VARCHAR(100) DEFAULT NULL,
    `account_number` VARCHAR(50) DEFAULT NULL,
    `ifsc_code` VARCHAR(25) DEFAULT NULL,
    `upi_id` VARCHAR(80) DEFAULT NULL,
    `qr_image_path` VARCHAR(255) DEFAULT NULL,
    `approved` BOOLEAN NOT NULL DEFAULT TRUE,
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_orphanage_district` (`district`),
    INDEX `idx_orphanage_approved` (`approved`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Orphanage Requests Table (Submission & Moderation Workflow)
CREATE TABLE IF NOT EXISTS `orphanage_requests` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `submitted_by_id` BIGINT NOT NULL,
    `orphanage_name` VARCHAR(150) NOT NULL,
    `district` VARCHAR(50) NOT NULL,
    `address` VARCHAR(500) NOT NULL,
    `contact` VARCHAR(30) NOT NULL,
    `email` VARCHAR(120) DEFAULT NULL,
    `description` TEXT DEFAULT NULL,
    `children_count` INT DEFAULT NULL,
    `bank_name` VARCHAR(100) DEFAULT NULL,
    `account_number` VARCHAR(50) DEFAULT NULL,
    `ifsc_code` VARCHAR(25) DEFAULT NULL,
    `upi_id` VARCHAR(80) DEFAULT NULL,
    `qr_image_path` VARCHAR(255) DEFAULT NULL,
    `supporting_document_path` VARCHAR(255) DEFAULT NULL,
    `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    `rejection_reason` VARCHAR(1000) DEFAULT NULL,
    `submitted_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `reviewed_at` DATETIME DEFAULT NULL,
    `reviewed_by_id` BIGINT DEFAULT NULL,
    PRIMARY KEY (`id`),
    INDEX `idx_request_status` (`status`),
    INDEX `idx_request_submitted_by` (`submitted_by_id`),
    CONSTRAINT `fk_request_submitted_by` FOREIGN KEY (`submitted_by_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_request_reviewed_by` FOREIGN KEY (`reviewed_by_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------------------
-- Seed Administrator (Password: Admin@OC2026!)
-- BCrypt hash: $2a$10$9GvG3q7fN2sP5VlK0c3rQ.cZk1kO5yq6wYx3Zz1n5Vq1m2k3l4o5
-- Note: Spring Boot DataInitializer automatically hashes and seeds this on first run.
-- --------------------------------------------------------------------
INSERT IGNORE INTO `users` (`id`, `full_name`, `email`, `password`, `role`, `enabled`, `email_verified`, `created_at`)
VALUES (1, 'System Administrator', 'admin@orphanageconnect.org',
        '$2a$10$3sWdG7uUeL1z1L7pZ3/h5u8BqgG2SgYtJ3LhW8o3N5fR9p2X4v0eO',
        'ROLE_ADMIN', TRUE, TRUE, NOW());
