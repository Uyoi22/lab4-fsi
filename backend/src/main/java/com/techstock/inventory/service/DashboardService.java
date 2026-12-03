package com.techstock.inventory.service;

import com.techstock.inventory.dto.CategoryBreakdownDto;
import com.techstock.inventory.dto.DashboardSummaryDto;
import com.techstock.inventory.model.MonthlyCashFlow;
import com.techstock.inventory.model.Product;
import com.techstock.inventory.repository.MonthlyCashFlowRepository;
import com.techstock.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ProductRepository productRepository;
    private final MonthlyCashFlowRepository cashFlowRepository;

    public DashboardService(ProductRepository productRepository, MonthlyCashFlowRepository cashFlowRepository) {
        this.productRepository = productRepository;
        this.cashFlowRepository = cashFlowRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        MonthlyCashFlow cashFlow = cashFlowRepository.findTopByOrderByIdDesc()
                .orElse(new MonthlyCashFlow("2026-12", BigDecimal.ZERO, BigDecimal.ZERO));

        List<Product> products = productRepository.findAll();

        BigDecimal immobilizedCapital = BigDecimal.ZERO;
        BigDecimal staleCapital = BigDecimal.ZERO;
        long criticalCount = 0;
        long staleCount = 0;

        for (Product p : products) {
            BigDecimal productValue = p.getUnitCost().multiply(BigDecimal.valueOf(p.getCurrentStock()));
            immobilizedCapital = immobilizedCapital.add(productValue);
            if (p.isCritical()) {
                criticalCount++;
            }
            if (p.isStale()) {
                staleCount++;
                staleCapital = staleCapital.add(productValue);
            }
        }

        Map<String, List<Product>> byCategory = products.stream()
                .collect(Collectors.groupingBy(Product::getCategory));

        List<CategoryBreakdownDto> breakdown = byCategory.entrySet().stream()
                .map(entry -> {
                    int totalUnits = entry.getValue().stream().mapToInt(Product::getCurrentStock).sum();
                    BigDecimal catValue = entry.getValue().stream()
                            .map(p -> p.getUnitCost().multiply(BigDecimal.valueOf(p.getCurrentStock())))
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new CategoryBreakdownDto(entry.getKey(), entry.getValue().size(), totalUnits, catValue);
                })
                .sorted(Comparator.comparing(CategoryBreakdownDto::totalCostValue).reversed())
                .toList();

        return new DashboardSummaryDto(
                cashFlow.getPeriod(),
                cashFlow.getMonthlyRevenue(),
                cashFlow.getPaymentCommitments(),
                cashFlow.getReorderCapacity(),
                immobilizedCapital,
                products.size(),
                criticalCount,
                staleCount,
                staleCapital,
                breakdown
        );
    }
}
