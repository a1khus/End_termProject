package com.team.solar.lead;

import com.team.solar.shared.PageResponse;
import com.team.solar.shared.TooManyRequestsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/leads")
public class LeadController {
    private final LeadService service;
    private final SpamGuard spam;

    public LeadController(LeadService service, SpamGuard spam) {
        this.service = service;
        this.spam = spam;
    }

    /** Public. Bots that fill the honeypot get a silent 202 and nothing is stored. */
    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody LeadRequest req, HttpServletRequest http) {
        if (spam.isHoneypotTripped(req.website())) return ResponseEntity.accepted().build();
        if (!spam.allow(http.getRemoteAddr())) {
            throw new TooManyRequestsException("Too many submissions. Please try again later.");
        }
        LeadResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/leads/" + created.id())).body(created);
    }

    @GetMapping
    public PageResponse<LeadResponse> list(@RequestParam(required = false) PipelineStage stage,
                                           @RequestParam(required = false) String q,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return service.search(stage, q, page, size);
    }

    @GetMapping("/stats")
    public LeadStats stats() { return service.stats(); }

    @GetMapping("/{id}")
    public LeadResponse get(@PathVariable Long id) { return service.get(id); }

    /** PATCH matches the PS07 brief; PUT kept as an alias for Member 2's original contract. */
    @RequestMapping(value = "/{id}/stage", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public LeadResponse updateStage(@PathVariable Long id, @Valid @RequestBody StageUpdateRequest req) {
        return service.updateStage(id, req.stage());
    }
}
