package com.example.pos.inventory;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) { this.service = service; }

    @PostMapping("/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public MovementResponse register(@Valid @RequestBody MovementRequest r) {
        return service.register(r);
    }

    @GetMapping("/{productId}/stock")
    public StockResponse stock(@PathVariable UUID productId) { return service.stock(productId); }

    @GetMapping("/{productId}/movements")
    public Page<MovementResponse> movements(@PathVariable UUID productId, Pageable pageable) {
        return service.movements(productId, pageable);
    }
}