CREATE TABLE allocation (
    id BIGSERIAL PRIMARY KEY,
    org_id UUID NOT NULL REFERENCES tenant(id),
    currency VARCHAR(3) NOT NULL,
    payment_id BIGINT REFERENCES payment(id) ON DELETE CASCADE,
    invoice_id BIGINT REFERENCES invoice(id) ON DELETE CASCADE,
    allocated_amount NUMERIC(10, 2) NOT NULL CHECK (allocated_amount > 0),
    allocation_date TIMESTAMP NOT NULL DEFAULT NOW(),
    allocated_by UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(), 
    CONSTRAINT chk_payment_currency CHECK (currency IN ('EUR','USD','GBP','XAF','CAD'))
);

CREATE INDEX idx_allocation_org ON allocation(org_id);
CREATE INDEX idx_allocation_payment ON allocation(payment_id);
CREATE INDEX idx_allocation_invoice ON allocation(invoice_id);

INSERT INTO allocation ( org_id, currency, allocated_amount, allocation_date, allocated_by) VALUES 
('11111111-1111-1111-1111-111111111111', 'USD', 100.00, '2023-04-01', '33333333-3333-3333-3333-333333333333'),
( '22222222-2222-2222-2222-222222222222', 'USD', 200.00, '2023-04-02', '44444444-4444-4444-4444-444444444444');