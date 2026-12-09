package com.skillforge.dto;

import jakarta.validation.constraints.NotBlank;

public class GitHubConnectRequest {
    @NotBlank
    private String username;

    public GitHubConnectRequest() {}

    public GitHubConnectRequest(String username) {
        this.username = username;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
}
