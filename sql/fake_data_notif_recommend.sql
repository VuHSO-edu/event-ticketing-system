-- ============================================================
-- FAKE DATA cho test Notification & Recommendation Service
-- Chạy sau khi Hibernate tạo bảng (ddl-auto: update)
-- ============================================================

-- ============================================
-- ADD organizer_id column to events table
-- ============================================
ALTER TABLE events ADD COLUMN IF NOT EXISTS organizer_id BIGINT;

-- ============================================
-- 1. THÊM USERS (password = 'password123')
--    Đa dạng để test collaborative filtering
-- ============================================
INSERT INTO users (username, password, email, role, "createdAt", "updatedAt", "isDeleted", access_token, refresh_token, file_id) VALUES
('ngocanh', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'ngocanh@event.com', 'USER', NOW() - INTERVAL '30 days', NOW(), 'N', NULL, NULL, NULL),
('minhduc', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'minhduc@event.com', 'USER', NOW() - INTERVAL '28 days', NOW(), 'N', NULL, NULL, NULL),
('thanhthao', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'thanhthao@event.com', 'USER', NOW() - INTERVAL '25 days', NOW(), 'N', NULL, NULL, NULL),
('quanghuy', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'quanghuy@event.com', 'USER', NOW() - INTERVAL '20 days', NOW(), 'N', NULL, NULL, NULL),
('linhnhi', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'linhnhi@event.com', 'USER', NOW() - INTERVAL '15 days', NOW(), 'N', NULL, NULL, NULL),
('ducthang', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'ducthang@event.com', 'USER', NOW() - INTERVAL '10 days', NOW(), 'N', NULL, NULL, NULL),
('myhanh', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'myhanh@event.com', 'USER', NOW() - INTERVAL '5 days', NOW(), 'N', NULL, NULL, NULL),
('coldstart_user', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'coldstart@event.com', 'USER', NOW() - INTERVAL '2 days', NOW(), 'N', NULL, NULL, NULL),
('organizer2', '$2a$12$lpNnOk.knqwAYstKCNMDo.S36q3P08a2/JlagN5mzIBq24zi1A4YK', 'organizer2@event.com', 'ORGANIZER', NOW() - INTERVAL '30 days', NOW(), 'N', NULL, NULL, NULL)
ON CONFLICT (username) DO UPDATE SET
    password = EXCLUDED.password,
    email = EXCLUDED.email,
    role = EXCLUDED.role,
    "isDeleted" = 'N';

-- ============================================
-- 2. THÊM SỰ KIỆN MỚI (id 11-20)
--    Có event mới tạo để test notification trigger
-- ============================================
INSERT INTO events (id, title, description, location, event_date, event_status, file_id, organizer_id) VALUES
(11, 'AI Summit 2026', 'Hội nghị chuyên sâu về AI và Machine Learning với chuyên gia đầu ngành', 'Hanoi International Center', '2026-07-10 08:00:00', 'PUBLISHED', NULL, 2),
(12, 'Bitcoin & Blockchain Conference', 'Khám phá xu hướng Crypto, Web3 và DeFi cùng chuyên gia quốc tế', 'Landmark 81, HCMC', '2026-08-22 09:00:00', 'PUBLISHED', NULL, 2),
(13, 'Startup Investment Forum', 'Gặp gỡ nhà đầu tư, pitching và networking cho startup Việt', 'Vinhomes Central Park', '2026-09-05 13:00:00', 'PUBLISHED', NULL, 2),
(14, 'Design Thinking Workshop', 'Workshop thực hành Design Thinking dành cho Product Manager & Designer', 'Dreamplex District 1', '2026-05-20 09:00:00', 'PUBLISHED', NULL, 14),
(15, 'E-Sports Championship', 'Giải đấu Esports lớn nhất năm với Valorant, LoL và CS2', 'Phu Tho Stadium, HCMC', '2026-10-01 10:00:00', 'PUBLISHED', NULL, 14),
(16, 'Mindfulness & Yoga Retreat', '2-day retreat kết hợp yoga, thiền và wellness tại Đà Lạt', 'Dalat Eco Resort', '2026-06-05 07:00:00', 'PUBLISHED', NULL, 14),
(17, 'Photography Masterclass', 'Lớp học nhiếp ảnh chuyên nghiệp cùng nhiếp ảnh gia hàng đầu', 'Saigon Photography Studio', '2026-05-28 14:00:00', 'PUBLISHED', NULL, 14),
(18, 'Marketing Growth Summit', 'Chiến lược Growth Marketing, SEO và Content cho business 2026', 'Novotel Saigon', '2026-07-15 08:30:00', 'PUBLISHED', NULL, 14),
(19, 'Halal Food Expo', 'Triển lãm ẩm thực Halal quốc tế lần đầu tiên tại Việt Nam', 'SECC District 7', '2026-08-12 10:00:00', 'PUBLISHED', NULL, 2),
(20, 'Jazz & Wine Night', 'Đêm nhạc Jazz acoustic kết hợp wine tasting sang trọng', 'Intercontinental Saigon', '2026-06-18 19:30:00', 'PUBLISHED', NULL, 2),
(21, 'NEW EVENT - Vừa tạo hôm nay', 'Sự kiện mới tạo để test notification gửi tới tất cả users', 'Online / Zoom', '2026-06-30 10:00:00', 'PUBLISHED', NULL, 2)
ON CONFLICT (id) DO UPDATE SET
  title = EXCLUDED.title,
  description = EXCLUDED.description,
  location = EXCLUDED.location,
  event_date = EXCLUDED.event_date,
  event_status = EXCLUDED.event_status,
  file_id = EXCLUDED.file_id,
  organizer_id = EXCLUDED.organizer_id;

-- ============================================
-- 3. THÊM TICKET TIERS cho event mới (id 11-21)
-- ============================================
INSERT INTO ticket_tiers (event_id, tier_name, price, quantity_per_ticket, available_quantity) VALUES
-- AI Summit (11)
(11, 'VIP Pass', 5000000, 80, 75),
(11, 'Standard Pass', 2000000, 400, 380),
(11, 'Student Pass', 800000, 150, 145),
-- Bitcoin Conference (12)
(12, 'Early Bird', 1500000, 200, 150),
(12, 'Standard Pass', 2500000, 500, 490),
-- Startup Forum (13)
(13, 'Investor Pass', 3000000, 100, 95),
(13, 'Startup Pass', 1000000, 300, 285),
(13, 'Observer Pass', 500000, 500, 480),
-- Design Workshop (14)
(14, 'Premium', 1200000, 30, 25),
(14, 'Standard', 600000, 70, 60),
-- E-Sports (15)
(15, 'Front Row VIP', 3500000, 50, 48),
(15, 'Standard Seat', 1000000, 1000, 980),
(15, 'Online Spectator', 300000, 5000, 5000),
-- Yoga Retreat (16)
(16, 'Deluxe Package', 4500000, 20, 18),
(16, 'Standard Retreat', 2500000, 50, 45),
-- Photography (17)
(17, 'All-Inclusive', 3000000, 25, 22),
(17, 'Basic', 1500000, 50, 48),
-- Marketing Summit (18)
(18, 'Executive Pass', 4000000, 60, 55),
(18, 'Professional Pass', 2000000, 200, 185),
-- Halal Food Expo (19)
(19, 'VIP Tasting', 1200000, 100, 95),
(19, 'Standard Entry', 300000, 800, 780),
-- Jazz Night (20)
(20, 'Couple Package', 5000000, 30, 28),
(20, 'Single Ticket', 3000000, 100, 95),
-- New Event (21)
(21, 'Free Pass', 0, 500, 500),
(21, 'Premium Pass', 1000000, 100, 100);

-- ============================================
-- 4. THÊM BOOKINGS (PAID) - Tạo interaction cho Recommendation
--    Nhóm user theo sở thích để test collaborative filtering:
--    - Nhóm Tech (user1, ngocanh, minhduc): event 1, 7, 11
--    - Nhóm Music (user2, thanhthao, linhnhi): event 2, 8, 20
--    - Nhóm Food (user3, myhanh): event 4, 9, 19
--    - Nhóm Business (quanghuy, ducthang): event 3, 13, 18
-- ============================================
INSERT INTO bookings (id, user_id, event_id, total_amount, status, created_at, expires_at) VALUES
-- Nhóm Tech (user_id 3=user1, 6=ngocanh, 7=minhduc)
(7, 3, 7, 2500000, 'PAID', NOW() - INTERVAL '15 days', NOW() - INTERVAL '15 days' + INTERVAL '10 minutes'),
(8, 6, 1, 2970000, 'PAID', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days' + INTERVAL '10 minutes'),
(9, 6, 7, 990000, 'PAID', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days' + INTERVAL '10 minutes'),
(10, 7, 1, 990000, 'PAID', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days' + INTERVAL '10 minutes'),
(11, 7, 11, 5000000, 'PAID', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days' + INTERVAL '10 minutes'),
(12, 3, 11, 2000000, 'PAID', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days' + INTERVAL '10 minutes'),

-- Nhóm Music (user_id 4=user2, 8=thanhthao, 10=linhnhi)
(13, 4, 8, 350000, 'PAID', NOW() - INTERVAL '14 days', NOW() - INTERVAL '14 days' + INTERVAL '10 minutes'),
(14, 8, 2, 1500000, 'PAID', NOW() - INTERVAL '11 days', NOW() - INTERVAL '11 days' + INTERVAL '10 minutes'),
(15, 8, 8, 350000, 'PAID', NOW() - INTERVAL '9 days', NOW() - INTERVAL '9 days' + INTERVAL '10 minutes'),
(16, 10, 2, 990000, 'PAID', NOW() - INTERVAL '7 days', NOW() - INTERVAL '7 days' + INTERVAL '10 minutes'),
(17, 10, 20, 3000000, 'PAID', NOW() - INTERVAL '2 days', NOW() - INTERVAL '2 days' + INTERVAL '10 minutes'),

-- Nhóm Food (user_id 5=user3, 11=myhanh)
(18, 5, 9, 1500000, 'PAID', NOW() - INTERVAL '13 days', NOW() - INTERVAL '13 days' + INTERVAL '10 minutes'),
(19, 11, 4, 200000, 'PAID', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days' + INTERVAL '10 minutes'),
(20, 11, 9, 800000, 'PAID', NOW() - INTERVAL '6 days', NOW() - INTERVAL '6 days' + INTERVAL '10 minutes'),
(21, 5, 19, 300000, 'PAID', NOW() - INTERVAL '1 day', NOW() - INTERVAL '1 day' + INTERVAL '10 minutes'),

-- Nhóm Business (user_id 9=quanghuy, 12=ducthang)
(22, 9, 3, 150000, 'PAID', NOW() - INTERVAL '12 days', NOW() - INTERVAL '12 days' + INTERVAL '10 minutes'),
(23, 12, 3, 500000, 'PAID', NOW() - INTERVAL '10 days', NOW() - INTERVAL '10 days' + INTERVAL '10 minutes'),
(24, 9, 13, 1000000, 'PAID', NOW() - INTERVAL '5 days', NOW() - INTERVAL '5 days' + INTERVAL '10 minutes'),
(25, 12, 18, 2000000, 'PAID', NOW() - INTERVAL '3 days', NOW() - INTERVAL '3 days' + INTERVAL '10 minutes'),

-- User đa sở thích (ngocanh cũng thích Sport)
(26, 6, 6, 300000, 'PAID', NOW() - INTERVAL '8 days', NOW() - INTERVAL '8 days' + INTERVAL '10 minutes'),

-- PENDING bookings (không tạo interaction)
(27, 3, 15, 1000000, 'PENDING', NOW() - INTERVAL '1 hour', NOW() + INTERVAL '10 minutes'),
(28, 4, 19, 300000, 'PENDING', NOW() - INTERVAL '30 minutes', NOW() + INTERVAL '10 minutes'),

-- EXPIRED bookings
(29, 11, 10, 50000, 'EXPIRED', NOW() - INTERVAL '30 days', NOW() - INTERVAL '30 days' + INTERVAL '10 minutes'),

-- CANCELLED booking
(30, 8, 5, 150000, 'CANCELLED', NOW() - INTERVAL '20 days', NOW() - INTERVAL '20 days' + INTERVAL '10 minutes')
ON CONFLICT (id) DO UPDATE SET
  total_amount = EXCLUDED.total_amount,
  status = EXCLUDED.status,
  created_at = EXCLUDED.created_at;

-- ============================================
-- 5. THÊM BOOKING ITEMS
-- ============================================
INSERT INTO booking_items (booking_id, ticket_tier_id, quantity, price_at_booking) VALUES
(7, 17, 1, 2500000),
(8, 1, 3, 990000),
(9, 18, 1, 990000),
(10, 2, 1, 990000),
(11, 23, 1, 5000000),
(12, 24, 1, 2000000),
(13, 21, 1, 350000),
(14, 5, 1, 1500000),
(15, 21, 1, 350000),
(16, 3, 1, 990000),
(17, 41, 1, 3000000),
(18, 19, 1, 1500000),
(19, 10, 1, 200000),
(20, 20, 1, 800000),
(21, 38, 1, 300000),
(22, 8, 1, 150000),
(23, 7, 1, 500000),
(24, 28, 1, 1000000),
(25, 35, 1, 2000000),
(26, 14, 1, 300000),
(27, 29, 1, 1000000),
(28, 38, 1, 300000),
(29, 22, 1, 50000),
(30, 12, 1, 150000);

-- ============================================
-- 6. THÊM USER_EVENT_INTERACTIONS
--    Dữ liệu huấn luyện cho collaborative filtering
--    Chỉ thêm cho booking PAID (ko thêm PENDING/EXPIRED/CANCELLED)
-- ============================================
INSERT INTO user_event_interactions (user_id, event_id, interaction_type, score, created_at) VALUES
-- Nhóm Tech (user1=3, ngocanh=6, minhduc=7)
(3, 1, 'BOOKING', 1.0, NOW() - INTERVAL '5 days'),
(3, 2, 'BOOKING', 1.0, NOW() - INTERVAL '3 days'),
(3, 7, 'BOOKING', 1.0, NOW() - INTERVAL '15 days'),
(3, 11, 'BOOKING', 1.0, NOW() - INTERVAL '3 days'),
(6, 1, 'BOOKING', 1.0, NOW() - INTERVAL '12 days'),
(6, 6, 'BOOKING', 1.0, NOW() - INTERVAL '8 days'),
(6, 7, 'BOOKING', 1.0, NOW() - INTERVAL '10 days'),
(7, 1, 'BOOKING', 1.0, NOW() - INTERVAL '8 days'),
(7, 11, 'BOOKING', 1.0, NOW() - INTERVAL '5 days'),

-- Nhóm Music (user2=4, thanhthao=8, linhnhi=10)
(4, 1, 'BOOKING', 1.0, NOW() - INTERVAL '2 days'),
(4, 3, 'BOOKING', 1.0, NOW() - INTERVAL '1 hour'),
(4, 8, 'BOOKING', 1.0, NOW() - INTERVAL '14 days'),
(8, 2, 'BOOKING', 1.0, NOW() - INTERVAL '11 days'),
(8, 8, 'BOOKING', 1.0, NOW() - INTERVAL '9 days'),
(8, 5, 'BOOKING', 1.0, NOW() - INTERVAL '20 days'),
(10, 2, 'BOOKING', 1.0, NOW() - INTERVAL '7 days'),
(10, 20, 'BOOKING', 1.0, NOW() - INTERVAL '2 days'),

-- Nhóm Food (user3=5, myhanh=11)
(5, 4, 'BOOKING', 1.0, NOW() - INTERVAL '10 hours'),
(5, 5, 'BOOKING', 1.0, NOW() - INTERVAL '6 hours'),
(5, 9, 'BOOKING', 1.0, NOW() - INTERVAL '13 days'),
(5, 19, 'BOOKING', 1.0, NOW() - INTERVAL '1 day'),
(11, 4, 'BOOKING', 1.0, NOW() - INTERVAL '10 days'),
(11, 9, 'BOOKING', 1.0, NOW() - INTERVAL '6 days'),
(11, 10, 'BOOKING', 1.0, NOW() - INTERVAL '30 days'),

-- Nhóm Business (quanghuy=9, ducthang=12)
(9, 3, 'BOOKING', 1.0, NOW() - INTERVAL '12 days'),
(9, 13, 'BOOKING', 1.0, NOW() - INTERVAL '5 days'),
(12, 3, 'BOOKING', 1.0, NOW() - INTERVAL '10 days'),
(12, 18, 'BOOKING', 1.0, NOW() - INTERVAL '3 days'),

-- Extra interactions (xem event, share, wishlist...)
(3, 14, 'VIEW', 0.5, NOW() - INTERVAL '2 days'),
(6, 11, 'VIEW', 0.5, NOW() - INTERVAL '4 days'),
(6, 14, 'SHARE', 0.3, NOW() - INTERVAL '1 day'),
(7, 14, 'WISHLIST', 0.4, NOW() - INTERVAL '3 days'),
(9, 18, 'VIEW', 0.5, NOW() - INTERVAL '4 days'),
(9, 14, 'SHARE', 0.3, NOW() - INTERVAL '2 days'),
(12, 13, 'VIEW', 0.5, NOW() - INTERVAL '6 days'),
(11, 19, 'WISHLIST', 0.4, NOW() - INTERVAL '1 day'),
(8, 20, 'VIEW', 0.5, NOW() - INTERVAL '3 days'),
(10, 8, 'SHARE', 0.3, NOW() - INTERVAL '5 days')
ON CONFLICT (user_id, event_id, interaction_type) DO NOTHING;

-- ============================================
-- 7. THÊM NOTIFICATION_LOG (giả lập lịch sử gửi email)
--    Một số SENT, một số FAILED để test
-- ============================================
INSERT INTO notification_log (idempotency_key, user_id, event_id, event_title, recipient_email, sent_at, status, error_message) VALUES
('notif-test-001', 3, 11, 'AI Summit 2026', 'user1@event.com', NOW() - INTERVAL '5 days', 'SENT', NULL),
('notif-test-002', 4, 11, 'AI Summit 2026', 'user2@event.com', NOW() - INTERVAL '5 days', 'SENT', NULL),
('notif-test-003', 5, 11, 'AI Summit 2026', 'user3@event.com', NOW() - INTERVAL '5 days', 'SENT', NULL),
('notif-test-004', 6, 11, 'AI Summit 2026', 'ngocanh@event.com', NOW() - INTERVAL '5 days', 'SENT', NULL),
('notif-test-005', 7, 12, 'Bitcoin & Blockchain Conference', 'minhduc@event.com', NOW() - INTERVAL '4 days', 'SENT', NULL),
('notif-test-006', 8, 12, 'Bitcoin & Blockchain Conference', 'thanhthao@event.com', NOW() - INTERVAL '4 days', 'FAILED', 'Connection refused: connect'),
('notif-test-007', 9, 13, 'Startup Investment Forum', 'quanghuy@event.com', NOW() - INTERVAL '3 days', 'SENT', NULL),
('notif-test-008', 12, 13, 'Startup Investment Forum', 'ducthang@event.com', NOW() - INTERVAL '3 days', 'SENT', NULL),
('notif-test-009', 10, 15, 'E-Sports Championship', 'linhnhi@event.com', NOW() - INTERVAL '2 days', 'SENT', NULL),
('notif-test-010', 11, 15, 'E-Sports Championship', 'myhanh@event.com', NOW() - INTERVAL '2 days', 'FAILED', 'Mailbox not found'),
('notif-test-011', 3, 18, 'Marketing Growth Summit', 'user1@event.com', NOW() - INTERVAL '1 day', 'SENT', NULL),
('notif-test-012', 7, 18, 'Marketing Growth Summit', 'minhduc@event.com', NOW() - INTERVAL '1 day', 'SENT', NULL),
('notif-test-013', 4, 20, 'Jazz & Wine Night', 'user2@event.com', NOW() - INTERVAL '12 hours', 'SENT', NULL),
('notif-test-014', 8, 20, 'Jazz & Wine Night', 'thanhthao@event.com', NOW() - INTERVAL '12 hours', 'SENT', NULL),
('notif-test-015', 5, 19, 'Halal Food Expo', 'user3@event.com', NOW() - INTERVAL '6 hours', 'SENT', NULL);

-- ============================================
-- 8. DANH SÁCH TÀI KHOẢN TEST
-- ============================================
-- | username       | password     | role      | email                    |
-- |----------------|-------------|-----------|--------------------------|
-- | admin          | password123 | ADMIN     | admin@event.com          |
-- | organizer1     | password123 | ORGANIZER | organizer1@event.com     |
-- | organizer2     | password123 | ORGANIZER | organizer2@event.com     |
-- | user1          | password123 | USER      | user1@event.com          |
-- | user2          | password123 | USER      | user2@event.com          |
-- | user3          | password123 | USER      | user3@event.com          |
-- | ngocanh        | password123 | USER      | ngocanh@event.com        |
-- | minhduc        | password123 | USER      | minhduc@event.com        |
-- | thanhthao      | password123 | USER      | thanhthao@event.com      |
-- | quanghuy       | password123 | USER      | quanghuy@event.com       |
-- | linhnhi        | password123 | USER      | linhnhi@event.com        |
-- | ducthang       | password123 | USER      | ducthang@event.com       |
-- | myhanh         | password123 | USER      | myhanh@event.com         |
-- | coldstart_user | password123 | USER      | coldstart@event.com      |

-- ============================================
-- 9. KỊCH BẢN TEST NOTIFICATION
-- ============================================
-- 1. Tạo event mới (id=21) -> System gửi notification tới TẤT CẢ users
--    Kiểm tra: notification_log có bản ghi mới cho từng user
--    Xem email ở MailDev: http://localhost:1080
--
-- 2. Gọi qua REST API: POST /api/v1/events (tạo event)
--    -> RecommendationConsumer.onNewEvent() -> NotificationTriggerService
--    -> Gửi NotificationMessage vào Kafka topic "notification-requests"
--    -> NotificationConsumer nhận -> EmailSenderService gửi email
--
-- 3. Kiểm tra idempotency: Gọi cùng event 2 lần -> chỉ gửi 1 email
--    Redis key: notify:triggered:{userId}:{eventId}
--    Redis key: notify:sent:{userId}:{eventId}
--    DB: notification_log.idempotency_key

-- ============================================
-- 10. KỊCH BẢN TEST RECOMMENDATION
-- ============================================
-- 1. Cold start: coldstart_user (id=13) chưa có interaction nào
--    -> API GET /api/v1/recommendations/13?limit=5
--    -> Expected: trả về event phổ biến nhất (popular fallback)
--
-- 2. User có sở thích Tech: user1 (id=3), ngocanh (id=6), minhduc (id=7)
--    -> API GET /api/v1/recommendations/3?limit=5
--    -> Expected: gợi ý event tech như AI Summit, Cording Bootcamp...
--    -> Nếu gọi /api/v1/recommendations/6?limit=5
--    -> Expected: gợi ý event 11 (AI Summit) hoặc 14 (Design Workshop) vì đã VIEW/SHARE
--
-- 3. User có sở thích Music: user2 (id=4), thanhthao (id=8)
--    -> API GET /api/v1/recommendations/4?limit=5
--    -> Expected: gợi ý event nhạc (2, 8, 20)
--
-- 4. User đa sở thích: ngocanh (id=6) vừa Tech vừa Sports
--    -> API GET /api/v1/recommendations/6?limit=5
--    -> Expected: mix giữa Tech events và Sports events
--
-- 5. Verify caching: Gọi cùng API 2 lần -> lần 2 từ Redis cache (nhanh hơn)
--    -> Redis key: recommendations:{userId}
--
-- 6. Verify cache invalidation: Khi có booking mới (PAID)
--    -> Gọi POST /api/v1/bookings -> booking-events topic
--    -> RecommendationConsumer.onBookingEvent() -> xóa cache
--    -> API GET /api/v1/recommendations/{userId} -> tính toán lại

-- ============================================
-- 11. KIỂM TRA SAU KHI CHẠY
-- ============================================
-- SELECT COUNT(*) FROM users;                        -- 14 users
-- SELECT COUNT(*) FROM events;                       -- 21 events
-- SELECT COUNT(*) FROM ticket_tiers;                 -- ~48 tiers
-- SELECT COUNT(*) FROM bookings;                     -- 30 bookings
-- SELECT COUNT(*) FROM user_event_interactions;      -- 36 interactions
-- SELECT COUNT(*) FROM notification_log;             -- 15 logs
-- SELECT * FROM notification_log WHERE status = 'SENT';
-- SELECT * FROM notification_log WHERE status = 'FAILED';
