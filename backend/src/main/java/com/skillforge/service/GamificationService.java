package com.skillforge.service;

import com.skillforge.dto.AchievementProgressDto;
import com.skillforge.dto.GamificationOverviewDto;
import com.skillforge.dto.XPTransactionDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GamificationService {

    private static final Logger logger = LoggerFactory.getLogger(GamificationService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private XPTransactionRepository xpTransactionRepository;

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private NotificationService notificationService;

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
    private StreakRepository streakRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public XPTransactionDto awardXP(Long studentProfileId, String activityType, String sourceModule,
                                   Long relatedEntityId, Integer xpAmount, String description) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        if (relatedEntityId != null && xpTransactionRepository.existsByStudentProfileIdAndActivityTypeAndRelatedEntityId(
                studentProfileId, activityType, relatedEntityId)) {
            logger.info("XP award skipped (idempotent duplicate): profile={}, activity={}, entity={}",
                    studentProfileId, activityType, relatedEntityId);
            List<XPTransaction> existing = xpTransactionRepository.findByStudentProfileIdOrderByCreatedAtDesc(studentProfileId);
            return existing.stream()
                    .filter(tx -> activityType.equals(tx.getActivityType()) && relatedEntityId.equals(tx.getRelatedEntityId()))
                    .findFirst()
                    .map(this::mapToDto)
                    .orElse(null);
        }

        XPTransaction tx = XPTransaction.builder()
                .studentProfile(profile)
                .activityType(activityType)
                .sourceModule(sourceModule)
                .relatedEntityId(relatedEntityId)
                .xpAmount(xpAmount != null ? xpAmount : 0)
                .description(description)
                .build();

        XPTransaction saved = xpTransactionRepository.save(tx);

        int oldXp = profile.getCurrentXp() != null ? profile.getCurrentXp() : 0;
        int newXp = oldXp + saved.getXpAmount();
        profile.setCurrentXp(newXp);

        int oldLevel = getLevelForXp(oldXp);
        int newLevel = getLevelForXp(newXp);
        profile.setCurrentLevel(newLevel);

        studentProfileRepository.save(profile);

        if (newLevel > oldLevel) {
            String title = getTitleForLevel(newLevel);
            notificationService.createNotification(
                    profile.getUser(),
                    "ACHIEVEMENT",
                    "Level Up!",
                    "Congratulations! You reached Level " + newLevel + " (" + title + ")!",
                    "GAMIFICATION",
                    profile.getId()
            );
        }

        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public GamificationOverviewDto getGamificationOverview() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        int xp = profile.getCurrentXp() != null ? profile.getCurrentXp() : 0;
        int level = getLevelForXp(xp);
        int minXp = getMinXpForLevel(level);
        int nextXp = getMinXpForLevel(level + 1);
        double progress = nextXp > minXp ? Math.min(100.0, Math.max(0.0, ((double) (xp - minXp) / (nextXp - minXp)) * 100.0)) : 100.0;

        List<UserAchievement> unlocked = userAchievementRepository.findByStudentProfileId(profile.getId());
        long totalAchievements = achievementRepository.count();

        List<XPTransaction> recentTx = xpTransactionRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId());
        List<XPTransactionDto> recentDtos = recentTx.stream()
                .limit(10)
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return GamificationOverviewDto.builder()
                .totalXp(xp)
                .level(level)
                .currentLevelMinXp(minXp)
                .nextLevelXp(nextXp)
                .progressPercentage(Math.round(progress * 10.0) / 10.0)
                .achievementsCount(unlocked.size())
                .totalAchievements((int) totalAchievements)
                .title(getTitleForLevel(level))
                .recentTransactions(recentDtos)
                .build();
    }

    @Transactional(readOnly = true)
    public List<XPTransactionDto> getXPTransactionHistory() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        return xpTransactionRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AchievementProgressDto> getAchievementProgressList() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();
        List<Achievement> allAchievements = achievementRepository.findAll();
        List<UserAchievement> unlockedList = userAchievementRepository.findByStudentProfileId(studentId);

        // Real metrics from DB
        List<Resume> resumes = resumeRepository.findByStudentProfileId(studentId);
        int resumeSkillsCount = 0;
        for (Resume r : resumes) {
            resumeSkillsCount += resumeSkillRepository.findByResumeId(r.getId()).size();
        }

        boolean hasGitHub = gitHubProfileRepository.findByStudentProfileId(studentId).isPresent();
        int interviewCount = interviewSessionRepository.findByStudentProfileId(studentId).size();
        int completedProjects = (int) projectRecommendationRepository.findByStudentProfileId(studentId).stream()
                .filter(p -> Boolean.TRUE.equals(p.getCompleted()))
                .count();

        int streak = streakRepository.findByStudentProfileId(studentId)
                .map(Streak::getCurrentStreak)
                .orElse(0);

        List<AchievementProgressDto> progressList = new ArrayList<>();

        for (Achievement ach : allAchievements) {
            boolean isUnlocked = unlockedList.stream()
                    .anyMatch(u -> u.getAchievement().getId().equals(ach.getId()));

            int currentMetric;
            int targetMetric;

            switch (ach.getCode()) {
                case "RESUME_UPLOADED":
                case "FIRST_RESUME":
                    currentMetric = resumeSkillsCount > 0 ? 1 : 0;
                    targetMetric = 1;
                    break;
                case "GITHUB_CONNECTED":
                case "GITHUB_SYNC":
                    currentMetric = hasGitHub ? 1 : 0;
                    targetMetric = 1;
                    break;
                case "FIRST_INTERVIEW":
                case "INTERVIEW_COMPLETED":
                    currentMetric = Math.min(interviewCount, 1);
                    targetMetric = 1;
                    break;
                case "INTERVIEW_MASTER":
                    currentMetric = interviewCount;
                    targetMetric = 3;
                    break;
                case "FIRST_PROJECT":
                case "PROJECT_COMPLETED":
                    currentMetric = Math.min(completedProjects, 1);
                    targetMetric = 1;
                    break;
                case "STREAK_3":
                    currentMetric = Math.min(streak, 3);
                    targetMetric = 3;
                    break;
                case "STREAK_7":
                    currentMetric = Math.min(streak, 7);
                    targetMetric = 7;
                    break;
                case "SKILL_EXPLORER":
                    currentMetric = Math.min(resumeSkillsCount, 5);
                    targetMetric = 5;
                    break;
                default:
                    currentMetric = isUnlocked ? 1 : 0;
                    targetMetric = 1;
                    break;
            }

            double progressPercentage = Math.min(100.0, ((double) currentMetric / targetMetric) * 100.0);

            progressList.add(AchievementProgressDto.builder()
                    .code(ach.getCode())
                    .title(ach.getTitle())
                    .description(ach.getDescription())
                    .currentMetric(currentMetric)
                    .targetMetric(targetMetric)
                    .progressPercentage(Math.round(progressPercentage * 10.0) / 10.0)
                    .unlocked(isUnlocked)
                    .xpReward(ach.getXpReward())
                    .badgeIconUrl(ach.getBadgeIconUrl())
                    .build());
        }

        return progressList;
    }

    public int getLevelForXp(int xp) {
        if (xp < 100) return 1;
        if (xp < 250) return 2;
        if (xp < 500) return 3;
        if (xp < 1000) return 4;
        if (xp < 2000) return 5;
        return 6 + (xp - 2000) / 1000;
    }

    public int getMinXpForLevel(int level) {
        if (level <= 1) return 0;
        if (level == 2) return 100;
        if (level == 3) return 250;
        if (level == 4) return 500;
        if (level == 5) return 1000;
        return 2000 + (level - 6) * 1000;
    }

    public String getTitleForLevel(int level) {
        switch (level) {
            case 1: return "Novice Developer";
            case 2: return "Apprentice Coder";
            case 3: return "Skill Builder";
            case 4: return "Code Craftsman";
            case 5: return "Tech Explorer";
            default: return "Master Architect";
        }
    }

    private XPTransactionDto mapToDto(XPTransaction tx) {
        return XPTransactionDto.builder()
                .id(tx.getId())
                .activityType(tx.getActivityType())
                .sourceModule(tx.getSourceModule())
                .relatedEntityId(tx.getRelatedEntityId())
                .xpAmount(tx.getXpAmount())
                .description(tx.getDescription())
                .createdAt(tx.getCreatedAt())
                .build();
    }
}
