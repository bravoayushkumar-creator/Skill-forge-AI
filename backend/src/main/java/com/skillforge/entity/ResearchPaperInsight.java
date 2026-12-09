package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "research_paper_insights")
public class ResearchPaperInsight {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "research_paper_id", nullable = false)
    private ResearchPaper researchPaper;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "insight_type", nullable = false, length = 50)
    private String insightType;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ResearchPaperInsight() {}

    public ResearchPaperInsight(Long id, ResearchPaper researchPaper, StudentProfile studentProfile,
                                String insightType, String content, LocalDateTime createdAt) {
        this.id = id;
        this.researchPaper = researchPaper;
        this.studentProfile = studentProfile;
        this.insightType = insightType;
        this.content = content;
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

    public String getInsightType() { return insightType; }
    public void setInsightType(String insightType) { this.insightType = insightType; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private ResearchPaper researchPaper;
        private StudentProfile studentProfile;
        private String insightType;
        private String content;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder researchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder insightType(String insightType) { this.insightType = insightType; return this; }
        public Builder content(String content) { this.content = content; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public ResearchPaperInsight build() {
            return new ResearchPaperInsight(id, researchPaper, studentProfile, insightType, content, createdAt);
        }
    }
}
