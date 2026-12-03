package com.techstock.inventory.service;

import com.techstock.inventory.dto.ProductRequestDto;
import com.techstock.inventory.dto.ProductResponseDto;
import com.techstock.inventory.exception.BusinessValidationException;
import com.techstock.inventory.exception.ResourceNotFoundException;
import com.techstock.inventory.model.Product;
import com.techstock.inventory.model.Supplier;
import com.techstock.inventory.repository.ProductRepository;
import com.techstock.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository, SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> findAll(String search, String category, boolean criticalOnly, boolean staleOnly) {
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
        String normalizedCategory = (category == null || category.isBlank()) ? null : category.trim();

        return productRepository.searchProducts(normalizedSearch, normalizedCategory, criticalOnly, staleOnly)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponseDto findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));
        return toResponse(product);
    }

    @Transactional
    public ProductResponseDto create(ProductRequestDto request) {
        validateStockBounds(request);
        productRepository.findBySkuIgnoreCase(request.sku().trim()).ifPresent(existing -> {
            throw new BusinessValidationException("Ya existe un producto con el SKU: " + request.sku());
        });

        Supplier supplier = findSupplier(request.supplierId());
        Product product = new Product();
        applyRequest(product, request, supplier);
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public ProductResponseDto update(Long id, ProductRequestDto request) {
        validateStockBounds(request);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + id));

        productRepository.findBySkuIgnoreCase(request.sku().trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessValidationException("Ya existe otro producto con el SKU: " + request.sku());
            }
        });

        Supplier supplier = findSupplier(request.supplierId());
        applyRequest(product, request, supplier);
        return toResponse(productRepository.save(product));
    }

    private void validateStockBounds(ProductRequestDto request) {
        if (request.idealStock() < request.minStock()) {
            throw new BusinessValidationException("El stock ideal debe ser mayor o igual al stock mínimo.");
        }
    }

    private Supplier findSupplier(Long supplierId) {
        return supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con id: " + supplierId));
    }

    private void applyRequest(Product product, ProductRequestDto request, Supplier supplier) {
        product.setSku(request.sku().trim().toUpperCase());
        product.setName(request.name().trim());
        product.setBrand(request.brand().trim());
        product.setCategory(request.category().trim());
        product.setSubcategory(request.subcategory() != null ? request.subcategory().trim() : null);
        product.setUnitCost(request.unitCost());
        product.setSalePrice(request.salePrice());
        product.setCurrentStock(request.currentStock());
        product.setMinStock(request.minStock());
        product.setIdealStock(request.idealStock());
        product.setDaysInInventory(request.daysInInventory());
        product.setSupplier(supplier);
    }

    private ProductResponseDto toResponse(Product p) {
        BigDecimal immobilizedValue = p.getUnitCost().multiply(BigDecimal.valueOf(p.getCurrentStock()));
        return new ProductResponseDto(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getBrand(),
                p.getCategory(),
                p.getSubcategory(),
                p.getUnitCost(),
                p.getSalePrice(),
                p.getCurrentStock(),
                p.getMinStock(),
                p.getIdealStock(),
                p.getDaysInInventory(),
                p.isCritical(),
                p.isStale(),
                immobilizedValue,
                p.getSupplier().getId(),
                p.getSupplier().getName()
        );
    }
}
