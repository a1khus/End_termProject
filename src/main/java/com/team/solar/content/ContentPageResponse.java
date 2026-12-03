package com.team.solar.content;

import java.time.Instant;

public record ContentPageResponse(Long id, String slug, String title, String body, boolean published, Instant updatedAt) {
    public static ContentPageResponse from(ContentPage p) {
        return new ContentPageResponse(p.getId(), p.getSlug(), p.getTitle(), p.getBody(), p.isPublished(), p.getUpdatedAt());
    }
}
