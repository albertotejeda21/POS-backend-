package com.example.pos.inventory;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_movement")
public class InventoryMovement {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MovementType type;

    @Column(name = "quantity_delta", nullable = false)
    private int quantityDelta;

    @Column(name = "sale_item_id")
    private UUID saleItemId;

    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "created_by", nullable = false, updatable = false)
    private String createdBy;

    protected InventoryMovement() {}

    public InventoryMovement(UUID productId, MovementType type, int quantityDelta,
                            UUID saleItemId, String reason, String createBy) {
        this.id = UUID.randomUUID();
        this.productId = productId;
        this.type = type;
        this.quantityDelta = quantityDelta;
        this.saleItemId = saleItemId;
        this.reason = reason;
        this.createdBy = createBy;
    }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public MovementType getType() { return type; }
    public int getQuantityDelta() { return quantityDelta; }
    public UUID getSaleItemId() { return saleItemId; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
   
    public String GetcreatedBy(){  return createdBy;}
}