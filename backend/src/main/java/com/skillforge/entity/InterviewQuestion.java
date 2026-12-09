package com.skillforge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "interview_questions")
public class InterviewQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_session_id", nullable = false)
    private InterviewSession interviewSession;

    @Column(name = "question_text", nullable = false, length = 1000)
    private String questionText;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "expected_points", length = 1000)
    private String expectedPoints;

    public InterviewQuestion() {}

    public InterviewQuestion(Long id, InterviewSession interviewSession, String questionText, String category, String expectedPoints) {
        this.id = id;
        this.interviewSession = interviewSession;
        this.questionText = questionText;
        this.category = category;
        this.expectedPoints = expectedPoints;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public InterviewSession getInterviewSession() { return interviewSession; }
    public void setInterviewSession(InterviewSession interviewSession) { this.interviewSession = interviewSession; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getExpectedPoints() { return expectedPoints; }
    public void setExpectedPoints(String expectedPoints) { this.expectedPoints = expectedPoints; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private InterviewSession interviewSession;
        private String questionText;
        private String category;
        private String expectedPoints;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder interviewSession(InterviewSession interviewSession) { this.interviewSession = interviewSession; return this; }
        public Builder questionText(String questionText) { this.questionText = questionText; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder expectedPoints(String expectedPoints) { this.expectedPoints = expectedPoints; return this; }

        public InterviewQuestion build() {
            return new InterviewQuestion(id, interviewSession, questionText, category, expectedPoints);
        }
    }
}
