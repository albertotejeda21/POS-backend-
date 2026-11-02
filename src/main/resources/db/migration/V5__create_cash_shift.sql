CREATE TABLE cash_shift (
    id               UUID PRIMARY KEY,
    status           VARCHAR(10) NOT NULL CHECK (status IN ('OPEN', 'CLOSED')),
    opening_cents    BIGINT      NOT NULL CHECK (opening_cents >= 0),
    opened_at        TIMESTAMPTZ NOT NULL DEFAULT now(),
    closed_at        TIMESTAMPTZ,
    expected_cents   BIGINT,
    counted_cents    BIGINT CHECK (counted_cents >= 0),
    difference_cents BIGINT,
    CONSTRAINT closed_has_data CHECK (
        status = 'OPEN' OR (closed_at IS NOT NULL AND expected_cents IS NOT NULL
                            AND counted_cents IS NOT NULL AND difference_cents IS NOT NULL))
);

-- Solo puede existir una fila con status OPEN
CREATE UNIQUE INDEX uq_one_open_shift ON cash_shift(status) WHERE status = 'OPEN';