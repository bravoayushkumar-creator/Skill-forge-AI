package com.skillforge.service;

import com.skillforge.ai.AIService;
import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectRecommendationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private SkillGapRepository skillGapRepository;

    @Autowired
    private ProjectRecommendationRepository projectRecommendationRepository;

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    @Autowired
    private CareerReadinessService careerReadinessService;

    @Autowired
    private AIService aiService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private SkillGapService skillGapService;

    @Autowired
    private AchievementService achievementService;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public List<ProjectRecommendation> generateRecommendations() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();

        List<String> currentSkills = studentSkillRepository.findByStudentProfileId(studentId).stream()
                .map(ss -> ss.getSkill().getName())
                .collect(Collectors.toList());

        List<String> skillGaps = skillGapRepository.findByStudentProfileId(studentId).stream()
                .map(sg -> sg.getSkill().getName())
                .collect(Collectors.toList());

        // Call AI Service
        List<ProjectRecommendationDto> dtos = aiService.recommendProjects(profile.getTargetCareer(), currentSkills, skillGaps);

        // Delete uncompleted recommendations to refresh
        List<ProjectRecommendation> existing = projectRecommendationRepository.findByStudentProfileId(studentId);
        List<ProjectRecommendation> toDelete = existing.stream().filter(pr -> !pr.getCompleted()).collect(Collectors.toList());
        projectRecommendationRepository.deleteAll(toDelete);

        List<ProjectRecommendation> newRecommendations = dtos.stream().map(dto -> ProjectRecommendation.builder()
                .studentProfile(profile)
                .title(truncate(dto.getTitle(), 150))
                .description(truncate(dto.getDescription(), 1000))
                .difficulty(normalizeDifficulty(dto.getDifficulty()))
                .estimatedDurationHours(dto.getEstimatedDurationHours() != null ? dto.getEstimatedDurationHours() : 20.0)
                .technologies(truncate(dto.getTechnologies(), 255))
                .skillsStrengthened(truncate(dto.getSkillsStrengthened(), 500))
                .whyRecommended(truncate(dto.getWhyRecommended(), 1000))
                .expectedPortfolioValue(truncate(dto.getExpectedPortfolioValue(), 1000))
                .completed(false)
                .build()).collect(Collectors.toList());

        List<ProjectRecommendation> saved = projectRecommendationRepository.saveAll(newRecommendations);

        // Notification
        Notification notification = Notification.builder()
                .user(user)
                .type("PROJECT")
                .title("New Projects Recommended")
                .message("We recommended " + saved.size() + " new projects tailored to your target gaps. Check them out!")
                .build();
        notificationRepository.save(notification);

        return saved;
    }

    @Transactional
    public List<ProjectRecommendation> getRecommendations() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        List<ProjectRecommendation> list = projectRecommendationRepository.findByStudentProfileId(profile.getId());
        if (list.isEmpty()) {
            try {
                return generateRecommendations();
            } catch (Exception e) {
                return list;
            }
        }
        return list;
    }

    @Transactional
    public ProjectRecommendation completeProject(Long projectId) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        ProjectRecommendation project = projectRecommendationRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Error: Recommendation record not found."));

        if (!project.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized complete project request.");
        }

        if (project.getCompleted()) {
            return project; // already completed
        }

        project.setCompleted(true);
        ProjectRecommendation saved = projectRecommendationRepository.save(project);

        // Cross-Module Intelligence: 
        // 1. Add/Update technology skills inside student skills
        if (project.getTechnologies() != null && !project.getTechnologies().isBlank()) {
            String[] techs = project.getTechnologies().split(",");
            for (String tech : techs) {
                String cleanTechName = tech.trim();
                if (cleanTechName.isBlank()) continue;

                Skill skill = skillRepository.findByNameIgnoreCase(cleanTechName)
                        .orElseGet(() -> skillRepository.save(Skill.builder()
                                .name(cleanTechName)
                                .category("FRAMEWORK")
                                .description("Added via project completion: " + project.getTitle())
                                .build()));

                StudentSkill ss = studentSkillRepository.findByStudentProfileIdAndSkillId(profile.getId(), skill.getId())
                        .orElseGet(() -> StudentSkill.builder()
                                .studentProfile(profile)
                                .skill(skill)
                                .source("PROJECT")
                                .build());

                ss.setProficiency(SkillProficiency.STRONG); // Completing project makes proficiency STRONG
                ss.setConfidenceScore(90.0); // 90% confidence score
                studentSkillRepository.save(ss);
            }
        }

        // 2. Recalculate Gaps
        try {
            skillGapService.calculateGaps();
        } catch (Exception ignored) {}

        // 3. Update Projects Score in Career Analytics
        List<ProjectRecommendation> allProjects = projectRecommendationRepository.findByStudentProfileId(profile.getId());
        long completedCount = allProjects.stream().filter(ProjectRecommendation::getCompleted).count();
        // Dynamic score: 33% per project, caps at 100%
        int calculatedScore = (int) Math.min(completedCount * 33L, 100L);
        if (completedCount >= 3) {
            calculatedScore = 100;
        }
        final int projectsScore = calculatedScore;

        CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(profile.getId())
                .orElseGet(() -> careerAnalyticsRepository.save(CareerAnalytics.builder()
                        .studentProfile(profile)
                        .skillsScore(50)
                        .projectsScore(projectsScore)
                        .interviewScore(0)
                        .consistencyScore(50)
                        .careerReadinessScore(50)
                        .build()));

        analytics.setProjectsScore(projectsScore);
        careerAnalyticsRepository.save(analytics);
        
        // 4. Update overall readiness
        try {
            careerReadinessService.updateReadinessScore(profile.getId(), analytics);
        } catch (Exception ignored) {}

        // 5. XP reward
        rewardXp(profile, 200); // 200 XP for project completion

        try {
            achievementService.checkForAchievement(profile.getId(), "FIRST_PROJECT");
        } catch (Exception ignored) {}

        // 6. Record Activity
        DailyActivity act = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("PROJECT_COMPLETED")
                .description("Completed portfolio project: " + project.getTitle())
                .xpEarned(200)
                .build();
        dailyActivityRepository.save(act);

        // 7. Notification
        Notification notification = Notification.builder()
                .user(user)
                .type("PROJECT")
                .title("Project Completed!")
                .message("Outstanding! You marked '" + project.getTitle() + "' as completed, earned 200 XP, and boosted your career readiness score.")
                .build();
        notificationRepository.save(notification);

        return saved;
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

    @Transactional
    public ProjectRecommendation createCustomProject(ProjectRecommendationDto dto) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        if (dto.getTitle() == null || dto.getTitle().isBlank()) {
            throw new RuntimeException("Error: Project title is required.");
        }
        if (dto.getDescription() == null || dto.getDescription().isBlank()) {
            throw new RuntimeException("Error: Project description is required.");
        }

        ProjectRecommendation project = ProjectRecommendation.builder()
                .studentProfile(profile)
                .title(truncate(dto.getTitle(), 150))
                .description(truncate(dto.getDescription(), 1000))
                .difficulty(normalizeDifficulty(dto.getDifficulty()))
                .estimatedDurationHours(dto.getEstimatedDurationHours() != null && dto.getEstimatedDurationHours() > 0 ? dto.getEstimatedDurationHours() : 20.0)
                .technologies(truncate(dto.getTechnologies() != null && !dto.getTechnologies().isBlank() ? dto.getTechnologies() : "React, REST API, Git", 255))
                .skillsStrengthened(truncate(dto.getSkillsStrengthened() != null && !dto.getSkillsStrengthened().isBlank() ? dto.getSkillsStrengthened() : "System Design, Implementation", 500))
                .whyRecommended(truncate(dto.getWhyRecommended() != null && !dto.getWhyRecommended().isBlank() ? dto.getWhyRecommended() : "Custom portfolio project added to strengthen practical engineering experience.", 1000))
                .expectedPortfolioValue(truncate(dto.getExpectedPortfolioValue() != null && !dto.getExpectedPortfolioValue().isBlank() ? dto.getExpectedPortfolioValue() : "High. Demonstrates self-driven initiative and end-to-end execution.", 1000))
                .completed(false)
                .build();

        return projectRecommendationRepository.save(project);
    }

    @Transactional
    public void deleteProject(Long projectId) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        ProjectRecommendation project = projectRecommendationRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Error: Project record not found."));

        if (!project.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized delete project request.");
        }

        projectRecommendationRepository.delete(project);
    }

    public java.util.Map<String, String> askProjectMentor(Long projectId, String question) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        ProjectRecommendation project = projectRecommendationRepository.findById(projectId)
                .orElseThrow(() -> new RuntimeException("Error: Project record not found."));

        if (!project.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized mentor request.");
        }

        List<String> currentSkills = studentSkillRepository.findByStudentProfileId(profile.getId()).stream()
                .map(ss -> ss.getSkill().getName())
                .collect(Collectors.toList());
        List<String> skillGaps = skillGapRepository.findByStudentProfileId(profile.getId()).stream()
                .map(sg -> sg.getSkill().getName())
                .collect(Collectors.toList());

        String contextualPrompt = String.format(
                "Project: '%s' (%s, ~%.0fh). Tech Stack: %s. Description: %s. Skills Strengthened: %s. Student Question: %s",
                project.getTitle(),
                project.getDifficulty(),
                project.getEstimatedDurationHours() != null ? project.getEstimatedDurationHours() : 20.0,
                project.getTechnologies(),
                project.getDescription(),
                project.getSkillsStrengthened(),
                question
        );

        java.util.Map<String, String> aiReply = aiService.askCareerAssistant(
                contextualPrompt,
                profile.getTargetCareer(),
                null,
                skillGaps,
                currentSkills
        );

        // Enrich fallback answers so they are deeply specific to this project
        if ("FALLBACK".equalsIgnoreCase(aiReply.get("provider"))) {
            aiReply.put("answer", buildFallbackProjectGuidance(project, question, skillGaps));
        }
        return aiReply;
    }

    private String buildFallbackProjectGuidance(ProjectRecommendation project, String question, List<String> skillGaps) {
        String q = question != null ? question.toLowerCase() : "";
        String title = project.getTitle();
        String stack = project.getTechnologies() != null ? project.getTechnologies() : "React, Spring Boot, PostgreSQL";

        if (q.contains("folder") || q.contains("structure") || q.contains("start") || q.contains("step 1")) {
            return String.format(
                    "Recommended Starter Structure for **%s** (%s):\n\n" +
                    "• `backend/` → `controller/`, `service/`, `repository/`, `entity/`, `dto/`, `security/`\n" +
                    "• `frontend/` → `src/pages/`, `src/components/`, `src/services/api.js`, `src/context/`\n" +
                    "• `README.md` + `.env.example` + `docker-compose.yml`\n\n" +
                    "**Step 1 Today:** Initialize Git repo, create your core data model, and verify one working `GET /health` or `GET /items` endpoint before building UI.",
                    title, stack);
        }
        if (q.contains("schema") || q.contains("database") || q.contains("db") || q.contains("table")) {
            return String.format(
                    "Core Database Schema for **%s**:\n\n" +
                    "1. **users** (`id`, `name`, `email` UNIQUE, `password_hash`, `role`, `created_at`)\n" +
                    "2. **core_records** (`id`, `user_id` FK, `title`, `status`, `metadata_json`, `updated_at`)\n" +
                    "3. **activity_logs** (`id`, `record_id` FK, `action`, `created_at`)\n\n" +
                    "Tip: Add indexes on `user_id` and `status`, and validate payloads using DTOs before saving.",
                    title);
        }
        if (q.contains("deploy") || q.contains("host") || q.contains("live")) {
            return String.format(
                    "Free & Fast Deployment Plan for **%s**:\n\n" +
                    "1. **Frontend:** Push to GitHub → connect repo on **Vercel** or **Netlify** (set `VITE_API_URL` env var).\n" +
                    "2. **Backend:** Deploy Dockerized backend on **Render.com** or **Railway.app**.\n" +
                    "3. **Database:** Provision free PostgreSQL on **Neon.tech** or **Supabase**.\n\n" +
                    "Once live, paste both the GitHub Repo URL and Live URL in the Workspace tab to earn +25 Portfolio Score!",
                    title);
        }
        if (q.contains("resume") || q.contains("bullet") || q.contains("cv")) {
            return String.format(
                    "ATS-Ready Resume Bullets for **%s**:\n\n" +
                    "• Built **%s** using **%s**, implementing modular APIs, validation, and responsive UI workflows.\n" +
                    "• Designed relational persistence and optimized query/API performance, reducing manual workflow friction.\n" +
                    "• Strengthened practical skills in **%s** with automated tests and clean documentation.",
                    title, title, stack, project.getSkillsStrengthened());
        }
        if (q.contains("mistake") || q.contains("avoid") || q.contains("debug")) {
            return String.format(
                    "Top Pitfalls to Avoid on **%s**:\n\n" +
                    "• Hardcoding API URLs or secrets → use `.env` and `import.meta.env`.\n" +
                    "• Building the entire UI before testing API contracts → test endpoints with Postman/curl first.\n" +
                    "• Skipping loading & error states → always show clear error banners when requests fail.",
                    title);
        }
        String gapsNote = (skillGaps != null && !skillGaps.isEmpty())
                ? " Focus especially on practicing **" + String.join(", ", skillGaps.subList(0, Math.min(2, skillGaps.size()))) + "** while building it."
                : "";
        return String.format(
                "For **%s** (%s):\n\n" +
                "1. Break the build into 3 vertical slices: Auth/Setup → Core Feature CRUD → Analytics/Polish.\n" +
                "2. Keep components small and commit after every working feature.\n" +
                "3. Document setup steps and screenshots in your `README.md`.%s",
                title, stack, gapsNote);
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return "";
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength - 3) + "...";
    }

    private String normalizeDifficulty(String difficulty) {
        if (difficulty == null) return "INTERMEDIATE";
        String upper = difficulty.trim().toUpperCase();
        if (upper.equals("BEGINNER") || upper.equals("INTERMEDIATE") || upper.equals("ADVANCED")) {
            return upper;
        }
        return "INTERMEDIATE";
    }
}
