package com.skillforge.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "daily_activities")
public class DailyActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "activity_type", nullable = false, length = 50)
    private String activityType;

    @Column(length = 500)
    private String description;

    @Column(name = "xp_earned", nullable = false)
    private Integer xpEarned = 0;

    @Column(name = "activity_date", nullable = false)
    private LocalDateTime activityDate;

    public DailyActivity() {}

    public DailyActivity(Long id, StudentProfile studentProfile, String activityType, String description, Integer xpEarned, LocalDateTime activityDate) {
        this.id = id;
        this.studentProfile = studentProfile;
        this.activityType = activityType;
        this.description = description;
        this.xpEarned = xpEarned != null ? xpEarned : 0;
        this.activityDate = activityDate;
    }

    @PrePersist
    protected void onCreate() {
        if (activityDate == null) activityDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public StudentProfile getStudentProfile() { return studentProfile; }
    public void setStudentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; }

    public String getActivityType() { return activityType; }
    public void setActivityType(String activityType) { this.activityType = activityType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getXpEarned() { return xpEarned; }
    public void setXpEarned(Integer xpEarned) { this.xpEarned = xpEarned; }

    public LocalDateTime getActivityDate() { return activityDate; }
    public void setActivityDate(LocalDateTime activityDate) { this.activityDate = activityDate; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private StudentProfile studentProfile;
        private String activityType;
        private String description;
        private Integer xpEarned = 0;
        private LocalDateTime activityDate;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder studentProfile(StudentProfile studentProfile) { this.studentProfile = studentProfile; return this; }
        public Builder activityType(String activityType) { this.activityType = activityType; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder xpEarned(Integer xpEarned) { this.xpEarned = xpEarned; return this; }
        public Builder activityDate(LocalDateTime activityDate) { this.activityDate = activityDate; return this; }

        public DailyActivity build() {
            return new DailyActivity(id, studentProfile, activityType, description, xpEarned, activityDate);
        }
    }
}
