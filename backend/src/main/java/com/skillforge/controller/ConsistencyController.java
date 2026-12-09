package com.skillforge.controller;

import com.skillforge.dto.ConsistencyDto;
import com.skillforge.dto.MessageResponse;
import com.skillforge.entity.DailyActivity;
import com.skillforge.service.DailyTargetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/consistency")
public class ConsistencyController {

    @Autowired
    private DailyTargetService dailyTargetService;

    @GetMapping
    public ResponseEntity<?> getConsistencyStats() {
        try {
            ConsistencyDto dto = dailyTargetService.getConsistencyStats();
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<DailyActivity>> getConsistencyHistory() {
        List<DailyActivity> activities = dailyTargetService.getRecentActivities();
        return ResponseEntity.ok(activities);
    }
}
