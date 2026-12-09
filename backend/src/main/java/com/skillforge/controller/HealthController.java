package com.skillforge.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Value("${app.ai.api-key:}")
    private String aiApiKey;

    @Value("${app.github.token:}")
    private String githubToken;

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", "UP");
        body.put("service", "skillforge-backend");
        body.put("aiMode", aiApiKey != null && !aiApiKey.isBlank() ? "GEMINI_API" : "HEURISTIC_FALLBACK");
        body.put("githubAuth", githubToken != null && !githubToken.isBlank());
        body.put("timestamp", Instant.now().toString());
        return ResponseEntity.ok(body);
    }
}
