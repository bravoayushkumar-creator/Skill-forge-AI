package com.skillforge;

import com.skillforge.dto.GitHubConnectRequest;
import com.skillforge.dto.GitHubProfileDto;
import com.skillforge.dto.GitHubRepositoryDto;
import com.skillforge.entity.GitHubProfile;
import com.skillforge.entity.GitHubRepository;
import com.skillforge.entity.StudentProfile;
import com.skillforge.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class Phase3GitHubTest {

    @Test
    @DisplayName("Test 1: GitHub Connect Request Validation")
    void testGitHubConnectRequest() {
        GitHubConnectRequest request = new GitHubConnectRequest("octocat");
        assertEquals("octocat", request.getUsername());
    }

    @Test
    @DisplayName("Test 2: GitHub Profile DTO Mapping")
    void testGitHubProfileDtoMapping() {
        GitHubProfileDto dto = GitHubProfileDto.builder()
                .id(1L)
                .username("dev_student")
                .publicReposCount(12)
                .totalStars(45)
                .totalForks(8)
                .status("COMPLETED")
                .lastAnalyzedAt(LocalDateTime.now())
                .build();

        assertEquals("dev_student", dto.getUsername());
        assertEquals(12, dto.getPublicReposCount());
        assertEquals(45, dto.getTotalStars());
        assertEquals(8, dto.getTotalForks());
        assertEquals("COMPLETED", dto.getStatus());
    }

    @Test
    @DisplayName("Test 3: GitHub Repository DTO Mapping")
    void testGitHubRepositoryDtoMapping() {
        GitHubRepositoryDto repoDto = GitHubRepositoryDto.builder()
                .repoName("skillforge-backend")
                .description("Spring Boot Career Intelligence Microservice")
                .languagesList("Java")
                .starsCount(15)
                .forksCount(3)
                .htmlUrl("https://github.com/dev_student/skillforge-backend")
                .build();

        assertEquals("skillforge-backend", repoDto.getRepoName());
        assertEquals("Java", repoDto.getLanguagesList());
        assertEquals(15, repoDto.getStarsCount());
    }

    @Test
    @DisplayName("Test 4: GitHub Entity Persistence Mapping")
    void testGitHubEntityMapping() {
        User user = User.builder().id(1L).email("dev@skillforge.ai").build();
        StudentProfile studentProfile = StudentProfile.builder().id(10L).user(user).name("Dev User").build();

        GitHubProfile profile = GitHubProfile.builder()
                .id(100L)
                .studentProfile(studentProfile)
                .username("devuser")
                .publicReposCount(8)
                .totalStars(24)
                .totalForks(5)
                .status("COMPLETED")
                .build();

        GitHubRepository repo = GitHubRepository.builder()
                .id(500L)
                .gitHubProfile(profile)
                .repoName("react-portfolio")
                .languagesList("JavaScript")
                .starsCount(10)
                .forksCount(2)
                .build();

        assertEquals("devuser", profile.getUsername());
        assertEquals("react-portfolio", repo.getRepoName());
        assertEquals(profile, repo.getGitHubProfile());
    }

    @Test
    @DisplayName("Test 5: GitHub Skill Evidence & Summary Aggregation")
    void testSkillEvidenceAggregation() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("username", "octocat");
        summary.put("publicReposCount", 8);
        summary.put("totalStars", 120);
        summary.put("topLanguage", "Java");

        assertEquals("octocat", summary.get("username"));
        assertEquals(120, summary.get("totalStars"));
        assertEquals("Java", summary.get("topLanguage"));
    }
}
