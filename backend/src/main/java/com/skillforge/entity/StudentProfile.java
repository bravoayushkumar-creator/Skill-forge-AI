package com.skillforge.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnore
    private User user;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String education;

    @Column(nullable = false, length = 150)
    private String college;

    @Column(nullable = false, length = 100)
    private String degree;

    @Column(nullable = false)
    private Integer year;

    @Column(name = "target_career", nullable = false, length = 100)
    private String targetCareer;

    @Column(name = "current_xp", nullable = false)
    private Integer currentXp = 0;

    @Column(name = "current_level", nullable = false)
    private Integer currentLevel = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public StudentProfile() {}

    public StudentProfile(Long id, User user, String name, String education, String college, String degree,
                          Integer year, String targetCareer, Integer currentXp, Integer currentLevel,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.user = user;
        this.name = name;
        this.education = education;
        this.college = college;
        this.degree = degree;
        this.year = year;
        this.targetCareer = targetCareer;
        this.currentXp = currentXp != null ? currentXp : 0;
        this.currentLevel = currentLevel != null ? currentLevel : 1;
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

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private User user;
        private String name;
        private String education;
        private String college;
        private String degree;
        private Integer year;
        private String targetCareer;
        private Integer currentXp = 0;
        private Integer currentLevel = 1;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder user(User user) { this.user = user; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder education(String education) { this.education = education; return this; }
        public Builder college(String college) { this.college = college; return this; }
        public Builder degree(String degree) { this.degree = degree; return this; }
        public Builder year(Integer year) { this.year = year; return this; }
        public Builder targetCareer(String targetCareer) { this.targetCareer = targetCareer; return this; }
        public Builder currentXp(Integer currentXp) { this.currentXp = currentXp; return this; }
        public Builder currentLevel(Integer currentLevel) { this.currentLevel = currentLevel; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public StudentProfile build() {
            return new StudentProfile(id, user, name, education, college, degree, year, targetCareer, currentXp, currentLevel, createdAt, updatedAt);
        }
    }
}
