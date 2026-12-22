ALTER TABLE orders
DROP CONSTRAINT IF EXISTS orders_idempotency_key_key;

ALTER TABLE orders
    ADD CONSTRAINT uk_customer_idempotency
        UNIQUE (customer_id, idempotency_key);