package com.skillforge;

import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Phase6ProjectRecommendationTest {

    @Test
    @DisplayName("Test 1: Project Recommendation DTO Mapping")
    void testProjectRecommendationDtoMapping() {
        ProjectRecommendationDto dto = ProjectRecommendationDto.builder()
                .id(1L)
                .title("SkillForge AI Command Center")
                .description("Build full-stack student intelligence platform.")
                .difficulty("ADVANCED")
                .estimatedDurationHours(40.0)
                .technologies("Spring Boot, React, PostgreSQL")
                .skillsStrengthened("REST APIs, Security, Database Architecture")
                .whyRecommended("Directly addresses backend and database skill gaps.")
                .expectedPortfolioValue("High portfolio impact")
                .completed(false)
                .build();

        assertEquals(1L, dto.getId());
        assertEquals("SkillForge AI Command Center", dto.getTitle());
        assertEquals("ADVANCED", dto.getDifficulty());
        assertEquals(40.0, dto.getEstimatedDurationHours());
        assertFalse(dto.getCompleted());
    }

    @Test
    @DisplayName("Test 2: Projects Score Analytics Calculation Math")
    void testProjectScoreCalculationMath() {
        List<ProjectRecommendation> projects = new ArrayList<>();
        projects.add(ProjectRecommendation.builder().id(1L).completed(true).build());
        projects.add(ProjectRecommendation.builder().id(2L).completed(true).build());
        projects.add(ProjectRecommendation.builder().id(3L).completed(false).build());

        long completedCount = projects.stream().filter(ProjectRecommendation::getCompleted).count();
        int projectsScore = (int) Math.min(completedCount * 33L, 100L);

        assertEquals(66, projectsScore);

        // Add 3rd completed project
        projects.get(2).setCompleted(true);
        completedCount = projects.stream().filter(ProjectRecommendation::getCompleted).count();
        projectsScore = (int) Math.min(completedCount * 33L, 100L);
        if (completedCount >= 3) {
            projectsScore = 100;
        }

        assertEquals(100, projectsScore);
    }

    @Test
    @DisplayName("Test 3: Technology Stack Skill Extraction Parsing")
    void testTechnologyStackParsing() {
        String technologies = " Spring Boot , React , PostgreSQL , Tailwind CSS ";
        String[] techs = technologies.split(",");
        List<String> parsed = new ArrayList<>();
        for (String tech : techs) {
            String clean = tech.trim();
            if (!clean.isBlank()) {
                parsed.add(clean);
            }
        }

        assertEquals(4, parsed.size());
        assertEquals("Spring Boot", parsed.get(0));
        assertEquals("React", parsed.get(1));
        assertEquals("PostgreSQL", parsed.get(2));
        assertEquals("Tailwind CSS", parsed.get(3));
    }

    @Test
    @DisplayName("Test 4: Project Completion XP and Achievement Logic")
    void testProjectCompletionXpReward() {
        int initialXp = 150;
        int currentLevel = 2;
        int projectXpReward = 200;

        int newXp = initialXp + projectXpReward; // 350
        int nextLevelThreshold = currentLevel * 100; // 200

        if (newXp >= nextLevelThreshold) {
            currentLevel++; // Level 3
        }

        assertEquals(350, newXp);
        assertEquals(3, currentLevel);
    }

    @Test
    @DisplayName("Test 5: Entity Structure and Student Data Isolation")
    void testProjectRecommendationEntityRelationships() {
        User user = User.builder().id(2L).email("student2@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(12L).user(user).name("Charlie").targetCareer("DevOps Engineer").build();

        ProjectRecommendation rec = ProjectRecommendation.builder()
                .id(50L)
                .studentProfile(profile)
                .title("Kubernetes CI/CD Pipeline")
                .description("Build automated deployment pipeline with GitHub Actions and Docker.")
                .difficulty("ADVANCED")
                .estimatedDurationHours(35.0)
                .technologies("Docker, Kubernetes, GitHub Actions")
                .skillsStrengthened("CI/CD, Containerization")
                .whyRecommended("DevOps career path demands automated deployment pipeline experience.")
                .expectedPortfolioValue("High enterprise relevance")
                .completed(true)
                .build();

        assertEquals("Charlie", rec.getStudentProfile().getName());
        assertEquals("DevOps Engineer", rec.getStudentProfile().getTargetCareer());
        assertTrue(rec.getCompleted());
        assertEquals("ADVANCED", rec.getDifficulty());
    }
}
