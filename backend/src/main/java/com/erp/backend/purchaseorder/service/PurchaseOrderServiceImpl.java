package com.erp.backend.purchaseorder.service;

import com.erp.backend.common.exception.ResourceNotFoundException;
import com.erp.backend.product.Product;
import com.erp.backend.product.ProductRepository;
import com.erp.backend.purchaseorder.PurchaseOrder;
import com.erp.backend.purchaseorder.PurchaseOrderItem;
import com.erp.backend.purchaseorder.PurchaseOrderRepository;
import com.erp.backend.purchaseorder.dto.*;
import com.erp.backend.supplier.Supplier;
import com.erp.backend.supplier.SupplierRepository;
import com.erp.backend.user.User;
import com.erp.backend.user.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Transactional
public class PurchaseOrderServiceImpl
        implements PurchaseOrderService {

    private final PurchaseOrderRepository orderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public PurchaseOrderServiceImpl(
            PurchaseOrderRepository orderRepository,
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public PurchaseOrderResponse create(
            PurchaseOrderCreateRequest request
    ) {

        Supplier supplier =
                supplierRepository.findById(
                        request.supplierId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Supplier not found with id: "
                                        + request.supplierId()
                        )
                );

        if (!supplier.getActive()) {
            throw new IllegalArgumentException(
                    "Cannot create an order for an inactive supplier."
            );
        }

        PurchaseOrder order =
                new PurchaseOrder();

        order.setOrderNumber(
                generateOrderNumber()
        );

        order.setSupplier(supplier);

        order.setOrderDate(
                request.orderDate() == null
                        ? LocalDate.now()
                        : request.orderDate()
        );

        order.setExpectedDate(
                request.expectedDate()
        );

        order.setStatus(
                PurchaseOrderStatus.DRAFT
        );

        order.setNotes(
                request.notes()
        );

        String username =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Authenticated user not found."
                                )
                        );

        order.setCreatedBy(user);

        BigDecimal subtotal =
                BigDecimal.ZERO;

        BigDecimal taxAmount =
                BigDecimal.ZERO;

        for (
                PurchaseOrderItemRequest itemRequest :
                request.items()
        ) {

            Product product =
                    productRepository.findById(
                            itemRequest.productId()
                    ).orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found with id: "
                                            + itemRequest.productId()
                            )
                    );

            if (!product.getActive()) {
                throw new IllegalArgumentException(
                        "Product '" +
                                product.getSku() +
                                "' is inactive."
                );
            }

            BigDecimal taxRate =
                    itemRequest.taxRate() == null
                            ? product.getTaxRate()
                            : itemRequest.taxRate();

            BigDecimal lineSubtotal =
                    itemRequest.quantity()
                            .multiply(
                                    itemRequest.unitPrice()
                            )
                            .setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            );

            BigDecimal lineTax =
                    lineSubtotal
                            .multiply(taxRate)
                            .divide(
                                    BigDecimal.valueOf(100),
                                    2,
                                    RoundingMode.HALF_UP
                            );

            BigDecimal lineTotal =
                    lineSubtotal.add(lineTax);

            PurchaseOrderItem item =
                    new PurchaseOrderItem();

            item.setProduct(product);
            item.setQuantity(
                    itemRequest.quantity()
            );
            item.setReceivedQuantity(
                    BigDecimal.ZERO
            );
            item.setUnitPrice(
                    itemRequest.unitPrice()
            );
            item.setTaxRate(taxRate);
            item.setLineSubtotal(
                    lineSubtotal
            );
            item.setLineTax(
                    lineTax
            );
            item.setLineTotal(
                    lineTotal
            );

            order.addItem(item);

            subtotal =
                    subtotal.add(lineSubtotal);

            taxAmount =
                    taxAmount.add(lineTax);
        }

        order.setSubtotal(subtotal);
        order.setTaxAmount(taxAmount);
        order.setTotalAmount(
                subtotal.add(taxAmount)
        );

        return toResponse(
                orderRepository.save(order)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PurchaseOrderResponse getById(Long id) {

        return toResponse(
                orderRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Purchase order not found with id: "
                                                + id
                                )
                        )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PurchaseOrderResponse> search(
            Long supplierId,
            PurchaseOrderStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable
    ) {

        return orderRepository
                .search(
                        supplierId,
                        status,
                        fromDate,
                        toDate,
                        pageable
                )
                .map(this::toResponse);
    }

    @Override
    public PurchaseOrderResponse updateStatus(
            Long id,
            PurchaseOrderStatus newStatus
    ) {

        PurchaseOrder order =
                orderRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Purchase order not found with id: "
                                                + id
                                )
                        );

        validateStatusTransition(
                order.getStatus(),
                newStatus
        );

        order.setStatus(newStatus);

        return toResponse(
                orderRepository.save(order)
        );
    }

    private void validateStatusTransition(
            PurchaseOrderStatus current,
            PurchaseOrderStatus next
    ) {

        if (current == next) {
            return;
        }

        switch (current) {

            case DRAFT -> {

                if (next != PurchaseOrderStatus.ORDERED &&
                        next != PurchaseOrderStatus.CANCELLED) {

                    throw new IllegalArgumentException(
                            "Invalid transition from DRAFT to "
                                    + next
                    );
                }
            }

            case ORDERED -> {

                if (next != PurchaseOrderStatus.PARTIALLY_RECEIVED &&
                        next != PurchaseOrderStatus.RECEIVED &&
                        next != PurchaseOrderStatus.CANCELLED) {

                    throw new IllegalArgumentException(
                            "Invalid transition from ORDERED to "
                                    + next
                    );
                }
            }

            case PARTIALLY_RECEIVED -> {

                if (next != PurchaseOrderStatus.RECEIVED) {

                    throw new IllegalArgumentException(
                            "Invalid transition from PARTIALLY_RECEIVED to "
                                    + next
                    );
                }
            }

            case RECEIVED, CANCELLED ->

                    throw new IllegalArgumentException(
                            "Cannot change status after "
                                    + current
                    );
        }
    }

    private PurchaseOrderResponse toResponse(
            PurchaseOrder order
    ) {

        var items =
                order.getItems()
                        .stream()
                        .map(item ->
                                new PurchaseOrderItemResponse(
                                        item.getId(),
                                        item.getProduct().getId(),
                                        item.getProduct().getSku(),
                                        item.getProduct().getName(),
                                        item.getQuantity(),
                                        item.getReceivedQuantity(),
                                        item.getUnitPrice(),
                                        item.getTaxRate(),
                                        item.getLineSubtotal(),
                                        item.getLineTax(),
                                        item.getLineTotal()
                                )
                        )
                        .toList();

        return new PurchaseOrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getSupplier().getId(),
                order.getSupplier().getSupplierCode(),
                order.getSupplier().getName(),
                order.getOrderDate(),
                order.getStatus(),
                order.getSubtotal(),
                order.getTaxAmount(),
                order.getTotalAmount(),
                order.getExpectedDate(),
                order.getNotes(),
                order.getCreatedBy() == null
                        ? null
                        : order.getCreatedBy().getId(),
                items,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private String generateOrderNumber() {

        String date =
                LocalDate.now()
                        .format(
                                DateTimeFormatter.BASIC_ISO_DATE
                        );

        long sequence =
                orderRepository.count() + 1;

        return String.format(
                "PO-%s-%05d",
                date,
                sequence
        );
    }
}    