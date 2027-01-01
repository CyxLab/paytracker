CREATE TABLE sites (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL
);

ALTER TABLE invoices ADD COLUMN site_id BIGINT REFERENCES sites(id);

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    site_id BIGINT NOT NULL REFERENCES sites(id),
    amount NUMERIC(12,2) NOT NULL,
    received_on DATE NOT NULL
);

CREATE TABLE payment_allocations (
    id BIGSERIAL PRIMARY KEY,
    payment_id BIGINT NOT NULL REFERENCES payments(id),
    invoice_id BIGINT NOT NULL REFERENCES invoices(id),
    amount NUMERIC(12,2) NOT NULL
);
