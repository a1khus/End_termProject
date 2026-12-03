package com.team.solar.estimate;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "roof_estimates")
public class RoofEstimate {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private Instant createdAt;
    @Column(columnDefinition = "TEXT") private String polygonJson;
    private Long pricingRuleId;
    private double roofAreaSqm;
    private double usableAreaSqm;
    private int panelCount;
    private double systemCapacityKw;
    private double dailyKwh;
    private double monthlyKwh;
    private double annualKwh;
    private double costPerKwUsed;
    private double tariffPerKwhUsed;
    private double installationCost;
    private double annualSavings;
    private Double paybackYears;
    @Column(length = 8) private String currency;

    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }

    public Long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getPolygonJson() { return polygonJson; }
    public void setPolygonJson(String v) { this.polygonJson = v; }
    public Long getPricingRuleId() { return pricingRuleId; }
    public void setPricingRuleId(Long v) { this.pricingRuleId = v; }
    public double getRoofAreaSqm() { return roofAreaSqm; }
    public void setRoofAreaSqm(double v) { this.roofAreaSqm = v; }
    public double getUsableAreaSqm() { return usableAreaSqm; }
    public void setUsableAreaSqm(double v) { this.usableAreaSqm = v; }
    public int getPanelCount() { return panelCount; }
    public void setPanelCount(int v) { this.panelCount = v; }
    public double getSystemCapacityKw() { return systemCapacityKw; }
    public void setSystemCapacityKw(double v) { this.systemCapacityKw = v; }
    public double getDailyKwh() { return dailyKwh; }
    public void setDailyKwh(double v) { this.dailyKwh = v; }
    public double getMonthlyKwh() { return monthlyKwh; }
    public void setMonthlyKwh(double v) { this.monthlyKwh = v; }
    public double getAnnualKwh() { return annualKwh; }
    public void setAnnualKwh(double v) { this.annualKwh = v; }
    public double getCostPerKwUsed() { return costPerKwUsed; }
    public void setCostPerKwUsed(double v) { this.costPerKwUsed = v; }
    public double getTariffPerKwhUsed() { return tariffPerKwhUsed; }
    public void setTariffPerKwhUsed(double v) { this.tariffPerKwhUsed = v; }
    public double getInstallationCost() { return installationCost; }
    public void setInstallationCost(double v) { this.installationCost = v; }
    public double getAnnualSavings() { return annualSavings; }
    public void setAnnualSavings(double v) { this.annualSavings = v; }
    public Double getPaybackYears() { return paybackYears; }
    public void setPaybackYears(Double v) { this.paybackYears = v; }
    public String getCurrency() { return currency; }
    public void setCurrency(String v) { this.currency = v; }
}
