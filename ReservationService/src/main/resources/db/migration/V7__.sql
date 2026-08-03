ALTER TABLE reservations
    ADD username VARCHAR(255);

ALTER TABLE reservations
    ALTER COLUMN username SET NOT NULL;

ALTER TABLE reservations
    DROP COLUMN customer_id;