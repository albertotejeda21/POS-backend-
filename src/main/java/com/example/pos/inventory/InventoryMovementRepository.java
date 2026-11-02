package com.example.pos.inventory;


import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, UUID> {    

   @Query("select coalesce(sum(m.quantityDelta), 0) from InventoryMovement m where m.productId = :productId")
long stockOf(@Param("productId") UUID productId);
    Page<InventoryMovement> findByProductIdOrderByCreatedAtDesc(UUID productId, Pageable pageable);
}

