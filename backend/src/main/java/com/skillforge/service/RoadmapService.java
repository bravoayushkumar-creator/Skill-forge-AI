package com.skillforge.service;

import com.skillforge.dto.LearningResourceDto;
import com.skillforge.dto.LearningRoadmapDto;
import com.skillforge.dto.RoadmapItemDto;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoadmapService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private CareerRoleRepository careerRoleRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private LearningRoadmapRepository learningRoadmapRepository;

    @Autowired
    private RoadmapItemRepository roadmapItemRepository;

    @Autowired
    private LearningResourceRepository learningResourceRepository;

    @Autowired
    private SkillGapRepository skillGapRepository;

    @Autowired
    private SkillRepository skillRepository;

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
    public LearningRoadmapDto generateRoadmap() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();

        // Find Target Career Role
        CareerRole careerRole = careerRoleRepository.findByTitleIgnoreCase(profile.getTargetCareer())
                .orElseGet(() -> careerRoleRepository.save(CareerRole.builder()
                        .title(profile.getTargetCareer())
                        .description("Auto-generated role: " + profile.getTargetCareer())
                        .build()));

        // Check if roadmap already exists
        LearningRoadmap roadmap = learningRoadmapRepository.findByStudentProfileId(studentId)
                .orElseGet(() -> learningRoadmapRepository.save(LearningRoadmap.builder()
                        .studentProfile(profile)
                        .careerRole(careerRole)
                        .status("NOT_STARTED")
                        .progressPercent(0)
                        .build()));

        // Preserve status of existing roadmap items to avoid resetting progress
        List<RoadmapItem> existingItems = roadmapItemRepository.findByLearningRoadmapIdOrderByOrderIndexAsc(roadmap.getId());
        Map<Long, String> preservedStatuses = existingItems.stream()
                .filter(item -> item.getSkill() != null)
                .collect(Collectors.toMap(item -> item.getSkill().getId(), RoadmapItem::getStatus, (s1, s2) -> s1));

        // Get student's current gaps
        List<SkillGap> gaps = skillGapRepository.findByStudentProfileId(studentId);
        if (gaps.isEmpty()) {
            throw new RuntimeException("No skill gaps calculated yet. Please run skill gap analysis first.");
        }

        // Delete old items and resources safely
        for (RoadmapItem oldItem : existingItems) {
            List<LearningResource> resources = learningResourceRepository.findByRoadmapItemId(oldItem.getId());
            learningResourceRepository.deleteAll(resources);
        }
        roadmapItemRepository.deleteAll(existingItems);

        List<RoadmapItem> newItems = new ArrayList<>();
        int orderIndex = 0;

        for (SkillGap gap : gaps) {
            String status = preservedStatuses.getOrDefault(gap.getSkill().getId(), "NOT_STARTED");
            String severity = gap.getGapSeverity() != null ? gap.getGapSeverity().toUpperCase() : "MEDIUM";
            
            double duration = 20.0;
            String difficulty = "INTERMEDIATE";

            if ("CRITICAL".equals(severity) || "STRONG_GAP".equals(severity)) {
                duration = 40.0;
                difficulty = "ADVANCED";
            } else if ("HIGH".equals(severity) || "MODERATE_GAP".equals(severity)) {
                duration = 20.0;
                difficulty = "INTERMEDIATE";
            } else if ("MEDIUM".equals(severity)) {
                duration = 15.0;
                difficulty = "INTERMEDIATE";
            } else {
                duration = 10.0;
                difficulty = "BEGINNER";
            }

            RoadmapItem item = RoadmapItem.builder()
                    .learningRoadmap(roadmap)
                    .skill(gap.getSkill())
                    .title("Master " + gap.getSkill().getName())
                    .description("Learn " + gap.getSkill().getName() + " concepts, patterns, and practical implementations. " + 
                            (gap.getReason() != null ? gap.getReason() : ""))
                    .priority(gap.getPriority() != null ? gap.getPriority() : "MEDIUM")
                    .difficulty(difficulty)
                    .estimatedDurationHours(duration)
                    .prerequisites("")
                    .status(status)
                    .orderIndex(orderIndex++)
                    .build();

            RoadmapItem savedItem = roadmapItemRepository.save(item);
            newItems.add(savedItem);

            // Generate Learning Resources
            seedResourcesForItem(savedItem);
        }

        // Update roadmap progress
        updateRoadmapProgress(roadmap, newItems);

        // Notify
        Notification notification = Notification.builder()
                .user(user)
                .type("ROADMAP")
                .title("Roadmap Updated")
                .message("Your learning roadmap has been adapted to the latest skill gap profile. Synced " + newItems.size() + " topics.")
                .build();
        notificationRepository.save(notification);

        return mapToDto(roadmap, newItems);
    }

    public LearningRoadmapDto getRoadmap() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        LearningRoadmap roadmap = learningRoadmapRepository.findByStudentProfileId(profile.getId())
                .orElseGet(() -> {
                    // Try auto-generating if skill gaps exist
                    List<SkillGap> gaps = skillGapRepository.findByStudentProfileId(profile.getId());
                    if (!gaps.isEmpty()) {
                        return null; // Signals auto-generate below
                    }
                    throw new RuntimeException("No roadmap generated yet. Please run roadmap generation.");
                });

        if (roadmap == null) {
            return generateRoadmap();
        }

        List<RoadmapItem> items = roadmapItemRepository.findByLearningRoadmapIdOrderByOrderIndexAsc(roadmap.getId());
        return mapToDto(roadmap, items);
    }

    @Transactional
    public RoadmapItemDto updateItemStatus(Long itemId, String newStatus) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        RoadmapItem item = roadmapItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Error: Roadmap item not found."));

        if (!item.getLearningRoadmap().getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized status update request.");
        }

        String oldStatus = item.getStatus();
        item.setStatus(newStatus);
        RoadmapItem savedItem = roadmapItemRepository.save(item);

        LearningRoadmap roadmap = item.getLearningRoadmap();
        List<RoadmapItem> items = roadmapItemRepository.findByLearningRoadmapIdOrderByOrderIndexAsc(roadmap.getId());
        updateRoadmapProgress(roadmap, items);

        // Cross-Module Intelligence: If item status changes to COMPLETED, add/update skill proficiency
        if ("COMPLETED".equalsIgnoreCase(newStatus) && !"COMPLETED".equalsIgnoreCase(oldStatus)) {
            // Update StudentSkill
            Skill skill = item.getSkill();
            if (skill != null) {
                StudentSkill studentSkill = studentSkillRepository.findByStudentProfileIdAndSkillId(profile.getId(), skill.getId())
                        .orElseGet(() -> StudentSkill.builder()
                                .studentProfile(profile)
                                .skill(skill)
                                .source("ROADMAP")
                                .build());

                studentSkill.setProficiency(SkillProficiency.STRONG); // Level up proficiency to STRONG on completion
                studentSkill.setConfidenceScore(95.0); // 95% confidence from curriculum completion
                studentSkillRepository.save(studentSkill);
            }

            // Record XP
            int xpReward = "HIGH".equalsIgnoreCase(item.getPriority()) ? 150 : 100;
            rewardXp(profile, xpReward);

            // Record activity
            DailyActivity act = DailyActivity.builder()
                    .studentProfile(profile)
                    .activityType("ROADMAP_COMPLETED")
                    .description("Completed learning topic: " + item.getTitle())
                    .xpEarned(xpReward)
                    .build();
            dailyActivityRepository.save(act);

            // Send notification
            Notification notif = Notification.builder()
                    .user(user)
                    .type("ROADMAP")
                    .title("Topic Completed!")
                    .message("You completed the learning topic '" + item.getTitle() + "' and earned " + xpReward + " XP!")
                    .build();
            notificationRepository.save(notif);
        }

        List<LearningResource> resources = learningResourceRepository.findByRoadmapItemId(savedItem.getId());
        List<LearningResourceDto> resourceDtos = resources.stream()
                .map(r -> LearningResourceDto.builder()
                        .id(r.getId())
                        .title(r.getTitle())
                        .url(r.getUrl())
                        .resourceType(r.getResourceType())
                        .durationMinutes(r.getDurationMinutes())
                        .build())
                .collect(Collectors.toList());

        return RoadmapItemDto.builder()
                .id(savedItem.getId())
                .skillName(savedItem.getSkill() != null ? savedItem.getSkill().getName() : "")
                .title(savedItem.getTitle())
                .description(savedItem.getDescription())
                .priority(savedItem.getPriority())
                .difficulty(savedItem.getDifficulty())
                .estimatedDurationHours(savedItem.getEstimatedDurationHours())
                .status(savedItem.getStatus())
                .orderIndex(savedItem.getOrderIndex())
                .resources(resourceDtos)
                .build();
    }

    private void updateRoadmapProgress(LearningRoadmap roadmap, List<RoadmapItem> items) {
        if (items.isEmpty()) {
            roadmap.setProgressPercent(0);
            learningRoadmapRepository.save(roadmap);
            return;
        }

        long completed = items.stream().filter(i -> "COMPLETED".equalsIgnoreCase(i.getStatus())).count();
        int progress = (int) Math.round(((double) completed / items.size()) * 100);

        roadmap.setProgressPercent(progress);
        if (progress == 100) {
            roadmap.setStatus("COMPLETED");
            
            // Completion reward
            rewardXp(roadmap.getStudentProfile(), 300);

            // Notification
            Notification completionNotif = Notification.builder()
                    .user(roadmap.getStudentProfile().getUser())
                    .type("ROADMAP")
                    .title("Roadmap Finished!")
                    .message("Outstanding! You have completed all learning items on your roadmap and earned 300 XP!")
                    .build();
            notificationRepository.save(completionNotif);
        } else if (progress > 0) {
            roadmap.setStatus("IN_PROGRESS");
        } else {
            roadmap.setStatus("NOT_STARTED");
        }
        learningRoadmapRepository.save(roadmap);
    }

    private void seedResourcesForItem(RoadmapItem item) {
        String name = item.getSkill() != null ? item.getSkill().getName().toLowerCase() : "";
        String rawSkillName = item.getSkill() != null ? item.getSkill().getName() : "Technology";

        List<LearningResource> existing = learningResourceRepository.findByRoadmapItemId(item.getId());
        if (!existing.isEmpty()) {
            learningResourceRepository.deleteAll(existing);
        }

        List<LearningResource> resources = new ArrayList<>();

        if (name.contains("java") && !name.contains("javascript")) {
            resources.add(createResource(item, "Java Full Course in Hindi (One Shot & Playlist) - CodeWithHarry", "https://www.youtube.com/playlist?list=PLu0W_9lII9agS67Uits0UnJyrYiXhDS6q", "VIDEO", 180));
            resources.add(createResource(item, "Java Placement Course in Hindi - Apna College", "https://www.youtube.com/playlist?list=PLfqMhTWNBTe3LtFWcvwpqTkUSlB32kJop", "VIDEO", 240));
            resources.add(createResource(item, "Java Programming Complete Playlist in Hindi - College Wallah", "https://www.youtube.com/playlist?list=PLDzeHZWIZsTryvtXdMr6rPh4IDExBxp7g", "VIDEO", 210));
            resources.add(createResource(item, "Java Masterclass Series in Hindi - Telusko Hindi", "https://www.youtube.com/playlist?list=PLsyeobzWj75549uBlyi3w3_X16n0K_5m_", "VIDEO", 150));
            resources.add(createResource(item, "Java Data Structures & OOPs in Hindi - Anuj Bhaiya", "https://www.youtube.com/playlist?list=PLUcsbZa0qzu3yNzzAxgvSgRobdUU657TN", "VIDEO", 190));
        } else if (name.contains("spring")) {
            resources.add(createResource(item, "Spring Boot & Spring Framework Full Course in Hindi - CodeWithHarry", "https://www.youtube.com/playlist?list=PLu0W_9lII9agS67Uits0UnJyrYiXhDS6q", "VIDEO", 240));
            resources.add(createResource(item, "Spring Boot Complete Playlist in Hindi - Learn Code With Durgesh", "https://www.youtube.com/playlist?list=PL0zysOflRCeldaGyO3d58V0beef63ceef", "VIDEO", 300));
            resources.add(createResource(item, "Spring Boot Tutorial for Beginners in Hindi - Telusko Hindi", "https://www.youtube.com/playlist?list=PLsyeobzWj75549uBlyi3w3_X16n0K_5m_", "VIDEO", 180));
            resources.add(createResource(item, "Spring Boot REST API & JPA Masterclass in Hindi - Java Guides Hindi", "https://www.youtube.com/watch?v=35EQXmHKZYs", "VIDEO", 200));
            resources.add(createResource(item, "Spring Boot + Microservices Project Playlist in Hindi - Engineering Digest", "https://www.youtube.com/watch?v=vtPkZShrvXQ", "VIDEO", 220));
        } else if (name.contains("postgres")) {
            resources.add(createResource(item, "PostgreSQL Database Full Course in Hindi - CodeWithHarry", "https://www.youtube.com/watch?v=qw--VYLpxG4", "VIDEO", 150));
            resources.add(createResource(item, "Complete PostgreSQL Database Playlist in Hindi - Yahoo Baba", "https://www.youtube.com/playlist?list=PL0b6OzIxLPbygT8aA_Z4nZldmIs0u-H8b", "VIDEO", 200));
            resources.add(createResource(item, "PostgreSQL Masterclass in Hindi - Thapa Technical", "https://www.youtube.com/watch?v=qw--VYLpxG4", "VIDEO", 140));
            resources.add(createResource(item, "PostgreSQL & Node/Java Integration in Hindi - Learn Code With Durgesh", "https://www.youtube.com/playlist?list=PL0zysOflRCeldaGyO3d58V0beef63ceef", "VIDEO", 180));
            resources.add(createResource(item, "PostgreSQL Advanced Queries & Triggers in Hindi - Gate Smashers", "https://www.youtube.com/playlist?list=PLxCzCOWd7aiFAN6I8CuViBuCdJgiOkT2Y", "VIDEO", 160));
        } else if (name.contains("sql") || name.contains("database") || name.contains("rdbms")) {
            resources.add(createResource(item, "SQL Full Course in Hindi (One Shot) - CodeWithHarry", "https://www.youtube.com/watch?v=hlGoQC332VM", "VIDEO", 180));
            resources.add(createResource(item, "Complete SQL & Database Tutorial in Hindi - Apna College", "https://www.youtube.com/watch?v=7S_tz1z_5bA", "VIDEO", 210));
            resources.add(createResource(item, "DBMS & SQL Complete Playlist in Hindi - Gate Smashers", "https://www.youtube.com/playlist?list=PLxCzCOWd7aiFAN6I8CuViBuCdJgiOkT2Y", "VIDEO", 240));
            resources.add(createResource(item, "SQL Queries & Joins Masterclass in Hindi - College Wallah", "https://www.youtube.com/playlist?list=PLDzeHZWIZsTryvtXdMr6rPh4IDExBxp7g", "VIDEO", 150));
            resources.add(createResource(item, "SQL Database Design & Queries in Hindi - Knowledge Gate", "https://www.youtube.com/playlist?list=PLmXKhU9FNesR1rSES7oLdJaNFgmuj0SYV", "VIDEO", 160));
        } else if (name.contains("docker") || name.contains("container")) {
            resources.add(createResource(item, "Docker Full Course in Hindi - CodeWithHarry", "https://www.youtube.com/watch?v=17XmF1j8g2U", "VIDEO", 180));
            resources.add(createResource(item, "Docker & Containerization Masterclass in Hindi - Piyush Garg", "https://www.youtube.com/watch?v=3c-iBn73dDE", "VIDEO", 150));
            resources.add(createResource(item, "Docker Complete Tutorial Playlist in Hindi - Learn Code With Durgesh", "https://www.youtube.com/playlist?list=PL0zysOflRCem-M2oX7tN5Jp5S_xX474W5", "VIDEO", 200));
            resources.add(createResource(item, "Docker DevOps Full Series in Hindi - Technical Guftgu", "https://www.youtube.com/playlist?list=PLX5010W072j6-bS_e8O478N-XQ17y2Q_8", "VIDEO", 210));
            resources.add(createResource(item, "Docker & Container Management in Hindi - TrainWithShubham", "https://www.youtube.com/playlist?list=PLdpzxooSMNIhN1oVab_TstI_2u24k6mR-", "VIDEO", 170));
        } else if (name.contains("python")) {
            resources.add(createResource(item, "Python 100 Days of Code Playlist in Hindi - CodeWithHarry", "https://www.youtube.com/playlist?list=PLu0W_9lII9agwh1XjJx1-V555yZX55Zg9", "VIDEO", 300));
            resources.add(createResource(item, "Python Full Course for Beginners in Hindi - Apna College", "https://www.youtube.com/watch?v=t2_Q2BRzeEE", "VIDEO", 240));
            resources.add(createResource(item, "Python Complete Masterclass in Hindi - College Wallah", "https://www.youtube.com/playlist?list=PLDzeHZWIZsTryvtXdMr6rPh4IDExBxp7g", "VIDEO", 210));
            resources.add(createResource(item, "Python Programming Series in Hindi - Telusko Hindi", "https://www.youtube.com/playlist?list=PLsyeobzWj75549uBlyi3w3_X16n0K_5m_", "VIDEO", 180));
            resources.add(createResource(item, "Python Data Structures & Projects in Hindi - Anuj Bhaiya", "https://www.youtube.com/playlist?list=PLUcsbZa0qzu3yNzzAxgvSgRobdUU657TN", "VIDEO", 190));
        } else if (name.contains("react")) {
            resources.add(createResource(item, "React JS Complete Course Playlist in Hindi - CodeWithHarry", "https://www.youtube.com/playlist?list=PLu0W_9lII9agxKOAiTuvkxuYDqM5w4fQc", "VIDEO", 270));
            resources.add(createResource(item, "React JS Full Course in Hindi - Chai aur Code (Hitesh Choudhary)", "https://www.youtube.com/playlist?list=PLu71SKxNbfoDqgPchmvIsL4hTNJIrtgeE", "VIDEO", 300));
            resources.add(createResource(item, "React JS Tutorial Series in Hindi - Thapa Technical", "https://www.youtube.com/playlist?list=PLwGdqUZWnOp3aROg4wypcRhZqJG3ajZWJ", "VIDEO", 240));
            resources.add(createResource(item, "React JS Masterclass & Projects in Hindi - Piyush Garg", "https://www.youtube.com/playlist?list=PLKhlp2qtUcSZyK6o3xO-gP-H6S7M_Z4u7", "VIDEO", 210));
            resources.add(createResource(item, "React JS Placement Course in Hindi - Apna College", "https://www.youtube.com/playlist?list=PLfqMhTWNBTe3LtFWcvwpqTkUSlB32kJop", "VIDEO", 180));
        } else if (name.contains("javascript") || name.equals("js")) {
            resources.add(createResource(item, "JavaScript Full Course in Hindi - Chai aur Code (Hitesh Choudhary)", "https://www.youtube.com/playlist?list=PLu71SKxNbfoBuX3f4EOACle2y-tRC5E37", "VIDEO", 320));
            resources.add(createResource(item, "JavaScript Complete Tutorial Series in Hindi - CodeWithHarry", "https://www.youtube.com/playlist?list=PLu0W_9lII9agyk081To1Cbt2eI55PzpDp", "VIDEO", 280));
            resources.add(createResource(item, "JavaScript Full Course for Beginners in Hindi - Thapa Technical", "https://www.youtube.com/watch?v=KGkiIBTq0y0", "VIDEO", 250));
            resources.add(createResource(item, "JavaScript Placement Course in Hindi - Apna College", "https://www.youtube.com/playlist?list=PLfqMhTWNBTe3LtFWcvwpqTkUSlB32kJop", "VIDEO", 220));
            resources.add(createResource(item, "Namaste JavaScript Series in Hindi - Akshay Saini", "https://www.youtube.com/playlist?list=PLlasXeu85E9cQ32gLCvAvr9vNaUccPVNP", "VIDEO", 200));
        } else if (name.contains("git") || name.contains("github")) {
            resources.add(createResource(item, "Git & GitHub Complete Tutorial in Hindi - CodeWithHarry", "https://www.youtube.com/watch?v=gwWKnnCMQ5c", "VIDEO", 120));
            resources.add(createResource(item, "Git & GitHub Full Series in Hindi - Chai aur Code", "https://www.youtube.com/playlist?list=PLu71SKxNbfoDqgPchmvIsL4hTNJIrtgeE", "VIDEO", 150));
            resources.add(createResource(item, "Git & GitHub Masterclass in Hindi - Apna College", "https://www.youtube.com/watch?v=ez3GgRHY62U", "VIDEO", 140));
            resources.add(createResource(item, "Git & GitHub Tutorial in Hindi - Kunal Kushwaha", "https://www.youtube.com/watch?v=apGV9Kg7ics", "VIDEO", 130));
            resources.add(createResource(item, "Git Version Control in Hindi - Gate Smashers", "https://www.youtube.com/playlist?list=PLxCzCOWd7aiFAN6I8CuViBuCdJgiOkT2Y", "VIDEO", 110));
        } else if (name.contains("dsa") || name.contains("data structure") || name.contains("algorithm")) {
            resources.add(createResource(item, "DSA Placement Course in Hindi - Apna College", "https://www.youtube.com/playlist?list=PLfqMhTWNBTe3LtFWcvwpqTkUSlB32kJop", "VIDEO", 300));
            resources.add(createResource(item, "Supreme DSA Course in Hindi - Love Babbar (CodeHelp)", "https://www.youtube.com/playlist?list=PLDzeHZWIZsTryvtXdMr6rPh4IDExBxp7g", "VIDEO", 350));
            resources.add(createResource(item, "DSA A2Z Sheet Series in Hindi - Striver (takeUforward)", "https://www.youtube.com/playlist?list=PLgUwDviBIf0oF6QL8m22w1hIDC1vJ_BHz", "VIDEO", 400));
            resources.add(createResource(item, "Data Structures & Algorithms in Hindi - Anuj Bhaiya", "https://www.youtube.com/playlist?list=PLUcsbZa0qzu3yNzzAxgvSgRobdUU657TN", "VIDEO", 280));
            resources.add(createResource(item, "DSA Bootcamp & Problem Solving in Hindi - Kunal Kushwaha", "https://www.youtube.com/playlist?list=PL9gnSGHSqcnr_DxHsP7AW9ftq0AtAyYqJ", "VIDEO", 320));
        } else if (name.contains("kubernetes") || name.contains("k8s") || name.contains("devops")) {
            resources.add(createResource(item, "Kubernetes Full Course in Hindi - CodeWithHarry", "https://www.youtube.com/watch?v=7XDeI5Gv6Gg", "VIDEO", 180));
            resources.add(createResource(item, "Kubernetes Tutorial Playlist in Hindi - TrainWithShubham", "https://www.youtube.com/playlist?list=PLdpzxooSMNIhN1oVab_TstI_2u24k6mR-", "VIDEO", 220));
            resources.add(createResource(item, "Kubernetes DevOps Series in Hindi - Technical Guftgu", "https://www.youtube.com/playlist?list=PLX5010W072j6-bS_e8O478N-XQ17y2Q_8", "VIDEO", 200));
            resources.add(createResource(item, "Kubernetes Architecture & Cluster Setup in Hindi - Piyush Garg", "https://www.youtube.com/watch?v=3c-iBn73dDE", "VIDEO", 160));
            resources.add(createResource(item, "Kubernetes Zero to Hero in Hindi - Abhishek Veeramalla", "https://www.youtube.com/playlist?list=PLdpzxooSMNIiN1oVab_TstI_2u24k6mR-", "VIDEO", 240));
        } else if (name.contains("microservice") || name.contains("system design")) {
            resources.add(createResource(item, "System Design Full Course Playlist in Hindi - Gate Smashers", "https://www.youtube.com/playlist?list=PLxCzCOWd7aiFAN6I8CuViBuCdJgiOkT2Y", "VIDEO", 250));
            resources.add(createResource(item, "Microservices Architecture Playlist in Hindi - Learn Code With Durgesh", "https://www.youtube.com/playlist?list=PL0zysOflRCeldaGyO3d58V0beef63ceef", "VIDEO", 280));
            resources.add(createResource(item, "System Design Concepts in Hindi - CodeHelp (Love Babbar)", "https://www.youtube.com/playlist?list=PLDzeHZWIZsTryvtXdMr6rPh4IDExBxp7g", "VIDEO", 220));
            resources.add(createResource(item, "Low Level & High Level System Design in Hindi - Keerti Purswani", "https://www.youtube.com/playlist?list=PLMC9hJrZzu2rLpLz3S6r1lP6XwP4J9V76", "VIDEO", 200));
            resources.add(createResource(item, "Spring Boot Microservices & Cloud in Hindi - Telusko", "https://www.youtube.com/playlist?list=PLsyeobzWj75549uBlyi3w3_X16n0K_5m_", "VIDEO", 240));
        } else {
            String query = rawSkillName.replace(" ", "+");
            resources.add(createResource(item, rawSkillName + " Full Course in Hindi - CodeWithHarry Playlist", "https://www.youtube.com/results?search_query=" + query + "+full+course+in+hindi+codewithharry", "VIDEO", 180));
            resources.add(createResource(item, rawSkillName + " Complete Tutorial Series in Hindi - Apna College", "https://www.youtube.com/results?search_query=" + query + "+tutorial+in+hindi+apna+college", "VIDEO", 210));
            resources.add(createResource(item, rawSkillName + " Masterclass & Placement Course in Hindi - College Wallah", "https://www.youtube.com/results?search_query=" + query + "+in+hindi+college+wallah", "VIDEO", 240));
            resources.add(createResource(item, rawSkillName + " Zero to Hero Playlist in Hindi - Telusko / Durgesh", "https://www.youtube.com/results?search_query=" + query + "+in+hindi+telusko", "VIDEO", 150));
            resources.add(createResource(item, rawSkillName + " Practical Guide & Hands-on in Hindi - Gate Smashers / Thapa Technical", "https://www.youtube.com/results?search_query=" + query + "+in+hindi+gate+smashers", "VIDEO", 190));
        }

        learningResourceRepository.saveAll(resources);
    }

    private LearningResource createResource(RoadmapItem item, String title, String url, String type, int duration) {
        return LearningResource.builder()
                .roadmapItem(item)
                .title(title)
                .url(url)
                .resourceType(type)
                .durationMinutes(duration)
                .build();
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

    private LearningRoadmapDto mapToDto(LearningRoadmap roadmap, List<RoadmapItem> items) {
        List<RoadmapItemDto> itemsList = items.stream()
                .map(item -> {
                    List<LearningResource> resources = learningResourceRepository.findByRoadmapItemId(item.getId());
                    if (resources == null || resources.size() < 5) {
                        seedResourcesForItem(item);
                        resources = learningResourceRepository.findByRoadmapItemId(item.getId());
                    }
                    List<LearningResourceDto> resourceDtos = resources.stream()
                            .map(r -> LearningResourceDto.builder()
                                    .id(r.getId())
                                    .title(r.getTitle())
                                    .url(r.getUrl())
                                    .resourceType(r.getResourceType())
                                    .durationMinutes(r.getDurationMinutes())
                                    .build())
                            .collect(Collectors.toList());

                    return RoadmapItemDto.builder()
                            .id(item.getId())
                            .skillName(item.getSkill() != null ? item.getSkill().getName() : "")
                            .title(item.getTitle())
                            .description(item.getDescription())
                            .priority(item.getPriority())
                            .difficulty(item.getDifficulty())
                            .estimatedDurationHours(item.getEstimatedDurationHours())
                            .status(item.getStatus())
                            .orderIndex(item.getOrderIndex())
                            .resources(resourceDtos)
                            .build();
                })
                .collect(Collectors.toList());

        return LearningRoadmapDto.builder()
                .id(roadmap.getId())
                .careerRoleTitle(roadmap.getCareerRole() != null ? roadmap.getCareerRole().getTitle() : "")
                .status(roadmap.getStatus())
                .progressPercent(roadmap.getProgressPercent())
                .items(itemsList)
                .build();
    }
}
