package com.erp.backend.product.service;

import com.erp.backend.product.dto.ProductCreateRequest;
import com.erp.backend.product.dto.ProductResponse;
import com.erp.backend.product.dto.ProductUpdateRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductService {

    ProductResponse create(ProductCreateRequest request);

    ProductResponse getById(Long id);

    Page<ProductResponse> search(
            String search,
            Boolean active,
            Pageable pageable
    );

    Page<ProductResponse> getLowStock(Pageable pageable);

    ProductResponse update(
            Long id,
            ProductUpdateRequest request
    );

    void delete(Long id);
}