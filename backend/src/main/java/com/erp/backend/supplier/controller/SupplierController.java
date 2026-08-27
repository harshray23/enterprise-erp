package com.erp.backend.supplier.controller;

import com.erp.backend.supplier.dto.*;
import com.erp.backend.supplier.service.SupplierService;

import jakarta.validation.Valid;

import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService service;

    public SupplierController(
            SupplierService service
    ) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<Page<SupplierResponse>> search(
            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            Boolean active,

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
                                Sort.Direction.ASC,
                                "name"
                        )
                );

        return ResponseEntity.ok(
                service.search(
                        search,
                        active,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.getById(id)
        );
    }

    @PostMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'PURCHASE_MANAGER')"
    )
    public ResponseEntity<SupplierResponse> create(
            @Valid
            @RequestBody
            SupplierCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'PURCHASE_MANAGER')"
    )
    public ResponseEntity<SupplierResponse> update(
            @PathVariable Long id,
            @Valid
            @RequestBody
            SupplierUpdateRequest request
    ) {

        return ResponseEntity.ok(
                service.update(
                        id,
                        request
                )
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        service.delete(id);

        return ResponseEntity.noContent()
                .build();
    }
}