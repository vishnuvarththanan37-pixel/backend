-- Quick Setup Script for MySQL Workbench
-- Copy and paste this entire script into MySQL Workbench and execute

-- Step 1: Create Database
CREATE DATABASE IF NOT EXISTS ocean_view_resort;
USE ocean_view_resort;

-- Step 2: Create Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    address VARCHAR(255) NOT NULL,
    role ENUM('admin', 'customer') NOT NULL DEFAULT 'customer',
    failed_login_attempts INT DEFAULT 0,
    account_locked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Step 3: Create Rooms Table
CREATE TABLE IF NOT EXISTS rooms (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_type ENUM('Single', 'Double', 'Suite') NOT NULL,
    rate_per_night DECIMAL(10, 2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Step 4: Create Reservations Table
CREATE TABLE IF NOT EXISTS reservations (
    reservation_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    guest_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    address VARCHAR(255) NOT NULL,
    room_type ENUM('Single', 'Double', 'Suite') NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    total_cost DECIMAL(10, 2) DEFAULT 0.00,
    status ENUM('pending', 'confirmed', 'cancelled') DEFAULT 'confirmed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    INDEX idx_check_dates (check_in, check_out),
    INDEX idx_room_type (room_type)
);

-- Step 5: Insert Default Admin User
-- Password hash for 'admin123' using BCrypt
INSERT INTO users (name, email, password, contact_number, address, role) VALUES
('Admin User', 'admin@oceanview.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '1234567890', 'Admin Address', 'admin')
ON DUPLICATE KEY UPDATE email=email;

-- Step 6: Insert Default Rooms
INSERT INTO rooms (room_type, rate_per_night, is_available, description) VALUES
('Single', 100.00, TRUE, 'Comfortable single room with ocean view'),
('Double', 150.00, TRUE, 'Spacious double room with ocean view'),
('Suite', 250.00, TRUE, 'Luxurious suite with premium ocean view'),
('Single', 100.00, TRUE, 'Comfortable single room with ocean view'),
('Double', 150.00, TRUE, 'Spacious double room with ocean view'),
('Suite', 250.00, TRUE, 'Luxurious suite with premium ocean view')
ON DUPLICATE KEY UPDATE room_id=room_id;

-- Step 7: Verify Setup
SELECT 'Database setup complete!' AS Status;
SELECT COUNT(*) AS 'Total Users' FROM users;
SELECT COUNT(*) AS 'Total Rooms' FROM rooms;

