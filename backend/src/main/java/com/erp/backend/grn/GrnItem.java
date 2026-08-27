package com.erp.backend.grn;

import com.erp.backend.product.Product;
import com.erp.backend.purchaseorder.PurchaseOrderItem;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "grn_items")
public class GrnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "grn_id",
            nullable = false
    )
    private Grn grn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "purchase_order_item_id",
            nullable = false
    )
    private PurchaseOrderItem purchaseOrderItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "product_id",
            nullable = false
    )
    private Product product;

    @Column(
            nullable = false,
            precision = 15,
            scale = 3
    )
    private BigDecimal quantity;

    @Column(
            name = "unit_cost",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal unitCost =
            BigDecimal.ZERO;

    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public GrnItem() {
    }

    public Long getId() {
        return id;
    }

    public Grn getGrn() {
        return grn;
    }

    public PurchaseOrderItem getPurchaseOrderItem() {
        return purchaseOrderItem;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setGrn(Grn grn) {
        this.grn = grn;
    }

    public void setPurchaseOrderItem(
            PurchaseOrderItem purchaseOrderItem
    ) {
        this.purchaseOrderItem =
                purchaseOrderItem;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }
}