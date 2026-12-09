package com.skillforge.dto;

import jakarta.validation.constraints.NotBlank;

public class RoadmapStatusUpdateRequest {
    @NotBlank
    private String status;

    public RoadmapStatusUpdateRequest() {}

    public RoadmapStatusUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
