CREATE TABLE sale_item (
    id                  UUID PRIMARY KEY,
    sale_id             UUID         NOT NULL REFERENCES sale(id),
    product_id          UUID         NOT NULL REFERENCES product(id),
    product_name        VARCHAR(200) NOT NULL,
    unit_price_cents    BIGINT       NOT NULL CHECK (unit_price_cents >= 0),
    tax_type            VARCHAR(20)  NOT NULL CHECK (tax_type IN ('IVA_16', 'IVA_0', 'EXENTO')),
    quantity            INTEGER      NOT NULL CHECK (quantity > 0),
    line_subtotal_cents BIGINT       NOT NULL CHECK (line_subtotal_cents >= 0),
    line_tax_cents      BIGINT       NOT NULL CHECK (line_tax_cents >= 0),
    line_total_cents    BIGINT       NOT NULL CHECK (line_total_cents >= 0),
    CONSTRAINT item_total_matches CHECK (line_total_cents = line_subtotal_cents + line_tax_cents)
);

CREATE INDEX idx_sale_item_sale ON sale_item(sale_id);

