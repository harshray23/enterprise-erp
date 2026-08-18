package com.erp.backend.product.controller;

import com.erp.backend.product.dto.ProductCreateRequest;
import com.erp.backend.product.dto.ProductResponse;
import com.erp.backend.product.dto.ProductUpdateRequest;
import com.erp.backend.product.service.ProductService;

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
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(
            ProductService productService
    ) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection
    ) {

        Pageable pageable = PageRequest.of(
                normalizePage(page),
                normalizeSize(size),
                buildSort(sortBy, sortDirection)
        );

        return ResponseEntity.ok(
                productService.search(
                        search,
                        active,
                        pageable
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                productService.getById(id)
        );
    }

    @GetMapping("/low-stock")
    public ResponseEntity<Page<ProductResponse>> lowStock(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(
                normalizePage(page),
                normalizeSize(size),
                Sort.by(
                        Sort.Direction.ASC,
                        "currentStock"
                )
        );

        return ResponseEntity.ok(
                productService.getLowStock(pageable)
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody ProductCreateRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request
    ) {

        return ResponseEntity.ok(
                productService.update(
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

        productService.delete(id);

        return ResponseEntity.noContent().build();
    }

    private int normalizePage(int page) {

        return Math.max(page, 0);
    }

    private int normalizeSize(int size) {

        return Math.min(
                Math.max(size, 1),
                100
        );
    }

    private Sort buildSort(
            String sortBy,
            String sortDirection
    ) {

        String safeSortBy = switch (sortBy) {
            case "sku",
                 "name",
                 "category",
                 "currentStock",
                 "minimumStock",
                 "sellingPrice",
                 "purchasePrice",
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
                safeSortBy
        );
    }
}