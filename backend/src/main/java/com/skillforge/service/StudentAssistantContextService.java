package com.skillforge.service;

import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregates complete live student state across all SkillForge modules so the AI Assistant
 * can answer personal, progress, diagnostics, and solution queries with exact real data.
 */
@Service
public class StudentAssistantContextService {

    @Autowired private UserRepository userRepository;
    @Autowired private StudentProfileRepository studentProfileRepository;
    @Autowired private CareerAnalyticsRepository careerAnalyticsRepository;
    @Autowired private SkillGapRepository skillGapRepository;
    @Autowired private StudentSkillRepository studentSkillRepository;
    @Autowired private ResumeRepository resumeRepository;
    @Autowired private GitHubProfileRepository gitHubProfileRepository;
    @Autowired private LearningRoadmapRepository learningRoadmapRepository;
    @Autowired private RoadmapItemRepository roadmapItemRepository;
    @Autowired private ProjectRecommendationRepository projectRecommendationRepository;
    @Autowired private DailyTargetRepository dailyTargetRepository;
    @Autowired private StreakRepository streakRepository;
    @Autowired private InterviewSessionRepository interviewSessionRepository;
    @Autowired private SavedJobRepository savedJobRepository;
    @Autowired private CoverLetterRepository coverLetterRepository;
    @Autowired private ResearchPaperRepository researchPaperRepository;
    @Autowired private FocusSessionRepository focusSessionRepository;

    @Transactional(readOnly = true)
    public Map<String, Object> buildFullContext(String userEmail, String fallbackCareer, Integer fallbackReadiness) {
        Map<String, Object> ctx = new LinkedHashMap<>();
        ctx.put("authenticated", false);
        ctx.put("targetCareer", fallbackCareer != null && !fallbackCareer.isBlank() ? fallbackCareer : "Software Engineer");
        ctx.put("readinessScore", fallbackReadiness != null ? fallbackReadiness : 50);
        ctx.put("topGaps", List.of());
        ctx.put("currentSkills", List.of());

        if (userEmail == null || userEmail.isBlank() || "anonymousUser".equals(userEmail)) {
            return ctx;
        }

        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null) return ctx;

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
        if (profile == null) return ctx;

        Long pid = profile.getId();
        ctx.put("authenticated", true);
        ctx.put("studentName", safe(profile.getName(), "Student"));
        ctx.put("email", safe(user.getEmail(), ""));
        ctx.put("college", safe(profile.getCollege(), ""));
        ctx.put("degree", safe(profile.getDegree(), ""));
        ctx.put("year", profile.getYear());
        ctx.put("education", safe(profile.getEducation(), ""));
        ctx.put("xp", profile.getCurrentXp() != null ? profile.getCurrentXp() : 0);
        ctx.put("level", profile.getCurrentLevel() != null ? profile.getCurrentLevel() : 1);

        String targetCareer = safe(profile.getTargetCareer(), String.valueOf(ctx.get("targetCareer")));
        ctx.put("targetCareer", targetCareer);

        // Career Analytics
        CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(pid).orElse(null);
        if (analytics != null) {
            ctx.put("readinessScore", nvl(analytics.getCareerReadinessScore(), 50));
            ctx.put("skillsScore", nvl(analytics.getSkillsScore(), 0));
            ctx.put("projectsScore", nvl(analytics.getProjectsScore(), 0));
            ctx.put("interviewScore", nvl(analytics.getInterviewScore(), 0));
            ctx.put("consistencyScore", nvl(analytics.getConsistencyScore(), 0));
        }

        // Skills & Skill Gaps
        List<String> skills = studentSkillRepository.findByStudentProfileId(pid).stream()
                .filter(s -> s.getSkill() != null)
                .map(s -> s.getSkill().getName())
                .distinct()
                .collect(Collectors.toList());
        ctx.put("currentSkills", skills);

        List<String> gaps = skillGapRepository.findByStudentProfileId(pid).stream()
                .filter(g -> g.getSkill() != null)
                .sorted(Comparator.comparingInt(g -> priorityRank(g.getPriority())))
                .map(g -> g.getSkill().getName())
                .distinct()
                .collect(Collectors.toList());
        ctx.put("topGaps", gaps);

        // Resumes
        List<Resume> resumes = resumeRepository.findByStudentProfileId(pid);
        ctx.put("resumesCount", resumes.size());
        if (!resumes.isEmpty()) {
            Resume latest = resumes.get(resumes.size() - 1);
            ctx.put("latestResumeFile", safe(latest.getFileName(), "Resume"));
            ctx.put("latestResumeScore", nvl(latest.getScore(), 0));
            ctx.put("resumeMissingSkills", safe(latest.getMissingSkills(), ""));
            ctx.put("resumeSuggestions", safe(latest.getImprovementSuggestions(), ""));
        }

        // GitHub
        GitHubProfile gh = gitHubProfileRepository.findByStudentProfileId(pid).orElse(null);
        if (gh != null) {
            ctx.put("githubUsername", safe(gh.getUsername(), ""));
            ctx.put("githubReposCount", nvl(gh.getPublicReposCount(), 0));
            ctx.put("githubStars", nvl(gh.getTotalStars(), 0));
            ctx.put("githubQualityScore", nvl(gh.getCodeQualityScore(), 0));
            ctx.put("githubRecruiterScore", nvl(gh.getRecruiterReadinessScore(), 0));
        }

        // Learning Roadmap
        Optional<LearningRoadmap> roadmapOpt = learningRoadmapRepository.findByStudentProfileId(pid);
        if (roadmapOpt.isPresent()) {
            List<RoadmapItem> items = roadmapItemRepository.findByLearningRoadmapIdOrderByOrderIndexAsc(roadmapOpt.get().getId());
            long done = items.stream().filter(i -> "COMPLETED".equalsIgnoreCase(i.getStatus())).count();
            List<String> nextItems = items.stream()
                    .filter(i -> !"COMPLETED".equalsIgnoreCase(i.getStatus()))
                    .map(RoadmapItem::getTitle)
                    .limit(4)
                    .collect(Collectors.toList());
            ctx.put("roadmapTotal", items.size());
            ctx.put("roadmapCompleted", (int) done);
            ctx.put("nextRoadmapItems", nextItems);
        } else {
            ctx.put("roadmapTotal", 0);
            ctx.put("roadmapCompleted", 0);
            ctx.put("nextRoadmapItems", List.of());
        }

        // Projects
        List<ProjectRecommendation> projects = projectRecommendationRepository.findByStudentProfileId(pid);
        long completedProj = projects.stream().filter(p -> Boolean.TRUE.equals(p.getCompleted())).count();
        List<String> activeProjects = projects.stream()
                .filter(p -> !Boolean.TRUE.equals(p.getCompleted()))
                .map(ProjectRecommendation::getTitle)
                .limit(4)
                .collect(Collectors.toList());
        ctx.put("projectsTotal", projects.size());
        ctx.put("projectsCompleted", (int) completedProj);
        ctx.put("activeProjects", activeProjects);

        // Daily Targets & Streak
        Streak streak = streakRepository.findByStudentProfileId(pid).orElse(null);
        ctx.put("currentStreak", streak != null ? nvl(streak.getCurrentStreak(), 0) : 0);
        ctx.put("longestStreak", streak != null ? nvl(streak.getLongestStreak(), 0) : 0);

        List<DailyTarget> todayTargets = dailyTargetRepository.findByStudentProfileIdAndTargetDate(pid, LocalDate.now());
        long todayDone = todayTargets.stream().filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus())).count();
        List<String> pendingTargets = todayTargets.stream()
                .filter(t -> !"COMPLETED".equalsIgnoreCase(t.getStatus()) && !"SKIPPED".equalsIgnoreCase(t.getStatus()))
                .map(DailyTarget::getTitle)
                .limit(5)
                .collect(Collectors.toList());
        ctx.put("todayTargetsTotal", todayTargets.size());
        ctx.put("todayTargetsCompleted", (int) todayDone);
        ctx.put("pendingTodayTargets", pendingTargets);

        // Interviews
        List<InterviewSession> interviews = interviewSessionRepository.findByStudentProfileId(pid);
        ctx.put("interviewsTotal", interviews.size());
        if (!interviews.isEmpty()) {
            double avg = interviews.stream()
                    .filter(s -> s.getScore() != null && s.getScore() > 0)
                    .mapToInt(InterviewSession::getScore)
                    .average()
                    .orElse(0.0);
            ctx.put("interviewsAvgScore", (int) Math.round(avg));
            ctx.put("lastInterviewRole", safe(interviews.get(interviews.size() - 1).getTargetRole(), targetCareer));
        } else {
            ctx.put("interviewsAvgScore", 0);
        }

        // Jobs & Cover Letters
        List<SavedJob> savedJobs = savedJobRepository.findByStudentProfileIdOrderByUpdatedAtDesc(pid);
        long appliedJobs = savedJobs.stream().filter(j -> "APPLIED".equalsIgnoreCase(j.getStatus()) || "INTERVIEWING".equalsIgnoreCase(j.getStatus()) || "OFFER".equalsIgnoreCase(j.getStatus())).count();
        ctx.put("savedJobsCount", savedJobs.size());
        ctx.put("appliedJobsCount", (int) appliedJobs);
        ctx.put("recentJobTitles", savedJobs.stream().map(j -> j.getTitle() + " @ " + j.getCompany()).limit(3).collect(Collectors.toList()));

        ctx.put("coverLettersCount", coverLetterRepository.findByStudentProfileIdOrderByCreatedAtDesc(pid).size());

        // Research Papers
        List<ResearchPaper> papers = researchPaperRepository.findByStudentProfileId(pid);
        ctx.put("researchPapersCount", papers.size());
        ctx.put("recentPaperNames", papers.stream().map(ResearchPaper::getFileName).limit(3).collect(Collectors.toList()));

        // Focus Sessions Today
        List<FocusSession> focusToday = focusSessionRepository
                .findByStudentProfileIdAndCompletedAtAfterOrderByCompletedAtDesc(pid, LocalDate.now().atStartOfDay());
        int focusMins = focusToday.stream()
                .filter(f -> "FOCUS".equalsIgnoreCase(f.getMode()))
                .mapToInt(f -> nvl(f.getDurationMinutes(), 0))
                .sum();
        ctx.put("todayFocusMinutes", focusMins);
        ctx.put("todayFocusSessions", (int) focusToday.stream().filter(f -> "FOCUS".equalsIgnoreCase(f.getMode())).count());

        return ctx;
    }

    private static int priorityRank(String p) {
        if ("HIGH".equalsIgnoreCase(p)) return 0;
        if ("MEDIUM".equalsIgnoreCase(p)) return 1;
        return 2;
    }

    private static String safe(String val, String def) {
        return (val != null && !val.isBlank()) ? val.trim() : def;
    }

    private static int nvl(Integer val, int def) {
        return val != null ? val : def;
    }
}
