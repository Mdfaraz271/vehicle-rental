-- ============================================================
-- DriveEase — Vehicle Rental System
-- MySQL Database Schema
-- Virtual University Final Year Project
-- ============================================================

CREATE DATABASE IF NOT EXISTS vehicle_rental_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE vehicle_rental_db;

-- ── Users Table ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id                BIGINT          NOT NULL AUTO_INCREMENT,
    first_name        VARCHAR(50)     NOT NULL,
    last_name         VARCHAR(50)     NOT NULL,
    email             VARCHAR(150)    NOT NULL UNIQUE,
    password          VARCHAR(255)    NOT NULL,
    phone             VARCHAR(20),
    date_of_birth     DATE,
    driving_license   VARCHAR(100),
    national_id       VARCHAR(20),
    address           TEXT,
    role              ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    status            ENUM('PENDING','ACTIVE','SUSPENDED','BANNED') NOT NULL DEFAULT 'PENDING',
    is_verified       BOOLEAN         NOT NULL DEFAULT FALSE,
    membership_type   ENUM('BASIC','SILVER','GOLD','PLATINUM') NOT NULL DEFAULT 'BASIC',
    profile_image     VARCHAR(500),
    created_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_users_email  (email),
    INDEX idx_users_role   (role),
    INDEX idx_users_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Vehicles Table ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS vehicles (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(150)    NOT NULL,
    category        ENUM('CAR','BUS','TRUCK','WAGON','BICYCLE','MOTORCYCLE','VAN','SUV') NOT NULL,
    make            VARCHAR(80)     NOT NULL,
    model           VARCHAR(80)     NOT NULL,
    year            INT             NOT NULL,
    color           VARCHAR(50),
    license_plate   VARCHAR(30)     UNIQUE,
    vin             VARCHAR(50)     UNIQUE,
    seat_capacity   INT,
    fuel_type       ENUM('PETROL','DIESEL','ELECTRIC','HYBRID','CNG'),
    transmission    ENUM('MANUAL','AUTOMATIC','CVT'),
    daily_rate      DECIMAL(10,2)   NOT NULL,
    weekly_rate     DECIMAL(10,2),
    monthly_rate    DECIMAL(10,2),
    status          ENUM('AVAILABLE','BOOKED','MAINTENANCE','RETIRED') NOT NULL DEFAULT 'AVAILABLE',
    description     TEXT,
    primary_image   VARCHAR(500),
    mileage         INT,
    features        VARCHAR(500),
    location        VARCHAR(200),
    created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    INDEX idx_vehicles_category (category),
    INDEX idx_vehicles_status   (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Bookings Table ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS bookings (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    booking_ref         VARCHAR(30)     NOT NULL UNIQUE,
    customer_id         BIGINT          NOT NULL,
    vehicle_id          BIGINT          NOT NULL,
    pickup_date         DATE            NOT NULL,
    return_date         DATE            NOT NULL,
    pickup_location     VARCHAR(200),
    drop_location       VARCHAR(200),
    status              ENUM('PENDING','CONFIRMED','ACTIVE','COMPLETED','CANCELLED','REJECTED') NOT NULL DEFAULT 'PENDING',
    payment_method      ENUM('CASH','ONLINE','CARD','BANK_TRANSFER'),
    payment_status      ENUM('UNPAID','PARTIAL','PAID','REFUNDED') NOT NULL DEFAULT 'UNPAID',
    total_days          INT,
    base_amount         DECIMAL(10,2),
    discount_amount     DECIMAL(10,2)   DEFAULT 0.00,
    tax_amount          DECIMAL(10,2)   DEFAULT 0.00,
    total_amount        DECIMAL(10,2),
    admin_notes         TEXT,
    customer_notes      TEXT,
    cancellation_reason TEXT,
    created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_bookings_customer FOREIGN KEY (customer_id) REFERENCES users(id)   ON DELETE CASCADE,
    CONSTRAINT fk_bookings_vehicle  FOREIGN KEY (vehicle_id)  REFERENCES vehicles(id) ON DELETE CASCADE,
    INDEX idx_bookings_customer (customer_id),
    INDEX idx_bookings_vehicle  (vehicle_id),
    INDEX idx_bookings_status   (status),
    INDEX idx_bookings_dates    (pickup_date, return_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ── Useful Views ─────────────────────────────────────────────
CREATE OR REPLACE VIEW v_booking_summary AS
SELECT
    b.id,
    b.booking_ref,
    CONCAT(u.first_name, ' ', u.last_name) AS customer_name,
    u.email                                 AS customer_email,
    v.name                                  AS vehicle_name,
    v.category                              AS vehicle_category,
    b.pickup_date,
    b.return_date,
    b.total_days,
    b.total_amount,
    b.status,
    b.payment_status,
    b.created_at
FROM bookings b
JOIN users    u ON b.customer_id = u.id
JOIN vehicles v ON b.vehicle_id  = v.id;

-- ── Reporting Query Examples ──────────────────────────────────
-- Monthly Revenue Report
-- SELECT MONTH(created_at) AS month, YEAR(created_at) AS year,
--        COUNT(*) AS total_bookings, SUM(total_amount) AS revenue
-- FROM bookings WHERE payment_status = 'PAID'
-- GROUP BY YEAR(created_at), MONTH(created_at)
-- ORDER BY year DESC, month DESC;

-- Vehicle Utilization
-- SELECT v.name, v.category, COUNT(b.id) AS total_bookings,
--        SUM(b.total_days) AS total_days_rented,
--        SUM(b.total_amount) AS revenue_generated
-- FROM vehicles v LEFT JOIN bookings b ON v.id = b.vehicle_id
--   AND b.status NOT IN ('CANCELLED','REJECTED')
-- GROUP BY v.id ORDER BY revenue_generated DESC;
