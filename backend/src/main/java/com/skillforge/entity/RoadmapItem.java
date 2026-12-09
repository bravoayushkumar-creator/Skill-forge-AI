package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "roadmap_items")
public class RoadmapItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learning_roadmap_id", nullable = false)
    private LearningRoadmap learningRoadmap;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column(nullable = false, length = 20)
    private String difficulty;

    @Column(name = "estimated_duration_hours")
    private Double estimatedDurationHours;

    @Column(length = 500)
    private String prerequisites;

    @Column(nullable = false, length = 30)
    private String status = "NOT_STARTED";

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public RoadmapItem() {}

    public RoadmapItem(Long id, LearningRoadmap learningRoadmap, Skill skill, String title, String description,
                       String priority, String difficulty, Double estimatedDurationHours, String prerequisites,
                       String status, Integer orderIndex, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.learningRoadmap = learningRoadmap;
        this.skill = skill;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.difficulty = difficulty;
        this.estimatedDurationHours = estimatedDurationHours;
        this.prerequisites = prerequisites;
        this.status = status != null ? status : "NOT_STARTED";
        this.orderIndex = orderIndex;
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

    public LearningRoadmap getLearningRoadmap() { return learningRoadmap; }
    public void setLearningRoadmap(LearningRoadmap learningRoadmap) { this.learningRoadmap = learningRoadmap; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Double getEstimatedDurationHours() { return estimatedDurationHours; }
    public void setEstimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; }

    public String getPrerequisites() { return prerequisites; }
    public void setPrerequisites(String prerequisites) { this.prerequisites = prerequisites; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private LearningRoadmap learningRoadmap;
        private Skill skill;
        private String title;
        private String description;
        private String priority;
        private String difficulty;
        private Double estimatedDurationHours;
        private String prerequisites;
        private String status = "NOT_STARTED";
        private Integer orderIndex;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder learningRoadmap(LearningRoadmap learningRoadmap) { this.learningRoadmap = learningRoadmap; return this; }
        public Builder skill(Skill skill) { this.skill = skill; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder priority(String priority) { this.priority = priority; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder estimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; return this; }
        public Builder prerequisites(String prerequisites) { this.prerequisites = prerequisites; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder orderIndex(Integer orderIndex) { this.orderIndex = orderIndex; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public RoadmapItem build() {
            return new RoadmapItem(id, learningRoadmap, skill, title, description, priority, difficulty,
                    estimatedDurationHours, prerequisites, status, orderIndex, createdAt, updatedAt);
        }
    }
}
