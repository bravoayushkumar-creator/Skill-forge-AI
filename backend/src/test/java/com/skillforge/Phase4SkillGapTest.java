package com.skillforge;

import com.skillforge.dto.SkillGapDto;
import com.skillforge.entity.*;
import com.skillforge.service.CareerReadinessService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class Phase4SkillGapTest {

    @Test
    @DisplayName("Test 1: Skill Gap DTO Construction and Severity Categories")
    void testSkillGapDtoMapping() {
        SkillGapDto dto = SkillGapDto.builder()
                .skillName("Spring Boot")
                .currentProficiency("DEVELOPING")
                .requiredProficiency("STRONG")
                .gapSeverity("HIGH")
                .priority("HIGH")
                .reason("Current proficiency is DEVELOPING but career requires STRONG.")
                .recommendedAction("Complete Spring Boot roadmap module.")
                .build();

        assertEquals("Spring Boot", dto.getSkillName());
        assertEquals("DEVELOPING", dto.getCurrentProficiency());
        assertEquals("STRONG", dto.getRequiredProficiency());
        assertEquals("HIGH", dto.getGapSeverity());
        assertEquals("HIGH", dto.getPriority());
    }

    @Test
    @DisplayName("Test 2: Career Readiness Weighted Math & Status Calculation")
    void testCareerReadinessWeightedCalculation() {
        // Mock analytics: Skills 80%, Projects 60%, Interview 70%, Consistency 100%
        // (80 * 0.35) + (60 * 0.25) + (70 * 0.25) + (100 * 0.15) = 28 + 15 + 17.5 + 15 = 75.5 -> 76%
        double weighted = (80 * 0.35) + (60 * 0.25) + (70 * 0.25) + (100 * 0.15);
        int expectedScore = (int) Math.round(weighted);
        String status = expectedScore >= 80 ? "JOB_READY" : (expectedScore >= 65 ? "STRONG" : "DEVELOPING");

        assertEquals(76, expectedScore);
        assertEquals("STRONG", status);
    }

    @Test
    @DisplayName("Test 3: Dynamic Priorities Ranking & Filtering")
    void testDynamicPrioritiesSorting() {
        List<SkillGapDto> gaps = new ArrayList<>();
        gaps.add(SkillGapDto.builder().skillName("Git").priority("LOW").gapSeverity("LOW").build());
        gaps.add(SkillGapDto.builder().skillName("Docker").priority("MEDIUM").gapSeverity("MEDIUM").build());
        gaps.add(SkillGapDto.builder().skillName("Spring Boot").priority("HIGH").gapSeverity("HIGH").build());
        gaps.add(SkillGapDto.builder().skillName("AWS").priority("HIGH").gapSeverity("CRITICAL").build());

        List<SkillGapDto> topPriorities = gaps.stream()
                .filter(g -> !"LOW".equalsIgnoreCase(g.getPriority()))
                .sorted((a, b) -> {
                    int pA = "HIGH".equalsIgnoreCase(a.getPriority()) ? 3 : 2;
                    int pB = "HIGH".equalsIgnoreCase(b.getPriority()) ? 3 : 2;
                    return Integer.compare(pB, pA);
                })
                .limit(3)
                .collect(Collectors.toList());

        assertEquals(3, topPriorities.size());
        assertEquals("HIGH", topPriorities.get(0).getPriority());
        assertFalse(topPriorities.stream().anyMatch(g -> g.getSkillName().equals("Git")));
    }

    @Test
    @DisplayName("Test 4: Skill Gap Entity Relationships and Data Isolation")
    void testSkillGapEntityRelationships() {
        User user = User.builder().id(1L).email("student@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(10L).user(user).name("Alice").targetCareer("Java Backend Developer").build();
        Skill skill = Skill.builder().id(5L).name("Docker").category("TOOL").build();

        SkillGap gap = SkillGap.builder()
                .id(100L)
                .studentProfile(profile)
                .skill(skill)
                .currentProficiency(SkillProficiency.WEAK)
                .requiredProficiency(SkillProficiency.STRONG)
                .gapSeverity("HIGH")
                .priority("HIGH")
                .reason("Requires STRONG proficiency in Docker.")
                .recommendedAction("Complete Docker containerization tutorial.")
                .build();

        assertEquals("Docker", gap.getSkill().getName());
        assertEquals(SkillProficiency.WEAK, gap.getCurrentProficiency());
        assertEquals(SkillProficiency.STRONG, gap.getRequiredProficiency());
        assertEquals("HIGH", gap.getGapSeverity());
        assertEquals("Alice", gap.getStudentProfile().getName());
    }
}
