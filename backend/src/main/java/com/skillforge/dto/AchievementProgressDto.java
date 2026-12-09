package com.skillforge.dto;

public class AchievementProgressDto {
    private String code;
    private String title;
    private String description;
    private Integer currentMetric;
    private Integer targetMetric;
    private Double progressPercentage;
    private Boolean unlocked;
    private Integer xpReward;
    private String badgeIconUrl;

    public AchievementProgressDto() {}

    public AchievementProgressDto(String code, String title, String description, Integer currentMetric,
                                  Integer targetMetric, Double progressPercentage, Boolean unlocked,
                                  Integer xpReward, String badgeIconUrl) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.currentMetric = currentMetric;
        this.targetMetric = targetMetric;
        this.progressPercentage = progressPercentage;
        this.unlocked = unlocked;
        this.xpReward = xpReward;
        this.badgeIconUrl = badgeIconUrl;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getCurrentMetric() { return currentMetric; }
    public void setCurrentMetric(Integer currentMetric) { this.currentMetric = currentMetric; }

    public Integer getTargetMetric() { return targetMetric; }
    public void setTargetMetric(Integer targetMetric) { this.targetMetric = targetMetric; }

    public Double getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(Double progressPercentage) { this.progressPercentage = progressPercentage; }

    public Boolean getUnlocked() { return unlocked; }
    public void setUnlocked(Boolean unlocked) { this.unlocked = unlocked; }

    public Integer getXpReward() { return xpReward; }
    public void setXpReward(Integer xpReward) { this.xpReward = xpReward; }

    public String getBadgeIconUrl() { return badgeIconUrl; }
    public void setBadgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String code;
        private String title;
        private String description;
        private Integer currentMetric = 0;
        private Integer targetMetric = 1;
        private Double progressPercentage = 0.0;
        private Boolean unlocked = false;
        private Integer xpReward = 0;
        private String badgeIconUrl;

        public Builder code(String code) { this.code = code; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder currentMetric(Integer currentMetric) { this.currentMetric = currentMetric; return this; }
        public Builder targetMetric(Integer targetMetric) { this.targetMetric = targetMetric; return this; }
        public Builder progressPercentage(Double progressPercentage) { this.progressPercentage = progressPercentage; return this; }
        public Builder unlocked(Boolean unlocked) { this.unlocked = unlocked; return this; }
        public Builder xpReward(Integer xpReward) { this.xpReward = xpReward; return this; }
        public Builder badgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; return this; }

        public AchievementProgressDto build() {
            return new AchievementProgressDto(code, title, description, currentMetric, targetMetric, progressPercentage, unlocked, xpReward, badgeIconUrl);
        }
    }
}
