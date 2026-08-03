ALTER TABLE payments
DROP
COLUMN paypal_payment_id;

ALTER TABLE payments
    ADD paypal_payment_id VARCHAR(255) NOT NULL;

ALTER TABLE payments
    ADD CONSTRAINT uc_payments_paypalpaymentid UNIQUE (paypal_payment_id);