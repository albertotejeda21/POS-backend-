package com.example.pos.sale;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SaleResponse(
        UUID id, UUID registerId, long folio, SaleStatus status,
        long subtotalCents, long taxCents, long totalCents,
        String createdBy, Instant createdAt, String cancelledBy,
        List<SaleItemResponse> items
) {
    static SaleResponse from(Sale s) {
        return new SaleResponse(s.getId(), s.getRegisterId(), s.getFolio(), s.getStatus(),
                s.getSubtotalCents(), s.getTaxCents(), s.getTotalCents(),
                s.getCreatedBy(), s.getCreatedAt(), s.getCancelledBy(),
                s.getItems().stream().map(SaleItemResponse::from).toList());
    }
}