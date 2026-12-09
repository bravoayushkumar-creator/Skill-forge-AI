package com.skillforge.controller;

import com.skillforge.dto.AchievementDto;
import com.skillforge.dto.AchievementProgressDto;
import com.skillforge.dto.GamificationOverviewDto;
import com.skillforge.dto.XPTransactionDto;
import com.skillforge.service.AchievementService;
import com.skillforge.service.GamificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/gamification")
public class GamificationController {

    @Autowired
    private GamificationService gamificationService;

    @Autowired
    private AchievementService achievementService;

    @GetMapping
    public ResponseEntity<GamificationOverviewDto> getGamificationOverview() {
        return ResponseEntity.ok(gamificationService.getGamificationOverview());
    }

    @PostMapping("/xp")
    public ResponseEntity<XPTransactionDto> awardXP(@RequestBody Map<String, Object> payload) {
        Long studentProfileId = payload.get("studentProfileId") != null ? ((Number) payload.get("studentProfileId")).longValue() : null;
        String activityType = (String) payload.get("activityType");
        String sourceModule = (String) payload.get("sourceModule");
        Long relatedEntityId = payload.get("relatedEntityId") != null ? ((Number) payload.get("relatedEntityId")).longValue() : null;
        Integer xpAmount = payload.get("xpAmount") != null ? ((Number) payload.get("xpAmount")).intValue() : 0;
        String description = (String) payload.get("description");

        XPTransactionDto tx = gamificationService.awardXP(studentProfileId, activityType, sourceModule, relatedEntityId, xpAmount, description);
        return ResponseEntity.ok(tx);
    }

    @GetMapping("/xp/history")
    public ResponseEntity<List<XPTransactionDto>> getXpHistory() {
        return ResponseEntity.ok(gamificationService.getXPTransactionHistory());
    }

    @GetMapping("/level")
    public ResponseEntity<Map<String, Object>> getLevelInfo() {
        GamificationOverviewDto overview = gamificationService.getGamificationOverview();
        Map<String, Object> res = new HashMap<>();
        res.put("level", overview.getLevel());
        res.put("title", overview.getTitle());
        res.put("totalXp", overview.getTotalXp());
        res.put("currentLevelMinXp", overview.getCurrentLevelMinXp());
        res.put("nextLevelXp", overview.getNextLevelXp());
        res.put("progressPercentage", overview.getProgressPercentage());
        return ResponseEntity.ok(res);
    }

    @GetMapping("/achievements")
    public ResponseEntity<List<AchievementDto>> getAchievements() {
        return ResponseEntity.ok(achievementService.getAchievements());
    }

    @GetMapping("/achievements/progress")
    public ResponseEntity<List<AchievementProgressDto>> getAchievementProgress() {
        return ResponseEntity.ok(gamificationService.getAchievementProgressList());
    }
}
