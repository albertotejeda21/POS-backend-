CREATE TABLE inventory_movement (
    id             UUID PRIMARY KEY,
    product_id     UUID         NOT NULL REFERENCES product(id),
    type           VARCHAR(20)  NOT NULL
                CHECK (type IN ('INITIAL', 'PURCHASE', 'SALE', 'CANCEL_SALE', 'ADJUSTMENT')),
    quantity_delta INTEGER      NOT NULL CHECK (quantity_delta <> 0),
    sale_item_id   UUID         REFERENCES sale_item(id),
    reason         VARCHAR(200),
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_movement_product ON inventory_movement(product_id);

-- Una línea de venta solo puede generar una salida y una devolución
CREATE UNIQUE INDEX uq_movement_sale_item_type
    ON inventory_movement(sale_item_id, type) WHERE sale_item_id IS NOT NULL;