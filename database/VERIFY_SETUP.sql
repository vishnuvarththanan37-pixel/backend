-- Verification Script - Run this after setup to verify everything is correct

USE ocean_view_resort;

-- Check if database exists
SELECT 'Database: ocean_view_resort' AS Check_Item, 
       CASE WHEN DATABASE() = 'ocean_view_resort' THEN '✓ OK' ELSE '✗ FAILED' END AS Status;

-- Check tables
SELECT 'Tables Check' AS Check_Item, 
       CASE WHEN (SELECT COUNT(*) FROM information_schema.tables 
                 WHERE table_schema = 'ocean_view_resort' 
                 AND table_name IN ('users', 'reservations', 'rooms')) = 3 
            THEN '✓ All 3 tables exist' 
            ELSE '✗ Missing tables' END AS Status;

-- Check admin user
SELECT 'Admin User' AS Check_Item,
       CASE WHEN EXISTS(SELECT 1 FROM users WHERE email = 'admin@oceanview.com' AND role = 'admin')
            THEN '✓ Admin user exists'
            ELSE '✗ Admin user missing' END AS Status;

-- Check rooms
SELECT 'Rooms' AS Check_Item,
       CASE WHEN (SELECT COUNT(*) FROM rooms) >= 3
            THEN CONCAT('✓ ', (SELECT COUNT(*) FROM rooms), ' rooms found')
            ELSE '✗ No rooms found' END AS Status;

-- Show admin user details
SELECT 'Admin Details' AS Info, name, email, role FROM users WHERE role = 'admin';

-- Show room types
SELECT 'Room Types' AS Info, room_type, rate_per_night, is_available FROM rooms;

