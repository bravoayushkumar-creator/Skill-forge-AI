package com.skillforge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "achievements")
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "xp_reward", nullable = false)
    private Integer xpReward = 0;

    @Column(name = "badge_icon_url", length = 255)
    private String badgeIconUrl;

    public Achievement() {}

    public Achievement(Long id, String code, String title, String description, Integer xpReward, String badgeIconUrl) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.description = description;
        this.xpReward = xpReward != null ? xpReward : 0;
        this.badgeIconUrl = badgeIconUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getXpReward() { return xpReward; }
    public void setXpReward(Integer xpReward) { this.xpReward = xpReward; }

    public String getBadgeIconUrl() { return badgeIconUrl; }
    public void setBadgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String code;
        private String title;
        private String description;
        private Integer xpReward = 0;
        private String badgeIconUrl;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder code(String code) { this.code = code; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder xpReward(Integer xpReward) { this.xpReward = xpReward; return this; }
        public Builder badgeIconUrl(String badgeIconUrl) { this.badgeIconUrl = badgeIconUrl; return this; }

        public Achievement build() {
            return new Achievement(id, code, title, description, xpReward, badgeIconUrl);
        }
    }
}
