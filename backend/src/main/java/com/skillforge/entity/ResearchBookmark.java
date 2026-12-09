package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "research_bookmarks")
public class ResearchBookmark {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "research_paper_id", nullable = false)
    private ResearchPaper researchPaper;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "section_name", nullable = false, length = 100)
    private String sectionName;

    @Column(name = "paragraph_snippet", columnDefinition = "TEXT")
    private String paragraphSnippet;

    @Column(name = "note_text", length = 500)
    private String noteText;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ResearchBookmark() {}

    public ResearchBookmark(Long id, ResearchPaper researchPaper, StudentProfile studentProfile,
                            String sectionName, String paragraphSnippet, String noteText, LocalDateTime createdAt) {
        this.id = id;
        this.researchPaper = researchPaper;
        this.studentProfile = studentProfile;
        this.sectionName = sectionName;
        this.paragraphSnippet = paragraphSnippet;
        this.noteText = noteText;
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

    public String getSectionName() { return sectionName; }
    public void setSectionName(String sectionName) { this.sectionName = sectionName; }

    public String getParagraphSnippet() { return paragraphSnippet; }
    public void setParagraphSnippet(String paragraphSnippet) { this.paragraphSnippet = paragraphSnippet; }

    public String getNoteText() { return noteText; }
    public void setNoteText(String noteText) { this.noteText = noteText; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private ResearchPaper researchPaper;
        private StudentProfile studentProfile;
        private String sectionName;
        private String paragraphSnippet;
        private String noteText;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder researchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder sectionName(String sectionName) { this.sectionName = sectionName; return this; }
        public Builder paragraphSnippet(String paragraphSnippet) { this.paragraphSnippet = paragraphSnippet; return this; }
        public Builder noteText(String noteText) { this.noteText = noteText; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public ResearchBookmark build() {
            return new ResearchBookmark(id, researchPaper, studentProfile, sectionName, paragraphSnippet, noteText, createdAt);
        }
    }
}
