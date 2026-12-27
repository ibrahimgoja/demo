-- Keycloak user UUID is users.id; drop keycloak_subject, polling tables, and local passwords.

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_schema = 'public'
          AND table_name = 'users'
          AND column_name = 'keycloak_subject'
    ) THEN
        UPDATE cart_items ci
        SET user_id = u.keycloak_subject::uuid
        FROM users u
        WHERE ci.user_id = u.id
          AND u.keycloak_subject IS NOT NULL;

        UPDATE orders o
        SET user_id = u.keycloak_subject::uuid
        FROM users u
        WHERE o.user_id = u.id
          AND u.keycloak_subject IS NOT NULL;

        DELETE FROM order_items oi
            USING orders o, users u
        WHERE oi.order_id = o.id
          AND o.user_id = u.id
          AND u.keycloak_subject IS NULL;

        DELETE FROM orders o
            USING users u
        WHERE o.user_id = u.id
          AND u.keycloak_subject IS NULL;

        DELETE FROM cart_items ci
            USING users u
        WHERE ci.user_id = u.id
          AND u.keycloak_subject IS NULL;

        DELETE FROM users WHERE keycloak_subject IS NULL;

        ALTER TABLE cart_items DROP CONSTRAINT IF EXISTS cart_items_user_id_fkey;
        ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_user_id_fkey;

        UPDATE users SET id = keycloak_subject::uuid WHERE keycloak_subject IS NOT NULL;

        DROP INDEX IF EXISTS users_keycloak_subject_key;
        ALTER TABLE users DROP COLUMN keycloak_subject;

        ALTER TABLE cart_items
            ADD CONSTRAINT cart_items_user_id_fkey FOREIGN KEY (user_id) REFERENCES users (id);

        ALTER TABLE orders
            ADD CONSTRAINT orders_user_id_fkey FOREIGN KEY (user_id) REFERENCES users (id);
    END IF;
END $$;

DROP TABLE IF EXISTS keycloak_sync_state;
DROP TABLE IF EXISTS identity_replication_cursor;

ALTER TABLE users DROP COLUMN IF EXISTS password;