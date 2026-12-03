package com.techstock.inventory.controller;

import com.techstock.inventory.dto.SupplierRequestDto;
import com.techstock.inventory.dto.SupplierResponseDto;
import com.techstock.inventory.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierService supplierService;

    public SupplierController(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    @GetMapping
    public List<SupplierResponseDto> findAll() {
        return supplierService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponseDto create(@Valid @RequestBody SupplierRequestDto request) {
        return supplierService.create(request);
    }
}
