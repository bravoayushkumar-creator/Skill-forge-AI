package com.skillforge.dto;

import java.util.List;

public class UserMeResponse {
    private Long id;
    private String email;
    private List<String> roles;
    private StudentProfileDto profile;

    public UserMeResponse() {}

    public UserMeResponse(Long id, String email, List<String> roles, StudentProfileDto profile) {
        this.id = id;
        this.email = email;
        this.roles = roles;
        this.profile = profile;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }

    public StudentProfileDto getProfile() { return profile; }
    public void setProfile(StudentProfileDto profile) { this.profile = profile; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String email;
        private List<String> roles;
        private StudentProfileDto profile;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder roles(List<String> roles) { this.roles = roles; return this; }
        public Builder profile(StudentProfileDto profile) { this.profile = profile; return this; }

        public UserMeResponse build() {
            return new UserMeResponse(id, email, roles, profile);
        }
    }
}
