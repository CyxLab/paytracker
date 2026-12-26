ALTER TABLE invoice ADD COLUMN due_date DATE;

-- Renseigner une date d'échéance pour les factures existantes (ex. created_at + 30 jours)
UPDATE invoice SET due_date = (created_at + INTERVAL '30 days')::date WHERE due_date IS NULL;

ALTER TABLE invoice ALTER COLUMN due_date SET NOT NULL;