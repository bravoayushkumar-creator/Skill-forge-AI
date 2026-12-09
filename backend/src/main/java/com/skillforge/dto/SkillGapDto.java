package com.skillforge.dto;

public class SkillGapDto {
    private String skillName;
    private String currentProficiency;
    private String requiredProficiency;
    private String gapSeverity;
    private String priority;
    private String reason;
    private String recommendedAction;

    public SkillGapDto() {}

    public SkillGapDto(String skillName, String currentProficiency, String requiredProficiency, String gapSeverity,
                       String priority, String reason, String recommendedAction) {
        this.skillName = skillName;
        this.currentProficiency = currentProficiency;
        this.requiredProficiency = requiredProficiency;
        this.gapSeverity = gapSeverity;
        this.priority = priority;
        this.reason = reason;
        this.recommendedAction = recommendedAction;
    }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getCurrentProficiency() { return currentProficiency; }
    public void setCurrentProficiency(String currentProficiency) { this.currentProficiency = currentProficiency; }

    public String getRequiredProficiency() { return requiredProficiency; }
    public void setRequiredProficiency(String requiredProficiency) { this.requiredProficiency = requiredProficiency; }

    public String getGapSeverity() { return gapSeverity; }
    public void setGapSeverity(String gapSeverity) { this.gapSeverity = gapSeverity; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String skillName;
        private String currentProficiency;
        private String requiredProficiency;
        private String gapSeverity;
        private String priority;
        private String reason;
        private String recommendedAction;

        public Builder skillName(String skillName) { this.skillName = skillName; return this; }
        public Builder currentProficiency(String currentProficiency) { this.currentProficiency = currentProficiency; return this; }
        public Builder requiredProficiency(String requiredProficiency) { this.requiredProficiency = requiredProficiency; return this; }
        public Builder gapSeverity(String gapSeverity) { this.gapSeverity = gapSeverity; return this; }
        public Builder priority(String priority) { this.priority = priority; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder recommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; return this; }

        public SkillGapDto build() {
            return new SkillGapDto(skillName, currentProficiency, requiredProficiency, gapSeverity, priority, reason, recommendedAction);
        }
    }
}
