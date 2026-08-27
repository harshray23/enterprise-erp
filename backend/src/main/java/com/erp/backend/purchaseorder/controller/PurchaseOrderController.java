package com.erp.backend.purchaseorder.controller;

import com.erp.backend.purchaseorder.dto.*;
import com.erp.backend.purchaseorder.service.PurchaseOrderService;

import jakarta.validation.Valid;

import org.springframework.data.domain.*;

import org.springframework.http.*;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService service;

    public PurchaseOrderController(
            PurchaseOrderService service
    ) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'PURCHASE_MANAGER')"
    )
    public ResponseEntity<PurchaseOrderResponse> create(
            @Valid
            @RequestBody
            PurchaseOrderCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        service.create(request)
                );
    }

    @GetMapping
    public ResponseEntity<Page<PurchaseOrderResponse>> search(
            @RequestParam(required = false)
            Long supplierId,

            @RequestParam(required = false)
            PurchaseOrderStatus status,

            @RequestParam(required = false)
            LocalDate fromDate,

            @RequestParam(required = false)
            LocalDate toDate,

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
                                "orderDate"
                        )
                );

        return ResponseEntity.ok(
                service.search(
                        supplierId,
                        status,
                        fromDate,
                        toDate,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseOrderResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.getById(id)
        );
    }

    @PutMapping("/{id}/status")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'PURCHASE_MANAGER')"
    )
    public ResponseEntity<PurchaseOrderResponse>
    updateStatus(
            @PathVariable Long id,
            @RequestParam PurchaseOrderStatus status
    ) {

        return ResponseEntity.ok(
                service.updateStatus(
                        id,
                        status
                )
        );
    }
}