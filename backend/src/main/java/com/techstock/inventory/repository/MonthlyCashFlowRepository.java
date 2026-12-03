package com.techstock.inventory.repository;

import com.techstock.inventory.model.MonthlyCashFlow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MonthlyCashFlowRepository extends JpaRepository<MonthlyCashFlow, Long> {
    Optional<MonthlyCashFlow> findTopByOrderByIdDesc();
}
