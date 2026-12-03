package com.team.solar.lead;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.team.solar.estimate.EstimateResponse;
import com.team.solar.estimate.EstimateService;
import com.team.solar.estimate.RoofEstimate;
import com.team.solar.shared.PageResponse;
import com.team.solar.shared.ResourceNotFoundException;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeadService {
    private final LeadRepository leads;
    private final EstimateService estimates;
    private final ObjectMapper mapper;

    public LeadService(LeadRepository leads, EstimateService estimates, ObjectMapper mapper) {
        this.leads = leads;
        this.estimates = estimates;
        this.mapper = mapper;
    }

    @Transactional
    public LeadResponse create(LeadRequest req) {
        Lead lead = new Lead();
        lead.setName(req.name().trim());
        lead.setEmail(req.email().trim().toLowerCase());
        lead.setPhone(req.phone().trim());
        lead.setCity(req.city().trim());
        lead.setMessage(req.message() == null ? null : req.message().trim());
        if (req.estimateId() != null) {
            RoofEstimate est = estimates.getEntity(req.estimateId());
            lead.setEstimate(est);
            try {
                lead.setEstimateSnapshot(mapper.writeValueAsString(EstimateResponse.from(est)));
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("Could not snapshot estimate", e);
            }
        }
        return toResponse(leads.save(lead));
    }

    @Transactional(readOnly = true)
    public PageResponse<LeadResponse> search(PipelineStage stage, String q, int page, int size) {
        String pattern = (q == null || q.isBlank()) ? null : "%" + q.trim().toLowerCase() + "%";
        int safeSize = Math.min(Math.max(size, 1), 100);
        var pageable = PageRequest.of(Math.max(page, 0), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.of(leads.search(stage, pattern, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public LeadResponse get(Long id) { return toResponse(find(id)); }

    @Transactional
    public LeadResponse updateStage(Long id, PipelineStage stage) {
        Lead lead = find(id);
        lead.setStage(stage);
        return toResponse(leads.save(lead));
    }

    @Transactional(readOnly = true)
    public LeadStats stats() {
        Map<PipelineStage, Long> byStage = new EnumMap<>(PipelineStage.class);
        for (PipelineStage s : PipelineStage.values()) byStage.put(s, 0L);
        long total = 0;
        for (Object[] row : leads.countByStage()) {
            long c = ((Number) row[1]).longValue();
            byStage.put((PipelineStage) row[0], c);
            total += c;
        }
        double win = total == 0 ? 0 : Math.round(byStage.get(PipelineStage.WON) * 10000.0 / total) / 100.0;
        return new LeadStats(total, byStage, leads.countByEstimateIsNotNull(), win);
    }

    private Lead find(Long id) {
        return leads.findById(id).orElseThrow(() -> new ResourceNotFoundException("Lead " + id + " not found"));
    }

    private LeadResponse toResponse(Lead l) {
        JsonNode snapshot = null;
        if (l.getEstimateSnapshot() != null) {
            try { snapshot = mapper.readTree(l.getEstimateSnapshot()); } catch (JsonProcessingException ignored) { }
        }
        Long estimateId = l.getEstimate() == null ? null : l.getEstimate().getId();
        return new LeadResponse(l.getId(), l.getName(), l.getEmail(), l.getPhone(), l.getCity(), l.getMessage(),
                l.getStage(), estimateId, snapshot, l.getCreatedAt(), l.getUpdatedAt());
    }
}
