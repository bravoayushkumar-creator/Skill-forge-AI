package com.skillforge.controller;

import com.skillforge.dto.GitHubConnectRequest;
import com.skillforge.dto.GitHubProfileDto;
import com.skillforge.dto.GitHubRepositoryDto;
import com.skillforge.dto.MessageResponse;
import com.skillforge.entity.GitHubProfile;
import com.skillforge.service.GitHubService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/github")
public class GitHubController {

    @Autowired
    private GitHubService gitHubService;

    @PostMapping("/connect")
    public ResponseEntity<?> connectProfile(@Valid @RequestBody GitHubConnectRequest request) {
        try {
            GitHubProfile profile = gitHubService.connectProfile(request.getUsername());
            profile = gitHubService.analyzeProfile();
            return ResponseEntity.ok(mapToDto(profile));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        try {
            GitHubProfile profile = gitHubService.getProfile();
            return ResponseEntity.ok(mapToDto(profile));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/repositories")
    public ResponseEntity<?> getRepositories() {
        try {
            List<GitHubRepositoryDto> list = gitHubService.getRepositories().stream()
                    .map(r -> GitHubRepositoryDto.builder()
                            .id(r.getId())
                            .repoName(r.getRepoName())
                            .description(r.getDescription())
                            .languagesList(r.getLanguagesList())
                            .starsCount(r.getStarsCount())
                            .forksCount(r.getForksCount())
                            .htmlUrl(r.getHtmlUrl())
                            .readmePresent(r.getReadmePresent())
                            .hasTests(r.getHasTests())
                            .codeQualityScore(r.getCodeQualityScore())
                            .aiReadme(r.getAiReadme())
                            .build())
                    .collect(Collectors.toList());
            return ResponseEntity.ok(list);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/repositories/{repoId}/generate-readme")
    public ResponseEntity<?> generateAiReadme(@PathVariable("repoId") Long repoId) {
        try {
            java.util.Map<String, String> res = gitHubService.generateAiReadme(repoId);
            return ResponseEntity.ok(res);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/recruiter-audit")
    public ResponseEntity<?> getRecruiterAudit() {
        try {
            java.util.Map<String, Object> res = gitHubService.getRecruiterAudit();
            return ResponseEntity.ok(res);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeProfile() {
        try {
            GitHubProfile profile = gitHubService.analyzeProfile();
            return ResponseEntity.ok(mapToDto(profile));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/sync")
    public ResponseEntity<?> syncProfile() {
        try {
            GitHubProfile profile = gitHubService.analyzeProfile();
            return ResponseEntity.ok(mapToDto(profile));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/skills")
    public ResponseEntity<?> getSkills() {
        try {
            return ResponseEntity.ok(gitHubService.getSkillEvidence());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/summary")
    public ResponseEntity<?> getSummary() {
        try {
            return ResponseEntity.ok(gitHubService.getSummary());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/persona")
    public ResponseEntity<?> getDeveloperPersona() {
        try {
            return ResponseEntity.ok(gitHubService.getDeveloperPersona());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/repositories/{repoId}/audit")
    public ResponseEntity<?> auditRepository(@PathVariable("repoId") Long repoId) {
        try {
            return ResponseEntity.ok(gitHubService.auditRepository(repoId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/recruiter-pitch")
    public ResponseEntity<?> generateRecruiterPitch(@RequestBody java.util.Map<String, String> request) {
        try {
            String role = request != null ? request.getOrDefault("targetRole", "Full-Stack Engineer") : "Full-Stack Engineer";
            String tone = request != null ? request.getOrDefault("tone", "STANDARD") : "STANDARD";
            return ResponseEntity.ok(gitHubService.generateRecruiterPitch(role, tone));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/activity-analytics")
    public ResponseEntity<?> getContributionAnalytics() {
        try {
            return ResponseEntity.ok(gitHubService.getContributionAnalytics());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    private GitHubProfileDto mapToDto(GitHubProfile profile) {
        return GitHubProfileDto.builder()
                .id(profile.getId())
                .username(profile.getUsername())
                .publicReposCount(profile.getPublicReposCount())
                .totalStars(profile.getTotalStars())
                .totalForks(profile.getTotalForks())
                .status(profile.getStatus())
                .lastAnalyzedAt(profile.getLastAnalyzedAt())
                .codeQualityScore(profile.getCodeQualityScore())
                .recruiterReadinessScore(profile.getRecruiterReadinessScore())
                .languagesDistribution(profile.getLanguagesDistribution())
                .build();
    }
}
