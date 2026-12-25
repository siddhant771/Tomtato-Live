
ALTER TABLE riders
    ADD CONSTRAINT chk_rider_capacity_valid
        CHECK (
            capacity > 0
                AND active_orders >= 0
                AND active_orders <= capacity
            );

ALTER TABLE orders
    ADD CONSTRAINT chk_order_rider_assignment
        CHECK (
            (status = 'ASSIGNED' AND rider_id IS NOT NULL)
                OR
            (status <> 'ASSIGNED')
            );

CREATE INDEX IF NOT EXISTS idx_dispatch_offers_expiry
    ON dispatch_offers(status, expires_at);

CREATE INDEX IF NOT EXISTS idx_dispatch_jobs_available
    ON dispatch_jobs(status, available_at);
