INSERT INTO users (username, email, password, total_area, color) VALUES
('ulaanrunner', 'ulaanrunner@example.com', '$2a$10$rPNVxY8UvzMGg7C8dTsgzOUqnR86sZONnsYdP/SwnF4meJ.wfvgZe', 188000, '#2563eb'),
('steppegirl', 'steppegirl@example.com', '$2a$10$rPNVxY8UvzMGg7C8dTsgzOUqnR86sZONnsYdP/SwnF4meJ.wfvgZe', 121000, '#16a34a'),
('gobitrail', 'gobitrail@example.com', '$2a$10$rPNVxY8UvzMGg7C8dTsgzOUqnR86sZONnsYdP/SwnF4meJ.wfvgZe', 86000, '#f59e0b');

INSERT INTO territories (user_id, area_size, polygon_coordinates, created_at) VALUES
(1, 188000, '[{"latitude":47.918,"longitude":106.905,"timestamp":"2026-06-12T01:00:00Z"},{"latitude":47.923,"longitude":106.913,"timestamp":"2026-06-12T01:06:00Z"},{"latitude":47.916,"longitude":106.922,"timestamp":"2026-06-12T01:12:00Z"},{"latitude":47.910,"longitude":106.912,"timestamp":"2026-06-12T01:18:00Z"},{"latitude":47.918,"longitude":106.905,"timestamp":"2026-06-12T01:00:00Z"}]', CURRENT_TIMESTAMP),
(2, 121000, '[{"latitude":47.914,"longitude":106.875,"timestamp":"2026-06-12T02:00:00Z"},{"latitude":47.919,"longitude":106.883,"timestamp":"2026-06-12T02:06:00Z"},{"latitude":47.912,"longitude":106.890,"timestamp":"2026-06-12T02:12:00Z"},{"latitude":47.907,"longitude":106.881,"timestamp":"2026-06-12T02:18:00Z"},{"latitude":47.914,"longitude":106.875,"timestamp":"2026-06-12T02:00:00Z"}]', CURRENT_TIMESTAMP),
(3, 86000, '[{"latitude":47.902,"longitude":106.925,"timestamp":"2026-06-12T03:00:00Z"},{"latitude":47.907,"longitude":106.932,"timestamp":"2026-06-12T03:06:00Z"},{"latitude":47.900,"longitude":106.938,"timestamp":"2026-06-12T03:12:00Z"},{"latitude":47.895,"longitude":106.929,"timestamp":"2026-06-12T03:18:00Z"},{"latitude":47.902,"longitude":106.925,"timestamp":"2026-06-12T03:00:00Z"}]', CURRENT_TIMESTAMP);

INSERT INTO runs (user_id, start_time, end_time, distance, duration, area_claimed) VALUES
(1, DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('MINUTE', 28, DATEADD('DAY', -3, CURRENT_TIMESTAMP)), 3100, 1680, 188000),
(2, DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('MINUTE', 22, DATEADD('DAY', -2, CURRENT_TIMESTAMP)), 2400, 1320, 121000),
(3, DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('MINUTE', 18, DATEADD('DAY', -1, CURRENT_TIMESTAMP)), 1900, 1080, 86000);
