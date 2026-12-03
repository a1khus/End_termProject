package com.team.solar.lead;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;

public record LeadResponse(
        Long id, String name, String email, String phone, String city, String message,
        PipelineStage stage, Long estimateId, JsonNode estimateSnapshot, Instant createdAt, Instant updatedAt) {
}
