package com.skillforge.dto;

public class SkillDto {
    private String name;
    private String category;
    private String proficiency;
    private Double confidenceScore;

    public SkillDto() {}

    public SkillDto(String name, String category, String proficiency, Double confidenceScore) {
        this.name = name;
        this.category = category;
        this.proficiency = proficiency;
        this.confidenceScore = confidenceScore;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getProficiency() { return proficiency; }
    public void setProficiency(String proficiency) { this.proficiency = proficiency; }

    public Double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private String category;
        private String proficiency;
        private Double confidenceScore;

        public Builder name(String name) { this.name = name; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder proficiency(String proficiency) { this.proficiency = proficiency; return this; }
        public Builder confidenceScore(Double confidenceScore) { this.confidenceScore = confidenceScore; return this; }

        public SkillDto build() {
            return new SkillDto(name, category, proficiency, confidenceScore);
        }
    }
}
