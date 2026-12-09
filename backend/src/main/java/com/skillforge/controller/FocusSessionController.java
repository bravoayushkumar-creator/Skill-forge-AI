package com.skillforge.controller;

import com.skillforge.dto.MessageResponse;
import com.skillforge.service.FocusSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/focus-sessions")
public class FocusSessionController {

    @Autowired
    private FocusSessionService focusSessionService;

    @PostMapping
    public ResponseEntity<?> completeSession(@RequestBody Map<String, Object> payload) {
        try {
            return ResponseEntity.ok(focusSessionService.recordSession(payload));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/today")
    public ResponseEntity<?> getToday() {
        return ResponseEntity.ok(focusSessionService.getTodaySummary());
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory() {
        return ResponseEntity.ok(focusSessionService.getHistory());
    }
}
