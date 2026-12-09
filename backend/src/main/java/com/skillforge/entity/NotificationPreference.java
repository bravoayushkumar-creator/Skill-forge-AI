package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_preferences")
public class NotificationPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications = true;

    @Column(name = "in_app_notifications", nullable = false)
    private Boolean inAppNotifications = true;

    @Column(name = "career_recommendations", nullable = false)
    private Boolean careerRecommendations = true;

    @Column(name = "learning_reminders", nullable = false)
    private Boolean learningReminders = true;

    @Column(name = "interview_notifications", nullable = false)
    private Boolean interviewNotifications = true;

    @Column(name = "achievement_notifications", nullable = false)
    private Boolean achievementNotifications = true;

    @Column(name = "security_notifications", nullable = false)
    private Boolean securityNotifications = true;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public NotificationPreference() {}

    public NotificationPreference(Long id, User user, Boolean emailNotifications, Boolean inAppNotifications,
                                Boolean careerRecommendations, Boolean learningReminders, Boolean interviewNotifications,
                                Boolean achievementNotifications, Boolean securityNotifications, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.emailNotifications = emailNotifications != null ? emailNotifications : true;
        this.inAppNotifications = inAppNotifications != null ? inAppNotifications : true;
        this.careerRecommendations = careerRecommendations != null ? careerRecommendations : true;
        this.learningReminders = learningReminders != null ? learningReminders : true;
        this.interviewNotifications = interviewNotifications != null ? interviewNotifications : true;
        this.achievementNotifications = achievementNotifications != null ? achievementNotifications : true;
        this.securityNotifications = securityNotifications != null ? securityNotifications : true;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private User user;
        private Boolean emailNotifications = true;
        private Boolean inAppNotifications = true;
        private Boolean careerRecommendations = true;
        private Boolean learningReminders = true;
        private Boolean interviewNotifications = true;
        private Boolean achievementNotifications = true;
        private Boolean securityNotifications = true;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder user(User user) { this.user = user; return this; }
        public Builder emailNotifications(Boolean emailNotifications) { this.emailNotifications = emailNotifications; return this; }
        public Builder inAppNotifications(Boolean inAppNotifications) { this.inAppNotifications = inAppNotifications; return this; }
        public Builder careerRecommendations(Boolean careerRecommendations) { this.careerRecommendations = careerRecommendations; return this; }
        public Builder learningReminders(Boolean learningReminders) { this.learningReminders = learningReminders; return this; }
        public Builder interviewNotifications(Boolean interviewNotifications) { this.interviewNotifications = interviewNotifications; return this; }
        public Builder achievementNotifications(Boolean achievementNotifications) { this.achievementNotifications = achievementNotifications; return this; }
        public Builder securityNotifications(Boolean securityNotifications) { this.securityNotifications = securityNotifications; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public NotificationPreference build() {
            return new NotificationPreference(id, user, emailNotifications, inAppNotifications, careerRecommendations,
                    learningReminders, interviewNotifications, achievementNotifications, securityNotifications, updatedAt);
        }
    }
}
