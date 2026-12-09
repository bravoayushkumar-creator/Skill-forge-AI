package com.skillforge.controller;

import com.skillforge.dto.SkillGapDto;
import com.skillforge.service.SkillGapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/skill-gaps")
public class SkillGapController {

    @Autowired
    private SkillGapService skillGapService;

    @GetMapping
    public ResponseEntity<List<SkillGapDto>> getSkillGaps() {
        List<SkillGapDto> gaps = skillGapService.getGaps();
        return ResponseEntity.ok(gaps);
    }

    @PostMapping("/calculate")
    public ResponseEntity<List<SkillGapDto>> calculateSkillGaps() {
        List<SkillGapDto> gaps = skillGapService.calculateGaps();
        return ResponseEntity.ok(gaps);
    }

    @PostMapping("/analyze")
    public ResponseEntity<List<SkillGapDto>> analyzeSkillGaps() {
        List<SkillGapDto> gaps = skillGapService.calculateGaps();
        return ResponseEntity.ok(gaps);
    }

    @GetMapping("/priorities")
    public ResponseEntity<List<SkillGapDto>> getTopPriorities() {
        List<SkillGapDto> priorities = skillGapService.getPriorities();
        return ResponseEntity.ok(priorities);
    }

    @GetMapping("/intelligence")
    public ResponseEntity<?> getMarketIntelligence(@RequestParam(value = "targetCareer", required = false) String targetCareer) {
        try {
            return ResponseEntity.ok(skillGapService.getMarketIntelligence(targetCareer));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/diagnostic")
    public ResponseEntity<?> generateDiagnosticQuiz(@RequestBody java.util.Map<String, String> request) {
        try {
            String skillName = request != null ? request.getOrDefault("skillName", "Java") : "Java";
            return ResponseEntity.ok(skillGapService.generateSkillDiagnosticQuiz(skillName));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/upgrade")
    public ResponseEntity<?> upgradeSkillProficiency(@RequestBody java.util.Map<String, String> request) {
        try {
            String skillName = request.get("skillName");
            String newProficiency = request.getOrDefault("newProficiency", "DEVELOPING");
            List<SkillGapDto> updatedGaps = skillGapService.upgradeSkillProficiency(skillName, newProficiency);
            return ResponseEntity.ok(updatedGaps);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("message", e.getMessage()));
        }
    }
}
