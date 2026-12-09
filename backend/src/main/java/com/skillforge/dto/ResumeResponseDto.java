package com.skillforge.dto;

import java.time.LocalDateTime;

public class ResumeResponseDto {
    private Long id;
    private String fileName;
    private String mimeType;
    private Long fileSize;
    private Integer score;
    private String status;
    private String detectedSkills;
    private String missingSkills;
    private String careerRelevance;
    private String improvementSuggestions;
    private Boolean fallbackModeActive = false;
    private String atsBreakdown;
    private Integer wordCount = 0;
    private Integer quantifiableMetricsCount = 0;
    private Integer actionVerbsCount = 0;
    private String rawText;
    private LocalDateTime createdAt;

    public ResumeResponseDto() {}

    public ResumeResponseDto(Long id, String fileName, String mimeType, Long fileSize, Integer score, String status,
                             String detectedSkills, String missingSkills, String careerRelevance, String improvementSuggestions,
                             Boolean fallbackModeActive, String atsBreakdown, Integer wordCount, Integer quantifiableMetricsCount,
                             Integer actionVerbsCount, String rawText, LocalDateTime createdAt) {
        this.id = id;
        this.fileName = fileName;
        this.mimeType = mimeType;
        this.fileSize = fileSize;
        this.score = score;
        this.status = status;
        this.detectedSkills = detectedSkills;
        this.missingSkills = missingSkills;
        this.careerRelevance = careerRelevance;
        this.improvementSuggestions = improvementSuggestions;
        this.fallbackModeActive = fallbackModeActive != null ? fallbackModeActive : false;
        this.atsBreakdown = atsBreakdown;
        this.wordCount = wordCount != null ? wordCount : 0;
        this.quantifiableMetricsCount = quantifiableMetricsCount != null ? quantifiableMetricsCount : 0;
        this.actionVerbsCount = actionVerbsCount != null ? actionVerbsCount : 0;
        this.rawText = rawText;
        this.createdAt = createdAt;
    }

    public ResumeResponseDto(Long id, String fileName, String mimeType, Long fileSize, Integer score, String status,
                             String detectedSkills, String missingSkills, String careerRelevance, String improvementSuggestions,
                             Boolean fallbackModeActive, String rawText, LocalDateTime createdAt) {
        this(id, fileName, mimeType, fileSize, score, status, detectedSkills, missingSkills, careerRelevance,
             improvementSuggestions, fallbackModeActive, null, 0, 0, 0, rawText, createdAt);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDetectedSkills() { return detectedSkills; }
    public void setDetectedSkills(String detectedSkills) { this.detectedSkills = detectedSkills; }

    public String getMissingSkills() { return missingSkills; }
    public void setMissingSkills(String missingSkills) { this.missingSkills = missingSkills; }

    public String getCareerRelevance() { return careerRelevance; }
    public void setCareerRelevance(String careerRelevance) { this.careerRelevance = careerRelevance; }

    public String getImprovementSuggestions() { return improvementSuggestions; }
    public void setImprovementSuggestions(String improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; }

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

    public String getRawText() { return rawText; }
    public void setRawText(String rawText) { this.rawText = rawText; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String fileName;
        private String mimeType;
        private Long fileSize;
        private Integer score;
        private String status;
        private String detectedSkills;
        private String missingSkills;
        private String careerRelevance;
        private String improvementSuggestions;
        private Boolean fallbackModeActive = false;
        private String atsBreakdown;
        private Integer wordCount = 0;
        private Integer quantifiableMetricsCount = 0;
        private Integer actionVerbsCount = 0;
        private String rawText;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder fileName(String fileName) { this.fileName = fileName; return this; }
        public Builder mimeType(String mimeType) { this.mimeType = mimeType; return this; }
        public Builder fileSize(Long fileSize) { this.fileSize = fileSize; return this; }
        public Builder score(Integer score) { this.score = score; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder detectedSkills(String detectedSkills) { this.detectedSkills = detectedSkills; return this; }
        public Builder missingSkills(String missingSkills) { this.missingSkills = missingSkills; return this; }
        public Builder careerRelevance(String careerRelevance) { this.careerRelevance = careerRelevance; return this; }
        public Builder improvementSuggestions(String improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; return this; }
        public Builder fallbackModeActive(Boolean fallbackModeActive) { this.fallbackModeActive = fallbackModeActive; return this; }
        public Builder atsBreakdown(String atsBreakdown) { this.atsBreakdown = atsBreakdown; return this; }
        public Builder wordCount(Integer wordCount) { this.wordCount = wordCount; return this; }
        public Builder quantifiableMetricsCount(Integer quantifiableMetricsCount) { this.quantifiableMetricsCount = quantifiableMetricsCount; return this; }
        public Builder actionVerbsCount(Integer actionVerbsCount) { this.actionVerbsCount = actionVerbsCount; return this; }
        public Builder rawText(String rawText) { this.rawText = rawText; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public ResumeResponseDto build() {
            return new ResumeResponseDto(id, fileName, mimeType, fileSize, score, status, detectedSkills, missingSkills,
                    careerRelevance, improvementSuggestions, fallbackModeActive, atsBreakdown, wordCount, quantifiableMetricsCount,
                    actionVerbsCount, rawText, createdAt);
        }
    }
}
