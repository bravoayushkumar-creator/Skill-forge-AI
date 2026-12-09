package com.skillforge.controller;

import com.skillforge.dto.MessageResponse;
import com.skillforge.service.JobMarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/job-market")
public class JobMarketController {

    @Autowired
    private JobMarketService jobMarketService;

    @GetMapping
    public ResponseEntity<?> getMarket(@RequestParam(value = "career", required = false) String career) {
        return ResponseEntity.ok(jobMarketService.getMarketIntelligence(career));
    }

    @GetMapping("/saved")
    public ResponseEntity<?> getSavedJobs() {
        return ResponseEntity.ok(jobMarketService.getSavedJobs());
    }

    @PostMapping("/saved")
    public ResponseEntity<?> saveJob(@RequestBody Map<String, Object> payload) {
        try {
            return ResponseEntity.ok(jobMarketService.saveJob(payload));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping(value = "/apply", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> applyToJob(
            @RequestParam("title") String title,
            @RequestParam("company") String company,
            @RequestParam(value = "salary", required = false) String salary,
            @RequestParam(value = "jobType", required = false) String jobType,
            @RequestParam(value = "careerRole", required = false) String careerRole,
            @RequestParam(value = "matchScore", required = false) Integer matchScore,
            @RequestParam(value = "requiredSkills", required = false) String requiredSkills,
            @RequestParam(value = "officialDomain", required = false) String officialDomain,
            @RequestParam(value = "applyUrl", required = false) String applyUrl,
            @RequestParam(value = "applyMode", required = false, defaultValue = "DIRECT_IN_APP") String applyMode,
            @RequestParam(value = "resumeId", required = false) Long resumeId,
            @RequestParam(value = "coverNote", required = false) String coverNote,
            @RequestParam(value = "portfolioUrl", required = false) String portfolioUrl,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {
        try {
            return ResponseEntity.ok(jobMarketService.applyToJob(
                    title, company, salary, jobType, careerRole, matchScore, requiredSkills,
                    officialDomain, applyUrl, applyMode, resumeId, coverNote, portfolioUrl, file));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(new MessageResponse("Resume upload failed: " + e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PatchMapping("/saved/{id}")
    public ResponseEntity<?> updateSavedJob(@PathVariable("id") Long id, @RequestBody Map<String, String> payload) {
        try {
            return ResponseEntity.ok(jobMarketService.updateSavedJobStatus(id, payload.get("status"), payload.get("notes")));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/saved/{id}")
    public ResponseEntity<?> deleteSavedJob(@PathVariable("id") Long id) {
        try {
            jobMarketService.deleteSavedJob(id);
            return ResponseEntity.ok(new MessageResponse("Job removed from tracker."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
