package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "skill_gaps",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"student_profile_id", "skill_id"})
       })
public class SkillGap {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_proficiency", nullable = false, length = 20)
    private SkillProficiency currentProficiency;

    @Enumerated(EnumType.STRING)
    @Column(name = "required_proficiency", nullable = false, length = 20)
    private SkillProficiency requiredProficiency;

    @Column(name = "gap_severity", nullable = false, length = 20)
    private String gapSeverity;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column(length = 500)
    private String reason;

    @Column(name = "recommended_action", length = 500)
    private String recommendedAction;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public SkillGap() {}

    public SkillGap(Long id, StudentProfile studentProfile, Skill skill, SkillProficiency currentProficiency,
                    SkillProficiency requiredProficiency, String gapSeverity, String priority, String reason,
                    String recommendedAction, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.skill = skill;
        this.currentProficiency = currentProficiency;
        this.requiredProficiency = requiredProficiency;
        this.gapSeverity = gapSeverity;
        this.priority = priority;
        this.reason = reason;
        this.recommendedAction = recommendedAction;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public Skill getSkill() { return skill; }
    public void setSkill(Skill skill) { this.skill = skill; }

    public SkillProficiency getCurrentProficiency() { return currentProficiency; }
    public void setCurrentProficiency(SkillProficiency currentProficiency) { this.currentProficiency = currentProficiency; }

    public SkillProficiency getRequiredProficiency() { return requiredProficiency; }
    public void setRequiredProficiency(SkillProficiency requiredProficiency) { this.requiredProficiency = requiredProficiency; }

    public String getGapSeverity() { return gapSeverity; }
    public void setGapSeverity(String gapSeverity) { this.gapSeverity = gapSeverity; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private Skill skill;
        private SkillProficiency currentProficiency;
        private SkillProficiency requiredProficiency;
        private String gapSeverity;
        private String priority;
        private String reason;
        private String recommendedAction;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder skill(Skill skill) { this.skill = skill; return this; }
        public Builder currentProficiency(SkillProficiency currentProficiency) { this.currentProficiency = currentProficiency; return this; }
        public Builder requiredProficiency(SkillProficiency requiredProficiency) { this.requiredProficiency = requiredProficiency; return this; }
        public Builder gapSeverity(String gapSeverity) { this.gapSeverity = gapSeverity; return this; }
        public Builder priority(String priority) { this.priority = priority; return this; }
        public Builder reason(String reason) { this.reason = reason; return this; }
        public Builder recommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public SkillGap build() {
            return new SkillGap(id, studentProfile, skill, currentProficiency, requiredProficiency, gapSeverity, priority, reason, recommendedAction, createdAt, updatedAt);
        }
    }
}
