package com.erp.backend.purchaseorder;

import com.erp.backend.product.Product;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_items")
public class PurchaseOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "purchase_order_id",
            nullable = false
    )
    private PurchaseOrder purchaseOrder;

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
            name = "received_quantity",
            nullable = false,
            precision = 15,
            scale = 3
    )
    private BigDecimal receivedQuantity =
            BigDecimal.ZERO;

    @Column(
            name = "unit_price",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal unitPrice;

    @Column(
            name = "tax_rate",
            nullable = false,
            precision = 5,
            scale = 2
    )
    private BigDecimal taxRate =
            BigDecimal.ZERO;

    @Column(
            name = "line_subtotal",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal lineSubtotal =
            BigDecimal.ZERO;

    @Column(
            name = "line_tax",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal lineTax =
            BigDecimal.ZERO;

    @Column(
            name = "line_total",
            nullable = false,
            precision = 15,
            scale = 2
    )
    private BigDecimal lineTotal =
            BigDecimal.ZERO;

    public PurchaseOrderItem() {
    }

    public Long getId() {
        return id;
    }

    public PurchaseOrder getPurchaseOrder() {
        return purchaseOrder;
    }

    public Product getProduct() {
        return product;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getReceivedQuantity() {
        return receivedQuantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public BigDecimal getLineSubtotal() {
        return lineSubtotal;
    }

    public BigDecimal getLineTax() {
        return lineTax;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setPurchaseOrder(
            PurchaseOrder purchaseOrder
    ) {
        this.purchaseOrder =
                purchaseOrder;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public void setReceivedQuantity(
            BigDecimal receivedQuantity
    ) {
        this.receivedQuantity =
                receivedQuantity;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public void setLineSubtotal(
            BigDecimal lineSubtotal
    ) {
        this.lineSubtotal = lineSubtotal;
    }

    public void setLineTax(BigDecimal lineTax) {
        this.lineTax = lineTax;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }
}