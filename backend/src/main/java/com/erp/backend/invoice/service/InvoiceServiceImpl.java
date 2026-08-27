package com.erp.backend.invoice.service;

import com.erp.backend.common.exception.ResourceNotFoundException;

import com.erp.backend.invoice.Invoice;
import com.erp.backend.invoice.InvoiceItem;
import com.erp.backend.invoice.InvoiceRepository;

import com.erp.backend.invoice.dto.*;

import com.erp.backend.salesorder.SalesOrder;
import com.erp.backend.salesorder.SalesOrderItem;
import com.erp.backend.salesorder.SalesOrderRepository;
import com.erp.backend.salesorder.dto.SalesOrderStatus;

import com.erp.backend.user.User;
import com.erp.backend.user.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@Transactional
public class InvoiceServiceImpl
        implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final SalesOrderRepository salesOrderRepository;
    private final UserRepository userRepository;

    public InvoiceServiceImpl(
            InvoiceRepository invoiceRepository,
            SalesOrderRepository salesOrderRepository,
            UserRepository userRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.salesOrderRepository = salesOrderRepository;
        this.userRepository = userRepository;
    }

    @Override
    public InvoiceResponse generateFromSalesOrder(
            Long salesOrderId
    ) {

        SalesOrder order =
                salesOrderRepository.findById(salesOrderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Sales order not found with id: "
                                                + salesOrderId
                                )
                        );

        if (order.getStatus() != SalesOrderStatus.CONFIRMED &&
                order.getStatus() != SalesOrderStatus.COMPLETED) {

            throw new IllegalArgumentException(
                    "Invoice can only be generated for a CONFIRMED " +
                            "or COMPLETED sales order."
            );
        }

        if (invoiceRepository
                .findBySalesOrderId(salesOrderId)
                .isPresent()) {

            throw new IllegalArgumentException(
                    "An invoice already exists for sales order "
                            + order.getOrderNumber()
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

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(
                generateInvoiceNumber()
        );

        invoice.setSalesOrder(order);

        invoice.setCustomer(
                order.getCustomer()
        );

        invoice.setInvoiceDate(
                LocalDate.now()
        );

        invoice.setStatus(
                InvoiceStatus.ISSUED
        );

        invoice.setSubtotal(
                order.getSubtotal()
        );

        invoice.setTaxAmount(
                order.getTaxAmount()
        );

        invoice.setTotalAmount(
                order.getTotalAmount()
        );

        invoice.setNotes(
                order.getNotes()
        );

        invoice.setCreatedBy(user);

        for (
                SalesOrderItem orderItem :
                order.getItems()
        ) {

            InvoiceItem invoiceItem =
                    new InvoiceItem();

            invoiceItem.setProduct(
                    orderItem.getProduct()
            );

            invoiceItem.setQuantity(
                    orderItem.getQuantity()
            );

            invoiceItem.setUnitPrice(
                    orderItem.getUnitPrice()
            );

            invoiceItem.setTaxRate(
                    orderItem.getTaxRate()
            );

            invoiceItem.setLineSubtotal(
                    orderItem.getLineSubtotal()
            );

            invoiceItem.setLineTax(
                    orderItem.getLineTax()
            );

            invoiceItem.setLineTotal(
                    orderItem.getLineTotal()
            );

            invoice.addItem(invoiceItem);
        }

        return toResponse(
                invoiceRepository.save(invoice)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponse getById(Long id) {

        return toResponse(
                invoiceRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Invoice not found with id: "
                                                + id
                                )
                        )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InvoiceResponse> search(
            InvoiceStatus status,
            Pageable pageable
    ) {

        if (status != null) {

            return invoiceRepository
                    .findByStatus(
                            status,
                            pageable
                    )
                    .map(this::toResponse);
        }

        return invoiceRepository
                .findAll(pageable)
                .map(this::toResponse);
    }

    private InvoiceResponse toResponse(
            Invoice invoice
    ) {

        var items =
                invoice.getItems()
                        .stream()
                        .map(item ->
                                new InvoiceItemResponse(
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

        return new InvoiceResponse(
                invoice.getId(),
                invoice.getInvoiceNumber(),
                invoice.getSalesOrder().getId(),
                invoice.getSalesOrder().getOrderNumber(),
                invoice.getCustomer().getId(),
                invoice.getCustomer().getCustomerCode(),
                invoice.getCustomer().getName(),
                invoice.getInvoiceDate(),
                invoice.getStatus(),
                invoice.getSubtotal(),
                invoice.getTaxAmount(),
                invoice.getTotalAmount(),
                invoice.getNotes(),
                items,
                invoice.getCreatedBy() == null
                        ? null
                        : invoice.getCreatedBy().getId(),
                invoice.getCreatedAt(),
                invoice.getUpdatedAt()
        );
    }

    private String generateInvoiceNumber() {

        String date =
                LocalDate.now()
                        .format(
                                DateTimeFormatter.BASIC_ISO_DATE
                        );

        long sequence =
                invoiceRepository.count() + 1;

        return String.format(
                "INV-%s-%05d",
                date,
                sequence
        );
    }
}