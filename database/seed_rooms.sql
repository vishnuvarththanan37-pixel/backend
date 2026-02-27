-- ============================================================
-- Ocean View Resort — Seed Data: Room Types + 40 Rooms
-- Run this after the application has created the tables (ddl-auto)
-- ============================================================

-- ── Room Type Configs ────────────────────────────────────────
INSERT INTO room_type_configs (type_name, rate_per_night, max_occupancy, description)
VALUES
  ('Single',   1000.00, 1, 'Cozy single room with ocean view, ideal for solo travellers'),
  ('Double',   5000.00, 2, 'Spacious double room with balcony and sea breeze'),
  ('Suite',   10000.00, 4, 'Luxury suite with living area, king bed, and panoramic ocean view'),
  ('Family',   8000.00, 6, 'Large family room with two queen beds and kids corner'),
  ('Deluxe',  15000.00, 2, 'Premium deluxe room with private jacuzzi and sunset deck')
ON CONFLICT (type_name) DO NOTHING;

-- ── 40 Rooms (8 per type) ───────────────────────────────────

-- Single Rooms (101–108)
INSERT INTO rooms (room_number, room_type, rate_per_night, max_occupancy, is_available, description) VALUES
  ('101', 'Single',  1000.00, 1, true, 'Single room — Ground floor, garden view'),
  ('102', 'Single',  1000.00, 1, true, 'Single room — Ground floor, pool side'),
  ('103', 'Single',  1000.00, 1, true, 'Single room — First floor, ocean view'),
  ('104', 'Single',  1000.00, 1, true, 'Single room — First floor, mountain view'),
  ('105', 'Single',  1000.00, 1, true, 'Single room — Second floor, ocean view'),
  ('106', 'Single',  1000.00, 1, true, 'Single room — Second floor, city view'),
  ('107', 'Single',  1000.00, 1, true, 'Single room — Third floor, ocean view'),
  ('108', 'Single',  1000.00, 1, true, 'Single room — Third floor, sunset view');

-- Double Rooms (201–208)
INSERT INTO rooms (room_number, room_type, rate_per_night, max_occupancy, is_available, description) VALUES
  ('201', 'Double',  5000.00, 2, true, 'Double room — Ground floor, garden view'),
  ('202', 'Double',  5000.00, 2, true, 'Double room — Ground floor, pool side'),
  ('203', 'Double',  5000.00, 2, true, 'Double room — First floor, ocean view'),
  ('204', 'Double',  5000.00, 2, true, 'Double room — First floor, balcony'),
  ('205', 'Double',  5000.00, 2, true, 'Double room — Second floor, ocean view'),
  ('206', 'Double',  5000.00, 2, true, 'Double room — Second floor, sunset view'),
  ('207', 'Double',  5000.00, 2, true, 'Double room — Third floor, ocean view'),
  ('208', 'Double',  5000.00, 2, true, 'Double room — Third floor, panoramic view');

-- Suite Rooms (301–308)
INSERT INTO rooms (room_number, room_type, rate_per_night, max_occupancy, is_available, description) VALUES
  ('301', 'Suite', 10000.00, 4, true, 'Suite — First floor, ocean view with living area'),
  ('302', 'Suite', 10000.00, 4, true, 'Suite — First floor, garden view with terrace'),
  ('303', 'Suite', 10000.00, 4, true, 'Suite — Second floor, panoramic ocean view'),
  ('304', 'Suite', 10000.00, 4, true, 'Suite — Second floor, sunset deck'),
  ('305', 'Suite', 10000.00, 4, true, 'Suite — Third floor, executive ocean view'),
  ('306', 'Suite', 10000.00, 4, true, 'Suite — Third floor, premium corner suite'),
  ('307', 'Suite', 10000.00, 4, true, 'Suite — Fourth floor, penthouse style'),
  ('308', 'Suite', 10000.00, 4, true, 'Suite — Fourth floor, rooftop access');

-- Family Rooms (401–408)
INSERT INTO rooms (room_number, room_type, rate_per_night, max_occupancy, is_available, description) VALUES
  ('401', 'Family',  8000.00, 6, true, 'Family room — Ground floor, garden access'),
  ('402', 'Family',  8000.00, 6, true, 'Family room — Ground floor, pool side'),
  ('403', 'Family',  8000.00, 6, true, 'Family room — First floor, kids play area nearby'),
  ('404', 'Family',  8000.00, 6, true, 'Family room — First floor, connecting rooms'),
  ('405', 'Family',  8000.00, 6, true, 'Family room — Second floor, ocean view'),
  ('406', 'Family',  8000.00, 6, true, 'Family room — Second floor, balcony'),
  ('407', 'Family',  8000.00, 6, true, 'Family room — Third floor, premium view'),
  ('408', 'Family',  8000.00, 6, true, 'Family room — Third floor, corner unit');

-- Deluxe Rooms (501–508)
INSERT INTO rooms (room_number, room_type, rate_per_night, max_occupancy, is_available, description) VALUES
  ('501', 'Deluxe', 15000.00, 2, true, 'Deluxe room — First floor, private jacuzzi'),
  ('502', 'Deluxe', 15000.00, 2, true, 'Deluxe room — First floor, sunset deck'),
  ('503', 'Deluxe', 15000.00, 2, true, 'Deluxe room — Second floor, ocean view jacuzzi'),
  ('504', 'Deluxe', 15000.00, 2, true, 'Deluxe room — Second floor, premium balcony'),
  ('505', 'Deluxe', 15000.00, 2, true, 'Deluxe room — Third floor, panoramic view'),
  ('506', 'Deluxe', 15000.00, 2, true, 'Deluxe room — Third floor, rooftop terrace'),
  ('507', 'Deluxe', 15000.00, 2, true, 'Deluxe room — Fourth floor, honeymoon special'),
  ('508', 'Deluxe', 15000.00, 2, true, 'Deluxe room — Fourth floor, VIP corner suite');

-- ============================================================
-- Summary: 5 room types, 40 rooms (8 per type)
--   Single  (101–108) @ LKR 1,000/night
--   Double  (201–208) @ LKR 5,000/night
--   Suite   (301–308) @ LKR 10,000/night
--   Family  (401–408) @ LKR 8,000/night
--   Deluxe  (501–508) @ LKR 15,000/night
-- ============================================================

