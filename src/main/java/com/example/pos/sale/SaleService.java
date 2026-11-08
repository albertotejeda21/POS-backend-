package com.example.pos.sale;

import com.example.pos.common.Actor;
import com.example.pos.common.ConflictException;
import com.example.pos.common.NotFoundException;
import com.example.pos.inventory.InventoryService;
import com.example.pos.product.Product;
import com.example.pos.product.ProductRepository;
import com.example.pos.register.RegisterService;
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
    private final ShiftProvider shiftProvider;
    private final RegisterService registerService;

    public SaleService(SaleRepository saleRepo, ProductRepository productRepo,
                    InventoryService inventoryService, ShiftProvider shiftProvider,
                    RegisterService registerService) {
        this.saleRepo = saleRepo;
        this.productRepo = productRepo;
        this.inventoryService = inventoryService;
        this.shiftProvider = shiftProvider;
        this.registerService = registerService;
    }

    @Transactional
    public SaleResponse create(SaleRequest r) {
        // Idempotencia: misma venta (id, caja y contenido) => se devuelve la guardada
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

            if (!saved.getRegisterId().equals(r.registerId()) || !pedido.equals(guardado)) {
                throw new ConflictException("El id no coincide con el contenido de la venta guardada");
            }
            return SaleResponse.from(saved);
        }

        // 1. Bloquea la caja y toma su folio (si algo falla después, el folio se deshace)
        long folio = registerService.nextFolio(r.registerId());

        // 2. Con la caja bloqueada, ya es seguro mirar su turno
        UUID shiftId = shiftProvider.requireOpenShiftId(r.registerId());

        // 3. Productos reales (el precio SIEMPRE sale de la base)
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

        // 4. Totales
        SaleTotals totals = SaleCalculator.calculate(inputs);

        // 5. Armar y guardar
        Sale sale = new Sale(r.id(), r.registerId(), folio, totals, Actor.current());
        for (int i = 0; i < products.size(); i++) {
            Product p = products.get(i);
            sale.addItem(new SaleItem(p.getId(), p.getName(), p.getPriceCents(),
                    p.getTaxType(), r.items().get(i).quantity(), totals.lines().get(i)));
        }
        sale.assignShift(shiftId);
        saleRepo.save(sale);
        for (SaleItem item : sale.getItems()) {
            inventoryService.recordSale(item.getProductId(), item.getId(), item.getQuantity());
        }
        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse cancel(UUID id, CancelRequest r) {
        Sale sale = saleRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Venta no encontrada: " + id));

        if (sale.getStatus() == SaleStatus.CANCELLED) {
            return SaleResponse.from(sale);   // idempotente
        }

        registerService.lock(sale.getRegisterId());   // no puede cruzarse con un cierre
        UUID openShift = shiftProvider.requireOpenShiftId(sale.getRegisterId());
        if (!openShift.equals(sale.getShiftId())) {
            throw new ConflictException("Solo se pueden cancelar ventas del turno abierto");
        }

        sale.cancel(r.reason(), Actor.current());
        for (SaleItem item : sale.getItems()) {
            inventoryService.recordCancelSale(item.getProductId(), item.getId(), item.getQuantity());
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