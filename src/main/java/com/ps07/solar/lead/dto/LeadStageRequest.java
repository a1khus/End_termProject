package com.ps07.solar.lead.dto;

import com.ps07.solar.lead.model.LeadStage;
import jakarta.validation.constraints.NotNull;

public record LeadStageRequest(@NotNull(message = "Select a lead stage.") LeadStage stage) {
}
