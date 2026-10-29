package com.example.pos.sale;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SaleResponse(
        UUID id, long folio, SaleStatus status,
        long subtotalCents, long taxCents, long totalCents,
        Instant createdAt, List<SaleItemResponse> items
) {
    static SaleResponse from(Sale s) {
        return new SaleResponse(s.getId(), s.getFolio(), s.getStatus(),
                s.getSubtotalCents(), s.getTaxCents(), s.getTotalCents(), s.getCreatedAt(),
                s.getItems().stream().map(SaleItemResponse::from).toList());
    }
}