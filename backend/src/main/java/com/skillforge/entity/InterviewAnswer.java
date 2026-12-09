package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interview_answers")
public class InterviewAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_question_id", nullable = false, unique = true)
    private InterviewQuestion interviewQuestion;

    @Column(name = "student_answer", columnDefinition = "TEXT")
    private String studentAnswer;

    @Column(name = "ai_feedback", columnDefinition = "TEXT")
    private String aiFeedback;

    @Column(nullable = false)
    private Integer score = 0;

    @Column(name = "technical_accuracy")
    private Integer technicalAccuracy;

    @Column(name = "completeness")
    private Integer completeness;

    @Column(name = "relevance")
    private Integer relevance;

    @Column(name = "communication")
    private Integer communication;

    @Column(name = "clarity")
    private Integer clarity;

    @Column(name = "covered_points", columnDefinition = "TEXT")
    private String coveredPoints;

    @Column(name = "missing_points", columnDefinition = "TEXT")
    private String missingPoints;

    @Column(name = "ideal_answer", columnDefinition = "TEXT")
    private String idealAnswer;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public InterviewAnswer() {}

    public InterviewAnswer(Long id, InterviewQuestion interviewQuestion, String studentAnswer, String aiFeedback, Integer score, LocalDateTime createdAt) {
        this.id = id;
        this.interviewQuestion = interviewQuestion;
        this.studentAnswer = studentAnswer;
        this.aiFeedback = aiFeedback;
        this.score = score != null ? score : 0;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public InterviewQuestion getInterviewQuestion() { return interviewQuestion; }
    public void setInterviewQuestion(InterviewQuestion interviewQuestion) { this.interviewQuestion = interviewQuestion; }

    public String getStudentAnswer() { return studentAnswer; }
    public void setStudentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; }

    public String getAiFeedback() { return aiFeedback; }
    public void setAiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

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

    public String getCoveredPoints() { return coveredPoints; }
    public void setCoveredPoints(String coveredPoints) { this.coveredPoints = coveredPoints; }

    public String getMissingPoints() { return missingPoints; }
    public void setMissingPoints(String missingPoints) { this.missingPoints = missingPoints; }

    public String getIdealAnswer() { return idealAnswer; }
    public void setIdealAnswer(String idealAnswer) { this.idealAnswer = idealAnswer; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private InterviewQuestion interviewQuestion;
        private String studentAnswer;
        private String aiFeedback;
        private Integer score = 0;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder interviewQuestion(InterviewQuestion interviewQuestion) { this.interviewQuestion = interviewQuestion; return this; }
        public Builder studentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; return this; }
        public Builder aiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; return this; }
        public Builder score(Integer score) { this.score = score; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public InterviewAnswer build() {
            return new InterviewAnswer(id, interviewQuestion, studentAnswer, aiFeedback, score, createdAt);
        }
    }
}
