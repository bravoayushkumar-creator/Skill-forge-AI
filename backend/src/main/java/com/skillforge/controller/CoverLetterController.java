package com.skillforge.controller;

import com.skillforge.dto.MessageResponse;
import com.skillforge.service.CoverLetterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/cover-letter")
public class CoverLetterController {

    @Autowired
    private CoverLetterService coverLetterService;

    @PostMapping("/generate")
    public ResponseEntity<?> generate(@RequestBody Map<String, Object> payload) {
        try {
            return ResponseEntity.ok(coverLetterService.generateCoverLetter(payload));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<?> history() {
        return ResponseEntity.ok(coverLetterService.getHistory());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable("id") Long id) {
        try {
            coverLetterService.deleteCoverLetter(id);
            return ResponseEntity.ok(new MessageResponse("Cover letter deleted."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
