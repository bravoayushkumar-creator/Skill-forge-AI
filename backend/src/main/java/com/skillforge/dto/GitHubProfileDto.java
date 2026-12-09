package com.skillforge.dto;

import java.time.LocalDateTime;

public class GitHubProfileDto {
    private Long id;
    private String username;
    private Integer publicReposCount;
    private Integer totalStars;
    private Integer totalForks;
    private String status;
    private LocalDateTime lastAnalyzedAt;
    private String languagesDistribution;
    private Integer codeQualityScore;
    private Integer recruiterReadinessScore;

    public GitHubProfileDto() {}

    public GitHubProfileDto(Long id, String username, Integer publicReposCount, Integer totalStars, Integer totalForks,
                            String status, LocalDateTime lastAnalyzedAt, String languagesDistribution,
                            Integer codeQualityScore, Integer recruiterReadinessScore) {
        this.id = id;
        this.username = username;
        this.publicReposCount = publicReposCount;
        this.totalStars = totalStars;
        this.totalForks = totalForks;
        this.status = status;
        this.lastAnalyzedAt = lastAnalyzedAt;
        this.languagesDistribution = languagesDistribution;
        this.codeQualityScore = codeQualityScore != null ? codeQualityScore : 75;
        this.recruiterReadinessScore = recruiterReadinessScore != null ? recruiterReadinessScore : 70;
    }

    public GitHubProfileDto(Long id, String username, Integer publicReposCount, Integer totalStars, Integer totalForks, String status, LocalDateTime lastAnalyzedAt) {
        this(id, username, publicReposCount, totalStars, totalForks, status, lastAnalyzedAt, null, 75, 70);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Integer getPublicReposCount() { return publicReposCount; }
    public void setPublicReposCount(Integer publicReposCount) { this.publicReposCount = publicReposCount; }

    public Integer getTotalStars() { return totalStars; }
    public void setTotalStars(Integer totalStars) { this.totalStars = totalStars; }

    public Integer getTotalForks() { return totalForks; }
    public void setTotalForks(Integer totalForks) { this.totalForks = totalForks; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getLastAnalyzedAt() { return lastAnalyzedAt; }
    public void setLastAnalyzedAt(LocalDateTime lastAnalyzedAt) { this.lastAnalyzedAt = lastAnalyzedAt; }

    public String getLanguagesDistribution() { return languagesDistribution; }
    public void setLanguagesDistribution(String languagesDistribution) { this.languagesDistribution = languagesDistribution; }

    public Integer getCodeQualityScore() { return codeQualityScore; }
    public void setCodeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; }

    public Integer getRecruiterReadinessScore() { return recruiterReadinessScore; }
    public void setRecruiterReadinessScore(Integer recruiterReadinessScore) { this.recruiterReadinessScore = recruiterReadinessScore; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String username;
        private Integer publicReposCount;
        private Integer totalStars;
        private Integer totalForks;
        private String status;
        private LocalDateTime lastAnalyzedAt;
        private String languagesDistribution;
        private Integer codeQualityScore = 75;
        private Integer recruiterReadinessScore = 70;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder username(String username) { this.username = username; return this; }
        public Builder publicReposCount(Integer publicReposCount) { this.publicReposCount = publicReposCount; return this; }
        public Builder totalStars(Integer totalStars) { this.totalStars = totalStars; return this; }
        public Builder totalForks(Integer totalForks) { this.totalForks = totalForks; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder lastAnalyzedAt(LocalDateTime lastAnalyzedAt) { this.lastAnalyzedAt = lastAnalyzedAt; return this; }
        public Builder languagesDistribution(String languagesDistribution) { this.languagesDistribution = languagesDistribution; return this; }
        public Builder codeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; return this; }
        public Builder recruiterReadinessScore(Integer recruiterReadinessScore) { this.recruiterReadinessScore = recruiterReadinessScore; return this; }

        public GitHubProfileDto build() {
            return new GitHubProfileDto(id, username, publicReposCount, totalStars, totalForks, status, lastAnalyzedAt,
                    languagesDistribution, codeQualityScore, recruiterReadinessScore);
        }
    }
}
