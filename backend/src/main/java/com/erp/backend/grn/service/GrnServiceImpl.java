package com.erp.backend.grn.service;

import com.erp.backend.common.exception.ResourceNotFoundException;

import com.erp.backend.grn.Grn;
import com.erp.backend.grn.GrnItem;
import com.erp.backend.grn.GrnRepository;

import com.erp.backend.grn.dto.*;

import com.erp.backend.inventory.service.InventoryService;

import com.erp.backend.product.Product;
import com.erp.backend.product.ProductRepository;

import com.erp.backend.purchaseorder.PurchaseOrder;
import com.erp.backend.purchaseorder.PurchaseOrderItem;
import com.erp.backend.purchaseorder.PurchaseOrderItemRepository;
import com.erp.backend.purchaseorder.PurchaseOrderRepository;

import com.erp.backend.purchaseorder.dto.PurchaseOrderStatus;

import com.erp.backend.user.User;
import com.erp.backend.user.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Transactional
public class GrnServiceImpl
        implements GrnService {

    private final GrnRepository grnRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryService inventoryService;

    public GrnServiceImpl(
            GrnRepository grnRepository,
            PurchaseOrderRepository purchaseOrderRepository,
            PurchaseOrderItemRepository purchaseOrderItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            InventoryService inventoryService
    ) {
        this.grnRepository = grnRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository =
                purchaseOrderItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.inventoryService = inventoryService;
    }

    @Override
    public GrnResponse create(
            GrnCreateRequest request
    ) {

        PurchaseOrder order =
                purchaseOrderRepository
                        .findByIdForUpdate(
                                request.purchaseOrderId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Purchase order not found with id: "
                                                + request.purchaseOrderId()
                                )
                        );

        if (
                order.getStatus() != PurchaseOrderStatus.ORDERED
                        &&
                order.getStatus() !=
                        PurchaseOrderStatus.PARTIALLY_RECEIVED
        ) {

            throw new IllegalArgumentException(
                    "GRN can only be created for an ORDERED or " +
                            "PARTIALLY_RECEIVED purchase order."
            );
        }

        String username =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getName();

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Authenticated user not found."
                                )
                        );

        Grn grn = new Grn();

        grn.setGrnNumber(
                generateGrnNumber()
        );

        grn.setPurchaseOrder(order);

        grn.setReceiptDate(
                request.receiptDate() == null
                        ? LocalDate.now()
                        : request.receiptDate()
        );

        grn.setStatus(
                GrnStatus.POSTED
        );

        grn.setNotes(
                request.notes()
        );

        grn.setCreatedBy(user);

        for (
                GrnItemRequest itemRequest :
                request.items()
        ) {

            PurchaseOrderItem poItem =
                    purchaseOrderItemRepository
                            .findByIdForUpdate(
                                    itemRequest.purchaseOrderItemId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Purchase order item not found with id: "
                                                    + itemRequest.purchaseOrderItemId()
                                    )
                            );

            if (!poItem.getPurchaseOrder()
                    .getId()
                    .equals(order.getId())) {

                throw new IllegalArgumentException(
                        "Purchase order item does not belong " +
                                "to the specified purchase order."
                );
            }

            BigDecimal remaining =
                    poItem.getQuantity()
                            .subtract(
                                    poItem.getReceivedQuantity()
                            );

            if (
                    itemRequest.quantity()
                            .compareTo(remaining) > 0
            ) {

                throw new IllegalArgumentException(
                        "Received quantity for product '" +
                                poItem.getProduct().getSku() +
                                "' exceeds remaining quantity. " +
                                "Remaining: " +
                                remaining
                );
            }

            Product product =
                    productRepository
                            .findByIdForUpdate(
                                    poItem.getProduct().getId()
                            )
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "Product not found with id: "
                                                    + poItem.getProduct().getId()
                                    )
                            );

            BigDecimal newReceived =
                    poItem.getReceivedQuantity()
                            .add(
                                    itemRequest.quantity()
                            );

            poItem.setReceivedQuantity(
                    newReceived
            );

            BigDecimal unitCost =
                    poItem.getUnitPrice();

            GrnItem grnItem =
                    new GrnItem();

            grnItem.setPurchaseOrderItem(
                    poItem
            );

            grnItem.setProduct(
                    product
            );

            grnItem.setQuantity(
                    itemRequest.quantity()
            );

            grnItem.setUnitCost(
                    unitCost
            );

            grn.addItem(grnItem);

            inventoryService.recordReceipt(
                    product,
                    itemRequest.quantity(),
                    "GRN",
                    null,
                    grn.getGrnNumber(),
                    user,
                    "Stock received through GRN "
                            + grn.getGrnNumber()
            );
        }

        boolean fullyReceived =
                order.getItems()
                        .stream()
                        .allMatch(item ->
                                item.getReceivedQuantity()
                                        .compareTo(
                                                item.getQuantity()
                                        ) >= 0
                        );

        order.setStatus(
                fullyReceived
                        ? PurchaseOrderStatus.RECEIVED
                        : PurchaseOrderStatus.PARTIALLY_RECEIVED
        );

        return toResponse(
                grnRepository.save(grn)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public GrnResponse getById(Long id) {

        return toResponse(
                grnRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "GRN not found with id: " + id
                                )
                        )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GrnResponse> search(
            Long purchaseOrderId,
            Pageable pageable
    ) {

        if (purchaseOrderId != null) {

            return grnRepository
                    .findByPurchaseOrderId(
                            purchaseOrderId,
                            pageable
                    )
                    .map(this::toResponse);
        }

        return grnRepository
                .findAll(pageable)
                .map(this::toResponse);
    }

    private GrnResponse toResponse(
            Grn grn
    ) {

        var items =
                grn.getItems()
                        .stream()
                        .map(item ->
                                new GrnItemResponse(
                                        item.getId(),
                                        item
                                                .getPurchaseOrderItem()
                                                .getId(),
                                        item
                                                .getProduct()
                                                .getId(),
                                        item
                                                .getProduct()
                                                .getSku(),
                                        item
                                                .getProduct()
                                                .getName(),
                                        item.getQuantity(),
                                        item.getUnitCost()
                                )
                        )
                        .toList();

        return new GrnResponse(
                grn.getId(),
                grn.getGrnNumber(),
                grn.getPurchaseOrder().getId(),
                grn.getPurchaseOrder().getOrderNumber(),
                grn.getReceiptDate(),
                grn.getStatus(),
                grn.getNotes(),
                grn.getCreatedBy() == null
                        ? null
                        : grn.getCreatedBy().getId(),
                items,
                grn.getCreatedAt(),
                grn.getUpdatedAt()
        );
    }

    private String generateGrnNumber() {

        String date =
                LocalDate.now()
                        .format(
                                DateTimeFormatter.BASIC_ISO_DATE
                        );

        long sequence =
                grnRepository.count() + 1;

        return String.format(
                "GRN-%s-%05d",
                date,
                sequence
        );
    }
}