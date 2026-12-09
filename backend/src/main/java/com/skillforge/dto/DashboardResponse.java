package com.skillforge.dto;

import java.util.List;

public class DashboardResponse {
    private StudentProfileDto student;
    private Integer careerReadiness;
    private List<SkillDto> skills;
    private List<SkillGapDto> skillGaps;
    private List<RoadmapItemDto> roadmap;
    private List<ProjectRecommendationDto> projectRecommendation;
    private List<InterviewSessionDto> interview;
    private List<DailyTargetDto> dailyTargets;
    private Integer consistency;
    private List<AchievementDto> achievements;
    private List<NotificationDto> notifications;
    private List<RecentActivityDto> recentActivity;
    private String profileCompletionStatus;
    private String themePreference;
    private String aiInsight;

    public DashboardResponse() {}

    public DashboardResponse(StudentProfileDto student, Integer careerReadiness, List<SkillDto> skills,
                             List<SkillGapDto> skillGaps, List<RoadmapItemDto> roadmap,
                             List<ProjectRecommendationDto> projectRecommendation, List<InterviewSessionDto> interview,
                             List<DailyTargetDto> dailyTargets, Integer consistency, List<AchievementDto> achievements,
                             List<NotificationDto> notifications, List<RecentActivityDto> recentActivity,
                             String profileCompletionStatus, String themePreference, String aiInsight) {
        this.student = student;
        this.careerReadiness = careerReadiness;
        this.skills = skills;
        this.skillGaps = skillGaps;
        this.roadmap = roadmap;
        this.projectRecommendation = projectRecommendation;
        this.interview = interview;
        this.dailyTargets = dailyTargets;
        this.consistency = consistency;
        this.achievements = achievements;
        this.notifications = notifications;
        this.recentActivity = recentActivity;
        this.profileCompletionStatus = profileCompletionStatus;
        this.themePreference = themePreference;
        this.aiInsight = aiInsight;
    }

    public StudentProfileDto getStudent() { return student; }
    public void setStudent(StudentProfileDto student) { this.student = student; }

    public Integer getCareerReadiness() { return careerReadiness; }
    public void setCareerReadiness(Integer careerReadiness) { this.careerReadiness = careerReadiness; }

    public List<SkillDto> getSkills() { return skills; }
    public void setSkills(List<SkillDto> skills) { this.skills = skills; }

    public List<SkillGapDto> getSkillGaps() { return skillGaps; }
    public void setSkillGaps(List<SkillGapDto> skillGaps) { this.skillGaps = skillGaps; }

    public List<RoadmapItemDto> getRoadmap() { return roadmap; }
    public void setRoadmap(List<RoadmapItemDto> roadmap) { this.roadmap = roadmap; }

    public List<ProjectRecommendationDto> getProjectRecommendation() { return projectRecommendation; }
    public void setProjectRecommendation(List<ProjectRecommendationDto> projectRecommendation) { this.projectRecommendation = projectRecommendation; }

    public List<InterviewSessionDto> getInterview() { return interview; }
    public void setInterview(List<InterviewSessionDto> interview) { this.interview = interview; }

    public List<DailyTargetDto> getDailyTargets() { return dailyTargets; }
    public void setDailyTargets(List<DailyTargetDto> dailyTargets) { this.dailyTargets = dailyTargets; }

    public Integer getConsistency() { return consistency; }
    public void setConsistency(Integer consistency) { this.consistency = consistency; }

    public List<AchievementDto> getAchievements() { return achievements; }
    public void setAchievements(List<AchievementDto> achievements) { this.achievements = achievements; }

    public List<NotificationDto> getNotifications() { return notifications; }
    public void setNotifications(List<NotificationDto> notifications) { this.notifications = notifications; }

    public List<RecentActivityDto> getRecentActivity() { return recentActivity; }
    public void setRecentActivity(List<RecentActivityDto> recentActivity) { this.recentActivity = recentActivity; }

    public String getProfileCompletionStatus() { return profileCompletionStatus; }
    public void setProfileCompletionStatus(String profileCompletionStatus) { this.profileCompletionStatus = profileCompletionStatus; }

    public String getThemePreference() { return themePreference; }
    public void setThemePreference(String themePreference) { this.themePreference = themePreference; }

    public String getAiInsight() { return aiInsight; }
    public void setAiInsight(String aiInsight) { this.aiInsight = aiInsight; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private StudentProfileDto student;
        private Integer careerReadiness;
        private List<SkillDto> skills;
        private List<SkillGapDto> skillGaps;
        private List<RoadmapItemDto> roadmap;
        private List<ProjectRecommendationDto> projectRecommendation;
        private List<InterviewSessionDto> interview;
        private List<DailyTargetDto> dailyTargets;
        private Integer consistency;
        private List<AchievementDto> achievements;
        private List<NotificationDto> notifications;
        private List<RecentActivityDto> recentActivity;
        private String profileCompletionStatus;
        private String themePreference;
        private String aiInsight;

        public Builder student(StudentProfileDto student) { this.student = student; return this; }
        public Builder careerReadiness(Integer careerReadiness) { this.careerReadiness = careerReadiness; return this; }
        public Builder skills(List<SkillDto> skills) { this.skills = skills; return this; }
        public Builder skillGaps(List<SkillGapDto> skillGaps) { this.skillGaps = skillGaps; return this; }
        public Builder roadmap(List<RoadmapItemDto> roadmap) { this.roadmap = roadmap; return this; }
        public Builder projectRecommendation(List<ProjectRecommendationDto> projectRecommendation) { this.projectRecommendation = projectRecommendation; return this; }
        public Builder interview(List<InterviewSessionDto> interview) { this.interview = interview; return this; }
        public Builder dailyTargets(List<DailyTargetDto> dailyTargets) { this.dailyTargets = dailyTargets; return this; }
        public Builder consistency(Integer consistency) { this.consistency = consistency; return this; }
        public Builder achievements(List<AchievementDto> achievements) { this.achievements = achievements; return this; }
        public Builder notifications(List<NotificationDto> notifications) { this.notifications = notifications; return this; }
        public Builder recentActivity(List<RecentActivityDto> recentActivity) { this.recentActivity = recentActivity; return this; }
        public Builder profileCompletionStatus(String profileCompletionStatus) { this.profileCompletionStatus = profileCompletionStatus; return this; }
        public Builder themePreference(String themePreference) { this.themePreference = themePreference; return this; }
        public Builder aiInsight(String aiInsight) { this.aiInsight = aiInsight; return this; }

        public DashboardResponse build() {
            return new DashboardResponse(student, careerReadiness, skills, skillGaps, roadmap, projectRecommendation,
                    interview, dailyTargets, consistency, achievements, notifications, recentActivity,
                    profileCompletionStatus, themePreference, aiInsight);
        }
    }
}
