-- Quick Setup Script for PostgreSQL
-- Run this in pgAdmin Query Tool or psql

-- Step 1: Create Database (run this first if database doesn't exist)
-- CREATE DATABASE ocean_view_resort;

-- Connect to the database
\c ocean_view_resort;

-- Step 2: Create ENUM types
DO $$ BEGIN
    CREATE TYPE user_role AS ENUM ('admin', 'customer');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE room_type_enum AS ENUM ('Single', 'Double', 'Suite');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

DO $$ BEGIN
    CREATE TYPE reservation_status AS ENUM ('pending', 'confirmed', 'cancelled');
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Step 3: Create Users Table
CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    address VARCHAR(255) NOT NULL,
    role user_role NOT NULL DEFAULT 'customer',
    failed_login_attempts INT DEFAULT 0,
    account_locked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Step 4: Create Rooms Table
CREATE TABLE IF NOT EXISTS rooms (
    room_id SERIAL PRIMARY KEY,
    room_type room_type_enum NOT NULL,
    rate_per_night DECIMAL(10, 2) NOT NULL,
    is_available BOOLEAN DEFAULT TRUE,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Step 5: Create Reservations Table
CREATE TABLE IF NOT EXISTS reservations (
    reservation_id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    guest_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(15) NOT NULL,
    address VARCHAR(255) NOT NULL,
    room_type room_type_enum NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    total_cost DECIMAL(10, 2) DEFAULT 0.00,
    status reservation_status DEFAULT 'confirmed',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Step 6: Create Indexes
CREATE INDEX IF NOT EXISTS idx_check_dates ON reservations(check_in, check_out);
CREATE INDEX IF NOT EXISTS idx_room_type ON reservations(room_type);

-- Step 7: Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Step 8: Create triggers for updated_at
DROP TRIGGER IF EXISTS update_users_updated_at ON users;
CREATE TRIGGER update_users_updated_at
    BEFORE UPDATE ON users
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

DROP TRIGGER IF EXISTS update_reservations_updated_at ON reservations;
CREATE TRIGGER update_reservations_updated_at
    BEFORE UPDATE ON reservations
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Step 9: Insert Default Admin User
-- Password hash for 'admin123' using BCrypt
INSERT INTO users (name, email, password, contact_number, address, role) VALUES
('Admin User', 'admin@oceanview.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '1234567890', 'Admin Address', 'admin')
ON CONFLICT (email) DO NOTHING;

-- Step 10: Insert Default Rooms
INSERT INTO rooms (room_type, rate_per_night, is_available, description) VALUES
('Single', 100.00, TRUE, 'Comfortable single room with ocean view'),
('Double', 150.00, TRUE, 'Spacious double room with ocean view'),
('Suite', 250.00, TRUE, 'Luxurious suite with premium ocean view'),
('Single', 100.00, TRUE, 'Comfortable single room with ocean view'),
('Double', 150.00, TRUE, 'Spacious double room with ocean view'),
('Suite', 250.00, TRUE, 'Luxurious suite with premium ocean view')
ON CONFLICT DO NOTHING;

-- Step 11: Verify Setup
SELECT 'Database setup complete!' AS Status;
SELECT COUNT(*) AS 'Total Users' FROM users;
SELECT COUNT(*) AS 'Total Rooms' FROM rooms;
SELECT name, email, role FROM users WHERE role = 'admin';

