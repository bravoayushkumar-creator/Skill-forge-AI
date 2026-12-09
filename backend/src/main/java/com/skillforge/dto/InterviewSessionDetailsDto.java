package com.skillforge.dto;

import java.time.LocalDateTime;
import java.util.List;

public class InterviewSessionDetailsDto {
    private Long id;
    private String targetRole;
    private String difficulty;
    private String interviewType;
    private Integer score;
    private String status;
    private String aiProvider;
    private Integer questionCount;
    private Integer technicalAccuracy;
    private Integer completeness;
    private Integer relevance;
    private Integer communication;
    private Integer clarity;
    private LocalDateTime createdAt;
    private List<InterviewQuestionDetailsDto> questions;

    public InterviewSessionDetailsDto() {}

    public InterviewSessionDetailsDto(Long id, String targetRole, String difficulty, String interviewType, Integer score,
                                     String status, String aiProvider, Integer questionCount, Integer technicalAccuracy,
                                     Integer completeness, Integer relevance, Integer communication, Integer clarity,
                                     LocalDateTime createdAt, List<InterviewQuestionDetailsDto> questions) {
        this.id = id;
        this.targetRole = targetRole;
        this.difficulty = difficulty;
        this.interviewType = interviewType;
        this.score = score;
        this.status = status;
        this.aiProvider = aiProvider;
        this.questionCount = questionCount;
        this.technicalAccuracy = technicalAccuracy;
        this.completeness = completeness;
        this.relevance = relevance;
        this.communication = communication;
        this.clarity = clarity;
        this.createdAt = createdAt;
        this.questions = questions;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getInterviewType() { return interviewType; }
    public void setInterviewType(String interviewType) { this.interviewType = interviewType; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAiProvider() { return aiProvider; }
    public void setAiProvider(String aiProvider) { this.aiProvider = aiProvider; }

    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

    public Integer getTechnicalAccuracy() { return technicalAccuracy; }
    public void setTechnicalAccuracy(Integer technicalAccuracy) { this.technicalAccuracy = technicalAccuracy; }

    public Integer getCompleteness() { return completeness; }
    public void setCompleteness(Integer completeness) { this.completeness = completeness; }

    public Integer getRelevance() { return relevance; }
    public void setRelevance(Integer relevance) { this.relevance = relevance; }

    public Integer getCommunication() { return communication; }
    public void setCommunication(Integer communication) { this.communication = communication; }

    public Integer getClarity() { return clarity; }
    public void setClarity(Integer clarity) { this.clarity = clarity; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<InterviewQuestionDetailsDto> getQuestions() { return questions; }
    public void setQuestions(List<InterviewQuestionDetailsDto> questions) { this.questions = questions; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String targetRole;
        private String difficulty;
        private String interviewType;
        private Integer score;
        private String status;
        private String aiProvider;
        private Integer questionCount;
        private Integer technicalAccuracy;
        private Integer completeness;
        private Integer relevance;
        private Integer communication;
        private Integer clarity;
        private LocalDateTime createdAt;
        private List<InterviewQuestionDetailsDto> questions;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder targetRole(String targetRole) { this.targetRole = targetRole; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder interviewType(String interviewType) { this.interviewType = interviewType; return this; }
        public Builder score(Integer score) { this.score = score; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder aiProvider(String aiProvider) { this.aiProvider = aiProvider; return this; }
        public Builder questionCount(Integer questionCount) { this.questionCount = questionCount; return this; }
        public Builder technicalAccuracy(Integer technicalAccuracy) { this.technicalAccuracy = technicalAccuracy; return this; }
        public Builder completeness(Integer completeness) { this.completeness = completeness; return this; }
        public Builder relevance(Integer relevance) { this.relevance = relevance; return this; }
        public Builder communication(Integer communication) { this.communication = communication; return this; }
        public Builder clarity(Integer clarity) { this.clarity = clarity; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder questions(List<InterviewQuestionDetailsDto> questions) { this.questions = questions; return this; }

        public InterviewSessionDetailsDto build() {
            return new InterviewSessionDetailsDto(id, targetRole, difficulty, interviewType, score, status, aiProvider,
                    questionCount, technicalAccuracy, completeness, relevance, communication, clarity, createdAt, questions);
        }
    }
}
