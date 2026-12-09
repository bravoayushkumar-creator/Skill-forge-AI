package com.skillforge;

import com.skillforge.ai.SkillDictionary;
import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Phase2ResumeTest {

    @Test
    @DisplayName("Test 1: Skill Extraction from Sample Resume Text")
    void testSkillExtractionFromText() {
        String sampleResumeText = """
            John Doe - Senior Software Engineer
            Email: john@example.com
            Experience:
            - Developed microservices using Java, Spring Boot, Hibernate, and REST APIs.
            - Built responsive web interfaces with React, JavaScript, and Tailwind CSS.
            - Managed PostgreSQL databases and Redis caching layer.
            - Deployed applications on AWS using Docker containers and Git CI/CD.
            """;

        List<String> extractedSkills = SkillDictionary.extractSkills(sampleResumeText);

        assertNotNull(extractedSkills);
        assertTrue(extractedSkills.contains("Java"));
        assertTrue(extractedSkills.contains("Spring Boot"));
        assertTrue(extractedSkills.contains("React"));
        assertTrue(extractedSkills.contains("PostgreSQL"));
        assertTrue(extractedSkills.contains("Docker"));
        assertTrue(extractedSkills.contains("AWS"));
    }

    @Test
    @DisplayName("Test 2: Resume Analysis Score Calculation")
    void testResumeAnalysisResultStructure() {
        List<String> detected = List.of("Java", "Spring Boot", "SQL", "React");
        List<String> missing = List.of("Docker", "AWS");
        List<String> recs = List.of("Add Docker containerization evidence", "Deploy project on AWS");

        ResumeAnalysisResultDto result = ResumeAnalysisResultDto.builder()
                .score(80)
                .detectedSkills(detected)
                .missingSkills(missing)
                .careerRelevance("Strong alignment for Java Backend Developer role.")
                .improvementRecommendations(recs)
                .fallbackModeActive(false)
                .build();

        assertEquals(80, result.getScore());
        assertEquals(4, result.getDetectedSkills().size());
        assertEquals(2, result.getMissingSkills().size());
        assertFalse(result.getFallbackModeActive());
    }

    @Test
    @DisplayName("Test 3: Resume Entity Persistence Mapping")
    void testResumeEntityMapping() {
        User user = User.builder().id(1L).email("student@college.edu").build();
        StudentProfile profile = StudentProfile.builder().id(10L).user(user).name("Alice").build();

        Resume resume = Resume.builder()
                .id(100L)
                .studentProfile(profile)
                .fileName("Alice_Resume_2026.pdf")
                .fileStorageId("uuid_Alice_Resume.pdf")
                .mimeType("application/pdf")
                .fileSize(204800L)
                .score(85)
                .status("COMPLETED")
                .build();

        assertEquals("Alice_Resume_2026.pdf", resume.getFileName());
        assertEquals("COMPLETED", resume.getStatus());
        assertEquals(85, resume.getScore());
        assertEquals(profile, resume.getStudentProfile());
    }
}
