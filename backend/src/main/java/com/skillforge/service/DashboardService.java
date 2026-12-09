package com.skillforge.service;

import com.skillforge.dto.*;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private SkillGapRepository skillGapRepository;

    @Autowired
    private LearningRoadmapRepository learningRoadmapRepository;

    @Autowired
    private RoadmapItemRepository roadmapItemRepository;

    @Autowired
    private ProjectRecommendationRepository projectRecommendationRepository;

    @Autowired
    private InterviewSessionRepository interviewSessionRepository;

    @Autowired
    private DailyTargetRepository dailyTargetRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private StreakRepository streakRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private ThemePreferenceRepository themePreferenceRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    public DashboardResponse getDashboardData() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Profile not found for the current user."));

        Long studentId = profile.getId();

        // 1. Student Info
        StudentProfileDto studentDto = StudentProfileDto.builder()
                .name(profile.getName())
                .education(profile.getEducation())
                .college(profile.getCollege())
                .degree(profile.getDegree())
                .year(profile.getYear())
                .targetCareer(profile.getTargetCareer())
                .currentXp(profile.getCurrentXp())
                .currentLevel(profile.getCurrentLevel())
                .build();

        // 2. Career Readiness & Component Scores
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

        // 3. Current Skills
        List<SkillDto> skillsList = studentSkillRepository.findByStudentProfileId(studentId).stream()
                .map(ss -> SkillDto.builder()
                        .name(ss.getSkill().getName())
                        .category(ss.getSkill().getCategory())
                        .proficiency(ss.getProficiency().name())
                        .confidenceScore(ss.getConfidenceScore())
                        .build())
                .collect(Collectors.toList());

        // 4. Skill Gaps
        List<SkillGapDto> skillGapsList = skillGapRepository.findByStudentProfileId(studentId).stream()
                .map(sg -> SkillGapDto.builder()
                        .skillName(sg.getSkill().getName())
                        .currentProficiency(sg.getCurrentProficiency().name())
                        .requiredProficiency(sg.getRequiredProficiency().name())
                        .gapSeverity(sg.getGapSeverity())
                        .priority(sg.getPriority())
                        .reason(sg.getReason())
                        .recommendedAction(sg.getRecommendedAction())
                        .build())
                .collect(Collectors.toList());

        // 5. Roadmap
        List<RoadmapItemDto> roadmapItemsList = new ArrayList<>();
        learningRoadmapRepository.findByStudentProfileId(studentId).ifPresent(lr -> {
            List<RoadmapItem> items = roadmapItemRepository.findByLearningRoadmapIdOrderByOrderIndexAsc(lr.getId());
            items.forEach(item -> roadmapItemsList.add(RoadmapItemDto.builder()
                    .id(item.getId())
                    .skillName(item.getSkill().getName())
                    .title(item.getTitle())
                    .description(item.getDescription())
                    .priority(item.getPriority())
                    .difficulty(item.getDifficulty())
                    .estimatedDurationHours(item.getEstimatedDurationHours())
                    .status(item.getStatus())
                    .orderIndex(item.getOrderIndex())
                    .build()));
        });

        // 6. Project Recommendations
        List<ProjectRecommendationDto> projectRecsList = projectRecommendationRepository.findByStudentProfileId(studentId).stream()
                .map(pr -> ProjectRecommendationDto.builder()
                        .id(pr.getId())
                        .title(pr.getTitle())
                        .description(pr.getDescription())
                        .difficulty(pr.getDifficulty())
                        .estimatedDurationHours(pr.getEstimatedDurationHours())
                        .technologies(pr.getTechnologies())
                        .skillsStrengthened(pr.getSkillsStrengthened())
                        .whyRecommended(pr.getWhyRecommended())
                        .expectedPortfolioValue(pr.getExpectedPortfolioValue())
                        .completed(pr.getCompleted())
                        .build())
                .collect(Collectors.toList());

        // 7. Mock Interviews
        List<InterviewSessionDto> interviewSessionsList = interviewSessionRepository.findByStudentProfileId(studentId).stream()
                .map(is -> InterviewSessionDto.builder()
                        .id(is.getId())
                        .targetRole(is.getTargetRole())
                        .difficulty(is.getDifficulty())
                        .interviewType(is.getInterviewType())
                        .score(is.getScore())
                        .status(is.getStatus())
                        .createdAt(is.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        // 8. Daily Targets (for today)
        List<DailyTargetDto> dailyTargetsList = dailyTargetRepository.findByStudentProfileIdAndTargetDate(studentId, LocalDate.now()).stream()
                .map(dt -> DailyTargetDto.builder()
                        .id(dt.getId())
                        .title(dt.getTitle())
                        .targetType(dt.getTargetType())
                        .status(dt.getStatus())
                        .targetDate(dt.getTargetDate())
                        .build())
                .collect(Collectors.toList());

        // 9. Consistency Streak
        Integer streakValue = streakRepository.findByStudentProfileId(studentId)
                .map(Streak::getCurrentStreak)
                .orElse(0);

        // 10. Achievements
        List<AchievementDto> achievementsList = new ArrayList<>();
        List<UserAchievement> unlocked = userAchievementRepository.findByStudentProfileId(studentId);
        List<Achievement> allAchievements = achievementRepository.findAll();
        
        allAchievements.forEach(ach -> {
            UserAchievement ua = unlocked.stream()
                    .filter(u -> u.getAchievement().getId().equals(ach.getId()))
                    .findFirst()
                    .orElse(null);
            
            achievementsList.add(AchievementDto.builder()
                    .code(ach.getCode())
                    .title(ach.getTitle())
                    .description(ach.getDescription())
                    .xpReward(ach.getXpReward())
                    .badgeIconUrl(ach.getBadgeIconUrl())
                    .unlocked(ua != null)
                    .unlockedAt(ua != null ? ua.getUnlockedAt() : null)
                    .build());
        });

        // 11. Recent Notifications
        List<NotificationDto> notificationsList = notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .limit(5)
                .map(n -> NotificationDto.builder()
                        .id(n.getId())
                        .type(n.getType())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .isRead(n.getIsRead())
                        .createdAt(n.getCreatedAt())
                        .relatedEntityType(n.getRelatedEntityType())
                        .relatedEntityId(n.getRelatedEntityId())
                        .build())
                .collect(Collectors.toList());

        // 12. Recent Activity Log
        List<RecentActivityDto> recentActivitiesList = dailyActivityRepository.findByStudentProfileIdOrderByActivityDateDesc(studentId).stream()
                .limit(10)
                .map(da -> RecentActivityDto.builder()
                        .type(da.getActivityType())
                        .description(da.getDescription())
                        .timestamp(da.getActivityDate())
                        .xpEarned(da.getXpEarned())
                        .build())
                .collect(Collectors.toList());

        // 13. Dynamic AI / Fallback next action insight
        String nextAction = calculateFallbackInsight(profile, skillGapsList, roadmapItemsList);

        // 14. Theme & Profile Completion Status
        String userTheme = themePreferenceRepository.findByUserId(user.getId())
                .map(ThemePreference::getTheme)
                .orElse("SYSTEM");
        
        boolean profileComplete = profile.getName() != null && !profile.getName().trim().isEmpty() &&
                                 profile.getTargetCareer() != null && !profile.getTargetCareer().trim().isEmpty() &&
                                 profile.getCollege() != null && !profile.getCollege().trim().isEmpty();
        String completionStatus = profileComplete ? "COMPLETE" : "INCOMPLETE";

        return DashboardResponse.builder()
                .student(studentDto)
                .careerReadiness(analytics.getCareerReadinessScore())
                .skills(skillsList)
                .skillGaps(skillGapsList)
                .roadmap(roadmapItemsList)
                .projectRecommendation(projectRecsList)
                .interview(interviewSessionsList)
                .dailyTargets(dailyTargetsList)
                .consistency(analytics.getConsistencyScore())
                .achievements(achievementsList)
                .notifications(notificationsList)
                .recentActivity(recentActivitiesList)
                .profileCompletionStatus(completionStatus)
                .themePreference(userTheme)
                .aiInsight(nextAction)
                .build();
    }

    private String calculateFallbackInsight(StudentProfile profile, List<SkillGapDto> gaps, List<RoadmapItemDto> roadmap) {
        if (gaps.isEmpty()) {
            return "Upload your resume or connect GitHub to identify skill gaps and receive target recommendations!";
        }
        
        List<SkillGapDto> highPriority = gaps.stream()
                .filter(g -> "HIGH".equalsIgnoreCase(g.getPriority()))
                .collect(Collectors.toList());
        
        if (!highPriority.isEmpty()) {
            SkillGapDto gap = highPriority.get(0);
            return String.format("Next Best Action: Focus on %s. Reason: It is a high-priority skill gap for %s. Expected Impact: Increase career readiness by bridging technical gaps.", 
                    gap.getSkillName(), profile.getTargetCareer());
        }
        
        List<RoadmapItemDto> inProgress = roadmap.stream()
                .filter(r -> "IN_PROGRESS".equalsIgnoreCase(r.getStatus()))
                .collect(Collectors.toList());
        
        if (!inProgress.isEmpty()) {
            return String.format("Next Best Action: Continue working on your roadmap topic '%s'.", inProgress.get(0).getTitle());
        }
        
        return "Practice a Mock Interview or build a new project from your recommendations to boost your career readiness score!";
    }
}
