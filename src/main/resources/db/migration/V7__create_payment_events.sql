
CREATE TABLE payment_events (
                                id BIGSERIAL PRIMARY KEY,
                                provider_event_id VARCHAR(150) NOT NULL UNIQUE,
                                order_id BIGINT NOT NULL REFERENCES orders(id),
                                event_type VARCHAR(100) NOT NULL,
                                amount NUMERIC(12, 2) NOT NULL,
                                received_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_payment_events_order
    ON payment_events(order_id);
