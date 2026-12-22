CREATE TABLE allocation (
    id BIGSERIAL PRIMARY KEY,
    org_id UUID NOT NULL REFERENCES tenant(id),
    currency VARCHAR(3) NOT NULL,
    payment_id BIGINT REFERENCES payment(id) ON DELETE CASCADE,
    invoice_id BIGINT REFERENCES invoice(id) ON DELETE CASCADE,
    amount_applied NUMERIC(10, 2) NOT NULL,
    allocation_date TIMESTAMP NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), 
    CONSTRAINT chk_payment_currency CHECK (currency IN ('EUR','USD','GBP','XAF','CAD'))
);

CREATE INDEX idx_allocation_org ON allocation(org_id);
CREATE INDEX idx_allocation_payment ON allocation(payment_id);
CREATE INDEX idx_allocation_invoice ON allocation(invoice_id);

INSERT INTO allocation ( org_id, currency, amount_applied, allocation_date) VALUES 
('11111111-1111-1111-1111-111111111111', 'USD', 100.00, '2023-04-01'),
( '22222222-2222-2222-2222-222222222222', 'USD', 200.00, '2023-04-02');