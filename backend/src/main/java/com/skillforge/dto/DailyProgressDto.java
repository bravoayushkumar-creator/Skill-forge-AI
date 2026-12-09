package com.skillforge.dto;

public class DailyProgressDto {
    private Integer totalTargets;
    private Integer completedTargets;
    private Integer pendingTargets;
    private Integer skippedTargets;
    private Integer completionPercentage;

    public DailyProgressDto() {}

    public DailyProgressDto(Integer totalTargets, Integer completedTargets, Integer pendingTargets, Integer skippedTargets, Integer completionPercentage) {
        this.totalTargets = totalTargets;
        this.completedTargets = completedTargets;
        this.pendingTargets = pendingTargets;
        this.skippedTargets = skippedTargets;
        this.completionPercentage = completionPercentage;
    }

    public Integer getTotalTargets() { return totalTargets; }
    public void setTotalTargets(Integer totalTargets) { this.totalTargets = totalTargets; }

    public Integer getCompletedTargets() { return completedTargets; }
    public void setCompletedTargets(Integer completedTargets) { this.completedTargets = completedTargets; }

    public Integer getPendingTargets() { return pendingTargets; }
    public void setPendingTargets(Integer pendingTargets) { this.pendingTargets = pendingTargets; }

    public Integer getSkippedTargets() { return skippedTargets; }
    public void setSkippedTargets(Integer skippedTargets) { this.skippedTargets = skippedTargets; }

    public Integer getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(Integer completionPercentage) { this.completionPercentage = completionPercentage; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer totalTargets;
        private Integer completedTargets;
        private Integer pendingTargets;
        private Integer skippedTargets;
        private Integer completionPercentage;

        public Builder totalTargets(Integer totalTargets) { this.totalTargets = totalTargets; return this; }
        public Builder completedTargets(Integer completedTargets) { this.completedTargets = completedTargets; return this; }
        public Builder pendingTargets(Integer pendingTargets) { this.pendingTargets = pendingTargets; return this; }
        public Builder skippedTargets(Integer skippedTargets) { this.skippedTargets = skippedTargets; return this; }
        public Builder completionPercentage(Integer completionPercentage) { this.completionPercentage = completionPercentage; return this; }

        public DailyProgressDto build() {
            return new DailyProgressDto(totalTargets, completedTargets, pendingTargets, skippedTargets, completionPercentage);
        }
    }
}
