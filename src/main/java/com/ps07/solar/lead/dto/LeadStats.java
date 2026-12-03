package com.ps07.solar.lead.dto;

import java.util.Map;

import com.ps07.solar.lead.model.LeadStage;

public record LeadStats(long total, Map<LeadStage, Long> byStage) {
}
