package com.erp.backend.salesorder.service;

import com.erp.backend.common.exception.ResourceNotFoundException;
import com.erp.backend.customer.Customer;
import com.erp.backend.customer.CustomerRepository;
import com.erp.backend.product.Product;
import com.erp.backend.product.ProductRepository;
import com.erp.backend.salesorder.SalesOrder;
import com.erp.backend.salesorder.SalesOrderItem;
import com.erp.backend.salesorder.SalesOrderRepository;
import com.erp.backend.salesorder.dto.*;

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
public class SalesOrderServiceImpl
        implements SalesOrderService {

    private final SalesOrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public SalesOrderServiceImpl(
            SalesOrderRepository orderRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Override
    public SalesOrderResponse create(
            SalesOrderCreateRequest request
    ) {

        Customer customer =
                customerRepository.findById(
                        request.customerId()
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Customer not found with id: "
                                        + request.customerId()
                        )
                );

        if (!customer.getActive()) {
            throw new IllegalArgumentException(
                    "Cannot create an order for an inactive customer."
            );
        }

        SalesOrder order = new SalesOrder();

        order.setOrderNumber(
                generateOrderNumber()
        );

        order.setCustomer(customer);

        order.setOrderDate(
                request.orderDate() == null
                        ? LocalDate.now()
                        : request.orderDate()
        );

        order.setStatus(
                SalesOrderStatus.DRAFT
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
                SalesOrderItemRequest itemRequest :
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

            SalesOrderItem item =
                    new SalesOrderItem();

            item.setProduct(product);
            item.setQuantity(
                    itemRequest.quantity()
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
    public SalesOrderResponse getById(Long id) {

        return toResponse(
                orderRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sales order not found with id: "
                                                + id
                                )
                        )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SalesOrderResponse> search(
            Long customerId,
            SalesOrderStatus status,
            LocalDate fromDate,
            LocalDate toDate,
            Pageable pageable
    ) {

        return orderRepository
                .search(
                        customerId,
                        status,
                        fromDate,
                        toDate,
                        pageable
                )
                .map(this::toResponse);
    }

    @Override
    public SalesOrderResponse updateStatus(
            Long id,
            SalesOrderStatus newStatus
    ) {

        SalesOrder order =
                orderRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sales order not found with id: "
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
            SalesOrderStatus current,
            SalesOrderStatus next
    ) {

        if (current == next) {
            return;
        }

        switch (current) {

            case DRAFT -> {
                if (next != SalesOrderStatus.CONFIRMED &&
                        next != SalesOrderStatus.CANCELLED) {

                    throw new IllegalArgumentException(
                            "Invalid transition from DRAFT to "
                                    + next
                    );
                }
            }

            case CONFIRMED -> {
                if (next != SalesOrderStatus.COMPLETED &&
                        next != SalesOrderStatus.CANCELLED) {

                    throw new IllegalArgumentException(
                            "Invalid transition from CONFIRMED to "
                                    + next
                    );
                }
            }

            case CANCELLED, COMPLETED ->

                    throw new IllegalArgumentException(
                            "Cannot change status after "
                                    + current
                    );
        }
    }

    private SalesOrderResponse toResponse(
            SalesOrder order
    ) {

        var items =
                order.getItems()
                        .stream()
                        .map(item ->
                                new SalesOrderItemResponse(
                                        item.getId(),
                                        item.getProduct().getId(),
                                        item.getProduct().getSku(),
                                        item.getProduct().getName(),
                                        item.getQuantity(),
                                        item.getUnitPrice(),
                                        item.getTaxRate(),
                                        item.getLineSubtotal(),
                                        item.getLineTax(),
                                        item.getLineTotal()
                                )
                        )
                        .toList();

        return new SalesOrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomer().getId(),
                order.getCustomer().getCustomerCode(),
                order.getCustomer().getName(),
                order.getOrderDate(),
                order.getStatus(),
                order.getSubtotal(),
                order.getTaxAmount(),
                order.getTotalAmount(),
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
                "SO-%s-%05d",
                date,
                sequence
        );
    }
}