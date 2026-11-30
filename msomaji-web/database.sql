-- MSOMAJI Educational Platform - MySQL 8+ / MariaDB Schema
-- Compatible with free PHP/MySQL shared hosting (cPanel, InfinityFree, 000webhost, XAMPP)

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

CREATE DATABASE IF NOT EXISTS `msomaji_db`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `msomaji_db`;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS `users` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `full_name` VARCHAR(120) NOT NULL,
  `email` VARCHAR(160) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `role` ENUM('student', 'teacher', 'admin') NOT NULL DEFAULT 'student',
  `institution` VARCHAR(160) NOT NULL DEFAULT '',
  `is_active` TINYINT(1) NOT NULL DEFAULT 1,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_users_email` (`email`),
  KEY `idx_users_role` (`role`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Categories Table (Education Level + Subject + Class/Grade)
CREATE TABLE IF NOT EXISTS `categories` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `education_level` ENUM('Primary', 'Secondary', 'College', 'University') NOT NULL,
  `subject` VARCHAR(100) NOT NULL,
  `class_grade` VARCHAR(60) NOT NULL,
  `description` VARCHAR(255) NOT NULL DEFAULT '',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_level_subject_class` (`education_level`, `subject`, `class_grade`),
  KEY `idx_cat_level` (`education_level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Resources Table
CREATE TABLE IF NOT EXISTS `resources` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT,
  `title` VARCHAR(200) NOT NULL,
  `description` TEXT NOT NULL,
  `resource_type` ENUM('PDF Book', 'Scheme of Work', 'Lesson Plan', 'Notes', 'Past Paper') NOT NULL,
  `education_level` ENUM('Primary', 'Secondary', 'College', 'University') NOT NULL,
  `category_id` INT UNSIGNED NULL,
  `subject` VARCHAR(100) NOT NULL,
  `class_grade` VARCHAR(60) NOT NULL,
  `file_name` VARCHAR(255) NOT NULL,
  `stored_name` VARCHAR(255) NOT NULL,
  `file_size_bytes` BIGINT UNSIGNED NOT NULL DEFAULT 0,
  `downloads_count` INT UNSIGNED NOT NULL DEFAULT 0,
  `uploaded_by` INT UNSIGNED NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_res_level` (`education_level`),
  KEY `idx_res_type` (`resource_type`),
  KEY `idx_res_subject` (`subject`),
  KEY `idx_res_downloads` (`downloads_count`),
  CONSTRAINT `fk_res_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_res_user` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Download Logs Table
CREATE TABLE IF NOT EXISTS `download_logs` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `resource_id` INT UNSIGNED NOT NULL,
  `user_id` INT UNSIGNED NULL,
  `ip_address` VARCHAR(45) NOT NULL DEFAULT '',
  `downloaded_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_dl_resource` (`resource_id`),
  KEY `idx_dl_time` (`downloaded_at`),
  CONSTRAINT `fk_dl_resource` FOREIGN KEY (`resource_id`) REFERENCES `resources` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_dl_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed Initial Categories
INSERT IGNORE INTO `categories` (`education_level`, `subject`, `class_grade`, `description`) VALUES
('Primary', 'Mathematics', 'Grade 6', 'Primary numeracy, fractions, ratios and geometry'),
('Primary', 'English', 'Grade 5', 'Grammar, comprehension and creative writing'),
('Primary', 'Science & Tech', 'Grade 6', 'Elementary science and nature exploration'),
('Secondary', 'Mathematics', 'Form 3', 'Algebra, trigonometry and circle geometry'),
('Secondary', 'Biology', 'Form 4', 'Genetics, evolution and ecology'),
('Secondary', 'Chemistry', 'Form 2', 'Atomic structure, bonding and reactions'),
('Secondary', 'Physics', 'Form 4', 'Optics, electricity and electromagnetism'),
('College', 'Computer Science', 'Diploma Yr 1', 'Programming, databases and networking'),
('College', 'Education Pedagogy', 'Diploma Yr 2', 'Curriculum planning and assessment'),
('University', 'Data Structures', 'Year 2', 'Algorithms, graphs and complexity analysis'),
('University', 'Macroeconomics', 'Year 1', 'GDP accounting, IS-LM and monetary policy');

-- Note: Register your first account on register.php — the first user automatically receives 'admin' privileges.
COMMIT;
