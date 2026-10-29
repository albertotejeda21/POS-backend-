package com.example.pos.sale;

import java.time.Instant;
import java.util.UUID;

public record SaleSummaryResponse(
        UUID id, long folio, SaleStatus status, long totalCents, Instant createdAt
) {
    static SaleSummaryResponse from(Sale s) {
        return new SaleSummaryResponse(s.getId(), s.getFolio(), s.getStatus(),
                s.getTotalCents(), s.getCreatedAt());
    }
}