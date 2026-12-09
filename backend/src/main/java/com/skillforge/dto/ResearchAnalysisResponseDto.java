package com.skillforge.dto;

public class ResearchAnalysisResponseDto {
    private Long id;
    private String summary;
    private String objectives;
    private String methodology;
    private String findings;
    private String limitations;
    private String paperComparison;
    private String researchGapSuggestions;

    public ResearchAnalysisResponseDto() {}

    public ResearchAnalysisResponseDto(Long id, String summary, String objectives, String methodology,
                                       String findings, String limitations, String paperComparison, String researchGapSuggestions) {
        this.id = id;
        this.summary = summary;
        this.objectives = objectives;
        this.methodology = methodology;
        this.findings = findings;
        this.limitations = limitations;
        this.paperComparison = paperComparison;
        this.researchGapSuggestions = researchGapSuggestions;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String summary;
        private String objectives;
        private String methodology;
        private String findings;
        private String limitations;
        private String paperComparison;
        private String researchGapSuggestions;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder summary(String summary) { this.summary = summary; return this; }
        public Builder objectives(String objectives) { this.objectives = objectives; return this; }
        public Builder methodology(String methodology) { this.methodology = methodology; return this; }
        public Builder findings(String findings) { this.findings = findings; return this; }
        public Builder limitations(String limitations) { this.limitations = limitations; return this; }
        public Builder paperComparison(String paperComparison) { this.paperComparison = paperComparison; return this; }
        public Builder researchGapSuggestions(String researchGapSuggestions) { this.researchGapSuggestions = researchGapSuggestions; return this; }

        public ResearchAnalysisResponseDto build() {
            return new ResearchAnalysisResponseDto(id, summary, objectives, methodology, findings, limitations, paperComparison, researchGapSuggestions);
        }
    }
}
