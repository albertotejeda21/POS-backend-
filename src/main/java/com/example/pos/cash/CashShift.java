package com.example.pos.cash;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "cash_shift")
public class CashShift {

    @Id
    private UUID id;

    @Column(name = "register_id", nullable = false, updatable = false)
    private UUID registerId;


    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShiftStatus status;

    @Column(name = "opening_cents", nullable = false)
    private long openingCents;
 
    @Column(name = "opened_by", nullable = false, updatable = false)
    private String openedBy;

    @Column(name = "opened_at", nullable = false, updatable = false)
    private Instant openedAt = Instant.now();

    
   @Column(name = "closed_by")
    private String closedBy;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "expected_cents")
    private Long expectedCents;

    @Column(name = "counted_cents")
    private Long countedCents;

    @Column(name = "difference_cents")
    private Long differenceCents;

    protected CashShift() {}

    public CashShift(UUID registerId, long openingCents, String openedBy) {
        this.id = UUID.randomUUID();
        this.registerId = registerId;
        this.status = ShiftStatus.OPEN;
        this.openingCents = openingCents;
        this.openedBy = openedBy;
    }

      public void close(long expected, long counted, String closedBy) {
        this.status = ShiftStatus.CLOSED;
        this.closedAt = Instant.now();
        this.closedBy = closedBy;
        this.expectedCents = expected;
        this.countedCents = counted;
        this.differenceCents = counted - expected;
    }


    public UUID getId() { return id; }
    public UUID getRegisterId() { return registerId; }
    public ShiftStatus getStatus() { return status; }
    public long getOpeningCents() { return openingCents; }
    public String getOpenedBy() { return openedBy; }
    public Instant getOpenedAt() { return openedAt; }
    public String getClosedBy() { return closedBy; }
    public Instant getClosedAt() { return closedAt; }
    public Long getExpectedCents() { return expectedCents; }
    public Long getCountedCents() { return countedCents; }
    public Long getDifferenceCents() { return differenceCents;
    
     }
}