-- Fake Data for Event Ticketing System
-- Run after tables are created by Hibernate (ddl-auto: update)
-- If column 'envent_date' exists, rename it: ALTER TABLE events RENAME COLUMN envent_date TO event_date;

-- ============================================
-- RES_FILE TABLE (for binary file storage)
-- ============================================
CREATE TABLE IF NOT EXISTS res_file (
    id BIGSERIAL PRIMARY KEY,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) NOT NULL,
    file_data BYTEA NOT NULL,
    file_size BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_deleted CHAR(1) NOT NULL DEFAULT 'N'
);

-- ============================================
-- USERS (password is 'password123' BCrypt encoded)
-- Note: file_id references res_file.id for avatar
-- ============================================
INSERT INTO users (username, password, email, role, "createdAt", "updatedAt", "isDeleted", access_token, refresh_token, file_id) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.e.r9kF/cXzCXGQ9K6', 'admin@event.com', 'ADMIN', NOW(), NOW(), 'N', NULL, NULL, NULL),
('organizer1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.e.r9kF/cXzCXGQ9K6', 'organizer1@event.com', 'ORGANIZER', NOW(), NOW(), 'N', NULL, NULL, NULL),
('user1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.e.r9kF/cXzCXGQ9K6', 'user1@event.com', 'USER', NOW(), NOW(), 'N', NULL, NULL, NULL),
('user2', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.e.r9kF/cXzCXGQ9K6', 'user2@event.com', 'USER', NOW(), NOW(), 'N', NULL, NULL, NULL),
('user3', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.e.r9kF/cXzCXGQ9K6', 'user3@event.com', 'USER', NOW(), NOW(), 'N', NULL, NULL, NULL);

-- ============================================
-- EVENTS (note: DB has BOTH envent_status AND event_status columns)
-- Note: file_id references res_file.id for event image
-- ============================================
INSERT INTO events (id, title, description, location, event_date, envent_status, event_status, file_id) VALUES
(1, 'Tech Conference 2026', 'Annual technology conference featuring the latest innovations in AI, Cloud, and DevOps', 'Ho Chi Minh City Convention Center', '2026-06-15 09:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(2, 'Music Festival', '3-day outdoor music festival with top Vietnamese and international artists', 'Vung Tau Beach', '2026-07-20 16:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(3, 'Startup Weekend', '54-hour startup hackathon for entrepreneurs and developers', 'FPT University HCM', '2026-05-10 18:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(4, 'Food Festival', 'Celebration of Vietnamese cuisine with local and international food vendors', 'Saigon Sky Garden', '2026-08-05 10:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(5, 'Art Exhibition', 'Modern art exhibition showcasing contemporary Vietnamese artists', 'Reunion Island Gallery', '2026-04-20 09:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(6, 'Sports Day', 'Corporate sports day with football, badminton and relay races', 'Thao Dien Sports Complex', '2026-05-25 07:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(7, 'Coding Bootcamp', 'Intensive 3-day programming bootcamp for beginners', 'Tech Hub District 1', '2026-06-01 08:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(8, 'Comedy Night', 'Stand-up comedy show featuring popular Vietnamese comedians', 'Acoustic Bar', '2026-04-30 20:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(9, 'Wine Tasting', 'Premium wine tasting event with sommeliers', 'Renaissance Hotel', '2026-05-15 19:00:00', 'PUBLISHED', 'PUBLISHED', NULL),
(10, 'Book Fair', 'Annual book fair with discounts and author meet-and-greet', 'Tan Binh Exhibition Center', '2026-07-01 09:00:00', 'PUBLISHED', 'PUBLISHED', NULL)
ON CONFLICT (id) DO UPDATE SET
  title = EXCLUDED.title,
  description = EXCLUDED.description,
  location = EXCLUDED.location,
  event_date = EXCLUDED.event_date,
  envent_status = EXCLUDED.envent_status,
  event_status = EXCLUDED.event_status,
  file_id = EXCLUDED.file_id;

-- ============================================
-- TICKET TIERS
-- ============================================
INSERT INTO ticket_tiers (event_id, tier_name, price, quantity_per_ticket, available_quantity) VALUES
-- Tech Conference (event_id = 1)
(1, 'VIP Pass', 2990000, 50, 45),
(1, 'Standard Pass', 990000, 500, 450),
(1, 'Student Pass', 490000, 200, 180),
-- Music Festival (event_id = 2)
(2, 'VIP Package', 5000000, 30, 25),
(2, 'General Admission', 1500000, 1000, 950),
(2, 'Early Bird', 990000, 500, 0),
-- Startup Weekend (event_id = 3)
(3, 'Team Registration', 500000, 100, 80),
(3, 'Individual', 150000, 200, 150),
-- Food Festival (event_id = 4)
(4, 'VIP Tasting', 800000, 100, 90),
(4, 'Standard Entry', 200000, 500, 480),
-- Art Exhibition (event_id = 5)
(5, 'Opening Night', 500000, 50, 40),
(5, 'Standard Entry', 150000, 300, 280),
-- Sports Day (event_id = 6)
(6, 'Team Registration', 300000, 50, 45),
(6, 'Individual', 100000, 200, 185),
-- Coding Bootcamp (event_id = 7)
(7, 'Full Bootcamp', 2500000, 40, 35),
(7, 'Day Pass', 990000, 60, 55),
-- Comedy Night (event_id = 8)
(8, 'Front Row', 700000, 30, 28),
(8, 'Standard', 350000, 150, 140),
-- Wine Tasting (event_id = 9)
(9, 'Premium Collection', 1500000, 40, 35),
(9, 'Standard Tasting', 800000, 80, 72),
-- Book Fair (event_id = 10)
(10, 'VIP Access', 300000, 50, 48),
(10, 'Standard Entry', 50000, 1000, 950);

-- ============================================
-- BOOKINGS
-- ============================================
INSERT INTO bookings (user_id, event_id, total_amount, status, created_at, expires_at) VALUES
(3, 1, 1980000, 'PAID', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days' + INTERVAL '10 minutes'),
(3, 2, 1500000, 'PAID', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days' + INTERVAL '10 minutes'),
(4, 1, 990000, 'PAID', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days' + INTERVAL '10 minutes'),
(4, 3, 150000, 'PENDING', NOW() - INTERVAL '1 hour', NOW() + INTERVAL '10 minutes'),
(5, 4, 400000, 'PAID', NOW() - INTERVAL '10 hours', NOW() - INTERVAL '10 hours' + INTERVAL '10 minutes'),
(5, 5, 300000, 'PAID', NOW() - INTERVAL '6 hours', NOW() - INTERVAL '6 hours' + INTERVAL '10 minutes');

-- ============================================
-- BOOKING ITEMS
-- ============================================
INSERT INTO booking_items (booking_id, ticket_tier_id, quantity, price_at_booking) VALUES
(1, 2, 2, 990000),
(2, 5, 1, 1500000),
(3, 2, 1, 990000),
(4, 8, 1, 150000),
(5, 10, 2, 200000),
(6, 12, 2, 150000);

-- ============================================
-- UPDATE available_quantity after bookings
-- ============================================
UPDATE ticket_tiers SET available_quantity = available_quantity - 2 WHERE id = 2;
UPDATE ticket_tiers SET available_quantity = available_quantity - 1 WHERE id = 5;
UPDATE ticket_tiers SET available_quantity = available_quantity - 1 WHERE id = 2;
UPDATE ticket_tiers SET available_quantity = available_quantity - 1 WHERE id = 8;
UPDATE ticket_tiers SET available_quantity = available_quantity - 2 WHERE id = 10;
UPDATE ticket_tiers SET available_quantity = available_quantity - 2 WHERE id = 12;
