INSERT INTO users (id, name, email)
SELECT 1, 'Ada Lovelace', 'ada@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 1);
INSERT INTO users (id, name, email)
SELECT 2, 'Grace Hopper', 'grace@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 2);

INSERT INTO events (id, title, event_time, ticket_price)
SELECT 101, 'Java Conference', TIMESTAMP '2027-06-15 09:00:00', 49.00
WHERE NOT EXISTS (SELECT 1 FROM events WHERE id = 101);
INSERT INTO events (id, title, event_time, ticket_price)
SELECT 102, 'Spring Workshop', TIMESTAMP '2027-07-20 13:30:00', 89.00
WHERE NOT EXISTS (SELECT 1 FROM events WHERE id = 102);

INSERT INTO user_accounts (user_id, balance, version)
SELECT 1, 200.00, 0
WHERE NOT EXISTS (SELECT 1 FROM user_accounts WHERE user_id = 1);
INSERT INTO user_accounts (user_id, balance, version)
SELECT 2, 200.00, 0
WHERE NOT EXISTS (SELECT 1 FROM user_accounts WHERE user_id = 2);

INSERT INTO tickets (id, user_id, event_id, category, place, price, status)
SELECT 1001, 1, 101, 'STANDARD', 23, 49.00, 'BOOKED'
WHERE NOT EXISTS (SELECT 1 FROM tickets WHERE id = 1001);
