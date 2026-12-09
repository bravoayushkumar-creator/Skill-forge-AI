package com.skillforge.controller;

import com.skillforge.dto.DailyTargetDto;
import com.skillforge.dto.MessageResponse;
import com.skillforge.dto.RoadmapStatusUpdateRequest;
import com.skillforge.entity.DailyActivity;
import com.skillforge.entity.Streak;
import com.skillforge.service.DailyTargetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/targets")
public class TargetController {

    @Autowired
    private DailyTargetService dailyTargetService;

    @GetMapping
    public ResponseEntity<List<DailyTargetDto>> getTargets(
            @RequestParam(value = "date", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<DailyTargetDto> targets = dailyTargetService.getTargetsForDate(date);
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

    @GetMapping("/streak")
    public ResponseEntity<?> getStreakStats() {
        try {
            Streak streak = dailyTargetService.getStreakStats();
            java.util.Map<String, Object> stats = new java.util.HashMap<>();
            stats.put("currentStreak", streak.getCurrentStreak());
            stats.put("longestStreak", streak.getLongestStreak());
            stats.put("lastActiveDate", streak.getLastActiveDate());
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/activities")
    public ResponseEntity<List<DailyActivity>> getActivities() {
        List<DailyActivity> activities = dailyTargetService.getRecentActivities();
        return ResponseEntity.ok(activities);
    }
}
