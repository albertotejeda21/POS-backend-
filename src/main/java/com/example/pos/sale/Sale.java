package com.example.pos.sale;

import jakarta.persistence.*;
import org.springframework.data.domain.Persistable;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sale")
public class Sale implements Persistable<UUID> {

    @Id
    private UUID id;

    @Column(name = "register_id", nullable = false, updatable = false)
    private UUID registerId;

    @Column(nullable = false)
    private long folio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SaleStatus status;

    @Column(name = "subtotal_cents", nullable = false)
    private long subtotalCents;

    @Column(name = "tax_cents", nullable = false)
    private long taxCents;

    @Column(name = "total_cents", nullable = false)
    private long totalCents;

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "shift_id")
    private UUID shiftId;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancel_reason")
    private String cancelReason;

    @Column(name = "cancelled_by")
    private String cancelledBy;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    @Transient
    private boolean isNew = true;

    protected Sale() {}

    public Sale(UUID id, UUID registerId, long folio, SaleTotals totals, String createdBy) {
        this.id = id;
        this.registerId = registerId;
        this.folio = folio;
        this.status = SaleStatus.COMPLETED;
        this.subtotalCents = totals.subtotalCents();
        this.taxCents = totals.taxCents();
        this.totalCents = totals.totalCents();
        this.createdBy = createdBy;
    }

    public void addItem(SaleItem item) {
        items.add(item);
        item.setSale(this);
    }

    public void assignShift(UUID shiftId) { this.shiftId = shiftId; }

    public void cancel(String reason, String by) {
        this.status = SaleStatus.CANCELLED;
        this.cancelledAt = Instant.now();
        this.cancelReason = reason;
        this.cancelledBy = by;
    }

    @Override public UUID getId() { return id; }
    @Override public boolean isNew() { return isNew; }

    @PostLoad
    @PostPersist
    void markNotNew() { this.isNew = false; }

    public UUID getRegisterId() { return registerId; }
    public long getFolio() { return folio; }
    public SaleStatus getStatus() { return status; }
    public long getSubtotalCents() { return subtotalCents; }
    public long getTaxCents() { return taxCents; }
    public long getTotalCents() { return totalCents; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public UUID getShiftId() { return shiftId; }
    public Instant getCancelledAt() { return cancelledAt; }
    public String getCancelReason() { return cancelReason; }
    public String getCancelledBy() { return cancelledBy; }
    public List<SaleItem> getItems() { return items; }
}