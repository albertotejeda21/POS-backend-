package com.example.pos.cash;

import java.time.Instant;
import java.util.UUID;

public record ShiftResponse(
        UUID id, ShiftStatus status, long openingCents,
        Instant openedAt, Instant closedAt,
        long salesCount, long salesTotalCents,
        long cancelledCount, long cancelledTotalCents,
        long expectedCents, Long countedCents, Long differenceCents
) {}