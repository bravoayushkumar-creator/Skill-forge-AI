package com.skillforge.dto;

import java.util.List;

public class ResumeAnalysisResultDto {
    private Integer score;
    private List<String> detectedSkills;
    private List<String> missingSkills;
    private String careerRelevance;
    private List<String> improvementRecommendations;
    private Boolean fallbackModeActive = false;
    private String atsBreakdown;
    private Integer wordCount = 0;
    private Integer quantifiableMetricsCount = 0;
    private Integer actionVerbsCount = 0;

    public ResumeAnalysisResultDto() {}

    public ResumeAnalysisResultDto(Integer score, List<String> detectedSkills, List<String> missingSkills,
                                   String careerRelevance, List<String> improvementRecommendations, Boolean fallbackModeActive,
                                   String atsBreakdown, Integer wordCount, Integer quantifiableMetricsCount, Integer actionVerbsCount) {
        this.score = score;
        this.detectedSkills = detectedSkills;
        this.missingSkills = missingSkills;
        this.careerRelevance = careerRelevance;
        this.improvementRecommendations = improvementRecommendations;
        this.fallbackModeActive = fallbackModeActive != null ? fallbackModeActive : false;
        this.atsBreakdown = atsBreakdown;
        this.wordCount = wordCount != null ? wordCount : 0;
        this.quantifiableMetricsCount = quantifiableMetricsCount != null ? quantifiableMetricsCount : 0;
        this.actionVerbsCount = actionVerbsCount != null ? actionVerbsCount : 0;
    }

    public ResumeAnalysisResultDto(Integer score, List<String> detectedSkills, List<String> missingSkills,
                                   String careerRelevance, List<String> improvementRecommendations, Boolean fallbackModeActive) {
        this(score, detectedSkills, missingSkills, careerRelevance, improvementRecommendations, fallbackModeActive, null, 0, 0, 0);
    }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public List<String> getDetectedSkills() { return detectedSkills; }
    public void setDetectedSkills(List<String> detectedSkills) { this.detectedSkills = detectedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public String getCareerRelevance() { return careerRelevance; }
    public void setCareerRelevance(String careerRelevance) { this.careerRelevance = careerRelevance; }

    public List<String> getImprovementRecommendations() { return improvementRecommendations; }
    public void setImprovementRecommendations(List<String> improvementRecommendations) { this.improvementRecommendations = improvementRecommendations; }

    public Boolean getFallbackModeActive() { return fallbackModeActive; }
    public void setFallbackModeActive(Boolean fallbackModeActive) { this.fallbackModeActive = fallbackModeActive; }

    public String getAtsBreakdown() { return atsBreakdown; }
    public void setAtsBreakdown(String atsBreakdown) { this.atsBreakdown = atsBreakdown; }

    public Integer getWordCount() { return wordCount; }
    public void setWordCount(Integer wordCount) { this.wordCount = wordCount; }

    public Integer getQuantifiableMetricsCount() { return quantifiableMetricsCount; }
    public void setQuantifiableMetricsCount(Integer quantifiableMetricsCount) { this.quantifiableMetricsCount = quantifiableMetricsCount; }

    public Integer getActionVerbsCount() { return actionVerbsCount; }
    public void setActionVerbsCount(Integer actionVerbsCount) { this.actionVerbsCount = actionVerbsCount; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Integer score;
        private List<String> detectedSkills;
        private List<String> missingSkills;
        private String careerRelevance;
        private List<String> improvementRecommendations;
        private Boolean fallbackModeActive = false;
        private String atsBreakdown;
        private Integer wordCount = 0;
        private Integer quantifiableMetricsCount = 0;
        private Integer actionVerbsCount = 0;

        public Builder score(Integer score) { this.score = score; return this; }
        public Builder detectedSkills(List<String> detectedSkills) { this.detectedSkills = detectedSkills; return this; }
        public Builder missingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; return this; }
        public Builder careerRelevance(String careerRelevance) { this.careerRelevance = careerRelevance; return this; }
        public Builder improvementRecommendations(List<String> improvementRecommendations) { this.improvementRecommendations = improvementRecommendations; return this; }
        public Builder fallbackModeActive(Boolean fallbackModeActive) { this.fallbackModeActive = fallbackModeActive; return this; }
        public Builder atsBreakdown(String atsBreakdown) { this.atsBreakdown = atsBreakdown; return this; }
        public Builder wordCount(Integer wordCount) { this.wordCount = wordCount; return this; }
        public Builder quantifiableMetricsCount(Integer quantifiableMetricsCount) { this.quantifiableMetricsCount = quantifiableMetricsCount; return this; }
        public Builder actionVerbsCount(Integer actionVerbsCount) { this.actionVerbsCount = actionVerbsCount; return this; }

        public ResumeAnalysisResultDto build() {
            return new ResumeAnalysisResultDto(score, detectedSkills, missingSkills, careerRelevance, improvementRecommendations,
                    fallbackModeActive, atsBreakdown, wordCount, quantifiableMetricsCount, actionVerbsCount);
        }
    }
}
