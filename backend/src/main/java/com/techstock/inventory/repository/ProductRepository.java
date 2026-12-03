package com.techstock.inventory.repository;

import com.techstock.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySkuIgnoreCase(String sku);

    long countBySupplierId(Long supplierId);

    @Query("""
        SELECT p FROM Product p
        WHERE (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.sku) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:category IS NULL OR p.category = :category)
          AND (:criticalOnly = false OR p.currentStock <= p.minStock)
          AND (:staleOnly = false OR p.daysInInventory > 90)
        ORDER BY p.id ASC
        """)
    List<Product> searchProducts(
            @Param("search") String search,
            @Param("category") String category,
            @Param("criticalOnly") boolean criticalOnly,
            @Param("staleOnly") boolean staleOnly
    );
}
