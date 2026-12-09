package com.skillforge.dto;

import jakarta.validation.constraints.Pattern;

public class ThemeDto {
    @Pattern(regexp = "^(?i)(LIGHT|DARK|SYSTEM)$", message = "Theme must be LIGHT, DARK, or SYSTEM")
    private String theme;

    public ThemeDto() {}

    public ThemeDto(String theme) {
        this.theme = theme;
    }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String theme;

        public Builder theme(String theme) { this.theme = theme; return this; }

        public ThemeDto build() {
            return new ThemeDto(theme);
        }
    }
}
