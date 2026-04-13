-- ============================================================
-- DriveEase - Vehicle Rental System
-- Database Setup Script (MySQL 8.x)
-- Tables are auto-created by Hibernate (ddl-auto=update)
-- This file is for reference / manual setup
-- ============================================================

CREATE DATABASE IF NOT EXISTS vehicle_rental_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vehicle_rental_db;

-- Note: Run the Spring Boot app first to auto-create all tables.
-- Then you can inspect them with:
--   SHOW TABLES;
--   DESCRIBE users;
--   DESCRIBE vehicles;
--   DESCRIBE bookings;

-- Default Admin (auto-seeded by DataInitializer.java):
-- Email:    admin@driveease.pk
-- Password: admin123

-- Demo Customer (auto-seeded):
-- Email:    customer@driveease.pk
-- Password: customer123

-- 13 demo vehicles are also seeded on first startup.
