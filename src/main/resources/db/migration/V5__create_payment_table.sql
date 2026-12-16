CREATE TABLE payment (
    id BIGSERIAL PRIMARY KEY,
    org_id UUID NOT NULL REFERENCES tenant(id),
    currency VARCHAR(3) NOT NULL,
    amount NUMERIC(10, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    reference VARCHAR(100),
    gateway_event_id VARCHAR(255),
    payment_date TIMESTAMP NOT NULL DEFAULT NOW(),
    value_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_payment_gateway_event_id UNIQUE (gateway_event_id),
    CONSTRAINT chk_payment_currency CHECK (currency IN ('EUR','USD','GBP','XAF','CAD'))
);

CREATE INDEX idx_payment_org ON payment(org_id);
CREATE INDEX idx_payment_status ON payment(status);
CREATE INDEX idx_payment_value_date ON payment(value_date);

INSERT INTO payment ( org_id, currency, amount, payment_method, value_date) VALUES 
('11111111-1111-1111-1111-111111111111', 'USD', 100.00, 'CREDIT_CARD', '2023-04-01'),
( '22222222-2222-2222-2222-222222222222', 'USD', 200.00, 'DEBIT_CARD', '2023-04-02'); 
