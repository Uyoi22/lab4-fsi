package com.techstock.inventory.service;

import com.techstock.inventory.dto.PurchaseOrderRequestDto;
import com.techstock.inventory.dto.PurchaseOrderResponseDto;
import com.techstock.inventory.dto.PurchaseOrderSuggestionDto;
import com.techstock.inventory.dto.PurchaseOrderSuggestionsResponseDto;
import com.techstock.inventory.exception.BusinessValidationException;
import com.techstock.inventory.exception.ResourceNotFoundException;
import com.techstock.inventory.model.MonthlyCashFlow;
import com.techstock.inventory.model.Product;
import com.techstock.inventory.model.PurchaseOrder;
import com.techstock.inventory.model.Supplier;
import com.techstock.inventory.repository.MonthlyCashFlowRepository;
import com.techstock.inventory.repository.ProductRepository;
import com.techstock.inventory.repository.PurchaseOrderRepository;
import com.techstock.inventory.repository.SupplierRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PurchaseOrderService {

    private final ProductRepository productRepository;
    private final SupplierRepository supplierRepository;
    private final MonthlyCashFlowRepository cashFlowRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;

    public PurchaseOrderService(
            ProductRepository productRepository,
            SupplierRepository supplierRepository,
            MonthlyCashFlowRepository cashFlowRepository,
            PurchaseOrderRepository purchaseOrderRepository) {
        this.productRepository = productRepository;
        this.supplierRepository = supplierRepository;
        this.cashFlowRepository = cashFlowRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
    }

    @Transactional(readOnly = true)
    public PurchaseOrderSuggestionsResponseDto getSuggestions() {
        BigDecimal reorderCapacity = cashFlowRepository.findTopByOrderByIdDesc()
                .map(MonthlyCashFlow::getReorderCapacity)
                .orElse(BigDecimal.ZERO);

        List<PurchaseOrderSuggestionDto> suggestions = productRepository.findAll().stream()
                .filter(p -> p.isCritical() && !p.isStale() && p.getIdealStock() > p.getCurrentStock())
                .map(p -> buildSuggestion(p, reorderCapacity))
                .toList();

        return new PurchaseOrderSuggestionsResponseDto(reorderCapacity, suggestions);
    }

    @Transactional(readOnly = true)
    public List<PurchaseOrderResponseDto> findAllOrders() {
        return purchaseOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PurchaseOrderResponseDto approveOrder(PurchaseOrderRequestDto request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id: " + request.productId()));

        Supplier supplier = supplierRepository.findById(request.supplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Proveedor no encontrado con id: " + request.supplierId()));

        BigDecimal totalCost = product.getUnitCost().multiply(BigDecimal.valueOf(request.quantity()));

        MonthlyCashFlow cashFlow = cashFlowRepository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new BusinessValidationException("No existe un periodo de flujo de caja configurado."));

        if (totalCost.compareTo(cashFlow.getReorderCapacity()) > 0) {
            throw new BusinessValidationException(
                    "El costo de la orden ($" + totalCost + ") excede la capacidad de reorden disponible ($" + cashFlow.getReorderCapacity() + ")."
            );
        }

        cashFlow.setPaymentCommitments(cashFlow.getPaymentCommitments().add(totalCost));
        cashFlowRepository.save(cashFlow);

        PurchaseOrder order = new PurchaseOrder(product, supplier, request.quantity(), product.getUnitCost(), totalCost, "APPROVED");
        return toResponse(purchaseOrderRepository.save(order));
    }

    private PurchaseOrderSuggestionDto buildSuggestion(Product p, BigDecimal reorderCapacity) {
        int suggestedQty = p.getIdealStock() - p.getCurrentStock();
        BigDecimal estimatedCost = p.getUnitCost().multiply(BigDecimal.valueOf(suggestedQty));
        boolean withinBudget = estimatedCost.compareTo(reorderCapacity) <= 0;
        String reason = String.format(
                "Stock actual (%d) <= mínimo (%d); rotación saludable (%d días).",
                p.getCurrentStock(), p.getMinStock(), p.getDaysInInventory()
        );

        return new PurchaseOrderSuggestionDto(
                p.getId(),
                p.getSku(),
                p.getName(),
                p.getCategory(),
                p.getSupplier().getId(),
                p.getSupplier().getName(),
                p.getSupplier().getLeadTimeDays(),
                p.getCurrentStock(),
                p.getMinStock(),
                p.getIdealStock(),
                suggestedQty,
                p.getUnitCost(),
                estimatedCost,
                withinBudget,
                reason
        );
    }

    private PurchaseOrderResponseDto toResponse(PurchaseOrder order) {
        return new PurchaseOrderResponseDto(
                order.getId(),
                order.getProduct().getId(),
                order.getProduct().getSku(),
                order.getProduct().getName(),
                order.getSupplier().getId(),
                order.getSupplier().getName(),
                order.getQuantity(),
                order.getUnitCost(),
                order.getTotalCost(),
                order.getStatus(),
                order.getCreatedAt()
        );
    }
}
