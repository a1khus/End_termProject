package com.team.solar.estimate;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Provide a roof polygon (preferred) or a plain roofAreaSqm. tariff/cost overrides are optional. */
public record EstimateRequest(
        @Size(max = 200) List<@Valid LatLng> polygon,
        @Positive Double roofAreaSqm,
        @Positive Double tariffPerKwh,
        @Positive Double costPerKw) {
}
