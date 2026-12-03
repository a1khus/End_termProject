package com.team.solar.content;

import com.team.solar.shared.ResourceNotFoundException;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class ContentController {
    private final ContentService service;

    public ContentController(ContentService service) { this.service = service; }

    // Public
    @GetMapping("/api/pages")
    public List<ContentPageResponse> published() { return service.listPublished(); }

    @GetMapping("/api/pages/{slug}")
    public ContentPageResponse bySlug(@PathVariable String slug) {
        return service.findPublished(slug).orElseThrow(() -> new ResourceNotFoundException("Page not found"));
    }

    // ADMIN only (enforced in SecurityConfig)
    @GetMapping("/api/admin/pages")
    public List<ContentPageResponse> all() { return service.listAll(); }

    @PostMapping("/api/admin/pages") @ResponseStatus(HttpStatus.CREATED)
    public ContentPageResponse create(@Valid @RequestBody ContentPageRequest req) { return service.create(req); }

    @PutMapping("/api/admin/pages/{id}")
    public ContentPageResponse update(@PathVariable Long id, @Valid @RequestBody ContentPageRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/api/admin/pages/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}
