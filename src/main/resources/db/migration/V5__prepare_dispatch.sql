-- Restaurant pickup locations
CREATE TABLE restaurants (
                             id BIGINT PRIMARY KEY,
                             latitude DOUBLE PRECISION,
                             longitude DOUBLE PRECISION,
                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT fk_restaurant_user
                                 FOREIGN KEY (id) REFERENCES users(id),

                             CONSTRAINT chk_restaurant_latitude
                                 CHECK (latitude IS NULL OR latitude BETWEEN -90 AND 90),

                             CONSTRAINT chk_restaurant_longitude
                                 CHECK (longitude IS NULL OR longitude BETWEEN -180 AND 180)
);

-- Connect each order to its restaurant
ALTER TABLE orders
    ADD COLUMN restaurant_id BIGINT;

ALTER TABLE orders
    ADD CONSTRAINT fk_order_restaurant
        FOREIGN KEY (restaurant_id) REFERENCES restaurants(id);

-- The rider assigned to an order
ALTER TABLE orders
    ADD COLUMN rider_id BIGINT;

ALTER TABLE orders
    ADD CONSTRAINT fk_order_rider
        FOREIGN KEY (rider_id) REFERENCES riders(id);

-- Background dispatch queue
CREATE TABLE dispatch_jobs (
                               id BIGSERIAL PRIMARY KEY,
                               order_id BIGINT NOT NULL UNIQUE REFERENCES orders(id),
                               status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                               attempts INTEGER NOT NULL DEFAULT 0,
                               available_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               CONSTRAINT chk_dispatch_job_status
                                   CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'))
);

CREATE INDEX idx_dispatch_jobs_ready
    ON dispatch_jobs(status, available_at);

-- Rider offers
CREATE TABLE dispatch_offers (
                                 id BIGSERIAL PRIMARY KEY,
                                 order_id BIGINT NOT NULL REFERENCES orders(id),
                                 rider_id BIGINT NOT NULL REFERENCES riders(id),
                                 status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                 offered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                 expires_at TIMESTAMP NOT NULL,
                                 responded_at TIMESTAMP,

                                 CONSTRAINT chk_dispatch_offer_status
                                     CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED', 'EXPIRED')),

                                 CONSTRAINT uk_offer_order_rider UNIQUE (order_id, rider_id)
);

CREATE INDEX idx_dispatch_offers_rider_status
    ON dispatch_offers(rider_id, status);

CREATE INDEX idx_dispatch_offers_order_status
    ON dispatch_offers(order_id, status);