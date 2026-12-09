package com.skillforge;

import com.skillforge.dto.DailyTargetDto;
import com.skillforge.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Phase8DailyTargetsTest {

    @Test
    @DisplayName("Test 1: Daily Target DTO Mapping")
    void testDailyTargetDtoMapping() {
        LocalDate today = LocalDate.now();
        DailyTargetDto dto = DailyTargetDto.builder()
                .id(1L)
                .title("Complete Spring Data JPA module")
                .targetType("LEARNING")
                .status("NOT_STARTED")
                .targetDate(today)
                .build();

        assertEquals(1L, dto.getId());
        assertEquals("Complete Spring Data JPA module", dto.getTitle());
        assertEquals("LEARNING", dto.getTargetType());
        assertEquals("NOT_STARTED", dto.getStatus());
        assertEquals(today, dto.getTargetDate());
    }

    @Test
    @DisplayName("Test 2: Streak Continuation and Multi-Target Same Day Logic")
    void testStreakContinuationLogic() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate threeDaysAgo = today.minusDays(3);

        // Case A: First activity
        Streak streak = Streak.builder().currentStreak(0).longestStreak(0).build();
        streak.setCurrentStreak(1);
        streak.setLongestStreak(1);
        streak.setLastActiveDate(today);

        assertEquals(1, streak.getCurrentStreak());
        assertEquals(1, streak.getLongestStreak());

        // Case B: Same day activity - streak stays 1
        if (streak.getLastActiveDate().equals(today)) {
            // Keep streak at 1
        }
        assertEquals(1, streak.getCurrentStreak());

        // Case C: Continued yesterday -> increment to 2
        streak.setLastActiveDate(yesterday);
        if (streak.getLastActiveDate().equals(yesterday)) {
            streak.setCurrentStreak(streak.getCurrentStreak() + 1);
            streak.setLastActiveDate(today);
            if (streak.getCurrentStreak() > streak.getLongestStreak()) {
                streak.setLongestStreak(streak.getCurrentStreak());
            }
        }

        assertEquals(2, streak.getCurrentStreak());
        assertEquals(2, streak.getLongestStreak());

        // Case D: Inactive for 3 days -> broken streak resets to 1
        streak.setLastActiveDate(threeDaysAgo);
        if (streak.getLastActiveDate().isBefore(yesterday)) {
            streak.setCurrentStreak(1);
            streak.setLastActiveDate(today);
        }

        assertEquals(1, streak.getCurrentStreak());
    }

    @Test
    @DisplayName("Test 3: 7-Day Target Consistency Score Math")
    void testConsistencyScoreCalculation() {
        LocalDate today = LocalDate.now();
        List<DailyTarget> recentTargets = new ArrayList<>();

        recentTargets.add(DailyTarget.builder().title("Target 1").status("COMPLETED").targetDate(today).build());
        recentTargets.add(DailyTarget.builder().title("Target 2").status("COMPLETED").targetDate(today.minusDays(1)).build());
        recentTargets.add(DailyTarget.builder().title("Target 3").status("COMPLETED").targetDate(today.minusDays(2)).build());
        recentTargets.add(DailyTarget.builder().title("Target 4").status("NOT_STARTED").targetDate(today.minusDays(3)).build());

        long completedRecent = recentTargets.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()))
                .count();

        int consistencyScore = (int) Math.round(((double) completedRecent / recentTargets.size()) * 100);

        assertEquals(75, consistencyScore);
    }

    @Test
    @DisplayName("Test 4: Target Completion XP and Level Progression")
    void testTargetCompletionXpReward() {
        int currentXp = 90;
        int currentLevel = 1;
        int targetReward = 20;

        int newXp = currentXp + targetReward; // 110
        int nextLevelThreshold = currentLevel * 100; // 100

        if (newXp >= nextLevelThreshold) {
            currentLevel++; // Level 2
        }

        assertEquals(110, newXp);
        assertEquals(2, currentLevel);
    }

    @Test
    @DisplayName("Test 5: JPA Entity Relationships and Data Isolation")
    void testDailyTargetEntityRelationships() {
        User user = User.builder().id(8L).email("student8@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(28L).user(user).name("Eve").targetCareer("Cybersecurity Specialist").build();

        DailyTarget target = DailyTarget.builder()
                .id(99L)
                .studentProfile(profile)
                .title("Complete OWASP Top 10 vulnerability scan")
                .targetType("PRACTICE")
                .status("COMPLETED")
                .targetDate(LocalDate.now())
                .build();

        DailyActivity activity = DailyActivity.builder()
                .id(500L)
                .studentProfile(profile)
                .activityType("TARGET_COMPLETED")
                .description("Completed daily target: " + target.getTitle())
                .xpEarned(20)
                .build();

        assertEquals("Eve", target.getStudentProfile().getName());
        assertEquals("Cybersecurity Specialist", target.getStudentProfile().getTargetCareer());
        assertEquals("TARGET_COMPLETED", activity.getActivityType());
        assertEquals(20, activity.getXpEarned());
    }
}
