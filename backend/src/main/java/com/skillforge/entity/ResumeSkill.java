package com.skillforge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "resume_skills")
public class ResumeSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "extracted_text_section", length = 500)
    private String extractedTextSection;

    public ResumeSkill() {}

    public ResumeSkill(Long id, Resume resume, Skill skill, String extractedTextSection) {
        this.id = id;
        this.resume = resume;
        this.skill = skill;
        this.extractedTextSection = extractedTextSection;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Resume getResume() { return resume; }
    public void setResume(Resume resume) { this.resume = resume; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    public String getExtractedTextSection() { return extractedTextSection; }
    public void setExtractedTextSection(String extractedTextSection) { this.extractedTextSection = extractedTextSection; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private Resume resume;
        private Skill skill;
        private String extractedTextSection;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder resume(Resume resume) { this.resume = resume; return this; }
        public Builder skill(Skill skill) { this.skill = skill; return this; }
        public Builder extractedTextSection(String extractedTextSection) { this.extractedTextSection = extractedTextSection; return this; }

        public ResumeSkill build() {
            return new ResumeSkill(id, resume, skill, extractedTextSection);
        }
    }
}
