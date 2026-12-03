package com.team.solar.estimate;

import jakarta.persistence.*;

/** Admin-configurable assumptions. The newest active rule is used for every estimate. */
@Entity
@Table(name = "pricing_rules")
public class PricingRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private boolean active = true;
    @Column(nullable = false) private int panelWattage;
    @Column(nullable = false) private double panelAreaSqm;
    @Column(nullable = false) private double usableFactor;
    @Column(nullable = false) private double peakSunHours;
    @Column(nullable = false) private double performanceRatio;
    @Column(nullable = false) private double costPerKw;
    @Column(nullable = false) private double tariffPerKwh;
    @Column(nullable = false, length = 8) private String currency = "INR";

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String v) { this.name = v; }
    public boolean isActive() { return active; }
    public void setActive(boolean v) { this.active = v; }
    public int getPanelWattage() { return panelWattage; }
    public void setPanelWattage(int v) { this.panelWattage = v; }
    public double getPanelAreaSqm() { return panelAreaSqm; }
    public void setPanelAreaSqm(double v) { this.panelAreaSqm = v; }
    public double getUsableFactor() { return usableFactor; }
    public void setUsableFactor(double v) { this.usableFactor = v; }
    public double getPeakSunHours() { return peakSunHours; }
    public void setPeakSunHours(double v) { this.peakSunHours = v; }
    public double getPerformanceRatio() { return performanceRatio; }
    public void setPerformanceRatio(double v) { this.performanceRatio = v; }
    public double getCostPerKw() { return costPerKw; }
    public void setCostPerKw(double v) { this.costPerKw = v; }
    public double getTariffPerKwh() { return tariffPerKwh; }
    public void setTariffPerKwh(double v) { this.tariffPerKwh = v; }
    public String getCurrency() { return currency; }
    public void setCurrency(String v) { this.currency = v; }
}
