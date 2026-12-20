-- Run manually after Flyway has created the users table:
-- psql -h <host> -p <port> -U <user> -d <database> -v ON_ERROR_STOP=1 -f backend/scripts/seed-local-user.sql

INSERT INTO users (id, email, version, created_at, updated_at)
VALUES (
    '11111111-1111-4111-8111-111111111111',
    'local@taskmanager.local',
    0,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
)
ON CONFLICT (id) DO UPDATE SET email = EXCLUDED.email;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM users
        WHERE id = '11111111-1111-4111-8111-111111111111'
          AND email = 'local@taskmanager.local'
    ) THEN
        RAISE EXCEPTION 'Local user ID is already used by another account.';
    END IF;
END
$$;
