package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "research_flashcards")
public class ResearchFlashcard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "research_paper_id", nullable = false)
    private ResearchPaper researchPaper;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String question;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String answer;

    @Column(length = 50)
    private String category;

    @Column(nullable = false)
    private Boolean reviewed = false;

    @Column(nullable = false)
    private Boolean understood = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ResearchFlashcard() {}

    public ResearchFlashcard(Long id, ResearchPaper researchPaper, StudentProfile studentProfile,
                             String question, String answer, String category, Boolean reviewed,
                             Boolean understood, LocalDateTime createdAt) {
        this.id = id;
        this.researchPaper = researchPaper;
        this.studentProfile = studentProfile;
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.reviewed = reviewed != null ? reviewed : false;
        this.understood = understood != null ? understood : false;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ResearchPaper getResearchPaper() { return researchPaper; }
    public void setResearchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public Boolean getReviewed() { return reviewed; }
    public void setReviewed(Boolean reviewed) { this.reviewed = reviewed; }

    public Boolean getUnderstood() { return understood; }
    public void setUnderstood(Boolean understood) { this.understood = understood; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private ResearchPaper researchPaper;
        private StudentProfile studentProfile;
        private String question;
        private String answer;
        private String category = "CONCEPT";
        private Boolean reviewed = false;
        private Boolean understood = false;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder researchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder question(String question) { this.question = question; return this; }
        public Builder answer(String answer) { this.answer = answer; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder reviewed(Boolean reviewed) { this.reviewed = reviewed; return this; }
        public Builder understood(Boolean understood) { this.understood = understood; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public ResearchFlashcard build() {
            return new ResearchFlashcard(id, researchPaper, studentProfile, question, answer, category, reviewed, understood, createdAt);
        }
    }
}
