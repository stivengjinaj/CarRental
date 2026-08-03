CREATE SEQUENCE IF NOT EXISTS gps_data_seq START WITH 1 INCREMENT BY 50;

CREATE SEQUENCE IF NOT EXISTS trip_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE trip
(
    id              BIGINT           NOT NULL,
    vehicle_id      BIGINT           NOT NULL,
    start_timestamp BIGINT           NOT NULL,
    end_timestamp   BIGINT           NOT NULL,
    duration_ms     BIGINT           NOT NULL,
    distance_meters DOUBLE PRECISION NOT NULL,
    reservation_id  BIGINT           NOT NULL,
    CONSTRAINT pk_trip PRIMARY KEY (id)
);

ALTER TABLE gps_data
    ADD reservation_id BIGINT;

ALTER TABLE gps_data
    ALTER COLUMN reservation_id SET NOT NULL;

ALTER TABLE gps_data
DROP
COLUMN id;

ALTER TABLE gps_data
    ADD id BIGINT NOT NULL PRIMARY KEY;