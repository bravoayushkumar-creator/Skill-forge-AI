package com.skillforge.service;

import com.skillforge.ai.AIService;
import com.skillforge.ai.AIServiceDispatcher;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CoverLetterService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private ProjectRecommendationRepository projectRecommendationRepository;

    @Autowired
    private CoverLetterRepository coverLetterRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private AIService aiService;

    @Autowired
    private AIServiceDispatcher aiServiceDispatcher;

    @Autowired
    private GamificationService gamificationService;

    private StudentProfile getAuthenticatedProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
        return studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
    }

    @Transactional
    public Map<String, Object> generateCoverLetter(Map<String, Object> payload) {
        StudentProfile profile = getAuthenticatedProfile();

        String jobTitle = strVal(payload.get("jobTitle"), "Software Engineer");
        String company = strVal(payload.get("company"), "Target Company");
        String name = strVal(payload.get("name"), profile.getName());
        String skills = strVal(payload.get("skills"), "");
        String experience = strVal(payload.get("experience"), "");
        String tone = strVal(payload.get("tone"), "Professional");
        String focus = strVal(payload.get("focus"), "Technical Skills");
        String targetCareer = strVal(payload.get("targetCareer"), profile.getTargetCareer());
        String jobDescription = strVal(payload.get("jobDescription"), "");

        // Auto-enrich skills from profile if omitted
        if (skills.isBlank()) {
            skills = studentSkillRepository.findByStudentProfileId(profile.getId()).stream()
                    .map(ss -> ss.getSkill().getName())
                    .limit(10)
                    .collect(Collectors.joining(", "));
        }

        String projects = projectRecommendationRepository.findByStudentProfileId(profile.getId()).stream()
                .map(ProjectRecommendation::getTitle)
                .limit(3)
                .collect(Collectors.joining(", "));

        Map<String, Object> aiParams = new HashMap<>();
        aiParams.put("name", name);
        aiParams.put("jobTitle", jobTitle);
        aiParams.put("company", company);
        aiParams.put("skills", skills);
        aiParams.put("experience", experience);
        aiParams.put("tone", tone);
        aiParams.put("focus", focus);
        aiParams.put("targetCareer", targetCareer);
        aiParams.put("jobDescription", jobDescription);
        aiParams.put("projects", projects);

        Map<String, Object> aiRes = aiService.generateCoverLetter(aiParams);
        String letterText = strVal(aiRes.get("coverLetter"), "Dear Hiring Manager,\n\nI am excited to apply for " + jobTitle + " at " + company + ".");
        int atsScore = parseInt(aiRes.get("atsMatchScore"), 80);
        List<String> matched = toList(aiRes.get("matchedKeywords"));
        List<String> missing = toList(aiRes.get("missingKeywords"));
        List<String> highlights = toList(aiRes.get("highlights"));
        String provider = strVal(aiRes.get("provider"), aiServiceDispatcher.getActiveProviderName());

        CoverLetter entity = new CoverLetter();
        entity.setStudentProfile(profile);
        entity.setJobTitle(jobTitle);
        entity.setCompany(company);
        entity.setTone(tone);
        entity.setFocusArea(focus);
        entity.setSkills(skills);
        entity.setExperience(experience);
        entity.setJobDescription(jobDescription);
        entity.setContent(letterText);
        entity.setAtsMatchScore(atsScore);
        entity.setMatchedKeywords(String.join(";;", matched));
        entity.setMissingKeywords(String.join(";;", missing));
        entity.setProvider(provider);

        CoverLetter saved = coverLetterRepository.save(entity);

        try {
            gamificationService.awardXP(profile.getId(), "COVER_LETTER_GENERATED", "COVER_LETTER", saved.getId(), 15,
                    "Generated tailored cover letter for " + jobTitle + " at " + company);
            dailyActivityRepository.save(DailyActivity.builder()
                    .studentProfile(profile)
                    .activityType("COVER_LETTER_GENERATED")
                    .description("Generated cover letter for " + jobTitle + " @ " + company)
                    .xpEarned(15)
                    .build());
        } catch (Exception ignored) {}

        Map<String, Object> res = mapToDto(saved);
        res.put("highlights", highlights);
        res.put("resolvedSkills", skills);
        return res;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getHistory() {
        StudentProfile profile = getAuthenticatedProfile();
        return coverLetterRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteCoverLetter(Long id) {
        StudentProfile profile = getAuthenticatedProfile();
        CoverLetter entity = coverLetterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cover letter not found."));
        if (!entity.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Unauthorized access.");
        }
        coverLetterRepository.delete(entity);
    }

    private Map<String, Object> mapToDto(CoverLetter c) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", c.getId());
        map.put("jobTitle", c.getJobTitle());
        map.put("company", c.getCompany());
        map.put("tone", c.getTone());
        map.put("focus", c.getFocusArea());
        map.put("skills", c.getSkills() != null ? c.getSkills() : "");
        map.put("experience", c.getExperience() != null ? c.getExperience() : "");
        map.put("jobDescription", c.getJobDescription() != null ? c.getJobDescription() : "");
        map.put("coverLetter", c.getContent());
        map.put("atsMatchScore", c.getAtsMatchScore() != null ? c.getAtsMatchScore() : 80);
        map.put("matchedKeywords", splitPoints(c.getMatchedKeywords()));
        map.put("missingKeywords", splitPoints(c.getMissingKeywords()));
        map.put("provider", c.getProvider());
        map.put("createdAt", c.getCreatedAt());
        return map;
    }

    private List<String> splitPoints(String raw) {
        if (raw == null || raw.isBlank()) return Collections.emptyList();
        return Arrays.stream(raw.split(";;")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
    }

    private String strVal(Object o, String def) {
        if (o == null) return def;
        String s = o.toString().trim();
        return s.isEmpty() ? def : s;
    }

    private int parseInt(Object o, int def) {
        if (o == null) return def;
        try { return Integer.parseInt(o.toString()); } catch (Exception e) { return def; }
    }

    private List<String> toList(Object raw) {
        if (raw instanceof Collection<?> col) {
            return col.stream().filter(Objects::nonNull).map(Object::toString).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
