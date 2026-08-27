package com.erp.backend.inventory;

import com.erp.backend.inventory.dto.InventoryTransactionType;
import com.erp.backend.product.Product;
import com.erp.backend.user.User;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "inventory_transactions"
)
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "product_id",
            nullable = false
    )
    private Product product;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "transaction_type",
            nullable = false,
            length = 30
    )
    private InventoryTransactionType transactionType;

    @Column(
            nullable = false,
            precision = 15,
            scale = 3
    )
    private BigDecimal quantity;

    @Column(
            name = "quantity_before",
            nullable = false,
            precision = 15,
            scale = 3
    )
    private BigDecimal quantityBefore;

    @Column(
            name = "quantity_after",
            nullable = false,
            precision = 15,
            scale = 3
    )
    private BigDecimal quantityAfter;

    @Column(
            name = "reference_type",
            length = 50
    )
    private String referenceType;

    @Column(
            name = "reference_id"
    )
    private Long referenceId;

    @Column(
            name = "reference_number",
            length = 100
    )
    private String referenceNumber;

    @Column(length = 1000)
    private String notes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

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

    public InventoryTransaction() {
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public InventoryTransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getQuantityBefore() {
        return quantityBefore;
    }

    public BigDecimal getQuantityAfter() {
        return quantityAfter;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getNotes() {
        return notes;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setTransactionType(
            InventoryTransactionType transactionType
    ) {
        this.transactionType = transactionType;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public void setQuantityBefore(
            BigDecimal quantityBefore
    ) {
        this.quantityBefore = quantityBefore;
    }

    public void setQuantityAfter(
            BigDecimal quantityAfter
    ) {
        this.quantityAfter = quantityAfter;
    }

    public void setReferenceType(
            String referenceType
    ) {
        this.referenceType = referenceType;
    }

    public void setReferenceId(Long referenceId) {
        this.referenceId = referenceId;
    }

    public void setReferenceNumber(
            String referenceNumber
    ) {
        this.referenceNumber = referenceNumber;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
}