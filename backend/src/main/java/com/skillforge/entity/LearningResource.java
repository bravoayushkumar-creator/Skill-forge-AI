package com.skillforge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "learning_resources")
public class LearningResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "roadmap_item_id", nullable = false)
    private RoadmapItem roadmapItem;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(name = "resource_type", nullable = false, length = 30)
    private String resourceType;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    public LearningResource() {}

    public LearningResource(Long id, RoadmapItem roadmapItem, String title, String url, String resourceType, Integer durationMinutes) {
        this.id = id;
        this.roadmapItem = roadmapItem;
        this.title = title;
        this.url = url;
        this.resourceType = resourceType;
        this.durationMinutes = durationMinutes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public RoadmapItem getRoadmapItem() { return roadmapItem; }
    public void setRoadmapItem(RoadmapItem roadmapItem) { this.roadmapItem = roadmapItem; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private RoadmapItem roadmapItem;
        private String title;
        private String url;
        private String resourceType;
        private Integer durationMinutes;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder roadmapItem(RoadmapItem roadmapItem) { this.roadmapItem = roadmapItem; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder url(String url) { this.url = url; return this; }
        public Builder resourceType(String resourceType) { this.resourceType = resourceType; return this; }
        public Builder durationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; return this; }

        public LearningResource build() {
            return new LearningResource(id, roadmapItem, title, url, resourceType, durationMinutes);
        }
    }
}
