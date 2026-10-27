package com.example.pos.product;
import java.util.UUID;


public record ProductResponse(
        UUID id, String barcode, String name,
        long priceCents, TaxType taxType, boolean active
) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getBarcode(), p.getName(),
                p.getPriceCents(), p.getTaxType(), p.isActive());
    }
}