package com.skillforge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_achievements",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = {"student_profile_id", "achievement_id"})
       })
public class UserAchievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievement achievement;

    @Column(name = "unlocked_at", nullable = false)
    private LocalDateTime unlockedAt;

    public UserAchievement() {}

    public UserAchievement(Long id, StudentProfile studentProfile, Achievement achievement, LocalDateTime unlockedAt) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.achievement = achievement;
        this.unlockedAt = unlockedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (unlockedAt == null) unlockedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public Achievement getAchievement() { return achievement; }
    public void setAchievement(Achievement achievement) { this.achievement = achievement; }

    public LocalDateTime getUnlockedAt() { return unlockedAt; }
    public void setUnlockedAt(LocalDateTime unlockedAt) { this.unlockedAt = unlockedAt; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private Achievement achievement;
        private LocalDateTime unlockedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder achievement(Achievement achievement) { this.achievement = achievement; return this; }
        public Builder unlockedAt(LocalDateTime unlockedAt) { this.unlockedAt = unlockedAt; return this; }

        public UserAchievement build() {
            return new UserAchievement(id, studentProfile, achievement, unlockedAt);
        }
    }
}
