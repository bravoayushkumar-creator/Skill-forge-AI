package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "research_paper_analyses")
public class ResearchPaperAnalysis {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "research_paper_id", nullable = false, unique = true)
    private ResearchPaper researchPaper;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String objectives;

    @Column(columnDefinition = "TEXT")
    private String methodology;

    @Column(columnDefinition = "TEXT")
    private String findings;

    @Column(columnDefinition = "TEXT")
    private String limitations;

    @Column(name = "paper_comparison", columnDefinition = "TEXT")
    private String paperComparison;

    @Column(name = "research_gap_suggestions", columnDefinition = "TEXT")
    private String researchGapSuggestions;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ResearchPaperAnalysis() {}

    public ResearchPaperAnalysis(Long id, ResearchPaper researchPaper, String summary, String objectives,
                                String methodology, String findings, String limitations, String paperComparison,
                                String researchGapSuggestions, LocalDateTime createdAt) {
        this.id = id;
        this.researchPaper = researchPaper;
        this.summary = summary;
        this.objectives = objectives;
        this.methodology = methodology;
        this.findings = findings;
        this.limitations = limitations;
        this.paperComparison = paperComparison;
        this.researchGapSuggestions = researchGapSuggestions;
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

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }

    public String getObjectives() { return objectives; }
    public void setObjectives(String objectives) { this.objectives = objectives; }

    public String getMethodology() { return methodology; }
    public void setMethodology(String methodology) { this.methodology = methodology; }

    public String getFindings() { return findings; }
    public void setFindings(String findings) { this.findings = findings; }

    public String getLimitations() { return limitations; }
    public void setLimitations(String limitations) { this.limitations = limitations; }

    public String getPaperComparison() { return paperComparison; }
    public void setPaperComparison(String paperComparison) { this.paperComparison = paperComparison; }

    public String getResearchGapSuggestions() { return researchGapSuggestions; }
    public void setResearchGapSuggestions(String researchGapSuggestions) { this.researchGapSuggestions = researchGapSuggestions; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private ResearchPaper researchPaper;
        private String summary;
        private String objectives;
        private String methodology;
        private String findings;
        private String limitations;
        private String paperComparison;
        private String researchGapSuggestions;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder researchPaper(ResearchPaper researchPaper) { this.researchPaper = researchPaper; return this; }
        public Builder summary(String summary) { this.summary = summary; return this; }
        public Builder objectives(String objectives) { this.objectives = objectives; return this; }
        public Builder methodology(String methodology) { this.methodology = methodology; return this; }
        public Builder findings(String findings) { this.findings = findings; return this; }
        public Builder limitations(String limitations) { this.limitations = limitations; return this; }
        public Builder paperComparison(String paperComparison) { this.paperComparison = paperComparison; return this; }
        public Builder researchGapSuggestions(String researchGapSuggestions) { this.researchGapSuggestions = researchGapSuggestions; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public ResearchPaperAnalysis build() {
            return new ResearchPaperAnalysis(id, researchPaper, summary, objectives, methodology, findings, limitations, paperComparison, researchGapSuggestions, createdAt);
        }
    }
}
