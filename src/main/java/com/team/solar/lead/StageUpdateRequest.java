package com.team.solar.lead;

import jakarta.validation.constraints.NotNull;

public record StageUpdateRequest(@NotNull PipelineStage stage) { }
