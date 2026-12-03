package com.techstock.inventory.model;

import jakarta.persistence.*;

@Entity
@Table(name = "suppliers")
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 120)
    private String contactEmail;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false)
    private Integer leadTimeDays;

    @Column(nullable = false, length = 80)
    private String paymentTerms;

    @Column(nullable = false)
    private Double rating;

    public Supplier() {
    }

    public Supplier(String name, String contactEmail, String phone, Integer leadTimeDays, String paymentTerms, Double rating) {
        this.name = name;
        this.contactEmail = contactEmail;
        this.phone = phone;
        this.leadTimeDays = leadTimeDays;
        this.paymentTerms = paymentTerms;
        this.rating = rating;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public Integer getLeadTimeDays() { return leadTimeDays; }
    public void setLeadTimeDays(Integer leadTimeDays) { this.leadTimeDays = leadTimeDays; }

    public String getPaymentTerms() { return paymentTerms; }
    public void setPaymentTerms(String paymentTerms) { this.paymentTerms = paymentTerms; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}
