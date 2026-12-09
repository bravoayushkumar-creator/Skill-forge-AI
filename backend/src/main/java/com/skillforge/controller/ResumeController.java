package com.skillforge.controller;

import com.skillforge.dto.MessageResponse;
import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.dto.ResumeResponseDto;
import com.skillforge.entity.Resume;
import com.skillforge.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/resumes")
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file") MultipartFile file) {
        try {
            Resume resume = resumeService.uploadResume(file);
            resumeService.analyzeResume(resume.getId());
            Resume updatedResume = resumeService.getResume(resume.getId());
            ResumeResponseDto dto = mapToDto(updatedResume);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(new MessageResponse("File storage failed: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ResumeResponseDto>> getResumes() {
        List<ResumeResponseDto> list = resumeService.getResumes().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResumeResponseDto> getResume(@PathVariable("id") Long id) {
        Resume resume = resumeService.getResume(id);
        return ResponseEntity.ok(mapToDto(resume));
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<?> analyzeResume(@PathVariable("id") Long id) {
        try {
            ResumeAnalysisResultDto result = resumeService.analyzeResume(id);
            Resume updatedResume = resumeService.getResume(id);
            return ResponseEntity.ok(mapToDto(updatedResume));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Analysis failed: " + e.getMessage()));
        }
    }

    @PostMapping("/enhance-bullet")
    public ResponseEntity<?> enhanceBulletPoint(@RequestBody java.util.Map<String, String> payload) {
        try {
            String bulletText = payload != null ? payload.get("bulletText") : "";
            java.util.Map<String, Object> result = resumeService.enhanceBullet(bulletText);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/compare")
    public ResponseEntity<?> compareResumes(@RequestParam("id1") Long id1, @RequestParam("id2") Long id2) {
        try {
            java.util.Map<String, Object> result = resumeService.compareResumes(id1, id2);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteResume(@PathVariable("id") Long id) {
        try {
            resumeService.deleteResume(id);
            return ResponseEntity.ok(new MessageResponse("Resume deleted successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    private ResumeResponseDto mapToDto(Resume resume) {
        return ResumeResponseDto.builder()
                .id(resume.getId())
                .fileName(resume.getFileName())
                .mimeType(resume.getMimeType())
                .fileSize(resume.getFileSize())
                .score(resume.getScore())
                .status(resume.getStatus())
                .detectedSkills(resume.getDetectedSkills())
                .missingSkills(resume.getMissingSkills())
                .careerRelevance(resume.getCareerRelevance())
                .improvementSuggestions(resume.getImprovementSuggestions())
                .fallbackModeActive(resume.getFallbackModeActive())
                .atsBreakdown(resume.getAtsBreakdown())
                .wordCount(resume.getWordCount())
                .quantifiableMetricsCount(resume.getQuantifiableMetricsCount())
                .actionVerbsCount(resume.getActionVerbsCount())
                .rawText(resume.getRawText())
                .createdAt(resume.getCreatedAt())
                .build();
    }
}
