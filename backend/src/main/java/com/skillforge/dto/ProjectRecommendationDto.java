package com.skillforge.dto;

public class ProjectRecommendationDto {
    private Long id;
    private String title;
    private String description;
    private String difficulty;
    private Double estimatedDurationHours;
    private String technologies;
    private String skillsStrengthened;
    private String whyRecommended;
    private String expectedPortfolioValue;
    private Boolean completed;

    public ProjectRecommendationDto() {}

    public ProjectRecommendationDto(Long id, String title, String description, String difficulty,
                                    Double estimatedDurationHours, String technologies, String skillsStrengthened,
                                    String whyRecommended, String expectedPortfolioValue, Boolean completed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.estimatedDurationHours = estimatedDurationHours;
        this.technologies = technologies;
        this.skillsStrengthened = skillsStrengthened;
        this.whyRecommended = whyRecommended;
        this.expectedPortfolioValue = expectedPortfolioValue;
        this.completed = completed;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Double getEstimatedDurationHours() { return estimatedDurationHours; }
    public void setEstimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; }

    public String getTechnologies() { return technologies; }
    public void setTechnologies(String technologies) { this.technologies = technologies; }

    public String getSkillsStrengthened() { return skillsStrengthened; }
    public void setSkillsStrengthened(String skillsStrengthened) { this.skillsStrengthened = skillsStrengthened; }

    public String getWhyRecommended() { return whyRecommended; }
    public void setWhyRecommended(String whyRecommended) { this.whyRecommended = whyRecommended; }

    public String getExpectedPortfolioValue() { return expectedPortfolioValue; }
    public void setExpectedPortfolioValue(String expectedPortfolioValue) { this.expectedPortfolioValue = expectedPortfolioValue; }

    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String title;
        private String description;
        private String difficulty;
        private Double estimatedDurationHours;
        private String technologies;
        private String skillsStrengthened;
        private String whyRecommended;
        private String expectedPortfolioValue;
        private Boolean completed;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder estimatedDurationHours(Double estimatedDurationHours) { this.estimatedDurationHours = estimatedDurationHours; return this; }
        public Builder technologies(String technologies) { this.technologies = technologies; return this; }
        public Builder skillsStrengthened(String skillsStrengthened) { this.skillsStrengthened = skillsStrengthened; return this; }
        public Builder whyRecommended(String whyRecommended) { this.whyRecommended = whyRecommended; return this; }
        public Builder expectedPortfolioValue(String expectedPortfolioValue) { this.expectedPortfolioValue = expectedPortfolioValue; return this; }
        public Builder completed(Boolean completed) { this.completed = completed; return this; }

        public ProjectRecommendationDto build() {
            return new ProjectRecommendationDto(id, title, description, difficulty, estimatedDurationHours,
                    technologies, skillsStrengthened, whyRecommended, expectedPortfolioValue, completed);
        }
    }
}
