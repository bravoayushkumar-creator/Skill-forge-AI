package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_targets")
public class DailyTarget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "target_type", length = 50)
    private String targetType;

    @Column(length = 50)
    private String category;

    @Column(name = "source_module", length = 50)
    private String sourceModule;

    @Column(length = 20)
    private String priority = "MEDIUM";

    @Column(name = "estimated_duration_minutes")
    private Integer estimatedDuration;

    @Column(nullable = false, length = 20)
    private String status = "NOT_STARTED";

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "completion_evidence", columnDefinition = "TEXT")
    private String completionEvidence;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public DailyTarget() {}

    public DailyTarget(Long id, StudentProfile studentProfile, String title, String description, String targetType,
                       String category, String sourceModule, String priority, Integer estimatedDuration, String status,
                       LocalDate targetDate, LocalDateTime completedAt, String completionEvidence, LocalDateTime createdAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.title = title;
        this.description = description;
        this.targetType = targetType;
        this.category = category;
        this.sourceModule = sourceModule;
        this.priority = priority != null ? priority : "MEDIUM";
        this.estimatedDuration = estimatedDuration;
        this.status = status != null ? status : "NOT_STARTED";
        this.targetDate = targetDate;
        this.completedAt = completedAt;
        this.completionEvidence = completionEvidence;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getSourceModule() { return sourceModule; }
    public void setSourceModule(String sourceModule) { this.sourceModule = sourceModule; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Integer getEstimatedDuration() { return estimatedDuration; }
    public void setEstimatedDuration(Integer estimatedDuration) { this.estimatedDuration = estimatedDuration; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    public String getCompletionEvidence() { return completionEvidence; }
    public void setCompletionEvidence(String completionEvidence) { this.completionEvidence = completionEvidence; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private String title;
        private String description;
        private String targetType;
        private String category;
        private String sourceModule;
        private String priority = "MEDIUM";
        private Integer estimatedDuration;
        private String status = "NOT_STARTED";
        private LocalDate targetDate;
        private LocalDateTime completedAt;
        private String completionEvidence;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder targetType(String targetType) { this.targetType = targetType; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder sourceModule(String sourceModule) { this.sourceModule = sourceModule; return this; }
        public Builder priority(String priority) { this.priority = priority; return this; }
        public Builder estimatedDuration(Integer estimatedDuration) { this.estimatedDuration = estimatedDuration; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder targetDate(LocalDate targetDate) { this.targetDate = targetDate; return this; }
        public Builder completedAt(LocalDateTime completedAt) { this.completedAt = completedAt; return this; }
        public Builder completionEvidence(String completionEvidence) { this.completionEvidence = completionEvidence; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public DailyTarget build() {
            return new DailyTarget(id, studentProfile, title, description, targetType, category, sourceModule,
                    priority, estimatedDuration, status, targetDate, completedAt, completionEvidence, createdAt);
        }
    }
}
