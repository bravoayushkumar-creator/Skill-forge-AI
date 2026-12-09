package com.skillforge.dto;

public class GitHubRepositoryDto {
    private Long id;
    private String repoName;
    private String description;
    private String languagesList;
    private Integer starsCount;
    private Integer forksCount;
    private String htmlUrl;
    private Boolean readmePresent;
    private Boolean hasTests;
    private Integer codeQualityScore;
    private String aiReadme;

    public GitHubRepositoryDto() {}

    public GitHubRepositoryDto(Long id, String repoName, String description, String languagesList, Integer starsCount,
                               Integer forksCount, String htmlUrl, Boolean readmePresent, Boolean hasTests,
                               Integer codeQualityScore, String aiReadme) {
        this.id = id;
        this.repoName = repoName;
        this.description = description;
        this.languagesList = languagesList;
        this.starsCount = starsCount;
        this.forksCount = forksCount;
        this.htmlUrl = htmlUrl;
        this.readmePresent = readmePresent != null ? readmePresent : false;
        this.hasTests = hasTests != null ? hasTests : false;
        this.codeQualityScore = codeQualityScore != null ? codeQualityScore : 75;
        this.aiReadme = aiReadme;
    }

    public GitHubRepositoryDto(String repoName, String description, String languagesList, Integer starsCount, Integer forksCount, String htmlUrl) {
        this(null, repoName, description, languagesList, starsCount, forksCount, htmlUrl, false, false, 75, null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String repoName;
        private String description;
        private String languagesList;
        private Integer starsCount;
        private Integer forksCount;
        private String htmlUrl;
        private Boolean readmePresent = false;
        private Boolean hasTests = false;
        private Integer codeQualityScore = 75;
        private String aiReadme;

        public Builder id(Long id) { this.id = id; return this; }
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

        public GitHubRepositoryDto build() {
            return new GitHubRepositoryDto(id, repoName, description, languagesList, starsCount, forksCount, htmlUrl,
                    readmePresent, hasTests, codeQualityScore, aiReadme);
        }
    }
}
