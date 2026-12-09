package com.skillforge.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.Map;

public class AnswerSubmissionRequest {
    @NotEmpty
    private Map<Long, String> answers;

    public AnswerSubmissionRequest() {}

    public AnswerSubmissionRequest(Map<Long, String> answers) {
        this.answers = answers;
    }

    public Map<Long, String> getAnswers() { return answers; }
    public void setAnswers(Map<Long, String> answers) { this.answers = answers; }
}
