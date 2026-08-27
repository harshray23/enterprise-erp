package com.erp.backend.invoice.controller;

import com.erp.backend.invoice.dto.InvoiceResponse;
import com.erp.backend.invoice.dto.InvoiceStatus;
import com.erp.backend.invoice.service.InvoiceService;

import org.springframework.http.HttpHeaders; 
import com.erp.backend.invoice.service.InvoicePdfService;
import org.springframework.http.MediaType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final InvoicePdfService invoicePdfService;

    public InvoiceController(
        InvoiceService invoiceService,
        InvoicePdfService invoicePdfService
) {
    this.invoiceService = invoiceService;
    this.invoicePdfService = invoicePdfService;
}

    @PostMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'SALES_EXECUTIVE', 'ACCOUNTANT')"
    )
    public ResponseEntity<InvoiceResponse> generate(
            @RequestParam Long salesOrderId
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        invoiceService
                                .generateFromSalesOrder(
                                        salesOrderId
                                )
                );
    }

    @GetMapping
    public ResponseEntity<Page<InvoiceResponse>> search(
            @RequestParam(required = false)
            InvoiceStatus status,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size
    ) {

        Pageable pageable =
                PageRequest.of(
                        Math.max(page, 0),
                        Math.min(Math.max(size, 1), 100),
                        Sort.by(
                                Sort.Direction.DESC,
                                "invoiceDate"
                        )
                );

        return ResponseEntity.ok(
                invoiceService.search(
                        status,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                invoiceService.getById(id)
        );
    }
    @GetMapping("/{id}/pdf")
@PreAuthorize(
        "hasAnyRole('ADMIN', 'SALES_EXECUTIVE', 'ACCOUNTANT')"
)
public ResponseEntity<byte[]> pdf(
        @PathVariable Long id
) {

    byte[] pdf =
            invoicePdfService.generatePdf(id);

    return ResponseEntity.ok()
            .header(
                    HttpHeaders.CONTENT_DISPOSITION,
                    "inline; filename=invoice-" + id + ".pdf"
            )
            .contentType(
                    MediaType.APPLICATION_PDF
            )
            .body(pdf);
}
}