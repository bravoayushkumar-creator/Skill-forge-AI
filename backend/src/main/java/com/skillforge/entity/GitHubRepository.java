package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "github_repositories")
public class GitHubRepository {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "github_profile_id", nullable = false)
    private GitHubProfile gitHubProfile;

    @Column(name = "repo_name", nullable = false, length = 150)
    private String repoName;

    @Column(length = 1000)
    private String description;

    @Column(name = "languages_list", length = 500)
    private String languagesList;

    @Column(name = "stars_count")
    private Integer starsCount = 0;

    @Column(name = "forks_count")
    private Integer forksCount = 0;

    @Column(name = "html_url", length = 255)
    private String htmlUrl;

    @Column(name = "readme_present")
    private Boolean readmePresent = false;

    @Column(name = "has_tests")
    private Boolean hasTests = false;

    @Column(name = "code_quality_score")
    private Integer codeQualityScore = 75;

    @Column(name = "ai_readme", columnDefinition = "TEXT")
    private String aiReadme;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public GitHubRepository() {}

    public GitHubRepository(Long id, GitHubProfile gitHubProfile, String repoName, String description,
                            String languagesList, Integer starsCount, Integer forksCount, String htmlUrl,
                            Boolean readmePresent, Boolean hasTests, Integer codeQualityScore, String aiReadme,
                            LocalDateTime createdAt) {
        this.id = id;
        this.gitHubProfile = gitHubProfile;
        this.repoName = repoName;
        this.description = description;
        this.languagesList = languagesList;
        this.starsCount = starsCount != null ? starsCount : 0;
        this.forksCount = forksCount != null ? forksCount : 0;
        this.htmlUrl = htmlUrl;
        this.readmePresent = readmePresent != null ? readmePresent : false;
        this.hasTests = hasTests != null ? hasTests : false;
        this.codeQualityScore = codeQualityScore != null ? codeQualityScore : 75;
        this.aiReadme = aiReadme;
        this.createdAt = createdAt;
    }

    public GitHubRepository(Long id, GitHubProfile gitHubProfile, String repoName, String description,
                            String languagesList, Integer starsCount, Integer forksCount, String htmlUrl, LocalDateTime createdAt) {
        this(id, gitHubProfile, repoName, description, languagesList, starsCount, forksCount, htmlUrl, false, false, 75, null, createdAt);
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public GitHubProfile getGitHubProfile() { return gitHubProfile; }
    public void setGitHubProfile(GitHubProfile gitHubProfile) { this.gitHubProfile = gitHubProfile; }

    public String getRepoName() { return repoName; }
    public void setRepoName(String repoName) { this.repoName = repoName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLanguagesList() { return languagesList; }
    public void setLanguagesList(String languagesList) { this.languagesList = languagesList; }

    public Integer getStarsCount() { return starsCount; }
    public void setStarsCount(Integer starsCount) { this.starsCount = starsCount; }

    public Integer getForksCount() { return forksCount; }
    public void setForksCount(Integer forksCount) { this.forksCount = forksCount; }

    public String getHtmlUrl() { return htmlUrl; }
    public void setHtmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; }

    public Boolean getReadmePresent() { return readmePresent; }
    public void setReadmePresent(Boolean readmePresent) { this.readmePresent = readmePresent; }

    public Boolean getHasTests() { return hasTests; }
    public void setHasTests(Boolean hasTests) { this.hasTests = hasTests; }

    public Integer getCodeQualityScore() { return codeQualityScore; }
    public void setCodeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; }

    public String getAiReadme() { return aiReadme; }
    public void setAiReadme(String aiReadme) { this.aiReadme = aiReadme; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private GitHubProfile gitHubProfile;
        private String repoName;
        private String description;
        private String languagesList;
        private Integer starsCount = 0;
        private Integer forksCount = 0;
        private String htmlUrl;
        private Boolean readmePresent = false;
        private Boolean hasTests = false;
        private Integer codeQualityScore = 75;
        private String aiReadme;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder gitHubProfile(GitHubProfile gitHubProfile) { this.gitHubProfile = gitHubProfile; return this; }
        public Builder repoName(String repoName) { this.repoName = repoName; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder languagesList(String languagesList) { this.languagesList = languagesList; return this; }
        public Builder starsCount(Integer starsCount) { this.starsCount = starsCount; return this; }
        public Builder forksCount(Integer forksCount) { this.forksCount = forksCount; return this; }
        public Builder htmlUrl(String htmlUrl) { this.htmlUrl = htmlUrl; return this; }
        public Builder readmePresent(Boolean readmePresent) { this.readmePresent = readmePresent; return this; }
        public Builder hasTests(Boolean hasTests) { this.hasTests = hasTests; return this; }
        public Builder codeQualityScore(Integer codeQualityScore) { this.codeQualityScore = codeQualityScore; return this; }
        public Builder aiReadme(String aiReadme) { this.aiReadme = aiReadme; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public GitHubRepository build() {
            return new GitHubRepository(id, gitHubProfile, repoName, description, languagesList, starsCount, forksCount, htmlUrl,
                    readmePresent, hasTests, codeQualityScore, aiReadme, createdAt);
        }
    }
}
