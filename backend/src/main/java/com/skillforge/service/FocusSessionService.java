package com.skillforge.service;

import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FocusSessionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private FocusSessionRepository focusSessionRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private GamificationService gamificationService;

    private StudentProfile getAuthenticatedProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
        return studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
    }

    @Transactional
    public Map<String, Object> recordSession(Map<String, Object> payload) {
        StudentProfile profile = getAuthenticatedProfile();
        String mode = payload.get("mode") != null ? payload.get("mode").toString().toUpperCase() : "FOCUS";
        int duration = payload.get("durationMinutes") instanceof Number n ? Math.max(1, n.intValue()) : 25;
        String topic = payload.get("topic") != null && !payload.get("topic").toString().isBlank()
                ? payload.get("topic").toString().trim()
                : "Deep Study Session";

        int xp = "FOCUS".equals(mode) ? Math.max(10, Math.min(50, duration)) : 0;

        FocusSession session = new FocusSession();
        session.setStudentProfile(profile);
        session.setMode(mode);
        session.setDurationMinutes(duration);
        session.setTopic(topic);
        session.setXpEarned(xp);
        FocusSession saved = focusSessionRepository.save(session);

        if (xp > 0) {
            try {
                gamificationService.awardXP(profile.getId(), "FOCUS_SESSION_COMPLETED", "FOCUS_TIMER", saved.getId(), xp,
                        "Completed " + duration + "m focus session: " + topic);
                dailyActivityRepository.save(DailyActivity.builder()
                        .studentProfile(profile)
                        .activityType("FOCUS_SESSION")
                        .description("Completed " + duration + "m focus sprint (" + topic + ")")
                        .xpEarned(xp)
                        .build());
            } catch (Exception ignored) {}
        }

        Map<String, Object> res = getTodaySummary();
        res.put("savedSession", mapDto(saved));
        res.put("xpEarned", xp);
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getTodaySummary() {
        StudentProfile profile = getAuthenticatedProfile();
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        List<FocusSession> today = focusSessionRepository
                .findByStudentProfileIdAndCompletedAtAfterOrderByCompletedAtDesc(profile.getId(), startOfDay);

        List<FocusSession> focusOnly = today.stream()
                .filter(s -> "FOCUS".equalsIgnoreCase(s.getMode()))
                .collect(Collectors.toList());

        int totalFocusMin = focusOnly.stream()
                .mapToInt(s -> s.getDurationMinutes() != null ? s.getDurationMinutes() : 0)
                .sum();

        Map<String, Object> res = new HashMap<>();
        res.put("sessionsCount", focusOnly.size());
        res.put("todayFocusMinutes", totalFocusMin);
        res.put("recentSessions", today.stream().limit(8).map(this::mapDto).collect(Collectors.toList()));
        return res;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getHistory() {
        StudentProfile profile = getAuthenticatedProfile();
        return focusSessionRepository.findByStudentProfileIdOrderByCompletedAtDesc(profile.getId()).stream()
                .limit(20)
                .map(this::mapDto)
                .collect(Collectors.toList());
    }

    private Map<String, Object> mapDto(FocusSession s) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", s.getId());
        m.put("mode", s.getMode());
        m.put("durationMinutes", s.getDurationMinutes());
        m.put("topic", s.getTopic());
        m.put("xpEarned", s.getXpEarned());
        m.put("completedAt", s.getCompletedAt());
        return m;
    }
}
