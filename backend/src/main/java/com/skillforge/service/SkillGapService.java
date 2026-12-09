package com.skillforge.service;

import com.skillforge.dto.SkillGapDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SkillGapService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private CareerRoleRepository careerRoleRepository;

    @Autowired
    private CareerRequiredSkillRepository careerRequiredSkillRepository;

    @Autowired
    private SkillGapRepository skillGapRepository;

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    @Autowired
    private CareerReadinessService careerReadinessService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private com.skillforge.ai.AIService aiService;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public List<SkillGapDto> calculateGaps() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();

        // 1. Ensure target career is seeded in the database
        CareerRole careerRole = getOrCreateCareerRole(profile.getTargetCareer());

        // 2. Fetch required skills for this career
        List<CareerRequiredSkill> requiredSkills = careerRequiredSkillRepository.findByCareerRoleId(careerRole.getId());

        // 3. Fetch student's current skills
        List<StudentSkill> studentSkills = studentSkillRepository.findByStudentProfileId(studentId);

        // 4. Delete existing gaps to recalculate fresh
        List<SkillGap> existingGaps = skillGapRepository.findByStudentProfileId(studentId);
        skillGapRepository.deleteAll(existingGaps);
        skillGapRepository.flush();

        List<SkillGap> newGaps = new ArrayList<>();
        double totalMaxScore = 0.0;
        double studentScoreSum = 0.0;

        for (CareerRequiredSkill req : requiredSkills) {
            Skill skill = req.getSkill();
            SkillProficiency expected = req.getExpectedProficiency();
            
            // Look up student proficiency
            StudentSkill studentSkill = studentSkills.stream()
                    .filter(ss -> ss.getSkill().getId().equals(skill.getId()))
                    .findFirst()
                    .orElse(null);

            SkillProficiency studentProf = studentSkill != null ? studentSkill.getProficiency() : SkillProficiency.MISSING;

            int expVal = getProficiencyValue(expected);
            int studVal = getProficiencyValue(studentProf);

            totalMaxScore += expVal;
            studentScoreSum += Math.min(studVal, expVal);

            int gapVal = expVal - studVal;
            
            String gapSeverity;
            String priority;
            String reason;
            String recommendedAction;

            if (gapVal <= 0) {
                gapSeverity = "LOW";
                priority = "LOW";
                reason = String.format("You meet or exceed the required proficiency of %s in %s.", expected.name(), skill.getName());
                recommendedAction = "Maintain your proficiency by applying this skill in future projects.";
            } else if (gapVal == 1) {
                gapSeverity = "MEDIUM";
                priority = req.getImportance().name();
                reason = String.format("Your current proficiency is %s but this career requires %s.", studentProf.name(), expected.name());
                recommendedAction = String.format("Complete the personalized roadmap topic for %s and build a portfolio project highlighting it.", skill.getName());
            } else if (gapVal == 2) {
                gapSeverity = "HIGH";
                priority = req.getImportance().name();
                reason = String.format("Your current proficiency is %s but this career requires %s.", studentProf.name(), expected.name());
                recommendedAction = String.format("Focus on %s learning items and complete a targeted practice project.", skill.getName());
            } else {
                gapSeverity = "CRITICAL";
                priority = "HIGH";
                reason = String.format("Your current proficiency is %s but this career requires %s.", studentProf.name(), expected.name());
                recommendedAction = String.format("High priority career gap in %s. Immediately add to learning targets.", skill.getName());
            }

            SkillGap gap = SkillGap.builder()
                    .studentProfile(profile)
                    .skill(skill)
                    .currentProficiency(studentProf)
                    .requiredProficiency(expected)
                    .gapSeverity(gapSeverity)
                    .priority(priority)
                    .reason(reason)
                    .recommendedAction(recommendedAction)
                    .build();
            
            newGaps.add(skillGapRepository.save(gap));
        }

        // Calculate Skill Match (skillsScore)
        int skillsScore = 100;
        if (totalMaxScore > 0) {
            skillsScore = (int) Math.round((studentScoreSum / totalMaxScore) * 100);
        }

        // Update Career Analytics
        CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(studentId)
                .orElseGet(() -> CareerAnalytics.builder()
                        .studentProfile(profile)
                        .careerReadinessScore(0)
                        .skillsScore(0)
                        .projectsScore(0)
                        .interviewScore(0)
                        .consistencyScore(0)
                        .build());
        
        analytics.setSkillsScore(skillsScore);
        careerReadinessService.updateReadinessScore(studentId, analytics);

        // Record activity
        DailyActivity gapActivity = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("SKILL_GAP_CALCULATED")
                .description("Calculated career skill gaps. Skill Match: " + skillsScore + "%")
                .xpEarned(20)
                .build();
        dailyActivityRepository.save(gapActivity);

        // Notification
        Notification notification = Notification.builder()
                .user(user)
                .type("SKILL_GAP")
                .title("Skill Gap Analysis Updated")
                .message("Skill Gap analysis recalculated. Your current target Skill Match is " + skillsScore + "%.")
                .build();
        notificationRepository.save(notification);

        return newGaps.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Transactional
    public List<SkillGapDto> getGaps() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        List<SkillGap> gaps = skillGapRepository.findByStudentProfileId(profile.getId());
        if (gaps.isEmpty()) {
            return calculateGaps();
        }
        return gaps.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<Map<String, Object>> generateSkillDiagnosticQuiz(String skillName) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        String targetRole = profile.getTargetCareer() != null ? profile.getTargetCareer() : "Java Backend Developer";
        return aiService.generateSkillDiagnosticQuiz(skillName, targetRole);
    }

    @Transactional
    public List<SkillGapDto> upgradeSkillProficiency(String skillName, String newProficiency) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Skill skill = skillRepository.findByNameIgnoreCase(skillName)
                .orElseGet(() -> skillRepository.save(Skill.builder()
                        .name(skillName)
                        .category("TECHNICAL")
                        .description("Upgraded skill proficiency via AI diagnostic")
                        .build()));

        SkillProficiency targetProf;
        try {
            targetProf = SkillProficiency.valueOf(newProficiency.toUpperCase());
        } catch (Exception e) {
            targetProf = SkillProficiency.DEVELOPING;
        }

        Optional<StudentSkill> existing = studentSkillRepository.findByStudentProfileIdAndSkillId(profile.getId(), skill.getId());
        if (existing.isPresent()) {
            StudentSkill ss = existing.get();
            ss.setProficiency(targetProf);
            ss.setConfidenceScore(Math.max(ss.getConfidenceScore(), 85.0));
            studentSkillRepository.save(ss);
        } else {
            StudentSkill ss = StudentSkill.builder()
                    .studentProfile(profile)
                    .skill(skill)
                    .proficiency(targetProf)
                    .confidenceScore(85.0)
                    .source("AI_DIAGNOSTIC")
                    .build();
            studentSkillRepository.save(ss);
        }

        DailyActivity upgradeActivity = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("SKILL_DIAGNOSTIC_PASSED")
                .description("Passed AI diagnostic test for " + skillName + ". Upgraded proficiency to " + targetProf.name() + "!")
                .xpEarned(30)
                .build();
        dailyActivityRepository.save(upgradeActivity);
        rewardXp(profile, 30);

        return calculateGaps();
    }

    public Map<String, Object> getMarketIntelligence(String targetCareerTitle) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        String career = (targetCareerTitle != null && !targetCareerTitle.isBlank()) ? targetCareerTitle : profile.getTargetCareer();
        if (career == null || career.isBlank()) career = "Java Backend Developer";

        Map<String, Object> res = new HashMap<>();
        res.put("targetCareer", career);

        String salaryRange;
        int activeJobs;
        List<Map<String, Object>> skillUnlocks;

        String lc = career.toLowerCase();
        if (lc.contains("java") || lc.contains("backend")) {
            salaryRange = "₹8.5L - ₹18.0L INR / $85k - $130k USD";
            activeJobs = 15400;
            skillUnlocks = List.of(
                Map.of("skill", "Docker & Kubernetes", "unlockPercent", "+24% More Job Openings"),
                Map.of("skill", "Spring Boot Microservices", "unlockPercent", "+32% Higher Salary Potential"),
                Map.of("skill", "PostgreSQL Optimization", "unlockPercent", "+18% Technical Interview Pass Rate")
            );
        } else if (lc.contains("frontend") || lc.contains("react")) {
            salaryRange = "₹7.0L - ₹16.0L INR / $75k - $120k USD";
            activeJobs = 18200;
            skillUnlocks = List.of(
                Map.of("skill", "TypeScript & Next.js", "unlockPercent", "+28% More Job Openings"),
                Map.of("skill", "Tailwind & UI Performance", "unlockPercent", "+20% Higher Offer Rates")
            );
        } else if (lc.contains("data") || lc.contains("ai") || lc.contains("python")) {
            salaryRange = "₹10.0L - ₹22.0L INR / $95k - $145k USD";
            activeJobs = 12800;
            skillUnlocks = List.of(
                Map.of("skill", "PyTorch / TensorFlow", "unlockPercent", "+35% Higher Salary Potential"),
                Map.of("skill", "Pandas & Data Pipelines", "unlockPercent", "+25% More Job Openings")
            );
        } else {
            salaryRange = "₹8.0L - ₹17.0L INR / $80k - $125k USD";
            activeJobs = 14000;
            skillUnlocks = List.of(
                Map.of("skill", "System Design & Cloud (AWS)", "unlockPercent", "+30% More Job Openings")
            );
        }

        res.put("salaryRange", salaryRange);
        res.put("activeJobsCount", activeJobs);
        res.put("skillUnlocks", skillUnlocks);
        res.put("demandTrend", "HIGH_DEMAND (Top 5% Growing Technical Roles)");
        return res;
    }

    private void rewardXp(StudentProfile profile, Integer xp) {
        profile.setCurrentXp(profile.getCurrentXp() + xp);
        int nextLevelThreshold = profile.getCurrentLevel() * 100;
        if (profile.getCurrentXp() >= nextLevelThreshold) {
            profile.setCurrentLevel(profile.getCurrentLevel() + 1);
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

    public List<SkillGapDto> getPriorities() {
        List<SkillGapDto> allGaps = getGaps();
        return allGaps.stream()
                .filter(g -> !"LOW".equalsIgnoreCase(g.getPriority()) && !"LOW".equalsIgnoreCase(g.getGapSeverity()))
                .sorted((a, b) -> {
                    int pA = "HIGH".equalsIgnoreCase(a.getPriority()) ? 3 : ("MEDIUM".equalsIgnoreCase(a.getPriority()) ? 2 : 1);
                    int pB = "HIGH".equalsIgnoreCase(b.getPriority()) ? 3 : ("MEDIUM".equalsIgnoreCase(b.getPriority()) ? 2 : 1);
                    return Integer.compare(pB, pA);
                })
                .limit(3)
                .collect(Collectors.toList());
    }

    private int getProficiencyValue(SkillProficiency p) {
        switch (p) {
            case STRONG: return 3;
            case DEVELOPING: return 2;
            case WEAK: return 1;
            case MISSING: default: return 0;
        }
    }

    private SkillGapDto mapToDto(SkillGap gap) {
        return SkillGapDto.builder()
                .skillName(gap.getSkill().getName())
                .currentProficiency(gap.getCurrentProficiency().name())
                .requiredProficiency(gap.getRequiredProficiency().name())
                .gapSeverity(gap.getGapSeverity())
                .priority(gap.getPriority())
                .reason(gap.getReason())
                .recommendedAction(gap.getRecommendedAction())
                .build();
    }

    @Transactional
    public List<SkillGapDto> selectCareerTarget(String title) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        String cleanTitle = (title != null && !title.isBlank()) ? title.trim() : "Java Backend Developer";
        profile.setTargetCareer(cleanTitle);
        studentProfileRepository.save(profile);

        return calculateGaps();
    }

    private CareerRole getOrCreateCareerRole(String title) {
        String cleanTitle = (title != null && !title.isBlank()) ? title.trim() : "Java Backend Developer";
        CareerRole career = careerRoleRepository.findByTitleIgnoreCase(cleanTitle)
                .orElseGet(() -> careerRoleRepository.save(CareerRole.builder()
                        .title(cleanTitle)
                        .description("Career role path for " + cleanTitle)
                        .build()));

        List<CareerRequiredSkill> reqs = careerRequiredSkillRepository.findByCareerRoleId(career.getId());
        if (reqs.isEmpty()) {
            seedRequiredSkills(career);
        }
        return career;
    }

    private void seedRequiredSkills(CareerRole career) {
        String lc = career.getTitle().toLowerCase();
        List<String[]> skillSpecs = new ArrayList<>();

        if (lc.contains("java") || lc.contains("backend")) {
            skillSpecs.add(new String[]{"Java", "LANGUAGE", "STRONG", "HIGH"});
            skillSpecs.add(new String[]{"Spring Boot", "FRAMEWORK", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"SQL", "DATABASE", "DEVELOPING", "MEDIUM"});
            skillSpecs.add(new String[]{"PostgreSQL", "DATABASE", "DEVELOPING", "MEDIUM"});
            skillSpecs.add(new String[]{"Docker", "TOOL", "WEAK", "MEDIUM"});
            skillSpecs.add(new String[]{"Git", "TOOL", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"REST API", "CONCEPT", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"AWS", "CLOUD", "WEAK", "LOW"});
        } else if (lc.contains("frontend") || lc.contains("react") || lc.contains("web")) {
            skillSpecs.add(new String[]{"JavaScript", "LANGUAGE", "STRONG", "HIGH"});
            skillSpecs.add(new String[]{"TypeScript", "LANGUAGE", "DEVELOPING", "MEDIUM"});
            skillSpecs.add(new String[]{"React", "FRAMEWORK", "STRONG", "HIGH"});
            skillSpecs.add(new String[]{"HTML", "LANGUAGE", "STRONG", "HIGH"});
            skillSpecs.add(new String[]{"CSS", "LANGUAGE", "STRONG", "HIGH"});
            skillSpecs.add(new String[]{"Git", "TOOL", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"Next.js", "FRAMEWORK", "DEVELOPING", "MEDIUM"});
            skillSpecs.add(new String[]{"REST API", "CONCEPT", "DEVELOPING", "HIGH"});
        } else {
            // Default skills seeder
            skillSpecs.add(new String[]{"Java", "LANGUAGE", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"Python", "LANGUAGE", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"SQL", "DATABASE", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"Git", "TOOL", "DEVELOPING", "HIGH"});
            skillSpecs.add(new String[]{"Docker", "TOOL", "WEAK", "MEDIUM"});
            skillSpecs.add(new String[]{"REST API", "CONCEPT", "DEVELOPING", "HIGH"});
        }

        for (String[] spec : skillSpecs) {
            String name = spec[0];
            String cat = spec[1];
            SkillProficiency prof = SkillProficiency.valueOf(spec[2]);
            SkillImportance imp = SkillImportance.valueOf(spec[3]);

            Skill skill = skillRepository.findByNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(Skill.builder()
                            .name(name)
                            .category(cat)
                            .description(name + " technical skill.")
                            .build()));

            CareerRequiredSkill crs = CareerRequiredSkill.builder()
                    .careerRole(career)
                    .skill(skill)
                    .expectedProficiency(prof)
                    .importance(imp)
                    .build();
            careerRequiredSkillRepository.save(crs);
        }
    }
}
