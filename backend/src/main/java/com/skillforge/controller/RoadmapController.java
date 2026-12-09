package com.skillforge.controller;

import com.skillforge.dto.LearningRoadmapDto;
import com.skillforge.dto.MessageResponse;
import com.skillforge.dto.RoadmapItemDto;
import com.skillforge.dto.RoadmapStatusUpdateRequest;
import com.skillforge.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {

    @Autowired
    private RoadmapService roadmapService;

    @GetMapping
    public ResponseEntity<?> getRoadmap() {
        try {
            LearningRoadmapDto dto = roadmapService.getRoadmap();
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateRoadmap() {
        try {
            LearningRoadmapDto dto = roadmapService.generateRoadmap();
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/items/{id}/status")
    public ResponseEntity<?> updateItemStatus(@PathVariable("id") Long id, @Valid @RequestBody RoadmapStatusUpdateRequest request) {
        try {
            RoadmapItemDto dto = roadmapService.updateItemStatus(id, request.getStatus());
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
