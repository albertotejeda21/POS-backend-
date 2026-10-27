CREATE TABLE product (
    id           UUID PRIMARY KEY,
    barcode      VARCHAR(50)  NOT NULL UNIQUE,
    name         VARCHAR(200) NOT NULL,
    price_cents  BIGINT       NOT NULL CHECK (price_cents >= 0),
    tax_type     VARCHAR(20)  NOT NULL CHECK (tax_type IN ('IVA_16', 'IVA_0', 'EXENTO')),
    active       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

