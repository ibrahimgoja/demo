ALTER TABLE users
    ADD COLUMN IF NOT EXISTS keycloak_subject VARCHAR(255);

CREATE UNIQUE INDEX IF NOT EXISTS users_keycloak_subject_key
    ON users (keycloak_subject)
    WHERE keycloak_subject IS NOT NULL;