package com.ps07.solar.lead.service;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;

import com.ps07.solar.lead.dto.LeadRequest;
import com.ps07.solar.lead.dto.LeadResponse;
import com.ps07.solar.lead.dto.LeadStats;
import com.ps07.solar.lead.model.Lead;
import com.ps07.solar.lead.model.LeadEstimateSnapshot;
import com.ps07.solar.lead.model.LeadStage;
import com.ps07.solar.lead.repository.LeadRepository;
import jakarta.persistence.criteria.Predicate;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile("!demo")
@Transactional(readOnly = true)
public class LeadService {

    private static final Sort MOST_RECENT = Sort.by(Sort.Direction.DESC, "createdAt", "id");

    private final LeadRepository repository;
    private final ObjectProvider<LeadEstimateLookup> estimateLookup;

    public LeadService(LeadRepository repository, ObjectProvider<LeadEstimateLookup> estimateLookup) {
        this.repository = repository;
        this.estimateLookup = estimateLookup;
    }

    @Transactional
    public LeadResponse create(LeadRequest request) {
        String estimateId = request.estimateId();
        if (request.location() == null && estimateId == null) {
            throw new LeadSubmissionException("location", "Enter your city or location.");
        }

        LeadEstimateSnapshot snapshot = null;
        if (estimateId != null) {
            LeadEstimateLookup lookup = estimateLookup.getIfAvailable();
            if (lookup != null) {
                snapshot = lookup.findSnapshot(estimateId).orElseThrow(() ->
                        new LeadSubmissionException("estimateId", "Calculate a fresh estimate and try again."));
            }
        }
        return LeadResponse.from(repository.saveAndFlush(new Lead(request, snapshot)));
    }

    public List<LeadResponse> findAll(String query, LeadStage stage) {
        Specification<Lead> filters = (root, select, criteria) -> criteria.conjunction();
        if (stage != null) {
            filters = filters.and((root, select, criteria) -> criteria.equal(root.get("stage"), stage));
        }
        if (query != null && !query.isBlank()) {
            filters = filters.and(matchesQuery(query.strip()));
        }
        return repository.findAll(filters, MOST_RECENT).stream().map(LeadResponse::from).toList();
    }

    private static Specification<Lead> matchesQuery(String query) {
        String text = "%" + query.toLowerCase(Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        String digits = query.replaceAll("[^0-9]", "");
        boolean phoneQuery = !digits.isEmpty() && query.matches("[+0-9(). -]+");
        return (root, select, criteria) -> {
            Predicate matches = criteria.or(
                    criteria.like(criteria.lower(root.get("name")), text, '!'),
                    criteria.like(criteria.lower(root.get("email")), text, '!'),
                    criteria.like(root.get("phone"), text, '!'));
            if (phoneQuery) {
                matches = criteria.or(matches, criteria.like(root.get("phoneDigits"), "%" + digits + "%"));
            }
            return matches;
        };
    }

    public LeadResponse findById(long id) {
        return LeadResponse.from(requireLead(id));
    }

    @Transactional
    public LeadResponse updateStage(long id, LeadStage stage) {
        Lead lead = requireLead(id);
        lead.changeStage(stage);
        repository.flush();
        return LeadResponse.from(lead);
    }

    public LeadStats stats() {
        var counts = new EnumMap<LeadStage, Long>(LeadStage.class);
        Arrays.stream(LeadStage.values()).forEach(stage -> counts.put(stage, 0L));
        for (LeadRepository.StageCount row : repository.countByStage()) {
            counts.put(row.getStage(), row.getLeadCount());
        }
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new LeadStats(total, counts);
    }

    private Lead requireLead(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lead not found."));
    }
}
