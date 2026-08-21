package com.erp.backend.customer.service;

import com.erp.backend.common.exception.ResourceNotFoundException;
import com.erp.backend.customer.Customer;
import com.erp.backend.customer.CustomerRepository;
import com.erp.backend.customer.dto.CustomerCreateRequest;
import com.erp.backend.customer.dto.CustomerResponse;
import com.erp.backend.customer.dto.CustomerUpdateRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class CustomerServiceImpl
        implements CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(
            CustomerRepository customerRepository
    ) {
        this.customerRepository = customerRepository;
    }

    @Override
    public CustomerResponse create(
            CustomerCreateRequest request
    ) {

        String code =
                normalize(request.customerCode());

        if (customerRepository.existsByCustomerCode(code)) {
            throw new IllegalArgumentException(
                    "A customer with code '" +
                            code +
                            "' already exists."
            );
        }

        Customer customer = new Customer();

        customer.setCustomerCode(code);
        customer.setName(normalize(request.name()));
        customer.setEmail(
                normalizeNullable(request.email())
        );
        customer.setPhone(
                normalizeNullable(request.phone())
        );
        customer.setBillingAddress(
                normalizeNullable(request.billingAddress())
        );
        customer.setShippingAddress(
                normalizeNullable(request.shippingAddress())
        );
        customer.setTaxNumber(
                normalizeNullable(request.taxNumber())
        );

        customer.setCreditLimit(
                request.creditLimit() == null
                        ? BigDecimal.ZERO
                        : request.creditLimit()
        );

        customer.setOutstandingBalance(
                BigDecimal.ZERO
        );

        customer.setActive(true);

        try {
            return toResponse(
                    customerRepository.save(customer)
            );
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalArgumentException(
                    "Unable to create customer."
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {

        Customer customer =
                customerRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Customer not found with id: " + id
                                )
                        );

        return toResponse(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CustomerResponse> search(
            String search,
            Boolean active,
            Pageable pageable
    ) {

        String normalizedSearch =
                search == null || search.isBlank()
                        ? null
                        : search.trim();

        return customerRepository
                .search(
                        normalizedSearch,
                        active,
                        pageable
                )
                .map(this::toResponse);
    }

    @Override
    public CustomerResponse update(
            Long id,
            CustomerUpdateRequest request
    ) {

        Customer customer =
                customerRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Customer not found with id: " + id
                                )
                        );

        String code =
                normalize(request.customerCode());

        customerRepository.findByCustomerCode(code)
                .ifPresent(existing -> {

                    if (!existing.getId().equals(id)) {

                        throw new IllegalArgumentException(
                                "A customer with code '" +
                                        code +
                                        "' already exists."
                        );
                    }
                });

        customer.setCustomerCode(code);
        customer.setName(normalize(request.name()));
        customer.setEmail(
                normalizeNullable(request.email())
        );
        customer.setPhone(
                normalizeNullable(request.phone())
        );
        customer.setBillingAddress(
                normalizeNullable(request.billingAddress())
        );
        customer.setShippingAddress(
                normalizeNullable(request.shippingAddress())
        );
        customer.setTaxNumber(
                normalizeNullable(request.taxNumber())
        );

        customer.setCreditLimit(
                request.creditLimit() == null
                        ? BigDecimal.ZERO
                        : request.creditLimit()
        );

        customer.setActive(
                request.active()
        );

        /*
         * outstandingBalance is never modified by
         * customer CRUD. It will be controlled by
         * invoices/payments later.
         */

        return toResponse(
                customerRepository.save(customer)
        );
    }

    @Override
    public void delete(Long id) {

        Customer customer =
                customerRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Customer not found with id: " + id
                                )
                        );

        customer.setActive(false);

        customerRepository.save(customer);
    }

    private CustomerResponse toResponse(
            Customer customer
    ) {

        return new CustomerResponse(
                customer.getId(),
                customer.getCustomerCode(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getBillingAddress(),
                customer.getShippingAddress(),
                customer.getTaxNumber(),
                customer.getCreditLimit(),
                customer.getOutstandingBalance(),
                customer.getActive(),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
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