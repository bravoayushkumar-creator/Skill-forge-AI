package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resumes")
public class Resume {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_storage_id", nullable = false, length = 255)
    private String fileStorageId;

    @Column(name = "mime_type", nullable = false, length = 100)
    private String mimeType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(nullable = false)
    private Integer score = 0;

    @Column(name = "raw_text", columnDefinition = "TEXT")
    private String rawText;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "detected_skills", columnDefinition = "TEXT")
    private String detectedSkills;

    @Column(name = "missing_skills", columnDefinition = "TEXT")
    private String missingSkills;

    @Column(name = "career_relevance", columnDefinition = "TEXT")
    private String careerRelevance;

    @Column(name = "improvement_suggestions", columnDefinition = "TEXT")
    private String improvementSuggestions;

    @Column(name = "fallback_mode_active")
    private Boolean fallbackModeActive = false;

    @Column(name = "ats_breakdown", columnDefinition = "TEXT")
    private String atsBreakdown;

    @Column(name = "word_count")
    private Integer wordCount = 0;

    @Column(name = "quantifiable_metrics_count")
    private Integer quantifiableMetricsCount = 0;

    @Column(name = "action_verbs_count")
    private Integer actionVerbsCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Resume() {}

    public Resume(Long id, StudentProfile studentProfile, String fileName, String fileStorageId, String mimeType,
                  Long fileSize, Integer score, String rawText, String status, String detectedSkills, String missingSkills,
                  String careerRelevance, String improvementSuggestions, Boolean fallbackModeActive, String atsBreakdown,
                  Integer wordCount, Integer quantifiableMetricsCount, Integer actionVerbsCount,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.fileName = fileName;
        this.fileStorageId = fileStorageId;
        this.mimeType = mimeType;
        this.fileSize = fileSize;
        this.score = score != null ? score : 0;
        this.rawText = rawText;
        this.status = status != null ? status : "PENDING";
        this.detectedSkills = detectedSkills;
        this.missingSkills = missingSkills;
        this.careerRelevance = careerRelevance;
        this.improvementSuggestions = improvementSuggestions;
        this.fallbackModeActive = fallbackModeActive != null ? fallbackModeActive : false;
        this.atsBreakdown = atsBreakdown;
        this.wordCount = wordCount != null ? wordCount : 0;
        this.quantifiableMetricsCount = quantifiableMetricsCount != null ? quantifiableMetricsCount : 0;
        this.actionVerbsCount = actionVerbsCount != null ? actionVerbsCount : 0;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Resume(Long id, StudentProfile studentProfile, String fileName, String fileStorageId, String mimeType,
                  Long fileSize, Integer score, String rawText, String status, String detectedSkills, String missingSkills,
                  String careerRelevance, String improvementSuggestions, Boolean fallbackModeActive,
                  LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, studentProfile, fileName, fileStorageId, mimeType, fileSize, score, rawText, status, detectedSkills,
             missingSkills, careerRelevance, improvementSuggestions, fallbackModeActive, null, 0, 0, 0, createdAt, updatedAt);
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

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getFileStorageId() { return fileStorageId; }
    public void setFileStorageId(String fileStorageId) { this.fileStorageId = fileStorageId; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getRawText() { return rawText; }
    public void setRawText(String rawText) { this.rawText = rawText; }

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
        private String fileName;
        private String fileStorageId;
        private String mimeType;
        private Long fileSize;
        private Integer score = 0;
        private String rawText;
        private String status = "PENDING";
        private String detectedSkills;
        private String missingSkills;
        private String careerRelevance;
        private String improvementSuggestions;
        private Boolean fallbackModeActive = false;
        private String atsBreakdown;
        private Integer wordCount = 0;
        private Integer quantifiableMetricsCount = 0;
        private Integer actionVerbsCount = 0;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder fileName(String fileName) { this.fileName = fileName; return this; }
        public Builder fileStorageId(String fileStorageId) { this.fileStorageId = fileStorageId; return this; }
        public Builder mimeType(String mimeType) { this.mimeType = mimeType; return this; }
        public Builder fileSize(Long fileSize) { this.fileSize = fileSize; return this; }
        public Builder score(Integer score) { this.score = score; return this; }
        public Builder rawText(String rawText) { this.rawText = rawText; return this; }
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
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public Resume build() {
            return new Resume(id, studentProfile, fileName, fileStorageId, mimeType, fileSize, score, rawText, status,
                    detectedSkills, missingSkills, careerRelevance, improvementSuggestions, fallbackModeActive,
                    atsBreakdown, wordCount, quantifiableMetricsCount, actionVerbsCount, createdAt, updatedAt);
        }
    }
}
