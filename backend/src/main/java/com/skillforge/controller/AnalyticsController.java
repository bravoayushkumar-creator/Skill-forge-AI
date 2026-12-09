package com.skillforge.controller;

import com.skillforge.dto.CareerAnalyticsDto;
import com.skillforge.dto.CareerAnalyticsSummaryDto;
import com.skillforge.entity.CareerAnalyticsHistory;
import com.skillforge.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping
    public ResponseEntity<CareerAnalyticsDto> getAnalytics() {
        CareerAnalyticsDto dto = analyticsService.getAnalytics();
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/career")
    public ResponseEntity<CareerAnalyticsSummaryDto> getCareerAnalyticsSummary() {
        return ResponseEntity.ok(analyticsService.getCareerAnalyticsSummary());
    }

    @GetMapping("/history")
    public ResponseEntity<List<CareerAnalyticsHistory>> getCareerHistory() {
        return ResponseEntity.ok(analyticsService.getCareerHistory());
    }

    @GetMapping("/skills")
    public ResponseEntity<Map<String, Object>> getSkillAnalytics() {
        return ResponseEntity.ok(analyticsService.getSkillAnalytics());
    }

    @GetMapping("/learning")
    public ResponseEntity<Map<String, Object>> getLearningAnalytics() {
        return ResponseEntity.ok(analyticsService.getLearningAnalytics());
    }

    @GetMapping("/interviews")
    public ResponseEntity<Map<String, Object>> getInterviewAnalytics() {
        return ResponseEntity.ok(analyticsService.getInterviewAnalytics());
    }

    @GetMapping("/projects")
    public ResponseEntity<Map<String, Object>> getProjectAnalytics() {
        return ResponseEntity.ok(analyticsService.getProjectAnalytics());
    }

    @GetMapping("/consistency")
    public ResponseEntity<Map<String, Object>> getConsistencyAnalytics() {
        return ResponseEntity.ok(analyticsService.getConsistencyAnalytics());
    }
}
