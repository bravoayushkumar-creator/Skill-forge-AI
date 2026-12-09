package com.skillforge.dto;

public class CareerAnalyticsSummaryDto {
    private Integer careerReadinessScore;
    private String readinessStatus;
    private Double readinessTrend;
    private String readinessTrendStatus;
    private Integer skillsScore;
    private Integer projectsScore;
    private Integer interviewScore;
    private Integer consistencyScore;
    private Integer totalSnapshots;
    private String latestSnapshotDate;

    public CareerAnalyticsSummaryDto() {}

    public CareerAnalyticsSummaryDto(Integer careerReadinessScore, String readinessStatus, Double readinessTrend,
                                    String readinessTrendStatus, Integer skillsScore, Integer projectsScore,
                                    Integer interviewScore, Integer consistencyScore, Integer totalSnapshots,
                                    String latestSnapshotDate) {
        this.careerReadinessScore = careerReadinessScore;
        this.readinessStatus = readinessStatus;
        this.readinessTrend = readinessTrend;
        this.readinessTrendStatus = readinessTrendStatus;
        this.skillsScore = skillsScore;
        this.projectsScore = projectsScore;
        this.interviewScore = interviewScore;
        this.consistencyScore = consistencyScore;
        this.totalSnapshots = totalSnapshots;
        this.latestSnapshotDate = latestSnapshotDate;
    }

    public Integer getCareerReadinessScore() { return careerReadinessScore; }
    public void setCareerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; }

    public String getReadinessStatus() { return readinessStatus; }
    public void setReadinessStatus(String readinessStatus) { this.readinessStatus = readinessStatus; }

    public Double getReadinessTrend() { return readinessTrend; }
    public void setReadinessTrend(Double readinessTrend) { this.readinessTrend = readinessTrend; }

    public String getReadinessTrendStatus() { return readinessTrendStatus; }
    public void setReadinessTrendStatus(String readinessTrendStatus) { this.readinessTrendStatus = readinessTrendStatus; }

    public Integer getSkillsScore() { return skillsScore; }
    public void setSkillsScore(Integer skillsScore) { this.skillsScore = skillsScore; }

    public Integer getProjectsScore() { return projectsScore; }
    public void setProjectsScore(Integer projectsScore) { this.projectsScore = projectsScore; }

    public Integer getInterviewScore() { return interviewScore; }
    public void setInterviewScore(Integer interviewScore) { this.interviewScore = interviewScore; }

    public Integer getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; }

    public Integer getTotalSnapshots() { return totalSnapshots; }
    public void setTotalSnapshots(Integer totalSnapshots) { this.totalSnapshots = totalSnapshots; }

    public String getLatestSnapshotDate() { return latestSnapshotDate; }
    public void setLatestSnapshotDate(String latestSnapshotDate) { this.latestSnapshotDate = latestSnapshotDate; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Integer careerReadinessScore = 0;
        private String readinessStatus = "BEGINNER";
        private Double readinessTrend = 0.0;
        private String readinessTrendStatus = "INSUFFICIENT_DATA";
        private Integer skillsScore = 0;
        private Integer projectsScore = 0;
        private Integer interviewScore = 0;
        private Integer consistencyScore = 0;
        private Integer totalSnapshots = 0;
        private String latestSnapshotDate;

        public Builder careerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; return this; }
        public Builder readinessStatus(String readinessStatus) { this.readinessStatus = readinessStatus; return this; }
        public Builder readinessTrend(Double readinessTrend) { this.readinessTrend = readinessTrend; return this; }
        public Builder readinessTrendStatus(String readinessTrendStatus) { this.readinessTrendStatus = readinessTrendStatus; return this; }
        public Builder skillsScore(Integer skillsScore) { this.skillsScore = skillsScore; return this; }
        public Builder projectsScore(Integer projectsScore) { this.projectsScore = projectsScore; return this; }
        public Builder interviewScore(Integer interviewScore) { this.interviewScore = interviewScore; return this; }
        public Builder consistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; return this; }
        public Builder totalSnapshots(Integer totalSnapshots) { this.totalSnapshots = totalSnapshots; return this; }
        public Builder latestSnapshotDate(String latestSnapshotDate) { this.latestSnapshotDate = latestSnapshotDate; return this; }

        public CareerAnalyticsSummaryDto build() {
            return new CareerAnalyticsSummaryDto(careerReadinessScore, readinessStatus, readinessTrend, readinessTrendStatus, skillsScore, projectsScore, interviewScore, consistencyScore, totalSnapshots, latestSnapshotDate);
        }
    }
}
