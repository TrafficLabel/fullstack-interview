-- Mock affiliates
INSERT INTO affiliate (id, name, email) VALUES
  (1, 'John Marketing', 'john@marketing.com'),
  (2, 'Sarah Promo', 'sarah@promo.com')
ON CONFLICT DO NOTHING;

-- Mock links
INSERT INTO link (id, affiliate_id, name, key, target_url) VALUES
  (1, 1, 'Summer Campaign', 'sum2024a', 'https://example.com/summer'),
  (2, 1, 'Winter Sale', 'win2024b', 'https://example.com/winter'),
  (3, 2, 'Social Media Ad', 'soc2024c', 'https://example.com/social'),
  (4, 2, 'Email Blast', 'eml2024d', 'https://example.com/email')
ON CONFLICT DO NOTHING;

-- Mock clicks (spread over last 30 days)
INSERT INTO click_event (link_id, clicked_at, ip_address, user_agent) VALUES
  (1, NOW() - INTERVAL '1 day', '192.168.1.10', 'Mozilla/5.0 Chrome/120.0'),
  (1, NOW() - INTERVAL '2 days', '10.0.0.15', 'Mozilla/5.0 Safari/605.1'),
  (1, NOW() - INTERVAL '3 days', '172.16.0.5', 'Mozilla/5.0 Firefox/121.0'),
  (1, NOW() - INTERVAL '5 days', '192.168.2.20', 'Mozilla/5.0 Chrome/120.0'),
  (1, NOW() - INTERVAL '10 days', '10.0.1.8', 'Mozilla/5.0 Mobile Safari/604.1'),
  (2, NOW() - INTERVAL '1 day', '192.168.3.30', 'Mozilla/5.0 Chrome/120.0'),
  (2, NOW() - INTERVAL '4 days', '10.0.2.25', 'Mozilla/5.0 Safari/605.1'),
  (2, NOW() - INTERVAL '7 days', '172.16.1.12', 'Mozilla/5.0 Firefox/121.0'),
  (3, NOW() - INTERVAL '2 days', '192.168.4.40', 'Mozilla/5.0 Chrome/120.0'),
  (3, NOW() - INTERVAL '3 days', '10.0.3.35', 'Mozilla/5.0 Safari/605.1'),
  (3, NOW() - INTERVAL '6 days', '172.16.2.18', 'Mozilla/5.0 Mobile Safari/604.1'),
  (3, NOW() - INTERVAL '12 days', '192.168.5.50', 'Mozilla/5.0 Chrome/120.0'),
  (3, NOW() - INTERVAL '15 days', '10.0.4.45', 'Mozilla/5.0 Firefox/121.0'),
  (3, NOW() - INTERVAL '20 days', '172.16.3.22', 'Mozilla/5.0 Chrome/120.0'),
  (4, NOW() - INTERVAL '1 day', '192.168.6.60', 'Mozilla/5.0 Chrome/120.0'),
  (4, NOW() - INTERVAL '5 days', '10.0.5.55', 'Mozilla/5.0 Safari/605.1'),
  (4, NOW() - INTERVAL '9 days', '172.16.4.28', 'Mozilla/5.0 Firefox/121.0');

-- Mock conversions
INSERT INTO conversion_event (click_id, type, amount, created_at) VALUES
  -- Link 1 clicks: 3 registrations, 2 deposits, 1 withdrawal
  ((SELECT id FROM click_event WHERE link_id = 1 ORDER BY id LIMIT 1 OFFSET 0), 'REGISTRATION', NULL, NOW() - INTERVAL '1 day' + INTERVAL '30 min'),
  ((SELECT id FROM click_event WHERE link_id = 1 ORDER BY id LIMIT 1 OFFSET 1), 'REGISTRATION', NULL, NOW() - INTERVAL '2 days' + INTERVAL '45 min'),
  ((SELECT id FROM click_event WHERE link_id = 1 ORDER BY id LIMIT 1 OFFSET 2), 'REGISTRATION', NULL, NOW() - INTERVAL '3 days' + INTERVAL '20 min'),
  ((SELECT id FROM click_event WHERE link_id = 1 ORDER BY id LIMIT 1 OFFSET 0), 'DEPOSIT', 150.00, NOW() - INTERVAL '1 day' + INTERVAL '2 hours'),
  ((SELECT id FROM click_event WHERE link_id = 1 ORDER BY id LIMIT 1 OFFSET 1), 'DEPOSIT', 75.50, NOW() - INTERVAL '2 days' + INTERVAL '3 hours'),
  ((SELECT id FROM click_event WHERE link_id = 1 ORDER BY id LIMIT 1 OFFSET 0), 'WITHDRAWAL', 50.00, NOW() - INTERVAL '12 hours'),
  -- Link 2 clicks: 1 registration, 1 deposit
  ((SELECT id FROM click_event WHERE link_id = 2 ORDER BY id LIMIT 1 OFFSET 0), 'REGISTRATION', NULL, NOW() - INTERVAL '1 day' + INTERVAL '1 hour'),
  ((SELECT id FROM click_event WHERE link_id = 2 ORDER BY id LIMIT 1 OFFSET 0), 'DEPOSIT', 200.00, NOW() - INTERVAL '1 day' + INTERVAL '4 hours'),
  -- Link 3 clicks: 2 registrations, 1 deposit, 1 withdrawal
  ((SELECT id FROM click_event WHERE link_id = 3 ORDER BY id LIMIT 1 OFFSET 0), 'REGISTRATION', NULL, NOW() - INTERVAL '2 days' + INTERVAL '1 hour'),
  ((SELECT id FROM click_event WHERE link_id = 3 ORDER BY id LIMIT 1 OFFSET 1), 'REGISTRATION', NULL, NOW() - INTERVAL '3 days' + INTERVAL '2 hours'),
  ((SELECT id FROM click_event WHERE link_id = 3 ORDER BY id LIMIT 1 OFFSET 0), 'DEPOSIT', 300.00, NOW() - INTERVAL '2 days' + INTERVAL '5 hours'),
  ((SELECT id FROM click_event WHERE link_id = 3 ORDER BY id LIMIT 1 OFFSET 0), 'WITHDRAWAL', 100.00, NOW() - INTERVAL '1 day');
  -- Link 4: intentionally no conversions (for the "clicks but no conversions" query)

-- Reset sequences to avoid conflicts with future inserts
SELECT setval('affiliate_id_seq', (SELECT MAX(id) FROM affiliate));
SELECT setval('link_id_seq', (SELECT MAX(id) FROM link));
