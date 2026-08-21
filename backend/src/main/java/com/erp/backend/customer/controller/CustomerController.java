package com.erp.backend.customer.controller;

import com.erp.backend.customer.dto.CustomerCreateRequest;
import com.erp.backend.customer.dto.CustomerResponse;
import com.erp.backend.customer.dto.CustomerUpdateRequest;
import com.erp.backend.customer.service.CustomerService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(
            CustomerService customerService
    ) {
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<Page<CustomerResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                buildSort(sortBy, sortDirection)
        );

        return ResponseEntity.ok(
                customerService.search(
                        search,
                        active,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                customerService.getById(id)
        );
    }

    @PostMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'SALES_EXECUTIVE')"
    )
    public ResponseEntity<CustomerResponse> create(
            @Valid
            @RequestBody
            CustomerCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        customerService.create(request)
                );
    }

    @PutMapping("/{id}")
    @PreAuthorize(
            "hasAnyRole('ADMIN', 'SALES_EXECUTIVE')"
    )
    public ResponseEntity<CustomerResponse> update(
            @PathVariable Long id,
            @Valid
            @RequestBody
            CustomerUpdateRequest request
    ) {

        return ResponseEntity.ok(
                customerService.update(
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

        customerService.delete(id);

        return ResponseEntity.noContent()
                .build();
    }

    private Sort buildSort(
            String sortBy,
            String sortDirection
    ) {

        String safeSort = switch (sortBy) {

            case "customerCode",
                 "name",
                 "email",
                 "phone",
                 "creditLimit",
                 "outstandingBalance",
                 "createdAt",
                 "updatedAt" ->
                    sortBy;

            default ->
                    "name";
        };

        Sort.Direction direction =
                "desc".equalsIgnoreCase(sortDirection)
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        return Sort.by(
                direction,
                safeSort
        );
    }
}