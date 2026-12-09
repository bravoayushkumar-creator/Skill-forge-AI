package com.skillforge.dto;

import java.time.LocalDate;

public class ConsistencyDto {
    private Integer currentStreak;
    private Integer longestStreak;
    private Integer activeDays;
    private Integer eligibleDays;
    private Integer consistencyPercentage;
    private LocalDate lastActiveDate;

    public ConsistencyDto() {}

    public ConsistencyDto(Integer currentStreak, Integer longestStreak, Integer activeDays, Integer eligibleDays, Integer consistencyPercentage, LocalDate lastActiveDate) {
        this.currentStreak = currentStreak;
        this.longestStreak = longestStreak;
        this.activeDays = activeDays;
        this.eligibleDays = eligibleDays;
        this.consistencyPercentage = consistencyPercentage;
        this.lastActiveDate = lastActiveDate;
    }

    public Integer getCurrentStreak() { return currentStreak; }
    public void setCurrentStreak(Integer currentStreak) { this.currentStreak = currentStreak; }

    public Integer getLongestStreak() { return longestStreak; }
    public void setLongestStreak(Integer longestStreak) { this.longestStreak = longestStreak; }

    public Integer getActiveDays() { return activeDays; }
    public void setActiveDays(Integer activeDays) { this.activeDays = activeDays; }

    public Integer getEligibleDays() { return eligibleDays; }
    public void setEligibleDays(Integer eligibleDays) { this.eligibleDays = eligibleDays; }

    public Integer getConsistencyPercentage() { return consistencyPercentage; }
    public void setConsistencyPercentage(Integer consistencyPercentage) { this.consistencyPercentage = consistencyPercentage; }

    public LocalDate getLastActiveDate() { return lastActiveDate; }
    public void setLastActiveDate(LocalDate lastActiveDate) { this.lastActiveDate = lastActiveDate; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer currentStreak;
        private Integer longestStreak;
        private Integer activeDays;
        private Integer eligibleDays;
        private Integer consistencyPercentage;
        private LocalDate lastActiveDate;

        public Builder currentStreak(Integer currentStreak) { this.currentStreak = currentStreak; return this; }
        public Builder longestStreak(Integer longestStreak) { this.longestStreak = longestStreak; return this; }
        public Builder activeDays(Integer activeDays) { this.activeDays = activeDays; return this; }
        public Builder eligibleDays(Integer eligibleDays) { this.eligibleDays = eligibleDays; return this; }
        public Builder consistencyPercentage(Integer consistencyPercentage) { this.consistencyPercentage = consistencyPercentage; return this; }
        public Builder lastActiveDate(LocalDate lastActiveDate) { this.lastActiveDate = lastActiveDate; return this; }

        public ConsistencyDto build() {
            return new ConsistencyDto(currentStreak, longestStreak, activeDays, eligibleDays, consistencyPercentage, lastActiveDate);
        }
    }
}
