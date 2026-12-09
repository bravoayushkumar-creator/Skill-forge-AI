package com.skillforge.controller;

import com.skillforge.dto.ConsistencyDto;
import com.skillforge.dto.DailyProgressDto;
import com.skillforge.dto.DailyTargetDto;
import com.skillforge.dto.MessageResponse;
import com.skillforge.dto.RoadmapStatusUpdateRequest;
import com.skillforge.entity.DailyActivity;
import com.skillforge.service.DailyTargetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/daily-targets")
public class DailyTargetController {

    @Autowired
    private DailyTargetService dailyTargetService;

    @GetMapping
    public ResponseEntity<List<DailyTargetDto>> getTargets(
            @RequestParam(value = "date", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<DailyTargetDto> targets = dailyTargetService.getTargetsForDate(date);
        return ResponseEntity.ok(targets);
    }

    @GetMapping("/today")
    public ResponseEntity<List<DailyTargetDto>> getTodayTargets() {
        List<DailyTargetDto> targets = dailyTargetService.getTargetsForDate(LocalDate.now());
        return ResponseEntity.ok(targets);
    }

    @PostMapping("/generate")
    public ResponseEntity<List<DailyTargetDto>> generateTargets() {
        List<DailyTargetDto> targets = dailyTargetService.generateDailyTargets();
        return ResponseEntity.ok(targets);
    }

    @PostMapping
    public ResponseEntity<?> createTarget(@Valid @RequestBody DailyTargetDto dto) {
        try {
            DailyTargetDto result = dailyTargetService.createTarget(dto);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTargetById(@PathVariable("id") Long id) {
        try {
            List<DailyTargetDto> targets = dailyTargetService.getTargetsForDate(LocalDate.now());
            DailyTargetDto target = targets.stream()
                    .filter(t -> t.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Target not found with ID: " + id));
            return ResponseEntity.ok(target);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<?> startTarget(@PathVariable("id") Long id) {
        try {
            DailyTargetDto result = dailyTargetService.startTarget(id);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeTarget(@PathVariable("id") Long id, @RequestBody(required = false) Map<String, String> body) {
        try {
            String evidence = body != null ? body.get("completionEvidence") : null;
            DailyTargetDto result = dailyTargetService.completeTargetWithEvidence(id, evidence);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/skip")
    public ResponseEntity<?> skipTarget(@PathVariable("id") Long id) {
        try {
            DailyTargetDto result = dailyTargetService.skipTarget(id);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateTarget(@PathVariable("id") Long id, @Valid @RequestBody DailyTargetDto dto) {
        try {
            DailyTargetDto result = dailyTargetService.updateTarget(id, dto);
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable("id") Long id, @Valid @RequestBody RoadmapStatusUpdateRequest request) {
        try {
            DailyTargetDto result = dailyTargetService.updateStatus(id, request.getStatus());
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTarget(@PathVariable("id") Long id) {
        try {
            dailyTargetService.deleteTarget(id);
            return ResponseEntity.ok(new MessageResponse("Target deleted successfully."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/progress")
    public ResponseEntity<DailyProgressDto> getProgress(
            @RequestParam(value = "date", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailyProgressDto progress = dailyTargetService.getDailyProgress(date);
        return ResponseEntity.ok(progress);
    }
}
