package com.example.pos.inventory;

import java.time.Instant;
import java.util.UUID;


public record MovementResponse(
        UUID id, UUID productId, MovementType type,
        int quantityDelta, UUID saleItemId, String reason, Instant createdAt, String createdBy
) {
    public static MovementResponse from(InventoryMovement m) {
        return new MovementResponse(
                m.getId(),
                m.getProductId(),
                m.getType(),
                m.getQuantityDelta(),
                m.getSaleItemId(),
                m.getReason(),
                m.getCreatedAt(),
                m.GetcreatedBy()
            
            );

    }
}