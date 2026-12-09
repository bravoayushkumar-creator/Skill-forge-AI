package com.skillforge.service;

import com.skillforge.dto.NotificationDto;
import com.skillforge.dto.NotificationPreferenceDto;
import com.skillforge.entity.*;
import com.skillforge.repository.NotificationPreferenceRepository;
import com.skillforge.repository.NotificationRepository;
import com.skillforge.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private NotificationPreferenceRepository notificationPreferenceRepository;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public void createNotification(User user, String type, String title, String message, String relatedType, Long relatedId) {
        NotificationPreference preference = notificationPreferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> notificationPreferenceRepository.save(NotificationPreference.builder()
                        .user(user)
                        .emailNotifications(true)
                        .inAppNotifications(true)
                        .careerRecommendations(true)
                        .learningReminders(true)
                        .interviewNotifications(true)
                        .achievementNotifications(true)
                        .securityNotifications(true)
                        .build()));

        // Check if settings allow notification of this type
        boolean allowed = true;
        if (!preference.getInAppNotifications()) {
            allowed = false;
        } else {
            switch (type.toUpperCase()) {
                case "PROJECT":
                    allowed = preference.getCareerRecommendations();
                    break;
                case "ROADMAP":
                case "SKILL_GAP":
                    allowed = preference.getLearningReminders();
                    break;
                case "INTERVIEW":
                    allowed = preference.getInterviewNotifications();
                    break;
                case "ACHIEVEMENT":
                case "STREAK":
                    allowed = preference.getAchievementNotifications();
                    break;
                case "SECURITY":
                    allowed = preference.getSecurityNotifications();
                    break;
            }
        }

        if (allowed) {
            Notification notif = Notification.builder()
                    .user(user)
                    .type(type)
                    .title(title)
                    .message(message)
                    .isRead(false)
                    .relatedEntityType(relatedType)
                    .relatedEntityId(relatedId)
                    .build();
            notificationRepository.save(notif);
        }
    }

    public List<NotificationDto> getNotifications() {
        User user = getAuthenticatedUser();
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(user.getId()).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public Long getUnreadCount() {
        User user = getAuthenticatedUser();
        return notificationRepository.countByUserIdAndIsRead(user.getId(), false);
    }

    @Transactional
    public void markAsRead(Long id) {
        User user = getAuthenticatedUser();
        Notification notif = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Notification not found."));

        if (!notif.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized notification modification.");
        }

        notif.setIsRead(true);
        notificationRepository.save(notif);
    }

    @Transactional
    public void markAllAsRead() {
        User user = getAuthenticatedUser();
        List<Notification> unread = notificationRepository.findByUserIdAndIsReadOrderByCreatedAtDesc(user.getId(), false);
        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
    }

    @Transactional
    public void deleteNotification(Long id) {
        User user = getAuthenticatedUser();
        Notification notif = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Notification not found."));

        if (!notif.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized notification deletion.");
        }

        notificationRepository.delete(notif);
    }

    public NotificationPreferenceDto getPreferences() {
        User user = getAuthenticatedUser();
        NotificationPreference preference = notificationPreferenceRepository.findByUserId(user.getId())
                .orElseGet(() -> notificationPreferenceRepository.save(NotificationPreference.builder()
                        .user(user)
                        .emailNotifications(true)
                        .inAppNotifications(true)
                        .careerRecommendations(true)
                        .learningReminders(true)
                        .interviewNotifications(true)
                        .achievementNotifications(true)
                        .securityNotifications(true)
                        .build()));

        return mapPrefToDto(preference);
    }

    @Transactional
    public NotificationPreferenceDto updatePreferences(NotificationPreferenceDto dto) {
        User user = getAuthenticatedUser();
        NotificationPreference preference = notificationPreferenceRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Notification preference record not found."));

        preference.setEmailNotifications(dto.getEmailNotifications());
        preference.setInAppNotifications(dto.getInAppNotifications());
        preference.setCareerRecommendations(dto.getCareerRecommendations());
        preference.setLearningReminders(dto.getLearningReminders());
        preference.setInterviewNotifications(dto.getInterviewNotifications());
        preference.setAchievementNotifications(dto.getAchievementNotifications());
        preference.setSecurityNotifications(dto.getSecurityNotifications());

        NotificationPreference saved = notificationPreferenceRepository.save(preference);
        return mapPrefToDto(saved);
    }

    private NotificationDto mapToDto(Notification n) {
        return NotificationDto.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .relatedEntityType(n.getRelatedEntityType())
                .relatedEntityId(n.getRelatedEntityId())
                .build();
    }

    private NotificationPreferenceDto mapPrefToDto(NotificationPreference p) {
        return NotificationPreferenceDto.builder()
                .emailNotifications(p.getEmailNotifications())
                .inAppNotifications(p.getInAppNotifications())
                .careerRecommendations(p.getCareerRecommendations())
                .learningReminders(p.getLearningReminders())
                .interviewNotifications(p.getInterviewNotifications())
                .achievementNotifications(p.getAchievementNotifications())
                .securityNotifications(p.getSecurityNotifications())
                .build();
    }
}
