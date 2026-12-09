package com.skillforge.service;

import com.skillforge.ai.AIService;
import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import com.skillforge.util.PdfTextExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private ResumeSkillRepository resumeSkillRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PdfTextExtractor pdfTextExtractor;

    @Autowired
    private AIService aiService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private AchievementService achievementService;

    private final Path fileStorageLocation = Paths.get("uploads/resumes").toAbsolutePath().normalize();

    public ResumeService() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public Resume uploadResume(MultipartFile file) throws IOException {
        // 1. File Validation
        String contentType = file.getContentType();
        if (contentType == null || !contentType.equals("application/pdf")) {
            throw new IllegalArgumentException("Invalid file format. Only PDF files are allowed.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Invalid file extension. Only .pdf files are allowed.");
        }

        // Limit size to 10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds the 10MB limit.");
        }

        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        // 2. Safe Storage Identifier
        String fileStorageId = UUID.randomUUID().toString() + "_" + originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        Path targetLocation = this.fileStorageLocation.resolve(fileStorageId);
        Files.copy(file.getInputStream(), targetLocation);

        // 3. Text Extraction
        String extractedText = pdfTextExtractor.extractText(file);

        // 4. Save to Database
        Resume resume = Resume.builder()
                .studentProfile(profile)
                .fileName(originalFilename)
                .fileStorageId(fileStorageId)
                .mimeType(contentType)
                .fileSize(file.getSize())
                .rawText(extractedText)
                .status("PENDING")
                .build();

        Resume savedResume = resumeRepository.save(resume);

        // Register upload activity
        DailyActivity uploadActivity = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("RESUME_UPLOADED")
                .description("Uploaded resume file: " + originalFilename)
                .xpEarned(10)
                .build();
        dailyActivityRepository.save(uploadActivity);
        rewardXp(profile, 10);

        // Create upload notification
        Notification notification = Notification.builder()
                .user(user)
                .type("RESUME")
                .title("Resume Uploaded")
                .message("Your resume " + originalFilename + " has been successfully uploaded and is ready for analysis.")
                .relatedEntityType("RESUME")
                .relatedEntityId(savedResume.getId())
                .build();
        notificationRepository.save(notification);

        return savedResume;
    }

    public List<Resume> getResumes() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        return resumeRepository.findByStudentProfileId(profile.getId());
    }

    public Resume getResume(Long id) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        Resume resume = resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Resume record not found."));
        
        if (!resume.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized access to resume.");
        }
        return resume;
    }

    @Transactional
    public ResumeAnalysisResultDto analyzeResume(Long id) {
        Resume resume = getResume(id);
        
        resume.setStatus("ANALYZING");
        resumeRepository.save(resume);

        StudentProfile profile = resume.getStudentProfile();

        try {
            // Call AI integration
            ResumeAnalysisResultDto analysisResult = aiService.analyzeResume(resume.getRawText(), profile.getTargetCareer());

            // Save detected skills
            for (String skillName : analysisResult.getDetectedSkills()) {
                Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                        .orElseGet(() -> skillRepository.save(Skill.builder()
                                .name(skillName)
                                .category("LANGUAGE") // Default fallback category
                                .description("Extracted from student profile evidence.")
                                .build()));

                // Link to StudentSkill
                if (studentSkillRepository.findByStudentProfileIdAndSkillId(profile.getId(), skill.getId()).isEmpty()) {
                    StudentSkill studentSkill = StudentSkill.builder()
                            .studentProfile(profile)
                            .skill(skill)
                            .proficiency(SkillProficiency.DEVELOPING) // Default starting proficiency
                            .source("RESUME")
                            .confidenceScore(75.0) // 75% confidence on resume evidence
                            .build();
                    studentSkillRepository.save(studentSkill);
                }

                // Link to ResumeSkill
                ResumeSkill resumeSkill = ResumeSkill.builder()
                        .resume(resume)
                        .skill(skill)
                        .extractedTextSection("Identified in PDF raw text.")
                        .build();
                resumeSkillRepository.save(resumeSkill);
            }

            // Update resume status and analysis results
            resume.setScore(analysisResult.getScore());
            resume.setDetectedSkills(analysisResult.getDetectedSkills() != null ? String.join(", ", analysisResult.getDetectedSkills()) : "");
            resume.setMissingSkills(analysisResult.getMissingSkills() != null ? String.join(", ", analysisResult.getMissingSkills()) : "");
            resume.setCareerRelevance(analysisResult.getCareerRelevance());
            resume.setImprovementSuggestions(analysisResult.getImprovementRecommendations() != null ? String.join("\n", analysisResult.getImprovementRecommendations()) : "");
            resume.setFallbackModeActive(analysisResult.getFallbackModeActive() != null ? analysisResult.getFallbackModeActive() : false);
            resume.setAtsBreakdown(analysisResult.getAtsBreakdown());
            resume.setWordCount(analysisResult.getWordCount());
            resume.setQuantifiableMetricsCount(analysisResult.getQuantifiableMetricsCount());
            resume.setActionVerbsCount(analysisResult.getActionVerbsCount());
            resume.setStatus("COMPLETED");
            resumeRepository.save(resume);

            achievementService.checkForAchievement(profile.getId(), "FIRST_RESUME");

            // Record analyzed activity
            DailyActivity analyzeActivity = DailyActivity.builder()
                    .studentProfile(profile)
                    .activityType("RESUME_ANALYZED")
                    .description("Analyzed resume: " + resume.getFileName() + " with score: " + analysisResult.getScore() + "%")
                    .xpEarned(50)
                    .build();
            dailyActivityRepository.save(analyzeActivity);
            rewardXp(profile, 50);

            // Notification
            Notification notification = Notification.builder()
                    .user(profile.getUser())
                    .type("RESUME")
                    .title("Resume Analysis Completed")
                    .message("Resume analysis completed. Identified " + analysisResult.getDetectedSkills().size() + " skills. Score: " + analysisResult.getScore() + "%")
                    .relatedEntityType("RESUME")
                    .relatedEntityId(resume.getId())
                    .build();
            notificationRepository.save(notification);

            return analysisResult;
        } catch (Exception e) {
            resume.setStatus("FAILED");
            resumeRepository.save(resume);
            throw new RuntimeException("Resume analysis pipeline failed: " + e.getMessage(), e);
        }
    }

    public java.util.Map<String, Object> enhanceBullet(String bulletText) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        String targetCareer = profile.getTargetCareer() != null ? profile.getTargetCareer() : "Software Engineer";
        return aiService.enhanceBulletPoint(bulletText, targetCareer);
    }

    public java.util.Map<String, Object> compareResumes(Long id1, Long id2) {
        Resume r1 = getResume(id1);
        Resume r2 = getResume(id2);

        java.util.Map<String, Object> comparison = new java.util.HashMap<>();
        
        java.util.Map<String, Object> res1 = new java.util.HashMap<>();
        res1.put("id", r1.getId());
        res1.put("fileName", r1.getFileName());
        res1.put("score", r1.getScore());
        res1.put("wordCount", r1.getWordCount());
        res1.put("quantifiableMetricsCount", r1.getQuantifiableMetricsCount());
        res1.put("actionVerbsCount", r1.getActionVerbsCount());
        res1.put("detectedSkills", r1.getDetectedSkills());
        res1.put("missingSkills", r1.getMissingSkills());
        res1.put("atsBreakdown", r1.getAtsBreakdown());
        res1.put("createdAt", r1.getCreatedAt());

        java.util.Map<String, Object> res2 = new java.util.HashMap<>();
        res2.put("id", r2.getId());
        res2.put("fileName", r2.getFileName());
        res2.put("score", r2.getScore());
        res2.put("wordCount", r2.getWordCount());
        res2.put("quantifiableMetricsCount", r2.getQuantifiableMetricsCount());
        res2.put("actionVerbsCount", r2.getActionVerbsCount());
        res2.put("detectedSkills", r2.getDetectedSkills());
        res2.put("missingSkills", r2.getMissingSkills());
        res2.put("atsBreakdown", r2.getAtsBreakdown());
        res2.put("createdAt", r2.getCreatedAt());

        int scoreDiff = r2.getScore() - r1.getScore();
        boolean r2Better = r2.getScore() >= r1.getScore();
        Long winnerId = r2Better ? r2.getId() : r1.getId();
        String winnerFile = r2Better ? r2.getFileName() : r1.getFileName();

        java.util.List<String> keyDiffs = new java.util.ArrayList<>();
        if (r2.getScore() != r1.getScore()) {
            keyDiffs.add(String.format("%s scored %d points %s than %s (%d vs %d).",
                    winnerFile, Math.abs(scoreDiff), r2Better ? "higher" : "lower", r2Better ? r1.getFileName() : r2.getFileName(),
                    r2Better ? r2.getScore() : r1.getScore(), r2Better ? r1.getScore() : r2.getScore()));
        }
        if (!r1.getQuantifiableMetricsCount().equals(r2.getQuantifiableMetricsCount())) {
            keyDiffs.add(String.format("Metrics count: %s has %d metrics vs %s with %d metrics.",
                    r1.getFileName(), r1.getQuantifiableMetricsCount(), r2.getFileName(), r2.getQuantifiableMetricsCount()));
        }
        if (!r1.getActionVerbsCount().equals(r2.getActionVerbsCount())) {
            keyDiffs.add(String.format("Action verb count: %s has %d power verbs vs %s with %d power verbs.",
                    r1.getFileName(), r1.getActionVerbsCount(), r2.getFileName(), r2.getActionVerbsCount()));
        }

        comparison.put("resume1", res1);
        comparison.put("resume2", res2);
        comparison.put("scoreDiff", Math.abs(scoreDiff));
        comparison.put("winnerId", winnerId);
        comparison.put("winnerFileName", winnerFile);
        comparison.put("comparisonSummary", String.format("Comparing '%s' vs '%s'. %s achieved a higher overall ATS score.", r1.getFileName(), r2.getFileName(), winnerFile));
        comparison.put("keyDifferences", keyDiffs);

        return comparison;
    }

    @Transactional
    public void deleteResume(Long id) {
        Resume resume = getResume(id);
        
        // Remove file from filesystem
        try {
            Path filePath = this.fileStorageLocation.resolve(resume.getFileStorageId());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // Log warning but continue deleting database record
        }

        // Delete related resume skills first
        List<ResumeSkill> resumeSkills = resumeSkillRepository.findByResumeId(resume.getId());
        resumeSkillRepository.deleteAll(resumeSkills);

        resumeRepository.delete(resume);
    }

    private void rewardXp(StudentProfile profile, Integer xp) {
        profile.setCurrentXp(profile.getCurrentXp() + xp);
        int nextLevelThreshold = profile.getCurrentLevel() * 100;
        if (profile.getCurrentXp() >= nextLevelThreshold) {
            profile.setCurrentLevel(profile.getCurrentLevel() + 1);
            
            // Level up notification
            Notification levelUpNotif = Notification.builder()
                    .user(profile.getUser())
                    .type("ACHIEVEMENT")
                    .title("Level Up!")
                    .message("Congratulations! You have reached Level " + profile.getCurrentLevel())
                    .build();
            notificationRepository.save(levelUpNotif);
        }
        studentProfileRepository.save(profile);
    }
}
