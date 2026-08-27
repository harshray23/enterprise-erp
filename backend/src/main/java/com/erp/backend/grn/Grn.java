package com.erp.backend.grn;

import com.erp.backend.grn.dto.GrnStatus;
import com.erp.backend.purchaseorder.PurchaseOrder;
import com.erp.backend.user.User;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "grns",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_grns_number",
                        columnNames = "grn_number"
                )
        }
)
public class Grn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "grn_number",
            nullable = false,
            length = 50
    )
    private String grnNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "purchase_order_id",
            nullable = false
    )
    private PurchaseOrder purchaseOrder;

    @Column(
            name = "receipt_date",
            nullable = false
    )
    private LocalDate receiptDate;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private GrnStatus status =
            GrnStatus.POSTED;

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

    @Column(
            name = "updated_at",
            nullable = false
    )
    private LocalDateTime updatedAt;

    @OneToMany(
            mappedBy = "grn",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<GrnItem> items =
            new ArrayList<>();

    @PrePersist
    protected void onCreate() {

        LocalDateTime now =
                LocalDateTime.now();

        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Grn() {
    }

    public Long getId() {
        return id;
    }

    public String getGrnNumber() {
        return grnNumber;
    }

    public PurchaseOrder getPurchaseOrder() {
        return purchaseOrder;
    }

    public LocalDate getReceiptDate() {
        return receiptDate;
    }

    public GrnStatus getStatus() {
        return status;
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

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<GrnItem> getItems() {
        return items;
    }

    public void setGrnNumber(String grnNumber) {
        this.grnNumber = grnNumber;
    }

    public void setPurchaseOrder(
            PurchaseOrder purchaseOrder
    ) {
        this.purchaseOrder = purchaseOrder;
    }

    public void setReceiptDate(
            LocalDate receiptDate
    ) {
        this.receiptDate = receiptDate;
    }

    public void setStatus(GrnStatus status) {
        this.status = status;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public void addItem(GrnItem item) {

        items.add(item);
        item.setGrn(this);
    }
}