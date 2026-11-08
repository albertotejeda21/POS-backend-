package com.example.pos.cash;

import java.time.Instant;
import java.util.UUID;

public record ShiftResponse(
        UUID id, UUID registerId, ShiftStatus status, long openingCents,
        String openedBy, Instant openedAt, String closedBy, Instant closedAt,
        long salesCount, long salesTotalCents,
        long cancelledCount, long cancelledTotalCents,
        long expectedCents, Long countedCents, Long differenceCents
) {}