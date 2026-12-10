-- Demo users for local development. This repeatable migration only runs when the `local` profile adds
-- `classpath:db/local` to the Flyway locations. The guards keep it safe to run more than once.
INSERT INTO passwd (name, email, is_admin)
SELECT 'Admin User', 'admin@example.com', TRUE
WHERE NOT EXISTS (SELECT 1 FROM passwd WHERE email = 'admin@example.com');

INSERT INTO passwd (name, email, is_admin)
SELECT 'Regular User', 'user@example.com', FALSE
WHERE NOT EXISTS (SELECT 1 FROM passwd WHERE email = 'user@example.com');

INSERT INTO passwd (name, email, is_admin)
SELECT 'Second User', 'second@example.com', FALSE
WHERE NOT EXISTS (SELECT 1 FROM passwd WHERE email = 'second@example.com');
