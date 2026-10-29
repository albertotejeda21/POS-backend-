package com.example.pos.sale;

import com.example.pos.product.TaxType;

public record SaleItemResponse(
        java.util.UUID productId, String productName, long unitPriceCents,
        TaxType taxType, int quantity,
        long lineSubtotalCents, long lineTaxCents, long lineTotalCents
) {
    static SaleItemResponse from(SaleItem i) {
        return new SaleItemResponse(i.getProductId(), i.getProductName(), i.getUnitPriceCents(),
                i.getTaxType(), i.getQuantity(),
                i.getLineSubtotalCents(), i.getLineTaxCents(), i.getLineTotalCents());
    }
}