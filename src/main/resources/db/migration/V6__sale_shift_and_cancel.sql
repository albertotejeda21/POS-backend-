ALTER TABLE sale ADD COLUMN shift_id      UUID REFERENCES cash_shift(id);
ALTER TABLE sale ADD COLUMN cancelled_at  TIMESTAMPTZ;
ALTER TABLE sale ADD COLUMN cancel_reason VARCHAR(200);

ALTER TABLE sale ADD CONSTRAINT sale_cancel_consistent
    CHECK ((status = 'CANCELLED') = (cancelled_at IS NOT NULL));

CREATE INDEX idx_sale_shift ON sale(shift_id);