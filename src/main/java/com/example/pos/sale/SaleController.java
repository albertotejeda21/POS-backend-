package com.example.pos.sale;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService service;

    public SaleController(SaleService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody SaleRequest r) { return service.create(r); }

    @GetMapping("/{id}")
    public SaleResponse get(@PathVariable UUID id) { return service.get(id); }

    @GetMapping
    public Page<SaleSummaryResponse> list(Pageable pageable) { return service.list(pageable); }


    @PostMapping("/{id}/cancel")
public SaleResponse cancel(@PathVariable UUID id, @Valid @RequestBody CancelRequest r) {
    return service.cancel(id, r);
}
}