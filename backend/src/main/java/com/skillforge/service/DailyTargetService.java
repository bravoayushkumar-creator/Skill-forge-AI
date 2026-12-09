package com.skillforge.service;

import com.skillforge.dto.ConsistencyDto;
import com.skillforge.dto.DailyProgressDto;
import com.skillforge.dto.DailyTargetDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DailyTargetService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private DailyTargetRepository dailyTargetRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private StreakRepository streakRepository;

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    @Autowired
    private CareerReadinessService careerReadinessService;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AchievementService achievementService;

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

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public DailyTargetDto createTarget(DailyTargetDto dto) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        LocalDate date = dto.getTargetDate() != null ? dto.getTargetDate() : LocalDate.now();

        DailyTarget target = DailyTarget.builder()
                .studentProfile(profile)
                .title(dto.getTitle())
                .description(dto.getDescription() != null ? dto.getDescription() : dto.getTitle())
                .targetType(dto.getTargetType() != null ? dto.getTargetType() : "LEARNING")
                .category(dto.getCategory() != null ? dto.getCategory() : "LEARNING")
                .sourceModule(dto.getSourceModule() != null ? dto.getSourceModule() : "SYSTEM")
                .priority(dto.getPriority() != null ? dto.getPriority() : "MEDIUM")
                .estimatedDuration(dto.getEstimatedDuration() != null ? dto.getEstimatedDuration() : 30)
                .status("NOT_STARTED")
                .targetDate(date)
                .build();

        DailyTarget saved = dailyTargetRepository.save(target);
        return mapToDto(saved);
    }

    @Transactional
    public List<DailyTargetDto> generateDailyTargets() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();
        LocalDate today = LocalDate.now();

        List<DailyTarget> existingToday = dailyTargetRepository.findByStudentProfileIdAndTargetDate(studentId, today);
        Set<String> existingTitles = existingToday.stream()
                .map(t -> t.getTitle().toLowerCase().trim())
                .collect(Collectors.toSet());

        List<DailyTarget> generated = new ArrayList<>();
        int maxTargets = 5;

        // 1. Generate from High-Priority Skill Gaps
        List<SkillGap> gaps = skillGapRepository.findByStudentProfileId(studentId);
        for (SkillGap gap : gaps) {
            if (existingToday.size() + generated.size() >= maxTargets) break;
            String title = "Practice " + gap.getSkill().getName() + " Concepts";
            if (!existingTitles.contains(title.toLowerCase())) {
                existingTitles.add(title.toLowerCase());
                generated.add(DailyTarget.builder()
                        .studentProfile(profile)
                        .title(title)
                        .description("Address priority gap in " + gap.getSkill().getName() + " for target career " + profile.getTargetCareer())
                        .targetType("PRACTICE")
                        .category("PRACTICE")
                        .sourceModule("SKILL_GAP")
                        .priority("HIGH".equalsIgnoreCase(gap.getPriority()) ? "HIGH" : "MEDIUM")
                        .estimatedDuration(30)
                        .status("NOT_STARTED")
                        .targetDate(today)
                        .build());
            }
        }

        // 2. Generate from Learning Roadmap
        Optional<LearningRoadmap> roadmapOpt = learningRoadmapRepository.findByStudentProfileId(studentId);
        if (roadmapOpt.isPresent()) {
            List<RoadmapItem> items = roadmapItemRepository.findByLearningRoadmapIdOrderByOrderIndexAsc(roadmapOpt.get().getId());
            for (RoadmapItem item : items) {
                if (existingToday.size() + generated.size() >= maxTargets) break;
                if (!"COMPLETED".equalsIgnoreCase(item.getStatus())) {
                    String title = item.getTitle();
                    if (!existingTitles.contains(title.toLowerCase())) {
                        existingTitles.add(title.toLowerCase());
                        generated.add(DailyTarget.builder()
                                .studentProfile(profile)
                                .title(title)
                                .description(item.getDescription())
                                .targetType("LEARNING")
                                .category("LEARNING")
                                .sourceModule("ROADMAP")
                                .priority(item.getPriority() != null ? item.getPriority() : "MEDIUM")
                                .estimatedDuration(45)
                                .status("NOT_STARTED")
                                .targetDate(today)
                                .build());
                    }
                }
            }
        }

        // 3. Generate from Portfolio Projects
        List<ProjectRecommendation> projects = projectRecommendationRepository.findByStudentProfileId(studentId);
        for (ProjectRecommendation proj : projects) {
            if (existingToday.size() + generated.size() >= maxTargets) break;
            if (!proj.getCompleted()) {
                String title = "Advance Project: " + proj.getTitle();
                if (!existingTitles.contains(title.toLowerCase())) {
                    existingTitles.add(title.toLowerCase());
                    generated.add(DailyTarget.builder()
                            .studentProfile(profile)
                            .title(title)
                            .description("Work on project tasks using " + proj.getTechnologies())
                            .targetType("PROJECT")
                            .category("PROJECT")
                            .sourceModule("PROJECT")
                            .priority("HIGH")
                            .estimatedDuration(60)
                            .status("NOT_STARTED")
                            .targetDate(today)
                            .build());
                }
            }
        }

        // 4. Generate Default Career Practice Target if list still empty
        if (existingToday.isEmpty() && generated.isEmpty()) {
            generated.add(DailyTarget.builder()
                    .studentProfile(profile)
                    .title("Review Core " + profile.getTargetCareer() + " Fundamentals")
                    .description("Daily review session to strengthen core engineering concepts.")
                    .targetType("REVIEW")
                    .category("REVIEW")
                    .sourceModule("CAREER")
                    .priority("MEDIUM")
                    .estimatedDuration(30)
                    .status("NOT_STARTED")
                    .targetDate(today)
                    .build());
        }

        List<DailyTarget> saved = dailyTargetRepository.saveAll(generated);
        List<DailyTarget> allToday = dailyTargetRepository.findByStudentProfileIdAndTargetDate(studentId, today);
        return allToday.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public List<DailyTargetDto> getTargetsForDate(LocalDate date) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        LocalDate queryDate = date != null ? date : LocalDate.now();

        List<DailyTarget> list = dailyTargetRepository.findByStudentProfileIdAndTargetDate(profile.getId(), queryDate);
        if (list.isEmpty() && queryDate.equals(LocalDate.now())) {
            return generateDailyTargets();
        }
        return list.stream().map(this::mapToDto).collect(Collectors.toList());
    }

    public DailyProgressDto getDailyProgress(LocalDate date) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        LocalDate queryDate = date != null ? date : LocalDate.now();
        List<DailyTarget> list = dailyTargetRepository.findByStudentProfileIdAndTargetDate(profile.getId(), queryDate);

        int total = list.size();
        int completed = (int) list.stream().filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus())).count();
        int pending = (int) list.stream().filter(t -> "NOT_STARTED".equalsIgnoreCase(t.getStatus()) || "IN_PROGRESS".equalsIgnoreCase(t.getStatus()) || "PENDING".equalsIgnoreCase(t.getStatus())).count();
        int skipped = (int) list.stream().filter(t -> "SKIPPED".equalsIgnoreCase(t.getStatus())).count();
        int percentage = total == 0 ? 0 : (int) Math.round(((double) completed / total) * 100);

        return DailyProgressDto.builder()
                .totalTargets(total)
                .completedTargets(completed)
                .pendingTargets(pending)
                .skippedTargets(skipped)
                .completionPercentage(percentage)
                .build();
    }

    public List<DailyActivity> getRecentActivities() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        return dailyActivityRepository.findByStudentProfileIdOrderByActivityDateDesc(profile.getId());
    }

    @Transactional
    public DailyTargetDto updateTarget(Long id, DailyTargetDto dto) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        DailyTarget target = dailyTargetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Target not found."));

        if (!target.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized target edit.");
        }

        target.setTitle(dto.getTitle());
        if (dto.getDescription() != null) target.setDescription(dto.getDescription());
        if (dto.getTargetType() != null) target.setTargetType(dto.getTargetType());
        if (dto.getCategory() != null) target.setCategory(dto.getCategory());
        if (dto.getSourceModule() != null) target.setSourceModule(dto.getSourceModule());
        if (dto.getPriority() != null) target.setPriority(dto.getPriority());
        if (dto.getEstimatedDuration() != null) target.setEstimatedDuration(dto.getEstimatedDuration());
        if (dto.getTargetDate() != null) target.setTargetDate(dto.getTargetDate());

        DailyTarget saved = dailyTargetRepository.save(target);
        return mapToDto(saved);
    }

    @Transactional
    public DailyTargetDto startTarget(Long id) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        DailyTarget target = dailyTargetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Target not found."));

        if (!target.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized target update.");
        }

        target.setStatus("IN_PROGRESS");
        DailyTarget saved = dailyTargetRepository.save(target);
        return mapToDto(saved);
    }

    @Transactional
    public DailyTargetDto completeTargetWithEvidence(Long id, String evidence) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        DailyTarget target = dailyTargetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Target not found."));

        if (!target.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized target status update.");
        }

        String oldStatus = target.getStatus();
        target.setStatus("COMPLETED");
        target.setCompletedAt(LocalDateTime.now());
        if (evidence != null && !evidence.isBlank()) {
            target.setCompletionEvidence(evidence.trim());
        }

        DailyTarget saved = dailyTargetRepository.save(target);

        // Cross-Module Intelligence: 
        if (!"COMPLETED".equalsIgnoreCase(oldStatus)) {
            // 1. Reward XP: 20 XP for target completion
            rewardXp(profile, 20);

            // 2. Log Activity
            DailyActivity act = DailyActivity.builder()
                    .studentProfile(profile)
                    .activityType("TARGET_COMPLETED")
                    .description("Completed daily target: " + target.getTitle())
                    .xpEarned(20)
                    .build();
            dailyActivityRepository.save(act);

            // 3. Recalculate Streak
            Streak streak = streakRepository.findByStudentProfileId(profile.getId())
                    .orElseGet(() -> Streak.builder()
                            .studentProfile(profile)
                            .currentStreak(0)
                            .longestStreak(0)
                            .build());

            LocalDate today = LocalDate.now();
            LocalDate yesterday = today.minusDays(1);

            if (streak.getLastActiveDate() == null) {
                // First target ever completed
                streak.setCurrentStreak(1);
                streak.setLongestStreak(1);
                streak.setLastActiveDate(today);
            } else if (streak.getLastActiveDate().equals(today)) {
                // Same day activity: preserve streak, ensure min 1
                if (streak.getCurrentStreak() == 0) {
                    streak.setCurrentStreak(1);
                }
                if (streak.getCurrentStreak() > streak.getLongestStreak()) {
                    streak.setLongestStreak(streak.getCurrentStreak());
                }
            } else if (streak.getLastActiveDate().equals(yesterday)) {
                // Active streak continued
                streak.setCurrentStreak(streak.getCurrentStreak() + 1);
                streak.setLastActiveDate(today);
                if (streak.getCurrentStreak() > streak.getLongestStreak()) {
                    streak.setLongestStreak(streak.getCurrentStreak());
                }
            } else if (streak.getLastActiveDate().isBefore(yesterday)) {
                // Streak broken, reset to 1
                streak.setCurrentStreak(1);
                streak.setLastActiveDate(today);
            }
            streakRepository.save(streak);

            if (streak.getCurrentStreak() >= 7) {
                try {
                    achievementService.checkForAchievement(profile.getId(), "STREAK_7_DAY");
                } catch (Exception ignored) {}
            }

            // 4. Update Consistency Score in Career Analytics
            LocalDate sevenDaysAgo = today.minusDays(7);
            List<DailyTarget> recentTargets = dailyTargetRepository.findByStudentProfileId(profile.getId()).stream()
                    .filter(t -> !t.getTargetDate().isBefore(sevenDaysAgo) && !t.getTargetDate().isAfter(today))
                    .collect(Collectors.toList());

            int consistencyScore = 100;
            if (!recentTargets.isEmpty()) {
                long completedRecent = recentTargets.stream()
                        .filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()))
                        .count();
                consistencyScore = (int) Math.round(((double) completedRecent / recentTargets.size()) * 100);
            } else if (streak.getCurrentStreak() == 0) {
                consistencyScore = 0;
            }

            CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(profile.getId())
                    .orElseGet(() -> careerAnalyticsRepository.save(CareerAnalytics.builder()
                            .studentProfile(profile)
                            .skillsScore(50)
                            .projectsScore(50)
                            .interviewScore(50)
                            .consistencyScore(50)
                            .careerReadinessScore(50)
                            .build()));

            analytics.setConsistencyScore(consistencyScore);
            careerAnalyticsRepository.save(analytics);
            
            // 5. Update overall readiness
            try {
                careerReadinessService.updateReadinessScore(profile.getId(), analytics);
            } catch (Exception ignored) {}

            // 6. Notification
            Notification notification = Notification.builder()
                    .user(user)
                    .type("TARGET")
                    .title("Target Completed")
                    .message("Completed: '" + target.getTitle() + "'. Streak: " + streak.getCurrentStreak() + " days. Readiness updated.")
                    .build();
            notificationRepository.save(notification);
        }

        return mapToDto(saved);
    }

    @Transactional
    public DailyTargetDto updateStatus(Long id, String status) {
        if ("COMPLETED".equalsIgnoreCase(status)) {
            return completeTargetWithEvidence(id, null);
        }

        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        DailyTarget target = dailyTargetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Target not found."));

        if (!target.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized target status update.");
        }

        target.setStatus(status);
        if (!"COMPLETED".equalsIgnoreCase(status)) {
            target.setCompletedAt(null);
        }

        DailyTarget saved = dailyTargetRepository.save(target);
        return mapToDto(saved);
    }

    @Transactional
    public DailyTargetDto skipTarget(Long id) {
        return updateStatus(id, "SKIPPED");
    }

    @Transactional
    public void deleteTarget(Long id) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        DailyTarget target = dailyTargetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Target not found."));

        if (!target.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized target deletion.");
        }

        dailyTargetRepository.delete(target);
    }

    public ConsistencyDto getConsistencyStats() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        
        Streak streak = streakRepository.findByStudentProfileId(profile.getId())
                .orElseGet(() -> streakRepository.save(Streak.builder()
                        .studentProfile(profile)
                        .currentStreak(0)
                        .longestStreak(0)
                        .build()));

        List<DailyActivity> activities = dailyActivityRepository.findByStudentProfileIdOrderByActivityDateDesc(profile.getId());
        long activeDaysCount = activities.stream()
                .map(a -> a.getActivityDate().toLocalDate())
                .distinct()
                .count();

        LocalDate createdDate = profile.getCreatedAt() != null ? profile.getCreatedAt().toLocalDate() : LocalDate.now().minusDays(1);
        long eligibleDays = Math.max(1, ChronoUnit.DAYS.between(createdDate, LocalDate.now()) + 1);

        int consistencyPercentage = (int) Math.min(100, Math.round(((double) activeDaysCount / eligibleDays) * 100));

        return ConsistencyDto.builder()
                .currentStreak(streak.getCurrentStreak())
                .longestStreak(streak.getLongestStreak())
                .activeDays((int) activeDaysCount)
                .eligibleDays((int) eligibleDays)
                .consistencyPercentage(consistencyPercentage)
                .lastActiveDate(streak.getLastActiveDate())
                .build();
    }

    public Streak getStreakStats() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        
        return streakRepository.findByStudentProfileId(profile.getId())
                .orElseGet(() -> streakRepository.save(Streak.builder()
                        .studentProfile(profile)
                        .currentStreak(0)
                        .longestStreak(0)
                        .build()));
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

    private DailyTargetDto mapToDto(DailyTarget target) {
        return DailyTargetDto.builder()
                .id(target.getId())
                .title(target.getTitle())
                .description(target.getDescription())
                .targetType(target.getTargetType())
                .category(target.getCategory())
                .sourceModule(target.getSourceModule())
                .priority(target.getPriority())
                .estimatedDuration(target.getEstimatedDuration())
                .status(target.getStatus())
                .targetDate(target.getTargetDate())
                .completionEvidence(target.getCompletionEvidence())
                .build();
    }
}
