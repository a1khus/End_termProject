package com.ps07.solar.lead.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public record LeadEstimateSnapshot(
        @Column(name = "estimate_roof_area", precision = 16, scale = 4) BigDecimal roofAreaSqM,
        @Column(name = "estimate_panel_count") Integer panelCount,
        @Column(name = "estimate_system_size", precision = 16, scale = 4) BigDecimal systemSizeKw,
        @Column(name = "estimate_annual_generation", precision = 16, scale = 4) BigDecimal annualGenerationKwh,
        @Column(name = "estimate_installation_cost", precision = 16, scale = 4) BigDecimal installationCost,
        @Column(name = "estimate_annual_savings", precision = 16, scale = 4) BigDecimal annualSavings,
        @Column(name = "estimate_currency", length = 3) String currency) {
}
