package com.skillforge.dto;

import java.time.LocalDate;

public class DailyTargetDto {
    private Long id;
    private String title;
    private String description;
    private String targetType;
    private String category;
    private String sourceModule;
    private String priority;
    private Integer estimatedDuration;
    private String status;
    private LocalDate targetDate;
    private String completionEvidence;

    public DailyTargetDto() {}

    public DailyTargetDto(Long id, String title, String description, String targetType, String category,
                          String sourceModule, String priority, Integer estimatedDuration, String status,
                          LocalDate targetDate, String completionEvidence) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.targetType = targetType;
        this.category = category;
        this.sourceModule = sourceModule;
        this.priority = priority;
        this.estimatedDuration = estimatedDuration;
        this.status = status;
        this.targetDate = targetDate;
        this.completionEvidence = completionEvidence;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public String getCompletionEvidence() { return completionEvidence; }
    public void setCompletionEvidence(String completionEvidence) { this.completionEvidence = completionEvidence; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String title;
        private String description;
        private String targetType;
        private String category;
        private String sourceModule;
        private String priority;
        private Integer estimatedDuration;
        private String status;
        private LocalDate targetDate;
        private String completionEvidence;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder targetType(String targetType) { this.targetType = targetType; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder sourceModule(String sourceModule) { this.sourceModule = sourceModule; return this; }
        public Builder priority(String priority) { this.priority = priority; return this; }
        public Builder estimatedDuration(Integer estimatedDuration) { this.estimatedDuration = estimatedDuration; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder targetDate(LocalDate targetDate) { this.targetDate = targetDate; return this; }
        public Builder completionEvidence(String completionEvidence) { this.completionEvidence = completionEvidence; return this; }

        public DailyTargetDto build() {
            return new DailyTargetDto(id, title, description, targetType, category, sourceModule, priority,
                    estimatedDuration, status, targetDate, completionEvidence);
        }
    }
}
