CREATE TABLE register (
    id         UUID PRIMARY KEY,
    code       VARCHAR(20)  NOT NULL UNIQUE,
    name       VARCHAR(100) NOT NULL,
    last_folio BIGINT       NOT NULL DEFAULT 0 CHECK (last_folio >= 0),
    active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Caja por defecto: hereda lo que ya existe y sigue su numeración
INSERT INTO register (id, code, name, last_folio)
VALUES ('00000000-0000-0000-0000-000000000001', 'CAJA-1', 'Caja principal',
        (SELECT COALESCE(MAX(folio), 0) FROM sale));

-- ===== sale =====
ALTER TABLE sale ADD COLUMN register_id  UUID REFERENCES register(id);
ALTER TABLE sale ADD COLUMN created_by   VARCHAR(50);
ALTER TABLE sale ADD COLUMN cancelled_by VARCHAR(50);

UPDATE sale SET register_id = '00000000-0000-0000-0000-000000000001', created_by = 'sistema';
UPDATE sale SET cancelled_by = 'sistema' WHERE cancelled_at IS NOT NULL;

ALTER TABLE sale ALTER COLUMN register_id SET NOT NULL;
ALTER TABLE sale ALTER COLUMN created_by  SET NOT NULL;

-- El folio deja de ser global
ALTER TABLE sale DROP CONSTRAINT IF EXISTS sale_folio_key;
ALTER TABLE sale ALTER COLUMN folio DROP DEFAULT;
DROP SEQUENCE IF EXISTS sale_folio_seq;
ALTER TABLE sale ADD CONSTRAINT uq_sale_register_folio UNIQUE (register_id, folio);

ALTER TABLE sale ADD CONSTRAINT sale_cancel_by_consistent
    CHECK ((cancelled_at IS NULL) = (cancelled_by IS NULL));

-- ===== cash_shift =====
ALTER TABLE cash_shift ADD COLUMN register_id UUID REFERENCES register(id);
ALTER TABLE cash_shift ADD COLUMN opened_by   VARCHAR(50);
ALTER TABLE cash_shift ADD COLUMN closed_by   VARCHAR(50);

UPDATE cash_shift SET register_id = '00000000-0000-0000-0000-000000000001', opened_by = 'sistema';
UPDATE cash_shift SET closed_by = 'sistema' WHERE status = 'CLOSED';

ALTER TABLE cash_shift ALTER COLUMN register_id SET NOT NULL;
ALTER TABLE cash_shift ALTER COLUMN opened_by   SET NOT NULL;
ALTER TABLE cash_shift ADD CONSTRAINT closed_has_closer
    CHECK (status = 'OPEN' OR closed_by IS NOT NULL);

-- Un turno abierto POR CAJA (antes era uno en todo el sistema)
DROP INDEX uq_one_open_shift;
CREATE UNIQUE INDEX uq_one_open_shift_per_register
    ON cash_shift(register_id) WHERE status = 'OPEN';

-- ===== inventory_movement =====
ALTER TABLE inventory_movement ADD COLUMN created_by VARCHAR(50);
UPDATE inventory_movement SET created_by = 'sistema';
ALTER TABLE inventory_movement ALTER COLUMN created_by SET NOT NULL;