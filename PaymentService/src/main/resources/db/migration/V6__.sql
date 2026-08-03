ALTER TABLE paypal_outbox_events
    ADD reservation_id BIGINT;

ALTER TABLE paypal_outbox_events
    ALTER COLUMN reservation_id SET NOT NULL;