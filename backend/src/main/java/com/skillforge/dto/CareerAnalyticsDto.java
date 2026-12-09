package com.skillforge.dto;

import java.util.List;
import java.util.Map;

public class CareerAnalyticsDto {
    private Integer careerReadinessScore;
    private String readinessStatus;
    private Integer skillsScore;
    private Integer projectsScore;
    private Integer interviewScore;
    private Integer consistencyScore;
    private List<Map<String, Object>> history;

    public CareerAnalyticsDto() {}

    public CareerAnalyticsDto(Integer careerReadinessScore, String readinessStatus, Integer skillsScore,
                              Integer projectsScore, Integer interviewScore, Integer consistencyScore,
                              List<Map<String, Object>> history) {
        this.careerReadinessScore = careerReadinessScore;
        this.readinessStatus = readinessStatus;
        this.skillsScore = skillsScore;
        this.projectsScore = projectsScore;
        this.interviewScore = interviewScore;
        this.consistencyScore = consistencyScore;
        this.history = history;
    }

    public Integer getCareerReadinessScore() { return careerReadinessScore; }
    public void setCareerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; }

    public String getReadinessStatus() { return readinessStatus; }
    public void setReadinessStatus(String readinessStatus) { this.readinessStatus = readinessStatus; }

    public Integer getSkillsScore() { return skillsScore; }
    public void setSkillsScore(Integer skillsScore) { this.skillsScore = skillsScore; }

    public Integer getProjectsScore() { return projectsScore; }
    public void setProjectsScore(Integer projectsScore) { this.projectsScore = projectsScore; }

    public Integer getInterviewScore() { return interviewScore; }
    public void setInterviewScore(Integer interviewScore) { this.interviewScore = interviewScore; }

    public Integer getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; }

    public List<Map<String, Object>> getHistory() { return history; }
    public void setHistory(List<Map<String, Object>> history) { this.history = history; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer careerReadinessScore;
        private String readinessStatus;
        private Integer skillsScore;
        private Integer projectsScore;
        private Integer interviewScore;
        private Integer consistencyScore;
        private List<Map<String, Object>> history;

        public Builder careerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; return this; }
        public Builder readinessStatus(String readinessStatus) { this.readinessStatus = readinessStatus; return this; }
        public Builder skillsScore(Integer skillsScore) { this.skillsScore = skillsScore; return this; }
        public Builder projectsScore(Integer projectsScore) { this.projectsScore = projectsScore; return this; }
        public Builder interviewScore(Integer interviewScore) { this.interviewScore = interviewScore; return this; }
        public Builder consistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; return this; }
        public Builder history(List<Map<String, Object>> history) { this.history = history; return this; }

        public CareerAnalyticsDto build() {
            return new CareerAnalyticsDto(careerReadinessScore, readinessStatus, skillsScore, projectsScore, interviewScore, consistencyScore, history);
        }
    }
}
