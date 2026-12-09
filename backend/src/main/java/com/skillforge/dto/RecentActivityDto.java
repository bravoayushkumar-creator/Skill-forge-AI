package com.skillforge.dto;

import java.time.LocalDateTime;

public class RecentActivityDto {
    private String type;
    private String description;
    private LocalDateTime timestamp;
    private Integer xpEarned;

    public RecentActivityDto() {}

    public RecentActivityDto(String type, String description, LocalDateTime timestamp, Integer xpEarned) {
        this.type = type;
        this.description = description;
        this.timestamp = timestamp;
        this.xpEarned = xpEarned;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Integer getXpEarned() { return xpEarned; }
    public void setXpEarned(Integer xpEarned) { this.xpEarned = xpEarned; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String type;
        private String description;
        private LocalDateTime timestamp;
        private Integer xpEarned;

        public Builder type(String type) { this.type = type; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }
        public Builder xpEarned(Integer xpEarned) { this.xpEarned = xpEarned; return this; }

        public RecentActivityDto build() {
            return new RecentActivityDto(type, description, timestamp, xpEarned);
        }
    }
}
