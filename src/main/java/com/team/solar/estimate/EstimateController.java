package com.team.solar.estimate;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/estimates")
public class EstimateController {
    private final EstimateService service;

    public EstimateController(EstimateService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<EstimateResponse> create(@Valid @RequestBody EstimateRequest req) {
        EstimateResponse created = service.create(req);
        return ResponseEntity.created(URI.create("/api/estimates/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public EstimateResponse get(@PathVariable Long id) { return service.get(id); }
}
