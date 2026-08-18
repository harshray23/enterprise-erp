package com.erp.backend.product.service;

import com.erp.backend.product.Product;
import com.erp.backend.product.ProductRepository;
import com.erp.backend.product.dto.ProductCreateRequest;
import com.erp.backend.product.dto.ProductResponse;
import com.erp.backend.product.dto.ProductUpdateRequest;

import com.erp.backend.common.exception.ResourceNotFoundException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(
            ProductRepository productRepository
    ) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductResponse create(ProductCreateRequest request) {

        String sku = normalize(request.sku());

        if (productRepository.existsBySku(sku)) {
            throw new IllegalArgumentException(
                    "A product with SKU '" + sku + "' already exists."
            );
        }

        validateStockLimits(
                request.minimumStock(),
                request.maximumStock()
        );

        Product product = new Product();

        product.setSku(sku);
        product.setName(normalize(request.name()));
        product.setDescription(normalizeNullable(request.description()));
        product.setCategory(normalizeNullable(request.category()));
        product.setUnit(normalizeNullable(request.unit()));

        product.setPurchasePrice(request.purchasePrice());
        product.setSellingPrice(request.sellingPrice());
        product.setTaxRate(request.taxRate());

        product.setMinimumStock(request.minimumStock());
        product.setMaximumStock(request.maximumStock());

        /*
         * Stock is deliberately not accepted from the client.
         * Stock will be changed by inventory transactions/GRNs/sales,
         * not by the product CRUD endpoint.
         */
        product.setCurrentStock(java.math.BigDecimal.ZERO);
        product.setActive(true);

        try {
            Product saved = productRepository.save(product);
            return toResponse(saved);

        } catch (DataIntegrityViolationException exception) {
            throw new IllegalArgumentException(
                    "Unable to create product. SKU may already exist."
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + id
                        )
                );

        return toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> search(
            String search,
            Boolean active,
            Pageable pageable
    ) {

        String normalizedSearch =
                search == null || search.isBlank()
                        ? null
                        : search.trim();

        return productRepository
                .search(normalizedSearch, active, pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getLowStock(Pageable pageable) {

        return productRepository
                .findLowStockProducts(pageable)
                .map(this::toResponse);
    }

    @Override
    public ProductResponse update(
            Long id,
            ProductUpdateRequest request
    ) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + id
                        )
                );

        String sku = normalize(request.sku());

        if (!product.getSku().equalsIgnoreCase(sku)) {

            productRepository.findBySku(sku)
                    .ifPresent(existing -> {

                        if (!existing.getId().equals(id)) {
                            throw new IllegalArgumentException(
                                    "A product with SKU '" +
                                            sku +
                                            "' already exists."
                            );
                        }
                    });
        }

        validateStockLimits(
                request.minimumStock(),
                request.maximumStock()
        );

        product.setSku(sku);
        product.setName(normalize(request.name()));
        product.setDescription(
                normalizeNullable(request.description())
        );
        product.setCategory(
                normalizeNullable(request.category())
        );
        product.setUnit(
                normalizeNullable(request.unit())
        );

        product.setPurchasePrice(request.purchasePrice());
        product.setSellingPrice(request.sellingPrice());
        product.setTaxRate(request.taxRate());

        product.setMinimumStock(request.minimumStock());
        product.setMaximumStock(request.maximumStock());

        product.setActive(request.active());

        /*
         * currentStock is intentionally not modified.
         */

        return toResponse(
                productRepository.save(product)
        );
    }

    @Override
    public void delete(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + id
                        )
                );

        /*
         * Products with inventory history should not be physically
         * deleted. We use soft delete by disabling the product.
         */
        product.setActive(false);

        productRepository.save(product);
    }

    private ProductResponse toResponse(Product product) {

        boolean lowStock =
                product.getCurrentStock()
                        .compareTo(product.getMinimumStock()) <= 0;

        return new ProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getCategory(),
                product.getUnit(),
                product.getPurchasePrice(),
                product.getSellingPrice(),
                product.getTaxRate(),
                product.getCurrentStock(),
                product.getMinimumStock(),
                product.getMaximumStock(),
                product.getActive(),
                lowStock,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    private void validateStockLimits(
            java.math.BigDecimal minimumStock,
            java.math.BigDecimal maximumStock
    ) {

        if (maximumStock != null &&
                maximumStock.compareTo(minimumStock) < 0) {

            throw new IllegalArgumentException(
                    "Maximum stock cannot be lower than minimum stock."
            );
        }
    }

    private String normalize(String value) {
        return value.trim();
    }

    private String normalizeNullable(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty()
                ? null
                : trimmed;
    }
}