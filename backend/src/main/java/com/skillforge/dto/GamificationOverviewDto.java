package com.skillforge.dto;

import java.util.List;

public class GamificationOverviewDto {
    private Integer totalXp;
    private Integer level;
    private Integer currentLevelMinXp;
    private Integer nextLevelXp;
    private Double progressPercentage;
    private Integer achievementsCount;
    private Integer totalAchievements;
    private String title;
    private List<XPTransactionDto> recentTransactions;

    public GamificationOverviewDto() {}

    public GamificationOverviewDto(Integer totalXp, Integer level, Integer currentLevelMinXp, Integer nextLevelXp,
                                  Double progressPercentage, Integer achievementsCount, Integer totalAchievements,
                                  String title, List<XPTransactionDto> recentTransactions) {
        this.totalXp = totalXp;
        this.level = level;
        this.currentLevelMinXp = currentLevelMinXp;
        this.nextLevelXp = nextLevelXp;
        this.progressPercentage = progressPercentage;
        this.achievementsCount = achievementsCount;
        this.totalAchievements = totalAchievements;
        this.title = title;
        this.recentTransactions = recentTransactions;
    }

    public Integer getTotalXp() { return totalXp; }
    public void setTotalXp(Integer totalXp) { this.totalXp = totalXp; }

    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }

    public Integer getCurrentLevelMinXp() { return currentLevelMinXp; }
    public void setCurrentLevelMinXp(Integer currentLevelMinXp) { this.currentLevelMinXp = currentLevelMinXp; }

    public Integer getNextLevelXp() { return nextLevelXp; }
    public void setNextLevelXp(Integer nextLevelXp) { this.nextLevelXp = nextLevelXp; }

    public Double getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(Double progressPercentage) { this.progressPercentage = progressPercentage; }

    public Integer getAchievementsCount() { return achievementsCount; }
    public void setAchievementsCount(Integer achievementsCount) { this.achievementsCount = achievementsCount; }

    public Integer getTotalAchievements() { return totalAchievements; }
    public void setTotalAchievements(Integer totalAchievements) { this.totalAchievements = totalAchievements; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<XPTransactionDto> getRecentTransactions() { return recentTransactions; }
    public void setRecentTransactions(List<XPTransactionDto> recentTransactions) { this.recentTransactions = recentTransactions; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Integer totalXp = 0;
        private Integer level = 1;
        private Integer currentLevelMinXp = 0;
        private Integer nextLevelXp = 100;
        private Double progressPercentage = 0.0;
        private Integer achievementsCount = 0;
        private Integer totalAchievements = 0;
        private String title = "Novice Developer";
        private List<XPTransactionDto> recentTransactions;

        public Builder totalXp(Integer totalXp) { this.totalXp = totalXp; return this; }
        public Builder level(Integer level) { this.level = level; return this; }
        public Builder currentLevelMinXp(Integer currentLevelMinXp) { this.currentLevelMinXp = currentLevelMinXp; return this; }
        public Builder nextLevelXp(Integer nextLevelXp) { this.nextLevelXp = nextLevelXp; return this; }
        public Builder progressPercentage(Double progressPercentage) { this.progressPercentage = progressPercentage; return this; }
        public Builder achievementsCount(Integer achievementsCount) { this.achievementsCount = achievementsCount; return this; }
        public Builder totalAchievements(Integer totalAchievements) { this.totalAchievements = totalAchievements; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder recentTransactions(List<XPTransactionDto> recentTransactions) { this.recentTransactions = recentTransactions; return this; }

        public GamificationOverviewDto build() {
            return new GamificationOverviewDto(totalXp, level, currentLevelMinXp, nextLevelXp, progressPercentage, achievementsCount, totalAchievements, title, recentTransactions);
        }
    }
}
