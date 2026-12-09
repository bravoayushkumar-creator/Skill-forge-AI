package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "github_profiles")
public class GitHubProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false, unique = true)
    private StudentProfile studentProfile;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(name = "public_repos_count")
    private Integer publicReposCount = 0;

    @Column(name = "total_stars")
    private Integer totalStars = 0;

    @Column(name = "total_forks")
    private Integer totalForks = 0;

    @Column(name = "languages_distribution", columnDefinition = "TEXT")
    private String languagesDistribution;

    @Column(name = "code_quality_score")
    private Integer codeQualityScore = 75;

    @Column(name = "recruiter_readiness_score")
    private Integer recruiterReadinessScore = 70;

    @Column(name = "last_analyzed_at")
    private LocalDateTime lastAnalyzedAt;

    @Column(length = 20)
    private String status = "PENDING";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public GitHubProfile() {}

    public GitHubProfile(Long id, StudentProfile studentProfile, String username, Integer publicReposCount,
                         Integer totalStars, Integer totalForks, String languagesDistribution, Integer codeQualityScore,
                         Integer recruiterReadinessScore, LocalDateTime lastAnalyzedAt, String status,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.username = username;
        this.publicReposCount = publicReposCount != null ? publicReposCount : 0;
        this.totalStars = totalStars != null ? totalStars : 0;
        this.totalForks = totalForks != null ? totalForks : 0;
        this.languagesDistribution = languagesDistribution;
        this.codeQualityScore = codeQualityScore != null ? codeQualityScore : 75;
        this.recruiterReadinessScore = recruiterReadinessScore != null ? recruiterReadinessScore : 70;
        this.lastAnalyzedAt = lastAnalyzedAt;
        this.status = status != null ? status : "PENDING";
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public GitHubProfile(Long id, StudentProfile studentProfile, String username, Integer publicReposCount,
                         Integer totalStars, Integer totalForks, LocalDateTime lastAnalyzedAt, String status,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, studentProfile, username, publicReposCount, totalStars, totalForks, null, 75, 70, lastAnalyzedAt, status, createdAt, updatedAt);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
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

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Integer getPublicReposCount() { return publicReposCount; }
    public void setPublicReposCount(Integer publicReposCount) { this.publicReposCount = publicReposCount; }

    public Integer getTotalStars() { return totalStars; }
    public void setTotalStars(Integer totalStars) { this.totalStars = totalStars; }

    public Integer getTotalForks() { return totalForks; }
    public void setTotalForks(Integer totalForks) { this.totalForks = totalForks; }

    public String getLanguagesDistribution() { return languagesDistribution; }
    public void setLanguagesDistribution(String languagesDistribution) { this.languagesDistribution = languagesDistribution; }

    public Integer getCodeQualityScore() { return codeQualityScore; }
    public void setCodeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; }

    public Integer getRecruiterReadinessScore() { return recruiterReadinessScore; }
    public void setRecruiterReadinessScore(Integer recruiterReadinessScore) { this.recruiterReadinessScore = recruiterReadinessScore; }

    public LocalDateTime getLastAnalyzedAt() { return lastAnalyzedAt; }
    public void setLastAnalyzedAt(LocalDateTime lastAnalyzedAt) { this.lastAnalyzedAt = lastAnalyzedAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private String username;
        private Integer publicReposCount = 0;
        private Integer totalStars = 0;
        private Integer totalForks = 0;
        private String languagesDistribution;
        private Integer codeQualityScore = 75;
        private Integer recruiterReadinessScore = 70;
        private LocalDateTime lastAnalyzedAt;
        private String status = "PENDING";
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder publicReposCount(Integer publicReposCount) { this.publicReposCount = publicReposCount; return this; }
        public Builder totalStars(Integer totalStars) { this.totalStars = totalStars; return this; }
        public Builder totalForks(Integer totalForks) { this.totalForks = totalForks; return this; }
        public Builder languagesDistribution(String languagesDistribution) { this.languagesDistribution = languagesDistribution; return this; }
        public Builder codeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; return this; }
        public Builder recruiterReadinessScore(Integer recruiterReadinessScore) { this.recruiterReadinessScore = recruiterReadinessScore; return this; }
        public Builder lastAnalyzedAt(LocalDateTime lastAnalyzedAt) { this.lastAnalyzedAt = lastAnalyzedAt; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public GitHubProfile build() {
            return new GitHubProfile(id, studentProfile, username, publicReposCount, totalStars, totalForks,
                    languagesDistribution, codeQualityScore, recruiterReadinessScore, lastAnalyzedAt, status, createdAt, updatedAt);
        }
    }
}
