package com.ps07.solar.lead.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.ps07.solar.lead.model.Lead;
import com.ps07.solar.lead.model.LeadEstimateSnapshot;
import com.ps07.solar.lead.model.LeadStage;

public record LeadResponse(
        Long id,
        String leadId,
        String name,
        String email,
        String phone,
        String location,
        BigDecimal monthlyElectricityBill,
        BigDecimal rooftopArea,
        String message,
        LeadStage stage,
        Instant createdAt,
        Instant updatedAt,
        String estimateId,
        LeadEstimateSnapshot estimateSnapshot) {

    public static LeadResponse from(Lead lead) {
        return new LeadResponse(
                lead.getId(), lead.getId().toString(), lead.getName(), lead.getEmail(), lead.getPhone(),
                lead.getLocation(), lead.getMonthlyElectricityBill(), lead.getRooftopArea(), lead.getMessage(),
                lead.getStage(), lead.getCreatedAt(), lead.getUpdatedAt(), lead.getEstimateId(),
                lead.getEstimateSnapshot());
    }
}
