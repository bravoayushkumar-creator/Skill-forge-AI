package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "xp_transactions")
public class XPTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "activity_type", nullable = false, length = 50)
    private String activityType;

    @Column(name = "source_module", nullable = false, length = 50)
    private String sourceModule;

    @Column(name = "related_entity_id")
    private Long relatedEntityId;

    @Column(name = "xp_amount", nullable = false)
    private Integer xpAmount;

    @Column(length = 500)
    private String description;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public XPTransaction() {}

    public XPTransaction(Long id, StudentProfile studentProfile, String activityType, String sourceModule,
                         Long relatedEntityId, Integer xpAmount, String description, LocalDateTime createdAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.activityType = activityType;
        this.sourceModule = sourceModule;
        this.relatedEntityId = relatedEntityId;
        this.xpAmount = xpAmount != null ? xpAmount : 0;
        this.description = description;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getSourceModule() { return sourceModule; }
    public void setSourceModule(String sourceModule) { this.sourceModule = sourceModule; }

    public Long getRelatedEntityId() { return relatedEntityId; }
    public void setRelatedEntityId(Long relatedEntityId) { this.relatedEntityId = relatedEntityId; }

    public Integer getXpAmount() { return xpAmount; }
    public void setXpAmount(Integer xpAmount) { this.xpAmount = xpAmount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private String activityType;
        private String sourceModule;
        private Long relatedEntityId;
        private Integer xpAmount = 0;
        private String description;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder activityType(String activityType) { this.activityType = activityType; return this; }
        public Builder sourceModule(String sourceModule) { this.sourceModule = sourceModule; return this; }
        public Builder relatedEntityId(Long relatedEntityId) { this.relatedEntityId = relatedEntityId; return this; }
        public Builder xpAmount(Integer xpAmount) { this.xpAmount = xpAmount; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public XPTransaction build() {
            return new XPTransaction(id, studentProfile, activityType, sourceModule, relatedEntityId, xpAmount, description, createdAt);
        }
    }
}
