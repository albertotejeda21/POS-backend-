package com.example.pos.sale;

import com.example.pos.product.TaxType;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "sale_item")
public class SaleItem {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @Column(name = "unit_price_cents", nullable = false)
    private long unitPriceCents;

    @Enumerated(EnumType.STRING)
    @Column(name = "tax_type", nullable = false)
    private TaxType taxType;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "line_subtotal_cents", nullable = false)
    private long lineSubtotalCents;

    @Column(name = "line_tax_cents", nullable = false)
    private long lineTaxCents;

    @Column(name = "line_total_cents", nullable = false)
    private long lineTotalCents;

    protected SaleItem() {}

    public SaleItem(UUID productId, String productName, long unitPriceCents,
        
                    TaxType taxType, int quantity, LineTotals t) {
                        
        this.id = UUID.randomUUID();
        this.productId = productId;
        this.productName = productName;
        this.unitPriceCents = unitPriceCents;
        this.taxType = taxType;
        this.quantity = quantity;
        this.lineSubtotalCents = t.subtotalCents();
        this.lineTaxCents = t.taxCents();
        this.lineTotalCents = t.totalCents();
    }

    void setSale(Sale sale) { this.sale = sale; }

    public UUID getId() { return id; }
    public UUID getProductId() { return productId; }
    public String getProductName() { return productName; }
    public long getUnitPriceCents() { return unitPriceCents; }
    public TaxType getTaxType() { return taxType; }
    public int getQuantity() { return quantity; }
    public long getLineSubtotalCents() { return lineSubtotalCents; }
    public long getLineTaxCents() { return lineTaxCents; }
    public long getLineTotalCents() { return lineTotalCents; }
}