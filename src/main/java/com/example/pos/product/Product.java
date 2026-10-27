package com.example.pos.product;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "product")
public class Product {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String barcode;

    @Column(nullable = false)
    private String name;

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Enumerated(EnumType.STRING)
    @Column(name = "tax_type", nullable = false)
    private TaxType taxType;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Product() {} // requerido por JPA

    public Product(String barcode, String name, long priceCents, TaxType taxType) {
        this.id = UUID.randomUUID();
        this.barcode = barcode;
        this.name = name;
        this.priceCents = priceCents;
        this.taxType = taxType;
    }

    public void update(String barcode, String name, long priceCents, TaxType taxType) {
        this.barcode = barcode;
        this.name = name;
        this.priceCents = priceCents;
        this.taxType = taxType;
    }

    public void deactivate() { this.active = false; }

    public UUID getId() { return id; }
    public String getBarcode() { return barcode; }
    public String getName() { return name; }
    public long getPriceCents() { return priceCents; }
    public TaxType getTaxType() { return taxType; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }

}
