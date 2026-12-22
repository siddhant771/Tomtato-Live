
CREATE TABLE riders (

                        id BIGINT PRIMARY KEY,

                        capacity INTEGER NOT NULL DEFAULT 2,

                        active_orders INTEGER NOT NULL DEFAULT 0,

                        status VARCHAR(20) NOT NULL DEFAULT 'OFFLINE',

                        latitude DOUBLE PRECISION,

                        longitude DOUBLE PRECISION,

                        location_updated_at TIMESTAMP,

                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                        CONSTRAINT fk_rider_user
                            FOREIGN KEY (id) REFERENCES users(id),

                        CONSTRAINT chk_rider_capacity
                            CHECK (capacity > 0),

                        CONSTRAINT chk_rider_active_orders
                            CHECK (
                                active_orders >= 0
                                    AND active_orders <= capacity
                                ),

                        CONSTRAINT chk_rider_status
                            CHECK (
                                status IN ('AVAILABLE', 'BUSY', 'OFFLINE')
                                ),

                        CONSTRAINT chk_rider_latitude
                            CHECK (
                                latitude IS NULL OR latitude BETWEEN -90 AND 90
                                ),

                        CONSTRAINT chk_rider_longitude
                            CHECK (
                                longitude IS NULL OR longitude BETWEEN -180 AND 180
                                )
);

CREATE INDEX idx_riders_status
    ON riders(status);

CREATE INDEX idx_riders_location
    ON riders(latitude, longitude);
CREATE INDEX idx_riders_geography
    ON riders
    USING GIST (
    (
    ST_SetSRID(
    ST_MakePoint(longitude, latitude),
    4326
    )::geography
    )
    );