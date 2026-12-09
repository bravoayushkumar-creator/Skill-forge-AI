package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "research_reading_progress")
public class ResearchReadingProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "research_paper_id", nullable = false, unique = true)
    private ResearchPaper researchPaper;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "progress_percent", nullable = false)
    private Integer progressPercent = 0;

    @Column(name = "last_read_section", length = 100)
    private String lastReadSection;

    @Column(name = "sections_completed_json", columnDefinition = "TEXT")
    private String sectionsCompletedJson;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ResearchReadingProgress() {}

    public ResearchReadingProgress(Long id, ResearchPaper researchPaper, StudentProfile studentProfile,
                                   Integer progressPercent, String lastReadSection,
                                   String sectionsCompletedJson, LocalDateTime updatedAt) {
        this.id = id;
        this.researchPaper = researchPaper;
        this.studentProfile = studentProfile;
        this.progressPercent = progressPercent != null ? progressPercent : 0;
        this.lastReadSection = lastReadSection;
        this.sectionsCompletedJson = sectionsCompletedJson;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ResearchPaper getResearchPaper() { return researchPaper; }
    public void setResearchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public Integer getProgressPercent() { return progressPercent; }
    public void setProgressPercent(Integer progressPercent) { this.progressPercent = progressPercent; }

    public String getLastReadSection() { return lastReadSection; }
    public void setLastReadSection(String lastReadSection) { this.lastReadSection = lastReadSection; }

    public String getSectionsCompletedJson() { return sectionsCompletedJson; }
    public void setSectionsCompletedJson(String sectionsCompletedJson) { this.sectionsCompletedJson = sectionsCompletedJson; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private ResearchPaper researchPaper;
        private StudentProfile studentProfile;
        private Integer progressPercent = 0;
        private String lastReadSection;
        private String sectionsCompletedJson;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder researchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder progressPercent(Integer progressPercent) { this.progressPercent = progressPercent; return this; }
        public Builder lastReadSection(String lastReadSection) { this.lastReadSection = lastReadSection; return this; }
        public Builder sectionsCompletedJson(String sectionsCompletedJson) { this.sectionsCompletedJson = sectionsCompletedJson; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public ResearchReadingProgress build() {
            return new ResearchReadingProgress(id, researchPaper, studentProfile, progressPercent, lastReadSection, sectionsCompletedJson, updatedAt);
        }
    }
}
