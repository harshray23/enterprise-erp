package com.erp.backend.inventory.service;

import com.erp.backend.inventory.InventoryTransaction;
import com.erp.backend.product.Product;
import com.erp.backend.user.User;

import java.math.BigDecimal;

public interface InventoryService {

    InventoryTransaction recordReceipt(
            Product product,
            BigDecimal quantity,
            String referenceType,
            Long referenceId,
            String referenceNumber,
            User user,
            String notes
    );

    BigDecimal getCurrentStock(Product product);
}