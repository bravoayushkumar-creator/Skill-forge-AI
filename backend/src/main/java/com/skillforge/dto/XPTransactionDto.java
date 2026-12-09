package com.skillforge.dto;

import java.time.LocalDateTime;

public class XPTransactionDto {
    private Long id;
    private String activityType;
    private String sourceModule;
    private Long relatedEntityId;
    private Integer xpAmount;
    private String description;
    private LocalDateTime createdAt;

    public XPTransactionDto() {}

    public XPTransactionDto(Long id, String activityType, String sourceModule, Long relatedEntityId,
                            Integer xpAmount, String description, LocalDateTime createdAt) {
        this.id = id;
        this.activityType = activityType;
        this.sourceModule = sourceModule;
        this.relatedEntityId = relatedEntityId;
        this.xpAmount = xpAmount;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
        private String activityType;
        private String sourceModule;
        private Long relatedEntityId;
        private Integer xpAmount;
        private String description;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder activityType(String activityType) { this.activityType = activityType; return this; }
        public Builder sourceModule(String sourceModule) { this.sourceModule = sourceModule; return this; }
        public Builder relatedEntityId(Long relatedEntityId) { this.relatedEntityId = relatedEntityId; return this; }
        public Builder xpAmount(Integer xpAmount) { this.xpAmount = xpAmount; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public XPTransactionDto build() {
            return new XPTransactionDto(id, activityType, sourceModule, relatedEntityId, xpAmount, description, createdAt);
        }
    }
}
