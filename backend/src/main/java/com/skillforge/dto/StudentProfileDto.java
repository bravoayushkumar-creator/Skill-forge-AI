package com.skillforge.dto;

public class StudentProfileDto {
    private String name;
    private String education;
    private String college;
    private String degree;
    private Integer year;
    private String targetCareer;
    private Integer currentXp;
    private Integer currentLevel;

    public StudentProfileDto() {}

    public StudentProfileDto(String name, String education, String college, String degree, Integer year, String targetCareer, Integer currentXp, Integer currentLevel) {
        this.name = name;
        this.education = education;
        this.college = college;
        this.degree = degree;
        this.year = year;
        this.targetCareer = targetCareer;
        this.currentXp = currentXp;
        this.currentLevel = currentLevel;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public String getCollege() { return college; }
    public void setCollege(String college) { this.college = college; }

    public String getDegree() { return degree; }
    public void setDegree(String degree) { this.degree = degree; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public String getTargetCareer() { return targetCareer; }
    public void setTargetCareer(String targetCareer) { this.targetCareer = targetCareer; }

    public Integer getCurrentXp() { return currentXp; }
    public void setCurrentXp(Integer currentXp) { this.currentXp = currentXp; }

    public Integer getCurrentLevel() { return currentLevel; }
    public void setCurrentLevel(Integer currentLevel) { this.currentLevel = currentLevel; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private String education;
        private String college;
        private String degree;
        private Integer year;
        private String targetCareer;
        private Integer currentXp;
        private Integer currentLevel;

        public Builder name(String name) { this.name = name; return this; }
        public Builder education(String education) { this.education = education; return this; }
        public Builder college(String college) { this.college = college; return this; }
        public Builder degree(String degree) { this.degree = degree; return this; }
        public Builder year(Integer year) { this.year = year; return this; }
        public Builder targetCareer(String targetCareer) { this.targetCareer = targetCareer; return this; }
        public Builder currentXp(Integer currentXp) { this.currentXp = currentXp; return this; }
        public Builder currentLevel(Integer currentLevel) { this.currentLevel = currentLevel; return this; }

        public StudentProfileDto build() {
            return new StudentProfileDto(name, education, college, degree, year, targetCareer, currentXp, currentLevel);
        }
    }
}
