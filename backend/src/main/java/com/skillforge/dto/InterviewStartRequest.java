package com.skillforge.dto;

import jakarta.validation.constraints.NotBlank;

public class InterviewStartRequest {
    @NotBlank
    private String targetRole;

    @NotBlank
    private String difficulty;

    @NotBlank
    private String interviewType;

    private Integer questionCount;

    private String focusTopic;

    public InterviewStartRequest() {}

    public InterviewStartRequest(String targetRole, String difficulty, String interviewType, Integer questionCount) {
        this.targetRole = targetRole;
        this.difficulty = difficulty;
        this.interviewType = interviewType;
        this.questionCount = questionCount;
    }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getInterviewType() { return interviewType; }
    public void setInterviewType(String interviewType) { this.interviewType = interviewType; }

    public Integer getQuestionCount() { return questionCount; }
    public void setQuestionCount(Integer questionCount) { this.questionCount = questionCount; }

    public String getFocusTopic() { return focusTopic; }
    public void setFocusTopic(String focusTopic) { this.focusTopic = focusTopic; }
}
