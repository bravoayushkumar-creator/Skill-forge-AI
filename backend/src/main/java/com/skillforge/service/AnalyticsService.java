package com.skillforge.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillforge.dto.CareerAnalyticsDto;
import com.skillforge.dto.CareerAnalyticsSummaryDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private static final Logger logger = LoggerFactory.getLogger(AnalyticsService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    @Autowired
    private CareerAnalyticsHistoryRepository careerAnalyticsHistoryRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private ResumeSkillRepository resumeSkillRepository;

    @Autowired
    private GitHubProfileRepository gitHubProfileRepository;

    @Autowired
    private InterviewSessionRepository interviewSessionRepository;

    @Autowired
    private ProjectRecommendationRepository projectRecommendationRepository;

    @Autowired
    private DailyTargetRepository dailyTargetRepository;

    @Autowired
    private LearningRoadmapRepository learningRoadmapRepository;

    @Autowired
    private StreakRepository streakRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public CareerAnalyticsDto getAnalytics() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();

        CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(studentId)
                .orElseGet(() -> {
                    CareerAnalytics defaultAnalytics = CareerAnalytics.builder()
                            .studentProfile(profile)
                            .careerReadinessScore(0)
                            .skillsScore(0)
                            .projectsScore(0)
                            .interviewScore(0)
                            .consistencyScore(0)
                            .build();
                    return careerAnalyticsRepository.save(defaultAnalytics);
                });

        updateHistorySnapshot(analytics);

        List<Map<String, Object>> historyList = new ArrayList<>();
        if (analytics.getHistoryJson() != null && !analytics.getHistoryJson().isBlank()) {
            try {
                historyList = objectMapper.readValue(analytics.getHistoryJson(),
                        new TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception e) {
                logger.error("Failed to parse career analytics history JSON: {}", e.getMessage());
            }
        }

        int score = analytics.getCareerReadinessScore();
        String status = score >= 80 ? "JOB_READY" : (score >= 65 ? "STRONG" : (score >= 45 ? "DEVELOPING" : "BEGINNER"));

        return CareerAnalyticsDto.builder()
                .careerReadinessScore(score)
                .readinessStatus(status)
                .skillsScore(analytics.getSkillsScore())
                .projectsScore(analytics.getProjectsScore())
                .interviewScore(analytics.getInterviewScore())
                .consistencyScore(analytics.getConsistencyScore())
                .history(historyList)
                .build();
    }

    @Transactional
    public CareerAnalyticsSummaryDto getCareerAnalyticsSummary() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();

        CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(studentId)
                .orElseGet(() -> careerAnalyticsRepository.save(CareerAnalytics.builder()
                        .studentProfile(profile)
                        .careerReadinessScore(0)
                        .skillsScore(0)
                        .projectsScore(0)
                        .interviewScore(0)
                        .consistencyScore(0)
                        .build()));

        List<CareerAnalyticsHistory> historyList = careerAnalyticsHistoryRepository.findByStudentProfileIdOrderByRecordedAtAsc(studentId);

        LocalDate today = LocalDate.now();
        boolean recordedToday = historyList.stream()
                .anyMatch(h -> h.getRecordedAt() != null && h.getRecordedAt().toLocalDate().equals(today));

        if (!recordedToday) {
            int score = analytics.getCareerReadinessScore();
            String status = score >= 80 ? "JOB_READY" : (score >= 65 ? "STRONG" : (score >= 45 ? "DEVELOPING" : "BEGINNER"));
            CareerAnalyticsHistory newHistory = CareerAnalyticsHistory.builder()
                    .studentProfile(profile)
                    .careerReadinessScore(score)
                    .skillsScore(analytics.getSkillsScore())
                    .projectsScore(analytics.getProjectsScore())
                    .interviewScore(analytics.getInterviewScore())
                    .consistencyScore(analytics.getConsistencyScore())
                    .readinessStatus(status)
                    .recordedAt(LocalDateTime.now())
                    .build();
            careerAnalyticsHistoryRepository.save(newHistory);
            historyList.add(newHistory);
        }

        int score = analytics.getCareerReadinessScore();
        String status = score >= 80 ? "JOB_READY" : (score >= 65 ? "STRONG" : (score >= 45 ? "DEVELOPING" : "BEGINNER"));

        double trend = 0.0;
        String trendStatus;

        if (historyList.size() < 2) {
            trendStatus = "INSUFFICIENT_DATA";
        } else {
            CareerAnalyticsHistory latest = historyList.get(historyList.size() - 1);
            CareerAnalyticsHistory previous = historyList.get(historyList.size() - 2);

            int diff = latest.getCareerReadinessScore() - previous.getCareerReadinessScore();
            if (previous.getCareerReadinessScore() > 0) {
                trend = Math.round(((double) diff / previous.getCareerReadinessScore()) * 100.0 * 10.0) / 10.0;
            } else {
                trend = (double) diff;
            }

            if (diff > 0) {
                trendStatus = "IMPROVING";
            } else if (diff < 0) {
                trendStatus = "DECLINING";
            } else {
                trendStatus = "STABLE";
            }
        }

        String latestDate = historyList.isEmpty() ? today.toString() :
                historyList.get(historyList.size() - 1).getRecordedAt().toLocalDate().toString();

        return CareerAnalyticsSummaryDto.builder()
                .careerReadinessScore(score)
                .readinessStatus(status)
                .readinessTrend(trend)
                .readinessTrendStatus(trendStatus)
                .skillsScore(analytics.getSkillsScore())
                .projectsScore(analytics.getProjectsScore())
                .interviewScore(analytics.getInterviewScore())
                .consistencyScore(analytics.getConsistencyScore())
                .totalSnapshots(historyList.size())
                .latestSnapshotDate(latestDate)
                .build();
    }

    @Transactional(readOnly = true)
    public List<CareerAnalyticsHistory> getCareerHistory() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        return careerAnalyticsHistoryRepository.findByStudentProfileIdOrderByRecordedAtAsc(profile.getId());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getSkillAnalytics() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<Resume> resumes = resumeRepository.findByStudentProfileId(profile.getId());
        List<ResumeSkill> skills = new ArrayList<>();
        for (Resume r : resumes) {
            skills.addAll(resumeSkillRepository.findByResumeId(r.getId()));
        }

        Map<String, Object> res = new HashMap<>();
        res.put("totalSkills", skills.size());
        res.put("verifiedSkills", skills.size()); // All extracted resume skills count as verified evidence

        Map<String, Long> categoryBreakdown = skills.stream()
                .collect(Collectors.groupingBy(
                        s -> s.getSkill() != null && s.getSkill().getCategory() != null ? s.getSkill().getCategory() : "GENERAL",
                        Collectors.counting()
                ));
        res.put("categoryBreakdown", categoryBreakdown);

        List<Map<String, Object>> skillList = skills.stream().map(s -> {
            Map<String, Object> item = new HashMap<>();
            item.put("name", s.getSkill() != null ? s.getSkill().getName() : "Unknown");
            item.put("category", s.getSkill() != null ? s.getSkill().getCategory() : "General");
            item.put("extractedSection", s.getExtractedTextSection());
            return item;
        }).collect(Collectors.toList());

        res.put("skills", skillList);
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLearningAnalytics() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Optional<LearningRoadmap> roadmapOpt = learningRoadmapRepository.findByStudentProfileId(profile.getId());
        Map<String, Object> res = new HashMap<>();

        if (roadmapOpt.isPresent()) {
            LearningRoadmap r = roadmapOpt.get();
            res.put("status", r.getStatus());
            res.put("progressPercent", r.getProgressPercent());
            res.put("careerRole", r.getCareerRole() != null ? r.getCareerRole().getTitle() : null);
        } else {
            res.put("status", "NOT_STARTED");
            res.put("progressPercent", 0);
            res.put("careerRole", null);
        }

        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getInterviewAnalytics() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<InterviewSession> sessions = interviewSessionRepository.findByStudentProfileId(profile.getId());
        Map<String, Object> res = new HashMap<>();
        res.put("totalSessions", sessions.size());

        List<InterviewSession> completed = sessions.stream()
                .filter(s -> "COMPLETED".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.toList());

        res.put("completedSessions", completed.size());

        double avgScore = completed.stream()
                .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                .average().orElse(0.0);

        int maxScore = completed.stream()
                .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                .max().orElse(0);

        res.put("averageScore", Math.round(avgScore * 10.0) / 10.0);
        res.put("highestScore", maxScore);
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getProjectAnalytics() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<ProjectRecommendation> projects = projectRecommendationRepository.findByStudentProfileId(profile.getId());
        Map<String, Object> res = new HashMap<>();
        res.put("totalProjects", projects.size());
        res.put("completedProjects", projects.stream().filter(p -> Boolean.TRUE.equals(p.getCompleted())).count());
        res.put("inProgressProjects", projects.stream().filter(p -> Boolean.FALSE.equals(p.getCompleted())).count());
        boolean hasGithub = gitHubProfileRepository.findByStudentProfileId(profile.getId()).isPresent();
        res.put("githubSynced", hasGithub);
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getConsistencyAnalytics() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<DailyTarget> targets = dailyTargetRepository.findByStudentProfileId(profile.getId());
        Map<String, Object> res = new HashMap<>();
        res.put("totalTargets", targets.size());

        long completed = targets.stream().filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus())).count();
        res.put("completedTargets", completed);
        res.put("completionPercentage", targets.isEmpty() ? 0.0 : Math.round(((double) completed / targets.size()) * 100.0 * 10.0) / 10.0);

        int streak = streakRepository.findByStudentProfileId(profile.getId())
                .map(Streak::getCurrentStreak)
                .orElse(0);
        res.put("streakDays", streak);
        return res;
    }

    private void updateHistorySnapshot(CareerAnalytics analytics) {
        String todayStr = LocalDate.now().toString();
        List<Map<String, Object>> historyList = new ArrayList<>();

        if (analytics.getHistoryJson() != null && !analytics.getHistoryJson().isBlank()) {
            try {
                historyList = objectMapper.readValue(analytics.getHistoryJson(),
                        new TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception e) {
                // Ignore
            }
        }

        boolean todayExists = false;
        for (Map<String, Object> entry : historyList) {
            if (todayStr.equals(entry.get("date"))) {
                entry.put("score", analytics.getCareerReadinessScore());
                todayExists = true;
                break;
            }
        }

        if (!todayExists) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", todayStr);
            entry.put("score", analytics.getCareerReadinessScore());
            historyList.add(entry);
        }

        if (historyList.size() > 30) {
            historyList.remove(0);
        }

        try {
            analytics.setHistoryJson(objectMapper.writeValueAsString(historyList));
            careerAnalyticsRepository.save(analytics);
        } catch (Exception e) {
            logger.error("Failed to serialize history list: {}", e.getMessage());
        }
    }
}
