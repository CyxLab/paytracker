CREATE TABLE discount (
    id BIGSERIAL PRIMARY KEY,
    org_id UUID NOT NULL REFERENCES tenant(id),
    currency VARCHAR(3) NOT NULL,
    invoice_id BIGINT REFERENCES invoice(id) ON DELETE CASCADE,
    allocation_id BIGINT REFERENCES allocation(id) ON DELETE CASCADE,
    discount_type VARCHAR(20) NOT NULL DEFAULT 'PERCENTAGE',
    amount NUMERIC(10, 2) NOT NULL,
    percentage NUMERIC(5, 2),
    fixed_amount NUMERIC(10, 2),
    applied_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_discount_currency CHECK (currency IN ('EUR','USD','GBP','XAF','CAD'))
);

CREATE INDEX idx_discount_org ON discount(org_id);
CREATE INDEX idx_discount_invoice ON discount(invoice_id);
CREATE INDEX idx_discount_allocation ON discount(allocation_id);

INSERT INTO discount ( org_id, currency, invoice_id, allocation_id, discount_type, amount, percentage, fixed_amount, applied_at, created_at ) VALUES 
('11111111-1111-1111-1111-111111111111', 'USD', 1, 1, 'PERCENTAGE', 50.00, 50.00, NULL, DEFAULT, DEFAULT),
( '22222222-2222-2222-2222-222222222222', 'USD', 2, 2, 'FIXED', 75.00, NULL, 75.00, DEFAULT, DEFAULT);