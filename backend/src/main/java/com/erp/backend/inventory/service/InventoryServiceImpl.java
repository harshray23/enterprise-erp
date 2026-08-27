package com.erp.backend.inventory.service;

import com.erp.backend.inventory.InventoryTransaction;
import com.erp.backend.inventory.InventoryTransactionRepository;
import com.erp.backend.inventory.dto.InventoryTransactionType;
import com.erp.backend.product.Product;
import com.erp.backend.user.User;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class InventoryServiceImpl
        implements InventoryService {

    private final InventoryTransactionRepository repository;

    public InventoryServiceImpl(
            InventoryTransactionRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public InventoryTransaction recordReceipt(
            Product product,
            BigDecimal quantity,
            String referenceType,
            Long referenceId,
            String referenceNumber,
            User user,
            String notes
    ) {

        BigDecimal before =
                product.getCurrentStock();

        BigDecimal after =
                before.add(quantity);

        product.setCurrentStock(after);

        InventoryTransaction transaction =
                new InventoryTransaction();

        transaction.setProduct(product);

        transaction.setTransactionType(
                InventoryTransactionType.RECEIPT
        );

        transaction.setQuantity(quantity);

        transaction.setQuantityBefore(before);

        transaction.setQuantityAfter(after);

        transaction.setReferenceType(
                referenceType
        );

        transaction.setReferenceId(
                referenceId
        );

        transaction.setReferenceNumber(
                referenceNumber
        );

        transaction.setCreatedBy(user);

        transaction.setNotes(notes);

        return repository.save(transaction);
    }

    @Override
    public BigDecimal getCurrentStock(
            Product product
    ) {
        return product.getCurrentStock();
    }
}