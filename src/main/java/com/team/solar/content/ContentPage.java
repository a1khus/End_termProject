package com.team.solar.content;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "content_pages", uniqueConstraints = @UniqueConstraint(name = "uk_content_slug", columnNames = "slug"))
public class ContentPage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String slug;
    @Column(nullable = false, length = 200) private String title;
    @Column(nullable = false, columnDefinition = "TEXT") private String body;
    @Column(nullable = false) private boolean published;
    @Column(nullable = false) private Instant updatedAt;

    @PrePersist @PreUpdate void touch() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getSlug() { return slug; }
    public void setSlug(String v) { this.slug = v; }
    public String getTitle() { return title; }
    public void setTitle(String v) { this.title = v; }
    public String getBody() { return body; }
    public void setBody(String v) { this.body = v; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean v) { this.published = v; }
    public Instant getUpdatedAt() { return updatedAt; }
}
