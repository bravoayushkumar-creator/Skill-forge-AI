package com.skillforge.dto;

public class NotificationPreferenceDto {
    private Boolean emailNotifications;
    private Boolean inAppNotifications;
    private Boolean careerRecommendations;
    private Boolean learningReminders;
    private Boolean interviewNotifications;
    private Boolean achievementNotifications;
    private Boolean securityNotifications;

    public NotificationPreferenceDto() {}

    public NotificationPreferenceDto(Boolean emailNotifications, Boolean inAppNotifications, Boolean careerRecommendations,
                                   Boolean learningReminders, Boolean interviewNotifications, Boolean achievementNotifications,
                                   Boolean securityNotifications) {
        this.emailNotifications = emailNotifications;
        this.inAppNotifications = inAppNotifications;
        this.careerRecommendations = careerRecommendations;
        this.learningReminders = learningReminders;
        this.interviewNotifications = interviewNotifications;
        this.achievementNotifications = achievementNotifications;
        this.securityNotifications = securityNotifications;
    }

    public Boolean getEmailNotifications() { return emailNotifications; }
    public void setEmailNotifications(Boolean emailNotifications) { this.emailNotifications = emailNotifications; }

    public Boolean getInAppNotifications() { return inAppNotifications; }
    public void setInAppNotifications(Boolean inAppNotifications) { this.inAppNotifications = inAppNotifications; }

    public Boolean getCareerRecommendations() { return careerRecommendations; }
    public void setCareerRecommendations(Boolean careerRecommendations) { this.careerRecommendations = careerRecommendations; }

    public Boolean getLearningReminders() { return learningReminders; }
    public void setLearningReminders(Boolean learningReminders) { this.learningReminders = learningReminders; }

    public Boolean getInterviewNotifications() { return interviewNotifications; }
    public void setInterviewNotifications(Boolean interviewNotifications) { this.interviewNotifications = interviewNotifications; }

    public Boolean getAchievementNotifications() { return achievementNotifications; }
    public void setAchievementNotifications(Boolean achievementNotifications) { this.achievementNotifications = achievementNotifications; }

    public Boolean getSecurityNotifications() { return securityNotifications; }
    public void setSecurityNotifications(Boolean securityNotifications) { this.securityNotifications = securityNotifications; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Boolean emailNotifications;
        private Boolean inAppNotifications;
        private Boolean careerRecommendations;
        private Boolean learningReminders;
        private Boolean interviewNotifications;
        private Boolean achievementNotifications;
        private Boolean securityNotifications;

        public Builder emailNotifications(Boolean emailNotifications) { this.emailNotifications = emailNotifications; return this; }
        public Builder inAppNotifications(Boolean inAppNotifications) { this.inAppNotifications = inAppNotifications; return this; }
        public Builder careerRecommendations(Boolean careerRecommendations) { this.careerRecommendations = careerRecommendations; return this; }
        public Builder learningReminders(Boolean learningReminders) { this.learningReminders = learningReminders; return this; }
        public Builder interviewNotifications(Boolean interviewNotifications) { this.interviewNotifications = interviewNotifications; return this; }
        public Builder achievementNotifications(Boolean achievementNotifications) { this.achievementNotifications = achievementNotifications; return this; }
        public Builder securityNotifications(Boolean securityNotifications) { this.securityNotifications = securityNotifications; return this; }

        public NotificationPreferenceDto build() {
            return new NotificationPreferenceDto(emailNotifications, inAppNotifications, careerRecommendations,
                    learningReminders, interviewNotifications, achievementNotifications, securityNotifications);
        }
    }
}
