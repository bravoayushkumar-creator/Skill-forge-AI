package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "career_analytics_history")
public class CareerAnalyticsHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "career_readiness_score", nullable = false)
    private Integer careerReadinessScore;

    @Column(name = "skills_score", nullable = false)
    private Integer skillsScore;

    @Column(name = "projects_score", nullable = false)
    private Integer projectsScore;

    @Column(name = "interview_score", nullable = false)
    private Integer interviewScore;

    @Column(name = "consistency_score", nullable = false)
    private Integer consistencyScore;

    @Column(name = "readiness_status", length = 30)
    private String readinessStatus;

    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;

    public CareerAnalyticsHistory() {}

    public CareerAnalyticsHistory(Long id, StudentProfile studentProfile, Integer careerReadinessScore, Integer skillsScore,
                                 Integer projectsScore, Integer interviewScore, Integer consistencyScore, String readinessStatus, LocalDateTime recordedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.careerReadinessScore = careerReadinessScore != null ? careerReadinessScore : 0;
        this.skillsScore = skillsScore != null ? skillsScore : 0;
        this.projectsScore = projectsScore != null ? projectsScore : 0;
        this.interviewScore = interviewScore != null ? interviewScore : 0;
        this.consistencyScore = consistencyScore != null ? consistencyScore : 0;
        this.readinessStatus = readinessStatus;
        this.recordedAt = recordedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public Integer getCareerReadinessScore() { return careerReadinessScore; }
    public void setCareerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; }

    public Integer getSkillsScore() { return skillsScore; }
    public void setSkillsScore(Integer skillsScore) { this.skillsScore = skillsScore; }

    public Integer getProjectsScore() { return projectsScore; }
    public void setProjectsScore(Integer projectsScore) { this.projectsScore = projectsScore; }

    public Integer getInterviewScore() { return interviewScore; }
    public void setInterviewScore(Integer interviewScore) { this.interviewScore = interviewScore; }

    public Integer getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; }

    public String getReadinessStatus() { return readinessStatus; }
    public void setReadinessStatus(String readinessStatus) { this.readinessStatus = readinessStatus; }

    public LocalDateTime getRecordedAt() { return recordedAt; }
    public void setRecordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private Integer careerReadinessScore = 0;
        private Integer skillsScore = 0;
        private Integer projectsScore = 0;
        private Integer interviewScore = 0;
        private Integer consistencyScore = 0;
        private String readinessStatus;
        private LocalDateTime recordedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder careerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; return this; }
        public Builder skillsScore(Integer skillsScore) { this.skillsScore = skillsScore; return this; }
        public Builder projectsScore(Integer projectsScore) { this.projectsScore = projectsScore; return this; }
        public Builder interviewScore(Integer interviewScore) { this.interviewScore = interviewScore; return this; }
        public Builder consistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; return this; }
        public Builder readinessStatus(String readinessStatus) { this.readinessStatus = readinessStatus; return this; }
        public Builder recordedAt(LocalDateTime recordedAt) { this.recordedAt = recordedAt; return this; }

        public CareerAnalyticsHistory build() {
            return new CareerAnalyticsHistory(id, studentProfile, careerReadinessScore, skillsScore, projectsScore, interviewScore, consistencyScore, readinessStatus, recordedAt);
        }
    }
}
