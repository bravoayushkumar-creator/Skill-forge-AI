package com.skillforge.dto;

import java.util.List;

public class RoadmapItemDto {
    private Long id;
    private String skillName;
    private String title;
    private String description;
    private String priority;
    private String difficulty;
    private Double estimatedDurationHours;
    private String status;
    private Integer orderIndex;
    private List<LearningResourceDto> resources;

    public RoadmapItemDto() {}

    public RoadmapItemDto(Long id, String skillName, String title, String description, String priority,
                          String difficulty, Double estimatedDurationHours, String status, Integer orderIndex,
                          List<LearningResourceDto> resources) {
        this.id = id;
        this.skillName = skillName;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.difficulty = difficulty;
        this.estimatedDurationHours = estimatedDurationHours;
        this.status = status;
        this.orderIndex = orderIndex;
        this.resources = resources;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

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

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }

    public List<LearningResourceDto> getResources() { return resources; }
    public void setResources(List<LearningResourceDto> resources) { this.resources = resources; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String skillName;
        private String title;
        private String description;
        private String priority;
        private String difficulty;
        private Double estimatedDurationHours;
        private String status;
        private Integer orderIndex;
        private List<LearningResourceDto> resources;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder skillName(String skillName) { this.skillName = skillName; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder priority(String priority) { this.priority = priority; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder estimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder orderIndex(Integer orderIndex) { this.orderIndex = orderIndex; return this; }
        public Builder resources(List<LearningResourceDto> resources) { this.resources = resources; return this; }

        public RoadmapItemDto build() {
            return new RoadmapItemDto(id, skillName, title, description, priority, difficulty, estimatedDurationHours, status, orderIndex, resources);
        }
    }
}
