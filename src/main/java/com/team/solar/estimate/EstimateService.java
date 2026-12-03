package com.team.solar.estimate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.team.solar.shared.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstimateService {
    static final double MIN_AREA_SQM = 5;
    static final double MAX_AREA_SQM = 1_000_000;

    private final PricingRuleRepository rules;
    private final RoofEstimateRepository estimates;
    private final ObjectMapper mapper;

    public EstimateService(PricingRuleRepository rules, RoofEstimateRepository estimates, ObjectMapper mapper) {
        this.rules = rules;
        this.estimates = estimates;
        this.mapper = mapper;
    }

    @Transactional
    public EstimateResponse create(EstimateRequest req) {
        PricingRule rule = rules.findFirstByActiveTrueOrderByIdDesc()
                .orElseThrow(() -> new IllegalStateException("No active pricing rule configured"));

        double roofArea;
        String polygonJson = null;
        if (req.polygon() != null && !req.polygon().isEmpty()) {
            if (req.polygon().size() < 3) throw new IllegalArgumentException("A roof polygon needs at least 3 points");
            roofArea = GeoUtil.polygonAreaSqm(req.polygon());
            try {
                polygonJson = mapper.writeValueAsString(req.polygon());
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Invalid polygon");
            }
        } else if (req.roofAreaSqm() != null) {
            roofArea = req.roofAreaSqm();
        } else {
            throw new IllegalArgumentException("Provide a roof polygon or roofAreaSqm");
        }
        if (roofArea < MIN_AREA_SQM || roofArea > MAX_AREA_SQM) {
            throw new IllegalArgumentException("Roof area must be between " + (int) MIN_AREA_SQM + " and "
                    + (int) MAX_AREA_SQM + " square metres");
        }

        double tariff = req.tariffPerKwh() != null ? req.tariffPerKwh() : rule.getTariffPerKwh();
        double costPerKw = req.costPerKw() != null ? req.costPerKw() : rule.getCostPerKw();

        double usable = roofArea * rule.getUsableFactor();
        int panels = (int) Math.floor(usable / rule.getPanelAreaSqm() + 1e-9);
        if (panels < 1) throw new IllegalArgumentException("Roof is too small for a single panel");

        double capacityKw = panels * rule.getPanelWattage() / 1000.0;
        double daily = capacityKw * rule.getPeakSunHours() * rule.getPerformanceRatio();
        double annual = daily * 365;
        double cost = capacityKw * costPerKw;
        double savings = annual * tariff;

        RoofEstimate e = new RoofEstimate();
        e.setPolygonJson(polygonJson);
        e.setPricingRuleId(rule.getId());
        e.setRoofAreaSqm(r2(roofArea));
        e.setUsableAreaSqm(r2(usable));
        e.setPanelCount(panels);
        e.setSystemCapacityKw(r2(capacityKw));
        e.setDailyKwh(r2(daily));
        e.setMonthlyKwh(r2(daily * 30));
        e.setAnnualKwh(r2(annual));
        e.setCostPerKwUsed(costPerKw);
        e.setTariffPerKwhUsed(tariff);
        e.setInstallationCost(r2(cost));
        e.setAnnualSavings(r2(savings));
        e.setPaybackYears(savings > 0 ? r2(cost / savings) : null);
        e.setCurrency(rule.getCurrency());
        return EstimateResponse.from(estimates.save(e));
    }

    @Transactional(readOnly = true)
    public EstimateResponse get(Long id) {
        return EstimateResponse.from(getEntity(id));
    }

    @Transactional(readOnly = true)
    public RoofEstimate getEntity(Long id) {
        return estimates.findById(id).orElseThrow(() -> new ResourceNotFoundException("Estimate " + id + " not found"));
    }

    private static double r2(double v) { return Math.round(v * 100.0) / 100.0; }
}
