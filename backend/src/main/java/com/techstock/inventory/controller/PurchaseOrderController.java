package com.techstock.inventory.controller;

import com.techstock.inventory.dto.PurchaseOrderRequestDto;
import com.techstock.inventory.dto.PurchaseOrderResponseDto;
import com.techstock.inventory.dto.PurchaseOrderSuggestionsResponseDto;
import com.techstock.inventory.service.PurchaseOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService) {
        this.purchaseOrderService = purchaseOrderService;
    }

    @GetMapping("/suggestions")
    public PurchaseOrderSuggestionsResponseDto getSuggestions() {
        return purchaseOrderService.getSuggestions();
    }

    @GetMapping
    public List<PurchaseOrderResponseDto> findAllOrders() {
        return purchaseOrderService.findAllOrders();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrderResponseDto approveOrder(@Valid @RequestBody PurchaseOrderRequestDto request) {
        return purchaseOrderService.approveOrder(request);
    }
}
