package com.skillforge.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

public class RegisterRequest {
    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Size(min = 6, max = 40)
    private String password;

    private Set<String> role;

    @NotBlank
    private String education;

    @NotBlank
    private String college;

    @NotBlank
    private String degree;

    @NotNull
    private Integer year;

    @NotBlank
    private String targetCareer;

    public RegisterRequest() {}

    public RegisterRequest(String name, String email, String password, Set<String> role, String education, String college, String degree, Integer year, String targetCareer) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.education = education;
        this.college = college;
        this.degree = degree;
        this.year = year;
        this.targetCareer = targetCareer;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Set<String> getRole() { return role; }
    public void setRole(Set<String> role) { this.role = role; }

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
}
