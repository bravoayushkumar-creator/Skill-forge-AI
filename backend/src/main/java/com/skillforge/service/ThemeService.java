package com.skillforge.service;

import com.skillforge.dto.ThemeDto;
import com.skillforge.entity.ThemePreference;
import com.skillforge.entity.User;
import com.skillforge.repository.ThemePreferenceRepository;
import com.skillforge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ThemeService {

    @Autowired
    private ThemePreferenceRepository themePreferenceRepository;

    @Autowired
    private UserRepository userRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    public ThemeDto getTheme() {
        User user = getAuthenticatedUser();
        ThemePreference pref = themePreferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> ThemePreference.builder().user(user).theme("SYSTEM").build());
        return new ThemeDto(pref.getTheme());
    }

    public ThemeDto updateTheme(ThemeDto dto) {
        User user = getAuthenticatedUser();
        ThemePreference pref = themePreferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> ThemePreference.builder().user(user).theme("SYSTEM").build());
        pref.setTheme(dto.getTheme().toUpperCase());
        ThemePreference saved = themePreferenceRepository.save(pref);
        return new ThemeDto(saved.getTheme());
    }
}
