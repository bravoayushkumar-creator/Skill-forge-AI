package com.skillforge.dto;

import java.time.LocalDateTime;

public class InterviewSessionDto {
    private Long id;
    private String targetRole;
    private String difficulty;
    private String interviewType;
    private Integer score;
    private String status;
    private LocalDateTime createdAt;

    public InterviewSessionDto() {}

    public InterviewSessionDto(Long id, String targetRole, String difficulty, String interviewType, Integer score, String status, LocalDateTime createdAt) {
        this.id = id;
        this.targetRole = targetRole;
        this.difficulty = difficulty;
        this.interviewType = interviewType;
        this.score = score;
        this.status = status;
        this.createdAt = createdAt;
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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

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
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder targetRole(String targetRole) { this.targetRole = targetRole; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder interviewType(String interviewType) { this.interviewType = interviewType; return this; }
        public Builder score(Integer score) { this.score = score; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public InterviewSessionDto build() {
            return new InterviewSessionDto(id, targetRole, difficulty, interviewType, score, status, createdAt);
        }
    }
}
