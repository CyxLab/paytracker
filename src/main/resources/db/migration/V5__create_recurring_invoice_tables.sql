
-- Add currency to invoices created by the new tenant-based model.
ALTER TABLE invoice
ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'INR';

-- Recurring invoice templates.
CREATE TABLE recurring_invoice_templates (
    id BIGSERIAL PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES tenant(id),
    template_name VARCHAR(255),
    customer_id BIGINT,
    customer_name VARCHAR(255),
    amount NUMERIC(15,2),
    currency VARCHAR(3),
    issue_day INTEGER NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP
);

CREATE INDEX idx_recurring_template_tenant
ON recurring_invoice_templates(tenant_id);

-- Line items stored in each recurring template.
CREATE TABLE recurring_invoice_template_lines (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL
        REFERENCES recurring_invoice_templates(id)
        ON DELETE CASCADE,
    description VARCHAR(255),
    quantity NUMERIC(15,4),
    unit_price NUMERIC(15,2),
    discount_percent NUMERIC(7,4)
);

-- Actual line items copied into generated invoices.
CREATE TABLE invoice_line (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL
        REFERENCES invoice(id)
        ON DELETE CASCADE,
    description VARCHAR(255) NOT NULL,
    quantity NUMERIC(15,4) NOT NULL,
    unit_price NUMERIC(15,2) NOT NULL,
    discount_percent NUMERIC(7,4) NOT NULL,
    line_total NUMERIC(15,2) NOT NULL,
    currency VARCHAR(3) NOT NULL
);

-- Prevent generating the same template twice in one billing month.
CREATE TABLE recurring_invoice_runs (
    id BIGSERIAL PRIMARY KEY,
    template_id BIGINT NOT NULL
        REFERENCES recurring_invoice_templates(id)
        ON DELETE CASCADE,
    billing_period VARCHAR(7) NOT NULL,
    generated_invoice_id BIGINT NOT NULL
        REFERENCES invoice(id),
    generated_at TIMESTAMP NOT NULL,
    CONSTRAINT uq_recurring_template_billing_period
        UNIQUE (template_id, billing_period)
);
