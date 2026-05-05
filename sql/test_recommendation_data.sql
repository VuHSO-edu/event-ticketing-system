-- ========================================
-- INSERT TEST DATA FOR RECOMMENDATION TEST
-- ========================================

-- Insert sample user_event_interactions
-- Simulates 5 users with different booking histories
INSERT INTO user_event_interactions (user_id, event_id, interaction_type, score, created_at)
VALUES
    -- User 1: booked rock concerts (events 1,2,3)
    (1, 1, 'BOOKING', 1.0, NOW() - INTERVAL '7 days'),
    (1, 2, 'BOOKING', 1.0, NOW() - INTERVAL '5 days'),
    (1, 3, 'BOOKING', 1.0, NOW() - INTERVAL '2 days'),

    -- User 2: booked rock concerts + jazz (events 1,2,4) - similar to User 1
    (2, 1, 'BOOKING', 1.0, NOW() - INTERVAL '6 days'),
    (2, 2, 'BOOKING', 1.0, NOW() - INTERVAL '4 days'),
    (2, 4, 'BOOKING', 1.0, NOW() - INTERVAL '1 day'),

    -- User 3: booked jazz only (events 4,5)
    (3, 4, 'BOOKING', 1.0, NOW() - INTERVAL '5 days'),
    (3, 5, 'BOOKING', 1.0, NOW() - INTERVAL '3 days'),

    -- User 4: booked same as User 1 (events 1,2,3) - strong similarity
    (4, 1, 'BOOKING', 1.0, NOW() - INTERVAL '8 days'),
    (4, 2, 'BOOKING', 1.0, NOW() - INTERVAL '6 days'),
    (4, 3, 'BOOKING', 1.0, NOW() - INTERVAL '1 day'),

    -- User 5: booked different events (events 5,6,7)
    (5, 5, 'BOOKING', 1.0, NOW() - INTERVAL '4 days'),
    (5, 6, 'BOOKING', 1.0, NOW() - INTERVAL '2 days'),
    (5, 7, 'BOOKING', 1.0, NOW() - INTERVAL '1 day')
ON CONFLICT (user_id, event_id, interaction_type) DO NOTHING;
