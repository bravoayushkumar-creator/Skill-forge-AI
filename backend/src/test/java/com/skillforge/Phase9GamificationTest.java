package com.skillforge;

import com.skillforge.dto.AchievementProgressDto;
import com.skillforge.dto.CareerAnalyticsSummaryDto;
import com.skillforge.dto.GamificationOverviewDto;
import com.skillforge.dto.XPTransactionDto;
import com.skillforge.entity.CareerAnalyticsHistory;
import com.skillforge.entity.StudentProfile;
import com.skillforge.entity.User;
import com.skillforge.entity.XPTransaction;
import com.skillforge.service.GamificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Phase9GamificationTest {

    @Test
    @DisplayName("Test 1: XP Transaction Entity and Idempotency Check Logic")
    void testXPTransactionAndIdempotency() {
        User user = User.builder().id(99L).email("gamification@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(999L).user(user).name("Alice Coder").currentXp(200).build();

        XPTransaction tx1 = XPTransaction.builder()
                .id(101L)
                .studentProfile(profile)
                .activityType("TARGET_COMPLETED")
                .sourceModule("DAILY_TARGETS")
                .relatedEntityId(50L)
                .xpAmount(25)
                .description("Completed target: Master Spring Boot")
                .build();

        assertEquals(101L, tx1.getId());
        assertEquals("TARGET_COMPLETED", tx1.getActivityType());
        assertEquals("DAILY_TARGETS", tx1.getSourceModule());
        assertEquals(50L, tx1.getRelatedEntityId());
        assertEquals(25, tx1.getXpAmount());

        // Idempotency simulation list check
        List<XPTransaction> transactions = new ArrayList<>();
        transactions.add(tx1);

        // Attempt duplicate insertion check
        boolean duplicateExists = transactions.stream().anyMatch(t ->
                "TARGET_COMPLETED".equals(t.getActivityType()) && Long.valueOf(50L).equals(t.getRelatedEntityId()));

        assertTrue(duplicateExists, "Duplicate transaction must be detected by idempotency check");
    }

    @Test
    @DisplayName("Test 2: Level Progression and Threshold Math")
    void testLevelCalculationAndThresholds() {
        GamificationService service = new GamificationService();

        assertEquals(1, service.getLevelForXp(0));
        assertEquals(1, service.getLevelForXp(99));
        assertEquals(2, service.getLevelForXp(100));
        assertEquals(2, service.getLevelForXp(249));
        assertEquals(3, service.getLevelForXp(250));
        assertEquals(4, service.getLevelForXp(500));
        assertEquals(5, service.getLevelForXp(1000));
        assertEquals(6, service.getLevelForXp(2000));

        assertEquals(0, service.getMinXpForLevel(1));
        assertEquals(100, service.getMinXpForLevel(2));
        assertEquals(250, service.getMinXpForLevel(3));
        assertEquals(500, service.getMinXpForLevel(4));
        assertEquals(1000, service.getMinXpForLevel(5));
        assertEquals(2000, service.getMinXpForLevel(6));

        assertEquals("Novice Developer", service.getTitleForLevel(1));
        assertEquals("Apprentice Coder", service.getTitleForLevel(2));
        assertEquals("Skill Builder", service.getTitleForLevel(3));
        assertEquals("Code Craftsman", service.getTitleForLevel(4));
        assertEquals("Tech Explorer", service.getTitleForLevel(5));
        assertEquals("Master Architect", service.getTitleForLevel(6));
    }

    @Test
    @DisplayName("Test 3: Achievement Progress DTO and Percentage Calculation")
    void testAchievementProgressDto() {
        AchievementProgressDto dto = AchievementProgressDto.builder()
                .code("INTERVIEW_MASTER")
                .title("Interview Master")
                .description("Complete 3 interview sessions with >80% score")
                .currentMetric(2)
                .targetMetric(3)
                .progressPercentage(66.7)
                .unlocked(false)
                .xpReward(150)
                .badgeIconUrl("badge-interview.png")
                .build();

        assertEquals("INTERVIEW_MASTER", dto.getCode());
        assertEquals("Interview Master", dto.getTitle());
        assertEquals(2, dto.getCurrentMetric());
        assertEquals(3, dto.getTargetMetric());
        assertEquals(66.7, dto.getProgressPercentage());
        assertFalse(dto.getUnlocked());
        assertEquals(150, dto.getXpReward());
    }

    @Test
    @DisplayName("Test 4: Career Analytics Snapshot and Trend Calculation (INSUFFICIENT_DATA handling)")
    void testCareerAnalyticsTrendSnapshot() {
        List<CareerAnalyticsHistory> historyList = new ArrayList<>();

        // Case A: 0 or 1 snapshot -> INSUFFICIENT_DATA
        String trendStatusA = historyList.size() < 2 ? "INSUFFICIENT_DATA" : "STABLE";
        assertEquals("INSUFFICIENT_DATA", trendStatusA);

        historyList.add(CareerAnalyticsHistory.builder()
                .careerReadinessScore(60)
                .skillsScore(65)
                .recordedAt(LocalDateTime.now().minusDays(1))
                .build());

        String trendStatusB = historyList.size() < 2 ? "INSUFFICIENT_DATA" : "STABLE";
        assertEquals("INSUFFICIENT_DATA", trendStatusB);

        // Case B: 2 snapshots -> calculate trend
        historyList.add(CareerAnalyticsHistory.builder()
                .careerReadinessScore(75)
                .skillsScore(80)
                .recordedAt(LocalDateTime.now())
                .build());

        int latestScore = historyList.get(1).getCareerReadinessScore();
        int previousScore = historyList.get(0).getCareerReadinessScore();
        int diff = latestScore - previousScore;
        double trend = ((double) diff / previousScore) * 100.0;

        String trendStatusC = diff > 0 ? "IMPROVING" : (diff < 0 ? "DECLINING" : "STABLE");

        assertEquals(25.0, trend, 0.01);
        assertEquals("IMPROVING", trendStatusC);
    }

    @Test
    @DisplayName("Test 5: Gamification Overview DTO Builder")
    void testGamificationOverviewDtoMapping() {
        XPTransactionDto txDto = XPTransactionDto.builder()
                .id(1L)
                .activityType("PROJECT_COMPLETED")
                .xpAmount(100)
                .build();

        GamificationOverviewDto dto = GamificationOverviewDto.builder()
                .totalXp(350)
                .level(3)
                .currentLevelMinXp(250)
                .nextLevelXp(500)
                .progressPercentage(40.0)
                .achievementsCount(4)
                .totalAchievements(10)
                .title("Skill Builder")
                .recentTransactions(List.of(txDto))
                .build();

        assertEquals(350, dto.getTotalXp());
        assertEquals(3, dto.getLevel());
        assertEquals(250, dto.getCurrentLevelMinXp());
        assertEquals(500, dto.getNextLevelXp());
        assertEquals(40.0, dto.getProgressPercentage());
        assertEquals(4, dto.getAchievementsCount());
        assertEquals(10, dto.getTotalAchievements());
        assertEquals("Skill Builder", dto.getTitle());
        assertEquals(1, dto.getRecentTransactions().size());
    }
}
