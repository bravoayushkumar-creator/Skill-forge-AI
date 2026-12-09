package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "research_paper_questions")
public class ResearchPaperQuestion {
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

    @Column(name = "evidence_text", columnDefinition = "TEXT")
    private String evidenceText;

    @Column(length = 100)
    private String section;

    @Column
    private Double confidence;

    @Column(length = 30)
    private String provider;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ResearchPaperQuestion() {}

    public ResearchPaperQuestion(Long id, ResearchPaper researchPaper, StudentProfile studentProfile,
                                 String question, String answer, String evidenceText, String section,
                                 Double confidence, String provider, LocalDateTime createdAt) {
        this.id = id;
        this.researchPaper = researchPaper;
        this.studentProfile = studentProfile;
        this.question = question;
        this.answer = answer;
        this.evidenceText = evidenceText;
        this.section = section;
        this.confidence = confidence;
        this.provider = provider;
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

    public String getEvidenceText() { return evidenceText; }
    public void setEvidenceText(String evidenceText) { this.evidenceText = evidenceText; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private ResearchPaper researchPaper;
        private StudentProfile studentProfile;
        private String question;
        private String answer;
        private String evidenceText;
        private String section;
        private Double confidence = 0.95;
        private String provider = "REAL_GEMINI";
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder researchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder question(String question) { this.question = question; return this; }
        public Builder answer(String answer) { this.answer = answer; return this; }
        public Builder evidenceText(String evidenceText) { this.evidenceText = evidenceText; return this; }
        public Builder section(String section) { this.section = section; return this; }
        public Builder confidence(Double confidence) { this.confidence = confidence; return this; }
        public Builder provider(String provider) { this.provider = provider; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public ResearchPaperQuestion build() {
            return new ResearchPaperQuestion(id, researchPaper, studentProfile, question, answer, evidenceText, section, confidence, provider, createdAt);
        }
    }
}
