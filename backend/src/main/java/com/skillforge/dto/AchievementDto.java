package com.skillforge.dto;

import java.time.LocalDateTime;

public class AchievementDto {
    private String code;
    private String title;
    private String description;
    private Integer xpReward;
    private String badgeIconUrl;
    private Boolean unlocked;
    private LocalDateTime unlockedAt;

    public AchievementDto() {}

    public AchievementDto(String code, String title, String description, Integer xpReward, String badgeIconUrl, Boolean unlocked, LocalDateTime unlockedAt) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.xpReward = xpReward;
        this.badgeIconUrl = badgeIconUrl;
        this.unlocked = unlocked;
        this.unlockedAt = unlockedAt;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getXpReward() { return xpReward; }
    public void setXpReward(Integer xpReward) { this.xpReward = xpReward; }

    public String getBadgeIconUrl() { return badgeIconUrl; }
    public void setBadgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; }

    public Boolean getUnlocked() { return unlocked; }
    public void setUnlocked(Boolean unlocked) { this.unlocked = unlocked; }

    public LocalDateTime getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(LocalDateTime unlockedAt) { this.unlockedAt = unlockedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String code;
        private String title;
        private String description;
        private Integer xpReward;
        private String badgeIconUrl;
        private Boolean unlocked;
        private LocalDateTime unlockedAt;

        public Builder code(String code) { this.code = code; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder xpReward(Integer xpReward) { this.xpReward = xpReward; return this; }
        public Builder badgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; return this; }
        public Builder unlocked(Boolean unlocked) { this.unlocked = unlocked; return this; }
        public Builder unlockedAt(LocalDateTime unlockedAt) { this.unlockedAt = unlockedAt; return this; }

        public AchievementDto build() {
            return new AchievementDto(code, title, description, xpReward, badgeIconUrl, unlocked, unlockedAt);
        }
    }
}
