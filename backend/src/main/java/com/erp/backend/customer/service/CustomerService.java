package com.erp.backend.customer.service;

import com.erp.backend.customer.dto.CustomerCreateRequest;
import com.erp.backend.customer.dto.CustomerResponse;
import com.erp.backend.customer.dto.CustomerUpdateRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    CustomerResponse create(CustomerCreateRequest request);

    CustomerResponse getById(Long id);

    Page<CustomerResponse> search(
            String search,
            Boolean active,
            Pageable pageable
    );

    CustomerResponse update(
            Long id,
            CustomerUpdateRequest request
    );

    void delete(Long id);
}