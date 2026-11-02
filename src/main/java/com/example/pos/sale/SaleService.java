package com.example.pos.sale;

import com.example.pos.inventory.InventoryService;
import com.example.pos.common.ConflictException;
import com.example.pos.common.NotFoundException;
import com.example.pos.product.Product;
import com.example.pos.product.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class SaleService {
private final SaleRepository saleRepo;
private final ProductRepository productRepo;
private final InventoryService inventoryService;

public SaleService(SaleRepository saleRepo, ProductRepository productRepo,
            InventoryService inventoryService) {
    this.saleRepo = saleRepo;
    this.productRepo = productRepo;
    this.inventoryService = inventoryService;
}

    @Transactional
    public SaleResponse create(SaleRequest r) {
        // Idempotencia: si esta venta ya existe, se devuelve tal cual
        Optional<Sale> existing = saleRepo.findById(r.id());
        if (existing.isPresent()) {
        Sale saved = existing.get();

        List<String> pedido = r.items().stream()
            .map(i -> i.productId() + ":" + i.quantity())
            .sorted()
            .toList();

        List<String> guardado = saved.getItems().stream()
            .map(i -> i.getProductId() + ":" + i.getQuantity())
            .sorted()
            .toList();

    if (!pedido.equals(guardado)) {
        throw new ConflictException("El id no coincide con el contenido de la venta guardada");
    }
    return SaleResponse.from(saved);
}
        // 1. Buscar productos reales (el precio SIEMPRE sale de la base)
        List<Product> products = new ArrayList<>();
        List<LineImput> inputs = new ArrayList<>();
        for (SaleItemRequest item : r.items()) {
            Product p = productRepo.findById(item.productId())
                    .orElseThrow(() -> new NotFoundException(
                            "Producto no encontrado: " + item.productId()));
            if (!p.isActive()) {
                throw new ConflictException("El producto está desactivado: " + p.getName());
            }
            products.add(p);
            inputs.add(new LineImput(p.getPriceCents(), item.quantity(), p.getTaxType()));
        }

        // 2. Calcular totales con la calculadora probada
        SaleTotals totals = SaleCalculator.calculate(inputs);

        // 3. Armar y guardar la venta con sus líneas
        Sale sale = new Sale(r.id(), saleRepo.nextFolio(), totals);
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            sale.addItem(new SaleItem(p.getId(), p.getName(), p.getPriceCents(),
                    p.getTaxType(), r.items().get(i).quantity(), totals.lines().get(i)));
        }
    saleRepo.save(sale);
for (SaleItem item : sale.getItems()) {
    inventoryService.recordSale(item.getProductId(), item.getId(), item.getQuantity());
}
return SaleResponse.from(sale);
    }

    @Transactional(readOnly = true)
    public SaleResponse get(UUID id) {
        return saleRepo.findById(id)
                .map(SaleResponse::from)
                .orElseThrow(() -> new NotFoundException("Venta no encontrada: " + id));
    }

    @Transactional(readOnly = true)
    public Page<SaleSummaryResponse> list(Pageable pageable) {
        return saleRepo.findAll(pageable).map(SaleSummaryResponse::from);
    }
}