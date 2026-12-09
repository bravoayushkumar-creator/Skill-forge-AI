package com.skillforge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "career_required_skills",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"career_role_id", "skill_id"})
       })
public class CareerRequiredSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "career_role_id", nullable = false)
    private CareerRole careerRole;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "expected_proficiency", nullable = false, length = 20)
    private SkillProficiency expectedProficiency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillImportance importance;

    public CareerRequiredSkill() {}

    public CareerRequiredSkill(Long id, CareerRole careerRole, Skill skill, SkillProficiency expectedProficiency, SkillImportance importance) {
        this.id = id;
        this.careerRole = careerRole;
        this.skill = skill;
        this.expectedProficiency = expectedProficiency;
        this.importance = importance;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public CareerRole getCareerRole() { return careerRole; }
    public void setCareerRole(CareerRole careerRole) { this.careerRole = careerRole; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    public SkillProficiency getExpectedProficiency() { return expectedProficiency; }
    public void setExpectedProficiency(SkillProficiency expectedProficiency) { this.expectedProficiency = expectedProficiency; }

    public SkillImportance getImportance() { return importance; }
    public void setImportance(SkillImportance importance) { this.importance = importance; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private CareerRole careerRole;
        private Skill skill;
        private SkillProficiency expectedProficiency;
        private SkillImportance importance;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder careerRole(CareerRole careerRole) { this.careerRole = careerRole; return this; }
        public Builder skill(Skill skill) { this.skill = skill; return this; }
        public Builder expectedProficiency(SkillProficiency expectedProficiency) { this.expectedProficiency = expectedProficiency; return this; }
        public Builder importance(SkillImportance importance) { this.importance = importance; return this; }

        public CareerRequiredSkill build() {
            return new CareerRequiredSkill(id, careerRole, skill, expectedProficiency, importance);
        }
    }
}
