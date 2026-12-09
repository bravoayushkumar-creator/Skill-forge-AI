package com.skillforge.controller;

import com.skillforge.dto.MessageResponse;
import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.entity.ProjectRecommendation;
import com.skillforge.service.ProjectRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private ProjectRecommendationService projectRecommendationService;

    @GetMapping
    public ResponseEntity<List<ProjectRecommendationDto>> getRecommendations() {
        List<ProjectRecommendationDto> list = projectRecommendationService.getRecommendations().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @PostMapping("/recommend")
    public ResponseEntity<?> generateRecommendations() {
        try {
            List<ProjectRecommendationDto> list = projectRecommendationService.generateRecommendations().stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(list);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createCustomProject(@RequestBody ProjectRecommendationDto dto) {
        try {
            ProjectRecommendation created = projectRecommendationService.createCustomProject(dto);
            return ResponseEntity.ok(mapToDto(created));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeProject(@PathVariable("id") Long id) {
        try {
            ProjectRecommendation project = projectRecommendationService.completeProject(id);
            return ResponseEntity.ok(mapToDto(project));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable("id") Long id) {
        try {
            projectRecommendationService.deleteProject(id);
            return ResponseEntity.ok(new MessageResponse("Project removed successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/mentor")
    public ResponseEntity<?> askProjectMentor(@PathVariable("id") Long id, @RequestBody java.util.Map<String, String> body) {
        try {
            String question = body != null ? body.getOrDefault("question", "") : "";
            return ResponseEntity.ok(projectRecommendationService.askProjectMentor(id, question));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    private ProjectRecommendationDto mapToDto(ProjectRecommendation pr) {
        return ProjectRecommendationDto.builder()
                .id(pr.getId())
                .title(pr.getTitle())
                .description(pr.getDescription())
                .difficulty(pr.getDifficulty())
                .estimatedDurationHours(pr.getEstimatedDurationHours())
                .technologies(pr.getTechnologies())
                .skillsStrengthened(pr.getSkillsStrengthened())
                .whyRecommended(pr.getWhyRecommended())
                .expectedPortfolioValue(pr.getExpectedPortfolioValue())
                .completed(pr.getCompleted())
                .build();
    }
}
