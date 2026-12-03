package com.techstock.inventory.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "monthly_cash_flows")
public class MonthlyCashFlow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String period;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyRevenue;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal paymentCommitments;

    public MonthlyCashFlow() {
    }

    public MonthlyCashFlow(String period, BigDecimal monthlyRevenue, BigDecimal paymentCommitments) {
        this.period = period;
        this.monthlyRevenue = monthlyRevenue;
        this.paymentCommitments = paymentCommitments;
    }

    public BigDecimal getReorderCapacity() {
        return monthlyRevenue.subtract(paymentCommitments);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }

    public BigDecimal getPaymentCommitments() { return paymentCommitments; }
    public void setPaymentCommitments(BigDecimal paymentCommitments) { this.paymentCommitments = paymentCommitments; }
}
