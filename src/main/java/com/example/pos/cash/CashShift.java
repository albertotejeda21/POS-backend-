package com.example.pos.cash;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cash_shift")
public class CashShift {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShiftStatus status;

    @Column(name = "opening_cents", nullable = false)
    private long openingCents;

    @Column(name = "opened_at", nullable = false, updatable = false)
    private Instant openedAt = Instant.now();

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "expected_cents")
    private Long expectedCents;

    @Column(name = "counted_cents")
    private Long countedCents;

    @Column(name = "difference_cents")
    private Long differenceCents;

    protected CashShift() {}

    public CashShift(long openingCents) {
        this.id = UUID.randomUUID();
        this.status = ShiftStatus.OPEN;
        this.openingCents = openingCents;
    }

    public void close(long expected, long counted) {
        this.status = ShiftStatus.CLOSED;
        this.closedAt = Instant.now();
        this.expectedCents = expected;
        this.countedCents = counted;
        this.differenceCents = counted - expected;
    }

    public UUID getId() { return id; }
    public ShiftStatus getStatus() { return status; }
    public long getOpeningCents() { return openingCents; }
    public Instant getOpenedAt() { return openedAt; }
    public Instant getClosedAt() { return closedAt; }
    public Long getExpectedCents() { return expectedCents; }
    public Long getCountedCents() { return countedCents; }
    public Long getDifferenceCents() { return differenceCents; }
}