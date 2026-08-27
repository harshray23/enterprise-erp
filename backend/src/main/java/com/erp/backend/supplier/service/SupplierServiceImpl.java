package com.erp.backend.supplier.service;

import com.erp.backend.common.exception.ResourceNotFoundException;
import com.erp.backend.supplier.Supplier;
import com.erp.backend.supplier.SupplierRepository;
import com.erp.backend.supplier.dto.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
public class SupplierServiceImpl
        implements SupplierService {

    private final SupplierRepository repository;

    public SupplierServiceImpl(
            SupplierRepository repository
    ) {
        this.repository = repository;
    }

    @Override
    public SupplierResponse create(
            SupplierCreateRequest request
    ) {

        String code =
                normalize(request.supplierCode());

        if (repository.existsBySupplierCode(code)) {
            throw new IllegalArgumentException(
                    "A supplier with code '" +
                            code +
                            "' already exists."
            );
        }

        Supplier supplier = new Supplier();

        supplier.setSupplierCode(code);
        supplier.setName(
                normalize(request.name())
        );
        supplier.setEmail(
                normalizeNullable(request.email())
        );
        supplier.setPhone(
                normalizeNullable(request.phone())
        );
        supplier.setAddress(
                normalizeNullable(request.address())
        );
        supplier.setTaxNumber(
                normalizeNullable(request.taxNumber())
        );
        supplier.setPaymentTermsDays(
                request.paymentTermsDays() == null
                        ? 0
                        : request.paymentTermsDays()
        );
        supplier.setOutstandingBalance(
                BigDecimal.ZERO
        );
        supplier.setActive(true);

        try {
            return toResponse(
                    repository.save(supplier)
            );
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException(
                    "Unable to create supplier."
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierResponse getById(Long id) {

        return toResponse(
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Supplier not found with id: " + id
                                )
                        )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SupplierResponse> search(
            String search,
            Boolean active,
            Pageable pageable
    ) {

        String normalized =
                search == null || search.isBlank()
                        ? null
                        : search.trim();

        return repository
                .search(
                        normalized,
                        active,
                        pageable
                )
                .map(this::toResponse);
    }

    @Override
    public SupplierResponse update(
            Long id,
            SupplierUpdateRequest request
    ) {

        Supplier supplier =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Supplier not found with id: " + id
                                )
                        );

        String code =
                normalize(request.supplierCode());

        repository.findBySupplierCode(code)
                .ifPresent(existing -> {

                    if (!existing.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "A supplier with code '" +
                                        code +
                                        "' already exists."
                        );
                    }
                });

        supplier.setSupplierCode(code);
        supplier.setName(
                normalize(request.name())
        );
        supplier.setEmail(
                normalizeNullable(request.email())
        );
        supplier.setPhone(
                normalizeNullable(request.phone())
        );
        supplier.setAddress(
                normalizeNullable(request.address())
        );
        supplier.setTaxNumber(
                normalizeNullable(request.taxNumber())
        );
        supplier.setPaymentTermsDays(
                request.paymentTermsDays() == null
                        ? 0
                        : request.paymentTermsDays()
        );
        supplier.setActive(
                request.active()
        );

        return toResponse(
                repository.save(supplier)
        );
    }

    @Override
    public void delete(Long id) {

        Supplier supplier =
                repository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Supplier not found with id: " + id
                                )
                        );

        supplier.setActive(false);

        repository.save(supplier);
    }

    private SupplierResponse toResponse(
            Supplier supplier
    ) {

        return new SupplierResponse(
                supplier.getId(),
                supplier.getSupplierCode(),
                supplier.getName(),
                supplier.getEmail(),
                supplier.getPhone(),
                supplier.getAddress(),
                supplier.getTaxNumber(),
                supplier.getPaymentTermsDays(),
                supplier.getOutstandingBalance(),
                supplier.getActive(),
                supplier.getCreatedAt(),
                supplier.getUpdatedAt()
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