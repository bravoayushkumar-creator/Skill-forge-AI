package com.skillforge.service;

import com.skillforge.dto.AchievementDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AchievementService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public void checkForAchievement(Long studentProfileId, String code) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Achievement achievement = achievementRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Error: Achievement not found for code: " + code));

        boolean alreadyUnlocked = userAchievementRepository.existsByStudentProfileIdAndAchievementId(
                studentProfileId, achievement.getId());

        if (alreadyUnlocked) {
            return; // Already unlocked
        }

        // Unlock Achievement
        UserAchievement ua = UserAchievement.builder()
                .studentProfile(profile)
                .achievement(achievement)
                .build();
        userAchievementRepository.save(ua);

        // Reward XP
        rewardXp(profile, achievement.getXpReward());

        // Log Activity
        DailyActivity act = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("ACHIEVEMENT_UNLOCKED")
                .description("Earned achievement badge: " + achievement.getTitle())
                .xpEarned(achievement.getXpReward())
                .build();
        dailyActivityRepository.save(act);

        // Notification
        Notification notification = Notification.builder()
                .user(profile.getUser())
                .type("ACHIEVEMENT")
                .title("Achievement Unlocked!")
                .message("You unlocked a new badge: '" + achievement.getTitle() + "' (+" + achievement.getXpReward() + " XP). Description: " + achievement.getDescription())
                .build();
        notificationRepository.save(notification);
    }

    public List<AchievementDto> getAchievements() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<Achievement> all = achievementRepository.findAll();
        List<UserAchievement> unlocked = userAchievementRepository.findByStudentProfileId(profile.getId());

        List<AchievementDto> list = new ArrayList<>();
        for (Achievement ach : all) {
            UserAchievement ua = unlocked.stream()
                    .filter(u -> u.getAchievement().getId().equals(ach.getId()))
                    .findFirst()
                    .orElse(null);

            list.add(AchievementDto.builder()
                    .code(ach.getCode())
                    .title(ach.getTitle())
                    .description(ach.getDescription())
                    .xpReward(ach.getXpReward())
                    .badgeIconUrl(ach.getBadgeIconUrl())
                    .unlocked(ua != null)
                    .unlockedAt(ua != null ? ua.getUnlockedAt() : null)
                    .build());
        }
        return list;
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
            
            // Check for level 5 achievement
            if (profile.getCurrentLevel() >= 5) {
                // Must run asynchronously or recursively check, but since we are in transactional block,
                // we can trigger check after completing this reward
                checkForAchievement(profile.getId(), "LEVEL_5");
            }
        }
        studentProfileRepository.save(profile);
    }
}
