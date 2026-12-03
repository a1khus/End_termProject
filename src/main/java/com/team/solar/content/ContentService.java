package com.team.solar.content;

import com.team.solar.shared.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContentService {
    private final ContentPageRepository repo;

    public ContentService(ContentPageRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<ContentPageResponse> listPublished() {
        return repo.findByPublishedTrueOrderByTitleAsc().stream().map(ContentPageResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ContentPageResponse> listAll() {
        return repo.findAll(Sort.by("title")).stream().map(ContentPageResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Optional<ContentPageResponse> findPublished(String slug) {
        return repo.findBySlugAndPublishedTrue(slug).map(ContentPageResponse::from);
    }

    @Transactional
    public ContentPageResponse create(ContentPageRequest req) {
        ContentPage p = new ContentPage();
        apply(p, req);
        return ContentPageResponse.from(repo.saveAndFlush(p));
    }

    @Transactional
    public ContentPageResponse update(Long id, ContentPageRequest req) {
        ContentPage p = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Page " + id + " not found"));
        apply(p, req);
        return ContentPageResponse.from(repo.saveAndFlush(p));
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Page " + id + " not found");
        repo.deleteById(id);
    }

    private void apply(ContentPage p, ContentPageRequest req) {
        p.setSlug(req.slug());
        p.setTitle(req.title().trim());
        p.setBody(req.body());
        p.setPublished(req.published());
    }
}
