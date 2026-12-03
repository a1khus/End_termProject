package com.team.solar.estimate;

import java.time.Instant;

public record EstimateResponse(
        Long id, Instant createdAt, double roofAreaSqm, double usableAreaSqm, int panelCount,
        double systemCapacityKw, double dailyKwh, double monthlyKwh, double annualKwh,
        double installationCost, double annualSavings, Double paybackYears,
        double costPerKwUsed, double tariffPerKwhUsed, String currency) {

    public static EstimateResponse from(RoofEstimate e) {
        return new EstimateResponse(e.getId(), e.getCreatedAt(), e.getRoofAreaSqm(), e.getUsableAreaSqm(),
                e.getPanelCount(), e.getSystemCapacityKw(), e.getDailyKwh(), e.getMonthlyKwh(), e.getAnnualKwh(),
                e.getInstallationCost(), e.getAnnualSavings(), e.getPaybackYears(),
                e.getCostPerKwUsed(), e.getTariffPerKwhUsed(), e.getCurrency());
    }
}
