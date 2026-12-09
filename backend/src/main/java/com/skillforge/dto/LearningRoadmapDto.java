package com.skillforge.dto;

import java.util.List;

public class LearningRoadmapDto {
    private Long id;
    private String careerRoleTitle;
    private String status;
    private Integer progressPercent;
    private List<RoadmapItemDto> items;

    public LearningRoadmapDto() {}

    public LearningRoadmapDto(Long id, String careerRoleTitle, String status, Integer progressPercent, List<RoadmapItemDto> items) {
        this.id = id;
        this.careerRoleTitle = careerRoleTitle;
        this.status = status;
        this.progressPercent = progressPercent;
        this.items = items;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCareerRoleTitle() { return careerRoleTitle; }
    public void setCareerRoleTitle(String careerRoleTitle) { this.careerRoleTitle = careerRoleTitle; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getProgressPercent() { return progressPercent; }
    public void setProgressPercent(Integer progressPercent) { this.progressPercent = progressPercent; }

    public List<RoadmapItemDto> getItems() { return items; }
    public void setItems(List<RoadmapItemDto> items) { this.items = items; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String careerRoleTitle;
        private String status;
        private Integer progressPercent;
        private List<RoadmapItemDto> items;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder careerRoleTitle(String careerRoleTitle) { this.careerRoleTitle = careerRoleTitle; return this; }
        public Builder status(String status) { this.status = status; return this; }
        public Builder progressPercent(Integer progressPercent) { this.progressPercent = progressPercent; return this; }
        public Builder items(List<RoadmapItemDto> items) { this.items = items; return this; }

        public LearningRoadmapDto build() {
            return new LearningRoadmapDto(id, careerRoleTitle, status, progressPercent, items);
        }
    }
}
