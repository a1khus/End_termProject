package com.ps07.solar.lead.controller;

import java.net.URI;
import java.util.List;

import com.ps07.solar.lead.dto.LeadRequest;
import com.ps07.solar.lead.dto.LeadResponse;
import com.ps07.solar.lead.dto.LeadStageRequest;
import com.ps07.solar.lead.dto.LeadStats;
import com.ps07.solar.lead.model.LeadStage;
import com.ps07.solar.lead.service.LeadService;
import com.ps07.solar.lead.service.LeadSubmissionLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("!demo")
@RequestMapping(value = "/api/leads", produces = MediaType.APPLICATION_JSON_VALUE)
class LeadApiController {

    private final LeadService leads;
    private final LeadSubmissionLimiter limiter;

    LeadApiController(LeadService leads, LeadSubmissionLimiter limiter) {
        this.leads = leads;
        this.limiter = limiter;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<LeadResponse> create(@Valid @RequestBody LeadRequest request, HttpServletRequest http) {
        if (!limiter.allow(http.getRemoteAddr())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many requests. Try again in a minute.");
        }
        LeadResponse lead = leads.create(request);
        return ResponseEntity.created(URI.create(http.getContextPath() + "/api/leads/" + lead.id())).body(lead);
    }

    @GetMapping
    List<LeadResponse> list(@RequestParam(required = false) String query,
            @RequestParam(required = false) LeadStage stage) {
        return leads.findAll(query, stage);
    }

    @GetMapping("/stats")
    LeadStats stats() {
        return leads.stats();
    }

    @GetMapping("/{id}")
    LeadResponse get(@PathVariable long id) {
        return leads.findById(id);
    }

    @RequestMapping(path = "/{id}/stage", method = {RequestMethod.PUT, RequestMethod.PATCH},
            consumes = MediaType.APPLICATION_JSON_VALUE)
    LeadResponse updateStage(@PathVariable long id, @Valid @RequestBody LeadStageRequest request) {
        return leads.updateStage(id, request.stage());
    }
}
