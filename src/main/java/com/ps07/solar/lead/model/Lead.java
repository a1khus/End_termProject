package com.ps07.solar.lead.model;

import java.math.BigDecimal;
import java.time.Instant;

import com.ps07.solar.lead.dto.LeadRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "leads")
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(nullable = false, length = 15)
    private String phoneDigits;

    @Column(length = 120)
    private String location;

    @Column(precision = 12, scale = 2)
    private BigDecimal monthlyElectricityBill;

    @Column(precision = 12, scale = 2)
    private BigDecimal rooftopArea;

    @Column(length = 2000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private LeadStage stage = LeadStage.NEW;

    @Column(length = 120)
    private String estimateId;

    @Embedded
    private LeadEstimateSnapshot estimateSnapshot;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    protected Lead() {
    }

    public Lead(LeadRequest request, LeadEstimateSnapshot estimateSnapshot) {
        this.name = request.name();
        this.email = request.email();
        this.phone = request.phone();
        this.phoneDigits = phone.replaceAll("[^0-9]", "");
        this.location = request.location();
        this.monthlyElectricityBill = request.monthlyElectricityBill();
        this.rooftopArea = request.rooftopArea();
        this.message = request.message();
        this.estimateId = request.estimateId();
        this.estimateSnapshot = estimateSnapshot;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getMonthlyElectricityBill() {
        return monthlyElectricityBill;
    }

    public BigDecimal getRooftopArea() {
        return rooftopArea;
    }

    public String getMessage() {
        return message;
    }

    public LeadStage getStage() {
        return stage;
    }

    public void changeStage(LeadStage stage) {
        this.stage = stage;
    }

    public String getEstimateId() {
        return estimateId;
    }

    public LeadEstimateSnapshot getEstimateSnapshot() {
        return estimateSnapshot;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
