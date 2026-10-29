CREATE SEQUENCE sale_folio_seq START 1;

CREATE TABLE sale (
    id             UUID PRIMARY KEY,
    folio          BIGINT      NOT NULL UNIQUE DEFAULT nextval('sale_folio_seq'),
    status         VARCHAR(20) NOT NULL CHECK (status IN ('COMPLETED', 'CANCELLED')),
    subtotal_cents BIGINT      NOT NULL CHECK (subtotal_cents >= 0),
    tax_cents      BIGINT      NOT NULL CHECK (tax_cents >= 0),
    total_cents    BIGINT      NOT NULL CHECK (total_cents >= 0),
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT sale_total_matches CHECK (total_cents = subtotal_cents + tax_cents)
);

