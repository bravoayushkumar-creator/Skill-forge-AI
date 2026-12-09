package com.skillforge.dto;

public class LearningResourceDto {
    private Long id;
    private String title;
    private String url;
    private String resourceType;
    private Integer durationMinutes;

    public LearningResourceDto() {}

    public LearningResourceDto(Long id, String title, String url, String resourceType, Integer durationMinutes) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.resourceType = resourceType;
        this.durationMinutes = durationMinutes;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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
        private String title;
        private String url;
        private String resourceType;
        private Integer durationMinutes;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder url(String url) { this.url = url; return this; }
        public Builder resourceType(String resourceType) { this.resourceType = resourceType; return this; }
        public Builder durationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; return this; }

        public LearningResourceDto build() {
            return new LearningResourceDto(id, title, url, resourceType, durationMinutes);
        }
    }
}
