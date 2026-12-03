package com.techstock.inventory.service;

import com.techstock.inventory.dto.SupplierRequestDto;
import com.techstock.inventory.dto.SupplierResponseDto;
import com.techstock.inventory.model.Supplier;
import com.techstock.inventory.repository.ProductRepository;
import com.techstock.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<SupplierResponseDto> findAll() {
        return supplierRepository.findAll().stream()
                .map(s -> toResponse(s, productRepository.countBySupplierId(s.getId())))
                .toList();
    }

    @Transactional
    public SupplierResponseDto create(SupplierRequestDto request) {
        Supplier supplier = new Supplier(
                request.name().trim(),
                request.contactEmail().trim(),
                request.phone() != null ? request.phone().trim() : null,
                request.leadTimeDays(),
                request.paymentTerms().trim(),
                request.rating()
        );
        Supplier saved = supplierRepository.save(supplier);
        return toResponse(saved, 0L);
    }

    private SupplierResponseDto toResponse(Supplier s, long productCount) {
        return new SupplierResponseDto(
                s.getId(),
                s.getName(),
                s.getContactEmail(),
                s.getPhone(),
                s.getLeadTimeDays(),
                s.getPaymentTerms(),
                s.getRating(),
                productCount
        );
    }
}
