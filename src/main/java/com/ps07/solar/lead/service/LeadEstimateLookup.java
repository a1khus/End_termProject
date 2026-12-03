package com.ps07.solar.lead.service;

import java.util.Optional;

import com.ps07.solar.lead.model.LeadEstimateSnapshot;

/** Implement as a Spring bean backed by the estimator's saved results. */
public interface LeadEstimateLookup {

    Optional<LeadEstimateSnapshot> findSnapshot(String estimateId);
}
