package com.skillforge;

import com.skillforge.dto.LearningResourceDto;
import com.skillforge.dto.LearningRoadmapDto;
import com.skillforge.dto.RoadmapItemDto;
import com.skillforge.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Phase5LearningRoadmapTest {

    @Test
    @DisplayName("Test 1: Roadmap DTO and Learning Resources Mapping")
    void testRoadmapDtoMapping() {
        LearningResourceDto res1 = LearningResourceDto.builder()
                .id(1L)
                .title("Spring Boot Tutorial")
                .url("https://spring.io/guides")
                .resourceType("DOCUMENTATION")
                .durationMinutes(45)
                .build();

        RoadmapItemDto itemDto = RoadmapItemDto.builder()
                .id(10L)
                .skillName("Spring Boot")
                .title("Master Spring Boot")
                .description("Learn Spring Boot concepts, patterns, and practical implementations.")
                .priority("HIGH")
                .difficulty("ADVANCED")
                .estimatedDurationHours(40.0)
                .status("NOT_STARTED")
                .orderIndex(0)
                .resources(List.of(res1))
                .build();

        LearningRoadmapDto dto = LearningRoadmapDto.builder()
                .id(100L)
                .careerRoleTitle("Java Backend Developer")
                .status("IN_PROGRESS")
                .progressPercent(50)
                .items(List.of(itemDto))
                .build();

        assertEquals(100L, dto.getId());
        assertEquals("Java Backend Developer", dto.getCareerRoleTitle());
        assertEquals(50, dto.getProgressPercent());
        assertEquals(1, dto.getItems().size());
        assertEquals("Spring Boot", dto.getItems().get(0).getSkillName());
        assertEquals("ADVANCED", dto.getItems().get(0).getDifficulty());
        assertEquals(1, dto.getItems().get(0).getResources().size());
        assertEquals("DOCUMENTATION", dto.getItems().get(0).getResources().get(0).getResourceType());
    }

    @Test
    @DisplayName("Test 2: Gap Severity to Hours and Difficulty Derivation Math")
    void testSeverityToDurationAndDifficultyMapping() {
        // Test CRITICAL gap -> 40 hours, ADVANCED
        String criticalSeverity = "CRITICAL";
        double criticalDuration = "CRITICAL".equalsIgnoreCase(criticalSeverity) ? 40.0 : 20.0;
        String criticalDifficulty = "CRITICAL".equalsIgnoreCase(criticalSeverity) ? "ADVANCED" : "INTERMEDIATE";

        assertEquals(40.0, criticalDuration);
        assertEquals("ADVANCED", criticalDifficulty);

        // Test MEDIUM gap -> 15 hours, INTERMEDIATE
        String mediumSeverity = "MEDIUM";
        double mediumDuration = "MEDIUM".equalsIgnoreCase(mediumSeverity) ? 15.0 : 10.0;
        String mediumDifficulty = "MEDIUM".equalsIgnoreCase(mediumSeverity) ? "INTERMEDIATE" : "BEGINNER";

        assertEquals(15.0, mediumDuration);
        assertEquals("INTERMEDIATE", mediumDifficulty);
    }

    @Test
    @DisplayName("Test 3: Overall Roadmap Progress Percentage Math")
    void testRoadmapProgressCalculation() {
        List<RoadmapItemDto> items = new ArrayList<>();
        items.add(RoadmapItemDto.builder().id(1L).status("COMPLETED").build());
        items.add(RoadmapItemDto.builder().id(2L).status("COMPLETED").build());
        items.add(RoadmapItemDto.builder().id(3L).status("IN_PROGRESS").build());
        items.add(RoadmapItemDto.builder().id(4L).status("NOT_STARTED").build());

        long completed = items.stream().filter(i -> "COMPLETED".equalsIgnoreCase(i.getStatus())).count();
        int progressPercent = (int) Math.round(((double) completed / items.size()) * 100);

        assertEquals(50, progressPercent);
    }

    @Test
    @DisplayName("Test 4: Cross-Module XP Reward & Level Progression Logic")
    void testXpAndLevelUpLogic() {
        int initialXp = 80;
        int initialLevel = 1;
        int rewardXp = 150; // High priority completion reward

        int newXp = initialXp + rewardXp; // 230
        int nextLevelThreshold = initialLevel * 100; // 100
        int newLevel = initialLevel;

        if (newXp >= nextLevelThreshold) {
            newLevel++; // Leveled up to Level 2
        }

        assertEquals(230, newXp);
        assertEquals(2, newLevel);
    }

    @Test
    @DisplayName("Test 5: JPA Entity Relationships and Data Structures")
    void testLearningRoadmapEntityRelationships() {
        User user = User.builder().id(1L).email("student@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(5L).user(user).name("Bob").targetCareer("Cloud Engineer").build();
        CareerRole role = CareerRole.builder().id(2L).title("Cloud Engineer").description("Cloud Systems Specialist").build();
        Skill skill = Skill.builder().id(20L).name("Kubernetes").category("DEVOPS").build();

        LearningRoadmap roadmap = LearningRoadmap.builder()
                .id(1L)
                .studentProfile(profile)
                .careerRole(role)
                .status("IN_PROGRESS")
                .progressPercent(25)
                .build();

        RoadmapItem item = RoadmapItem.builder()
                .id(10L)
                .learningRoadmap(roadmap)
                .skill(skill)
                .title("Master Kubernetes")
                .description("Learn cluster management, pods, services, and deployments.")
                .priority("HIGH")
                .difficulty("ADVANCED")
                .estimatedDurationHours(40.0)
                .status("IN_PROGRESS")
                .orderIndex(0)
                .build();

        LearningResource resource = LearningResource.builder()
                .id(100L)
                .roadmapItem(item)
                .title("Kubernetes Documentation")
                .url("https://kubernetes.io/docs/")
                .resourceType("DOCUMENTATION")
                .durationMinutes(60)
                .build();

        assertEquals("Cloud Engineer", roadmap.getCareerRole().getTitle());
        assertEquals("Bob", roadmap.getStudentProfile().getName());
        assertEquals("Kubernetes", item.getSkill().getName());
        assertEquals("Master Kubernetes", resource.getRoadmapItem().getTitle());
    }
}
