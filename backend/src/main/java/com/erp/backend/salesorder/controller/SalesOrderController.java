package com.erp.backend.salesorder.controller;

import com.erp.backend.salesorder.dto.*;
import com.erp.backend.salesorder.service.SalesOrderService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/sales-orders")
public class SalesOrderController {

    private final SalesOrderService service;

    public SalesOrderController(
            SalesOrderService service
    ) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'SALES_EXECUTIVE')"
    )
    public ResponseEntity<SalesOrderResponse> create(
            @Valid
            @RequestBody
            SalesOrderCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        service.create(request)
                );
    }

    @GetMapping
    public ResponseEntity<Page<SalesOrderResponse>> search(
            @RequestParam(required = false)
            Long customerId,

            @RequestParam(required = false)
            SalesOrderStatus status,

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
                        customerId,
                        status,
                        fromDate,
                        toDate,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SalesOrderResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.getById(id)
        );
    }

    @PutMapping("/{id}/status")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'SALES_EXECUTIVE')"
    )
    public ResponseEntity<SalesOrderResponse>
    updateStatus(
            @PathVariable Long id,
            @RequestParam SalesOrderStatus status
    ) {

        return ResponseEntity.ok(
                service.updateStatus(
                        id,
                        status
                )
        );
    }
}