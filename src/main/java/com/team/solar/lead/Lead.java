package com.team.solar.lead;

import com.team.solar.estimate.RoofEstimate;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "leads", indexes = {
        @Index(name = "idx_leads_stage", columnList = "stage"),
        @Index(name = "idx_leads_created", columnList = "createdAt")})
public class Lead {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 100) private String name;
    @Column(nullable = false, length = 150) private String email;
    @Column(nullable = false, length = 20) private String phone;
    @Column(nullable = false, length = 100) private String city;
    @Column(length = 2000) private String message;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private PipelineStage stage = PipelineStage.NEW;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "estimate_id")
    private RoofEstimate estimate;
    /** Frozen copy of the estimate as the visitor saw it when submitting. */
    @Column(columnDefinition = "TEXT") private String estimateSnapshot;
    @Column(nullable = false) private Instant createdAt;
    @Column(nullable = false) private Instant updatedAt;

    @PrePersist void onCreate() { createdAt = Instant.now(); updatedAt = createdAt; if (stage == null) stage = PipelineStage.NEW; }
    @PreUpdate void onUpdate() { updatedAt = Instant.now(); }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String v) { this.name = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getPhone() { return phone; }
    public void setPhone(String v) { this.phone = v; }
    public String getCity() { return city; }
    public void setCity(String v) { this.city = v; }
    public String getMessage() { return message; }
    public void setMessage(String v) { this.message = v; }
    public PipelineStage getStage() { return stage; }
    public void setStage(PipelineStage v) { this.stage = v; }
    public RoofEstimate getEstimate() { return estimate; }
    public void setEstimate(RoofEstimate v) { this.estimate = v; }
    public String getEstimateSnapshot() { return estimateSnapshot; }
    public void setEstimateSnapshot(String v) { this.estimateSnapshot = v; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
