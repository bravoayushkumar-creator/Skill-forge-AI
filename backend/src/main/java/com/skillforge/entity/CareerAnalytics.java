package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "career_analytics")
public class CareerAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false, unique = true)
    private StudentProfile studentProfile;

    @Column(name = "career_readiness_score", nullable = false)
    private Integer careerReadinessScore = 0;

    @Column(name = "skills_score", nullable = false)
    private Integer skillsScore = 0;

    @Column(name = "projects_score", nullable = false)
    private Integer projectsScore = 0;

    @Column(name = "interview_score", nullable = false)
    private Integer interviewScore = 0;

    @Column(name = "consistency_score", nullable = false)
    private Integer consistencyScore = 0;

    @Column(name = "history_json", columnDefinition = "TEXT")
    private String historyJson;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public CareerAnalytics() {}

    public CareerAnalytics(Long id, StudentProfile studentProfile, Integer careerReadinessScore, Integer skillsScore,
                           Integer projectsScore, Integer interviewScore, Integer consistencyScore,
                           String historyJson, LocalDateTime updatedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.careerReadinessScore = careerReadinessScore != null ? careerReadinessScore : 0;
        this.skillsScore = skillsScore != null ? skillsScore : 0;
        this.projectsScore = projectsScore != null ? projectsScore : 0;
        this.interviewScore = interviewScore != null ? interviewScore : 0;
        this.consistencyScore = consistencyScore != null ? consistencyScore : 0;
        this.historyJson = historyJson;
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

    public String getHistoryJson() { return historyJson; }
    public void setHistoryJson(String historyJson) { this.historyJson = historyJson; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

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
        private String historyJson;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder careerReadinessScore(Integer careerReadinessScore) { this.careerReadinessScore = careerReadinessScore; return this; }
        public Builder skillsScore(Integer skillsScore) { this.skillsScore = skillsScore; return this; }
        public Builder projectsScore(Integer projectsScore) { this.projectsScore = projectsScore; return this; }
        public Builder interviewScore(Integer interviewScore) { this.interviewScore = interviewScore; return this; }
        public Builder consistencyScore(Integer consistencyScore) { this.consistencyScore = consistencyScore; return this; }
        public Builder historyJson(String historyJson) { this.historyJson = historyJson; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public CareerAnalytics build() {
            return new CareerAnalytics(id, studentProfile, careerReadinessScore, skillsScore, projectsScore, interviewScore, consistencyScore, historyJson, updatedAt);
        }
    }
}
