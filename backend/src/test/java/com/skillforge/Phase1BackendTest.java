package com.skillforge;

import com.skillforge.dto.*;
import com.skillforge.entity.*;
import com.skillforge.security.jwt.JwtUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

public class Phase1BackendTest {

    private BCryptPasswordEncoder passwordEncoder;
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        jwtUtils = new JwtUtils();
        // Set sample secret & expiration for test
        org.springframework.test.util.ReflectionTestUtils.setField(jwtUtils, "jwtSecret", 
            "your_super_secret_jwt_key_that_is_at_least_256_bits_long_and_secure_for_production_use_123456");
        org.springframework.test.util.ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 86400000);
    }

    @Test
    @DisplayName("Test 1: BCrypt Password Hashing and Validation")
    void testPasswordHashing() {
        String rawPassword = "StudentPassword123!";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
        assertFalse(passwordEncoder.matches("WrongPassword", encodedPassword));
    }

    @Test
    @DisplayName("Test 2: JWT Token Generation and Validation")
    void testJwtTokenUtils() {
        String email = "teststudent@skillforge.ai";
        com.skillforge.security.services.UserDetailsImpl userPrincipal = 
            new com.skillforge.security.services.UserDetailsImpl(1L, email, "password", Collections.emptyList());
        org.springframework.security.core.Authentication auth = 
            new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(userPrincipal, null);

        String token = jwtUtils.generateJwtToken(auth);

        assertNotNull(token);
        assertTrue(jwtUtils.validateJwtToken(token));
        assertEquals(email, jwtUtils.getUserNameFromJwtToken(token));
    }

    @Test
    @DisplayName("Test 3: Student Profile DTO Construction & Mapping")
    void testStudentProfileMapping() {
        User user = User.builder()
                .id(1L)
                .email("student@college.edu")
                .password(passwordEncoder.encode("secret"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        StudentProfile profile = StudentProfile.builder()
                .id(100L)
                .user(user)
                .name("Alex Johnson")
                .college("Tech University")
                .degree("B.Tech Computer Science")
                .year(4)
                .education("Undergraduate")
                .targetCareer("Java Backend Developer")
                .currentXp(250)
                .currentLevel(2)
                .build();

        assertEquals("Alex Johnson", profile.getName());
        assertEquals("Java Backend Developer", profile.getTargetCareer());
        assertEquals(user, profile.getUser());
    }

    @Test
    @DisplayName("Test 4: Theme Preference DTO & Persistence Model")
    void testThemePreferenceModel() {
        ThemeDto themeDto = new ThemeDto("DARK");
        assertEquals("DARK", themeDto.getTheme());

        ThemePreference pref = ThemePreference.builder()
                .id(5L)
                .theme("LIGHT")
                .build();

        assertEquals("LIGHT", pref.getTheme());
    }

    @Test
    @DisplayName("Test 5: Dashboard Response Data Isolation & Construction")
    void testDashboardResponseConstruction() {
        StudentProfileDto studentDto = StudentProfileDto.builder()
                .name("Jane Smith")
                .targetCareer("Cloud Engineer")
                .college("State University")
                .build();

        DashboardResponse response = DashboardResponse.builder()
                .student(studentDto)
                .careerReadiness(75)
                .skills(Collections.emptyList())
                .skillGaps(Collections.emptyList())
                .roadmap(Collections.emptyList())
                .projectRecommendation(Collections.emptyList())
                .interview(Collections.emptyList())
                .dailyTargets(Collections.emptyList())
                .consistency(100)
                .achievements(Collections.emptyList())
                .notifications(Collections.emptyList())
                .recentActivity(Collections.emptyList())
                .profileCompletionStatus("COMPLETE")
                .themePreference("DARK")
                .aiInsight("Next Best Action: Focus on Spring Boot!")
                .build();

        assertNotNull(response.getStudent());
        assertEquals("Jane Smith", response.getStudent().getName());
        assertEquals("COMPLETE", response.getProfileCompletionStatus());
        assertEquals("DARK", response.getThemePreference());
        assertEquals(75, response.getCareerReadiness());
    }
}
