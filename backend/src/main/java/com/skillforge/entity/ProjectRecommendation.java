package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "project_recommendations")
public class ProjectRecommendation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false, length = 30)
    private String difficulty;

    @Column(name = "estimated_duration_hours")
    private Double estimatedDurationHours;

    @Column(length = 255)
    private String technologies;

    @Column(name = "skills_strengthened", length = 500)
    private String skillsStrengthened;

    @Column(name = "why_recommended", length = 1000)
    private String whyRecommended;

    @Column(name = "expected_portfolio_value", length = 1000)
    private String expectedPortfolioValue;

    @Column(nullable = false)
    private Boolean completed = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProjectRecommendation() {}

    public ProjectRecommendation(Long id, StudentProfile studentProfile, String title, String description,
                                 String difficulty, Double estimatedDurationHours, String technologies,
                                 String skillsStrengthened, String whyRecommended, String expectedPortfolioValue,
                                 Boolean completed, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.estimatedDurationHours = estimatedDurationHours;
        this.technologies = technologies;
        this.skillsStrengthened = skillsStrengthened;
        this.whyRecommended = whyRecommended;
        this.expectedPortfolioValue = expectedPortfolioValue;
        this.completed = completed != null ? completed : false;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Double getEstimatedDurationHours() { return estimatedDurationHours; }
    public void setEstimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; }

    public String getTechnologies() { return technologies; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }

    public String getSkillsStrengthened() { return skillsStrengthened; }
    public void setSkillsStrengthened(String skillsStrengthened) { this.skillsStrengthened = skillsStrengthened; }

    public String getWhyRecommended() { return whyRecommended; }
    public void setWhyRecommended(String whyRecommended) { this.whyRecommended = whyRecommended; }

    public String getExpectedPortfolioValue() { return expectedPortfolioValue; }
    public void setExpectedPortfolioValue(String expectedPortfolioValue) { this.expectedPortfolioValue = expectedPortfolioValue; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private String title;
        private String description;
        private String difficulty;
        private Double estimatedDurationHours;
        private String technologies;
        private String skillsStrengthened;
        private String whyRecommended;
        private String expectedPortfolioValue;
        private Boolean completed = false;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder estimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; return this; }
        public Builder technologies(String technologies) { this.technologies = technologies; return this; }
        public Builder skillsStrengthened(String skillsStrengthened) { this.skillsStrengthened = skillsStrengthened; return this; }
        public Builder whyRecommended(String whyRecommended) { this.whyRecommended = whyRecommended; return this; }
        public Builder expectedPortfolioValue(String expectedPortfolioValue) { this.expectedPortfolioValue = expectedPortfolioValue; return this; }
        public Builder completed(Boolean completed) { this.completed = completed; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public ProjectRecommendation build() {
            return new ProjectRecommendation(id, studentProfile, title, description, difficulty, estimatedDurationHours,
                    technologies, skillsStrengthened, whyRecommended, expectedPortfolioValue, completed, createdAt, updatedAt);
        }
    }
}
