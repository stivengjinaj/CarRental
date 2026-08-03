CREATE TABLE gps_data (
                          id SERIAL PRIMARY KEY,
                          latitude DOUBLE PRECISION NOT NULL,
                          longitude DOUBLE PRECISION NOT NULL,
                          timestamp BIGINT NOT NULL,
                          vehicle_id BIGINT NOT NULL
);
