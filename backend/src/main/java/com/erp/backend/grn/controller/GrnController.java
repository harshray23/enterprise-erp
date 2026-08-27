package com.erp.backend.grn.controller;

import com.erp.backend.grn.dto.GrnCreateRequest;
import com.erp.backend.grn.dto.GrnResponse;
import com.erp.backend.grn.service.GrnService;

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
@RequestMapping("/api/grns")
public class GrnController {

    private final GrnService grnService;

    public GrnController(
            GrnService grnService
    ) {
        this.grnService = grnService;
    }

    @PostMapping
    @PreAuthorize(
            "hasAnyRole(" +
                    "'ADMIN'," +
                    "'PURCHASE_MANAGER'," +
                    "'INVENTORY_OFFICER'" +
                    ")"
    )
    public ResponseEntity<GrnResponse> create(
            @Valid
            @RequestBody
            GrnCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        grnService.create(request)
                );
    }

    @GetMapping
    public ResponseEntity<Page<GrnResponse>> search(
            @RequestParam(required = false)
            Long purchaseOrderId,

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
                                "createdAt"
                        )
                );

        return ResponseEntity.ok(
                grnService.search(
                        purchaseOrderId,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<GrnResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                grnService.getById(id)
        );
    }
}