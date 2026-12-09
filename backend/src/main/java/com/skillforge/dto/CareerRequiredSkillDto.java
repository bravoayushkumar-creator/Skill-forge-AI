package com.skillforge.dto;

public class CareerRequiredSkillDto {
    private String skillName;
    private String category;
    private String expectedProficiency;
    private String importance;

    public CareerRequiredSkillDto() {}

    public CareerRequiredSkillDto(String skillName, String category, String expectedProficiency, String importance) {
        this.skillName = skillName;
        this.category = category;
        this.expectedProficiency = expectedProficiency;
        this.importance = importance;
    }

    public String getSkillName() { return skillName; }
    public void setSkillName(String skillName) { this.skillName = skillName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getExpectedProficiency() { return expectedProficiency; }
    public void setExpectedProficiency(String expectedProficiency) { this.expectedProficiency = expectedProficiency; }

    public String getImportance() { return importance; }
    public void setImportance(String importance) { this.importance = importance; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String skillName;
        private String category;
        private String expectedProficiency;
        private String importance;

        public Builder skillName(String skillName) { this.skillName = skillName; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder expectedProficiency(String expectedProficiency) { this.expectedProficiency = expectedProficiency; return this; }
        public Builder importance(String importance) { this.importance = importance; return this; }

        public CareerRequiredSkillDto build() {
            return new CareerRequiredSkillDto(skillName, category, expectedProficiency, importance);
        }
    }
}
