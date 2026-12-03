package com.team.solar.lead;

import java.util.Map;

public record LeadStats(long total, Map<PipelineStage, Long> byStage, long withEstimate, double winRatePercent) { }
