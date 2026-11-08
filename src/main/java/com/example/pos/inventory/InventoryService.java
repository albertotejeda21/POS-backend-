package com.example.pos.inventory;

import com.example.pos.common.Actor;
import com.example.pos.common.NotFoundException;
import com.example.pos.product.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryMovementRepository repo;
    private final ProductRepository productRepo;

    public InventoryService(InventoryMovementRepository repo, ProductRepository productRepo) {
        this.repo = repo;
        this.productRepo = productRepo;
    }

    // Movimientos manuales (los que puede pedir un usuario por la API)
    @Transactional
    public MovementResponse register(MovementRequest r) {
        if (!productRepo.existsById(r.productId())) {
            throw new NotFoundException("Producto no encontrado: " + r.productId());
        }
        if (r.quantity() == 0) {
            throw new IllegalArgumentException("La cantidad no puede ser 0");
        }
        switch (r.type()) {
            case INITIAL, PURCHASE -> {
                if (r.quantity() < 0) {
                    throw new IllegalArgumentException("Una entrada debe ser positiva");
                }
            }
            case ADJUSTMENT -> { } // puede ser positivo o negativo
            case SALE, CANCEL_SALE -> throw new IllegalArgumentException(
                    "Ese tipo de movimiento lo genera el sistema, no se registra a mano");
        }
        InventoryMovement m = new InventoryMovement(
                r.productId(), r.type(), r.quantity(), null, r.reason(), Actor.current());
        return MovementResponse.from(repo.save(m));
    }

    // Lo usan otros servicios dentro de SU transacción (por eso no abre una propia)
    @Transactional
    public void recordSale(UUID productId, UUID saleItemId, int quantity) {
        repo.save(new InventoryMovement(productId, MovementType.SALE, -quantity, saleItemId, null, Actor.current()));
    }

    @Transactional
public void recordCancelSale(UUID productId, UUID saleItemId, int quantity) {
    repo.save(new InventoryMovement(productId, MovementType.CANCEL_SALE, quantity, saleItemId, null,Actor.current()));
}

    @Transactional(readOnly = true)
    public StockResponse stock(UUID productId) {
        if (!productRepo.existsById(productId)) {
            throw new NotFoundException("Producto no encontrado: " + productId);
        }
        return new StockResponse(productId, repo.stockOf(productId));
    }

    @Transactional(readOnly = true)
    public Page<MovementResponse> movements(UUID productId, Pageable pageable) {
        return repo.findByProductIdOrderByCreatedAtDesc(productId, pageable)
                .map(MovementResponse::from);
    }
}