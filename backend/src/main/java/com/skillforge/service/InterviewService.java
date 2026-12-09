package com.skillforge.service;

import com.skillforge.ai.AIService;
import com.skillforge.ai.AIServiceDispatcher;
import com.skillforge.dto.AnswerSubmissionRequest;
import com.skillforge.dto.InterviewQuestionDetailsDto;
import com.skillforge.dto.InterviewSessionDetailsDto;
import com.skillforge.dto.InterviewStartRequest;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private GitHubProfileRepository gitHubProfileRepository;

    @Autowired
    private GitHubRepositoryRepository gitHubRepositoryRepository;

    @Autowired
    private SkillGapRepository skillGapRepository;

    @Autowired
    private ProjectRecommendationRepository projectRecommendationRepository;

    @Autowired
    private InterviewSessionRepository interviewSessionRepository;

    @Autowired
    private InterviewQuestionRepository interviewQuestionRepository;

    @Autowired
    private InterviewAnswerRepository interviewAnswerRepository;

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    @Autowired
    private CareerReadinessService careerReadinessService;

    @Autowired
    private AIService aiService;

    @Autowired
    private AIServiceDispatcher aiServiceDispatcher;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private AchievementService achievementService;

    @Autowired
    private GamificationService gamificationService;

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public InterviewSessionDetailsDto startSession(InterviewStartRequest request) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        Long studentId = profile.getId();
        int requestedCount = request.getQuestionCount() != null ? Math.max(1, Math.min(request.getQuestionCount(), 15)) : 3;

        Map<String, Object> context = buildStudentContext(profile, studentId, requestedCount);
        if (request.getFocusTopic() != null && !request.getFocusTopic().isBlank()) {
            context.put("focusTopic", request.getFocusTopic().trim());
        }

        // Create Session
        InterviewSession session = InterviewSession.builder()
                .studentProfile(profile)
                .targetRole(request.getTargetRole())
                .difficulty(request.getDifficulty())
                .interviewType(request.getInterviewType())
                .score(0)
                .status("IN_PROGRESS")
                .build();

        InterviewSession savedSession = interviewSessionRepository.save(session);

        // Generate AI Questions with full database context
        List<Map<String, String>> questionsData = aiService.generateInterviewQuestions(
                request.getTargetRole(), request.getDifficulty(), request.getInterviewType(), context);

        String provider = aiServiceDispatcher.getActiveProviderName();

        List<InterviewQuestion> savedQuestions = new ArrayList<>();
        @SuppressWarnings("unchecked")
        List<String> pastTexts = (List<String>) context.getOrDefault("previouslyAskedQuestions", Collections.emptyList());
        Set<String> seenTexts = pastTexts.stream()
                .map(s -> s.toLowerCase().replaceAll("\\s+", " ").trim())
                .collect(Collectors.toSet());

        for (Map<String, String> qMap : questionsData) {
            String text = qMap.get("questionText");
            if (text == null || text.trim().isEmpty() || text.length() < 5) continue;

            String normalized = text.toLowerCase().replaceAll("\\s+", " ").trim();
            if (seenTexts.contains(normalized)) {
                continue;
            }
            seenTexts.add(normalized);

            String category = qMap.getOrDefault("category", "TECHNICAL");
            String points = qMap.getOrDefault("expectedPoints", "Demonstrate conceptual understanding and practical implementation.");

            InterviewQuestion q = InterviewQuestion.builder()
                    .interviewSession(savedSession)
                    .questionText(truncate(text.trim(), 1000))
                    .category(truncate(category, 50))
                    .expectedPoints(truncate(points, 1000))
                    .build();
            savedQuestions.add(interviewQuestionRepository.save(q));
        }

        // If validation filtered out all questions or AI returned empty list, insert context-derived safe question
        if (savedQuestions.isEmpty()) {
            InterviewQuestion fallbackQ = InterviewQuestion.builder()
                    .interviewSession(savedSession)
                    .questionText("Explain your approach to designing scalable, fault-tolerant applications as a " + request.getTargetRole() + ".")
                    .category("TECHNICAL")
                    .expectedPoints("System architecture, REST APIs, database indexing")
                    .build();
            savedQuestions.add(interviewQuestionRepository.save(fallbackQ));
        }

        List<InterviewQuestionDetailsDto> qDtos = savedQuestions.stream()
                .map(q -> InterviewQuestionDetailsDto.builder()
                        .questionId(q.getId())
                        .questionText(q.getQuestionText())
                        .category(q.getCategory())
                        .difficulty(savedSession.getDifficulty())
                        .expectedPoints(q.getExpectedPoints())
                        .build())
                .collect(Collectors.toList());

        return InterviewSessionDetailsDto.builder()
                .id(savedSession.getId())
                .targetRole(savedSession.getTargetRole())
                .difficulty(savedSession.getDifficulty())
                .interviewType(savedSession.getInterviewType())
                .score(0)
                .status(savedSession.getStatus())
                .aiProvider(provider)
                .questionCount(savedQuestions.size())
                .createdAt(savedSession.getCreatedAt())
                .questions(qDtos)
                .build();
    }

    @Transactional
    public InterviewSessionDetailsDto submitAnswers(Long id, AnswerSubmissionRequest request) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        InterviewSession session = interviewSessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Interview session not found."));

        if (!session.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized interview submission request.");
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(session.getStatus())) {
            throw new RuntimeException("Error: Session has already been submitted and evaluated.");
        }

        List<InterviewQuestion> questions = interviewQuestionRepository.findByInterviewSessionId(session.getId());
        Map<Long, String> submissions = request.getAnswers() != null ? request.getAnswers() : Collections.emptyMap();

        double totalScore = 0.0;
        double totalAccuracy = 0.0;
        double totalCompleteness = 0.0;
        double totalRelevance = 0.0;
        double totalComm = 0.0;
        double totalClarity = 0.0;
        int scoredCount = 0;

        List<InterviewQuestionDetailsDto> questionsFeedback = new ArrayList<>();

        for (InterviewQuestion q : questions) {
            String studentAns = submissions.getOrDefault(q.getId(), "");
            String trimmed = studentAns != null ? studentAns.trim() : "";

            InterviewAnswer existing = interviewAnswerRepository.findByInterviewQuestionId(q.getId()).orElse(null);
            InterviewQuestionDetailsDto qDto;

            if (existing != null && !trimmed.isEmpty()
                    && trimmed.equals(existing.getStudentAnswer() != null ? existing.getStudentAnswer().trim() : "")
                    && existing.getTechnicalAccuracy() != null) {
                qDto = mapQuestionToDto(q, session.getDifficulty(), existing);
            } else if (!trimmed.isEmpty()) {
                EvalResult eval = evaluateAndPersistAnswer(q, trimmed, session.getTargetRole(), session.getDifficulty());
                qDto = eval.questionDto;
            } else if (existing != null && existing.getStudentAnswer() != null && !existing.getStudentAnswer().isBlank()) {
                qDto = mapQuestionToDto(q, session.getDifficulty(), existing);
            } else {
                qDto = InterviewQuestionDetailsDto.builder()
                        .questionId(q.getId())
                        .questionText(q.getQuestionText())
                        .category(q.getCategory())
                        .difficulty(session.getDifficulty())
                        .expectedPoints(q.getExpectedPoints())
                        .studentAnswer("")
                        .aiFeedback("Not answered in this session.")
                        .score(0)
                        .technicalAccuracy(0)
                        .completeness(0)
                        .relevance(0)
                        .communication(0)
                        .clarity(0)
                        .coveredPoints(Collections.emptyList())
                        .missingPoints(parsePointsString(q.getExpectedPoints()))
                        .build();
            }

            if (qDto.getStudentAnswer() != null && !qDto.getStudentAnswer().isBlank()) {
                scoredCount++;
                totalScore += qDto.getScore() != null ? qDto.getScore() : 0;
                totalAccuracy += qDto.getTechnicalAccuracy() != null ? qDto.getTechnicalAccuracy() : 0;
                totalCompleteness += qDto.getCompleteness() != null ? qDto.getCompleteness() : 0;
                totalRelevance += qDto.getRelevance() != null ? qDto.getRelevance() : 0;
                totalComm += qDto.getCommunication() != null ? qDto.getCommunication() : 0;
                totalClarity += qDto.getClarity() != null ? qDto.getClarity() : 0;
            }

            questionsFeedback.add(qDto);
        }

        int count = Math.max(1, scoredCount);
        int avgScore = (int) Math.round(totalScore / count);
        int avgAccuracy = (int) Math.round(totalAccuracy / count);
        int avgCompleteness = (int) Math.round(totalCompleteness / count);
        int avgRelevance = (int) Math.round(totalRelevance / count);
        int avgComm = (int) Math.round(totalComm / count);
        int avgClarity = (int) Math.round(totalClarity / count);

        // Update Session
        session.setScore(avgScore);
        session.setStatus("COMPLETED");
        interviewSessionRepository.save(session);

        // Cross-Module Intelligence: 
        // 1. Save Interview Score in Career Analytics
        CareerAnalytics analytics = careerAnalyticsRepository.findByStudentProfileId(profile.getId())
                .orElseGet(() -> careerAnalyticsRepository.save(CareerAnalytics.builder()
                        .studentProfile(profile)
                        .skillsScore(50)
                        .projectsScore(50)
                        .interviewScore(0)
                        .consistencyScore(50)
                        .careerReadinessScore(50)
                        .build()));

        analytics.setInterviewScore(avgScore);
        careerAnalyticsRepository.save(analytics);
        
        // 2. Update overall readiness
        try {
            careerReadinessService.updateReadinessScore(profile.getId(), analytics);
        } catch (Exception ignored) {}

        // 3. Reward XP: 100 base + 2 * avgScore
        int xpReward = 100 + (2 * avgScore);
        try {
            gamificationService.awardXP(profile.getId(), "INTERVIEW_COMPLETED", "INTERVIEW", session.getId(), xpReward,
                    "Completed " + session.getTargetRole() + " mock interview (" + avgScore + "%)");
        } catch (Exception ignored) {
            rewardXp(profile, xpReward);
        }

        try {
            achievementService.checkForAchievement(profile.getId(), "FIRST_INTERVIEW");
        } catch (Exception ignored) {}

        // 4. Record Activity
        DailyActivity act = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("INTERVIEW_COMPLETED")
                .description("Completed mock interview for " + session.getTargetRole() + " with score: " + avgScore + "%")
                .xpEarned(xpReward)
                .build();
        dailyActivityRepository.save(act);

        // 5. Notification
        Notification notification = Notification.builder()
                .user(user)
                .type("INTERVIEW")
                .title("Interview Evaluation Ready")
                .message("Mock interview completed. Score: " + avgScore + "%. We awarded you " + xpReward + " XP based on your response quality.")
                .build();
        notificationRepository.save(notification);

        String provider = aiServiceDispatcher.getActiveProviderName();

        return InterviewSessionDetailsDto.builder()
                .id(session.getId())
                .targetRole(session.getTargetRole())
                .difficulty(session.getDifficulty())
                .interviewType(session.getInterviewType())
                .score(avgScore)
                .status(session.getStatus())
                .aiProvider(provider)
                .questionCount(questions.size())
                .technicalAccuracy(avgAccuracy)
                .completeness(avgCompleteness)
                .relevance(avgRelevance)
                .communication(avgComm)
                .clarity(avgClarity)
                .createdAt(session.getCreatedAt())
                .questions(questionsFeedback)
                .build();
    }

    public List<InterviewSessionDetailsDto> getHistory() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        return interviewSessionRepository.findByStudentProfileId(profile.getId()).stream()
                .map(this::mapSessionToDto)
                .collect(Collectors.toList());
    }

    public InterviewSessionDetailsDto getSession(Long id) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        InterviewSession session = interviewSessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Session not found."));

        if (!session.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized interview access.");
        }

        return mapSessionToDto(session);
    }

    private int parseInteger(Object val, int defaultVal) {
        if (val == null) return defaultVal;
        try {
            return Integer.parseInt(val.toString());
        } catch (Exception e) {
            return defaultVal;
        }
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

    private InterviewSessionDetailsDto mapSessionToDto(InterviewSession session) {
        List<InterviewQuestion> questions = interviewQuestionRepository.findByInterviewSessionId(session.getId());

        List<InterviewQuestionDetailsDto> qDtos = new ArrayList<>();
        double sumAcc = 0, sumComp = 0, sumRel = 0, sumComm = 0, sumClar = 0;
        int evaluatedCount = 0;

        for (InterviewQuestion q : questions) {
            InterviewAnswer ans = interviewAnswerRepository.findByInterviewQuestionId(q.getId()).orElse(null);
            InterviewQuestionDetailsDto qDto = mapQuestionToDto(q, session.getDifficulty(), ans);
            qDtos.add(qDto);

            if (ans != null && ans.getStudentAnswer() != null && !ans.getStudentAnswer().isBlank()) {
                evaluatedCount++;
                sumAcc += qDto.getTechnicalAccuracy() != null ? qDto.getTechnicalAccuracy() : session.getScore();
                sumComp += qDto.getCompleteness() != null ? qDto.getCompleteness() : session.getScore();
                sumRel += qDto.getRelevance() != null ? qDto.getRelevance() : session.getScore();
                sumComm += qDto.getCommunication() != null ? qDto.getCommunication() : session.getScore();
                sumClar += qDto.getClarity() != null ? qDto.getClarity() : session.getScore();
            }
        }

        int div = Math.max(1, evaluatedCount);
        int avgAcc = evaluatedCount > 0 ? (int) Math.round(sumAcc / div) : session.getScore();
        int avgComp = evaluatedCount > 0 ? (int) Math.round(sumComp / div) : session.getScore();
        int avgRel = evaluatedCount > 0 ? (int) Math.round(sumRel / div) : session.getScore();
        int avgComm = evaluatedCount > 0 ? (int) Math.round(sumComm / div) : session.getScore();
        int avgClar = evaluatedCount > 0 ? (int) Math.round(sumClar / div) : session.getScore();

        String provider = aiServiceDispatcher.getActiveProviderName();

        return InterviewSessionDetailsDto.builder()
                .id(session.getId())
                .targetRole(session.getTargetRole())
                .difficulty(session.getDifficulty())
                .interviewType(session.getInterviewType())
                .score(session.getScore())
                .status(session.getStatus())
                .aiProvider(provider)
                .questionCount(questions.size())
                .technicalAccuracy(avgAcc)
                .completeness(avgComp)
                .relevance(avgRel)
                .communication(avgComm)
                .clarity(avgClar)
                .createdAt(session.getCreatedAt())
                .questions(qDtos)
                .build();
    }

    private InterviewQuestionDetailsDto mapQuestionToDto(InterviewQuestion q, String difficulty, InterviewAnswer ans) {
        String feedback = ans != null ? ans.getAiFeedback() : null;
        int qScore = ans != null ? ans.getScore() : 0;

        String strengths = "";
        String weaknesses = "";
        String suggestions = "";
        if (feedback != null && feedback.contains("|")) {
            String[] parts = feedback.split("\\|");
            if (parts.length > 0) strengths = parts[0].trim();
            if (parts.length > 1) weaknesses = parts[1].trim();
            if (parts.length > 2) suggestions = parts[2].trim();
        }

        return InterviewQuestionDetailsDto.builder()
                .questionId(q.getId())
                .questionText(q.getQuestionText())
                .category(q.getCategory())
                .difficulty(difficulty)
                .expectedPoints(q.getExpectedPoints())
                .studentAnswer(ans != null ? ans.getStudentAnswer() : null)
                .aiFeedback(feedback)
                .score(qScore)
                .technicalAccuracy(ans != null && ans.getTechnicalAccuracy() != null ? ans.getTechnicalAccuracy() : qScore)
                .completeness(ans != null && ans.getCompleteness() != null ? ans.getCompleteness() : qScore)
                .relevance(ans != null && ans.getRelevance() != null ? ans.getRelevance() : qScore)
                .communication(ans != null && ans.getCommunication() != null ? ans.getCommunication() : qScore)
                .clarity(ans != null && ans.getClarity() != null ? ans.getClarity() : qScore)
                .strengths(strengths)
                .weaknesses(weaknesses)
                .improvementSuggestions(suggestions)
                .coveredPoints(ans != null ? parsePointsString(ans.getCoveredPoints()) : Collections.emptyList())
                .missingPoints(ans != null ? parsePointsString(ans.getMissingPoints()) : Collections.emptyList())
                .idealAnswer(ans != null ? ans.getIdealAnswer() : null)
                .build();
    }

    private static class EvalResult {
        final InterviewQuestionDetailsDto questionDto;
        final String spokenResponse;
        EvalResult(InterviewQuestionDetailsDto questionDto, String spokenResponse) {
            this.questionDto = questionDto;
            this.spokenResponse = spokenResponse;
        }
    }

    private EvalResult evaluateAndPersistAnswer(InterviewQuestion q, String trimmedAnswer, String targetRole, String difficulty) {
        Map<String, Object> evaluation = aiService.evaluateInterviewAnswer(
                q.getQuestionText(), trimmedAnswer, q.getExpectedPoints(), targetRole, difficulty);

        int score = parseInteger(evaluation.get("score"), 50);
        int accuracy = parseInteger(evaluation.get("technicalAccuracy"), score);
        int completeness = parseInteger(evaluation.get("completeness"), score);
        int relevance = parseInteger(evaluation.get("relevance"), score);
        int comm = parseInteger(evaluation.get("communication"), score);
        int clarity = parseInteger(evaluation.get("clarity"), score);

        String strengths = evaluation.containsKey("strengths") && evaluation.get("strengths") != null
                ? evaluation.get("strengths").toString() : "Clear technical terminology.";
        String weaknesses = evaluation.containsKey("weaknesses") && evaluation.get("weaknesses") != null
                ? evaluation.get("weaknesses").toString() : "Could expand with a concrete production example.";
        String suggestions = evaluation.containsKey("suggestions") && evaluation.get("suggestions") != null
                ? evaluation.get("suggestions").toString() : "Explain trade-offs and edge cases.";
        String feedbackCombined = strengths + " | " + weaknesses + " | " + suggestions;

        List<String> covered = toStringList(evaluation.get("coveredPoints"));
        List<String> missing = toStringList(evaluation.get("missingPoints"));
        String idealAnswer = evaluation.get("idealAnswer") != null ? evaluation.get("idealAnswer").toString() : "";

        String spokenResponse = evaluation.containsKey("spokenSummary") && evaluation.get("spokenSummary") != null
                ? evaluation.get("spokenSummary").toString()
                : String.format("You scored %d out of 100. %s %s", score, strengths, suggestions);

        InterviewAnswer answer = interviewAnswerRepository.findByInterviewQuestionId(q.getId())
                .orElseGet(() -> InterviewAnswer.builder().interviewQuestion(q).build());
        answer.setStudentAnswer(trimmedAnswer);
        answer.setAiFeedback(feedbackCombined);
        answer.setScore(score);
        answer.setTechnicalAccuracy(accuracy);
        answer.setCompleteness(completeness);
        answer.setRelevance(relevance);
        answer.setCommunication(comm);
        answer.setClarity(clarity);
        answer.setCoveredPoints(String.join(";;", covered));
        answer.setMissingPoints(String.join(";;", missing));
        answer.setIdealAnswer(idealAnswer);
        interviewAnswerRepository.save(answer);

        InterviewQuestionDetailsDto qDto = InterviewQuestionDetailsDto.builder()
                .questionId(q.getId())
                .questionText(q.getQuestionText())
                .category(q.getCategory())
                .difficulty(difficulty)
                .expectedPoints(q.getExpectedPoints())
                .studentAnswer(trimmedAnswer)
                .aiFeedback(feedbackCombined)
                .score(score)
                .technicalAccuracy(accuracy)
                .completeness(completeness)
                .relevance(relevance)
                .communication(comm)
                .clarity(clarity)
                .strengths(strengths)
                .weaknesses(weaknesses)
                .improvementSuggestions(suggestions)
                .coveredPoints(covered)
                .missingPoints(missing)
                .idealAnswer(idealAnswer)
                .build();

        return new EvalResult(qDto, spokenResponse);
    }

    private List<String> toStringList(Object raw) {
        if (raw instanceof Collection<?> col) {
            return col.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<String> parsePointsString(String raw) {
        if (raw == null || raw.isBlank()) return Collections.emptyList();
        String sep = raw.contains(";;") ? ";;" : ",";
        return Arrays.stream(raw.split(sep))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> evaluateSingleQuestion(Long sessionId, Long questionId, String studentAnswer) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        InterviewSession session = interviewSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Error: Interview session not found."));

        if (!session.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized interview evaluation request.");
        }

        String trimmed = studentAnswer != null ? studentAnswer.trim() : "";
        if (trimmed.isEmpty()) {
            throw new RuntimeException("Answer cannot be empty.");
        }

        InterviewQuestion q = interviewQuestionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Error: Question not found."));

        if (!q.getInterviewSession().getId().equals(session.getId())) {
            throw new RuntimeException("Error: Question does not belong to this session.");
        }

        EvalResult eval = evaluateAndPersistAnswer(q, trimmed, session.getTargetRole(), session.getDifficulty());

        Map<String, Object> res = new HashMap<>();
        res.put("question", eval.questionDto);
        res.put("spokenResponse", eval.spokenResponse);
        res.put("aiProvider", aiServiceDispatcher.getActiveProviderName());
        return res;
    }

    @Transactional
    public void deleteSession(Long id) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        InterviewSession session = interviewSessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Interview session not found."));

        if (!session.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized delete request.");
        }

        List<InterviewQuestion> questions = interviewQuestionRepository.findByInterviewSessionId(session.getId());
        for (InterviewQuestion q : questions) {
            interviewAnswerRepository.findByInterviewQuestionId(q.getId())
                    .ifPresent(interviewAnswerRepository::delete);
        }
        interviewQuestionRepository.deleteAll(questions);
        interviewSessionRepository.delete(session);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getInterviewStats() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<InterviewSession> all = interviewSessionRepository.findByStudentProfileId(profile.getId());
        List<InterviewSession> completed = all.stream()
                .filter(s -> "COMPLETED".equalsIgnoreCase(s.getStatus()))
                .collect(Collectors.toList());

        int avgScore = completed.isEmpty() ? 0 : (int) Math.round(
                completed.stream().mapToInt(s -> s.getScore() != null ? s.getScore() : 0).average().orElse(0));
        int bestScore = completed.stream()
                .mapToInt(s -> s.getScore() != null ? s.getScore() : 0)
                .max().orElse(0);

        List<Map<String, Object>> trend = completed.stream()
                .sorted(Comparator.comparing(InterviewSession::getCreatedAt))
                .map(s -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", s.getId());
                    m.put("role", s.getTargetRole());
                    m.put("score", s.getScore());
                    m.put("difficulty", s.getDifficulty());
                    return m;
                })
                .collect(Collectors.toList());

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSessions", all.size());
        stats.put("completedSessions", completed.size());
        stats.put("averageScore", avgScore);
        stats.put("bestScore", bestScore);
        stats.put("trend", trend);
        return stats;
    }

    @Transactional
    public Map<String, Object> generateNextQuestion(Long sessionId, Map<String, String> options) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        InterviewSession session = interviewSessionRepository.findById(sessionId)
                .orElseThrow(() -> new RuntimeException("Error: Interview session not found."));

        if (!session.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized interview access.");
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(session.getStatus())) {
            throw new RuntimeException("Error: Cannot add questions to a completed session.");
        }

        Map<String, Object> context = buildStudentContext(profile, profile.getId(), 1);
        if (options != null) {
            if (options.get("focusTopic") != null && !options.get("focusTopic").isBlank()) {
                context.put("focusTopic", options.get("focusTopic").trim());
            }
            if (options.get("mode") != null && !options.get("mode").isBlank()) {
                context.put("mode", options.get("mode").trim());
            }
            if (options.get("previousQuestion") != null) {
                context.put("previousQuestion", options.get("previousQuestion"));
            }
            if (options.get("previousAnswer") != null) {
                context.put("previousAnswer", options.get("previousAnswer"));
            }
        }

        List<Map<String, String>> generated = aiService.generateInterviewQuestions(
                session.getTargetRole(), session.getDifficulty(), session.getInterviewType(), context);

        @SuppressWarnings("unchecked")
        List<String> pastTexts = (List<String>) context.getOrDefault("previouslyAskedQuestions", Collections.emptyList());
        Set<String> seenTexts = pastTexts.stream()
                .map(s -> s.toLowerCase().replaceAll("\\s+", " ").trim())
                .collect(Collectors.toSet());

        Map<String, String> chosen = null;
        for (Map<String, String> cand : generated) {
            String text = cand.get("questionText");
            if (text != null && !text.isBlank()) {
                String norm = text.toLowerCase().replaceAll("\\s+", " ").trim();
                if (!seenTexts.contains(norm)) {
                    chosen = cand;
                    break;
                }
            }
        }

        if (chosen == null) {
            chosen = Map.of(
                    "questionText", String.format("Dynamic Scenario (%d): How would you design observability, retries, and graceful degradation for a critical %s service?", System.currentTimeMillis() % 10000, session.getTargetRole()),
                    "category", "ROLE_SPECIFIC",
                    "expectedPoints", "Retries with backoff, circuit breakers, structured logging, metrics"
            );
        }

        InterviewQuestion saved = interviewQuestionRepository.save(InterviewQuestion.builder()
                .interviewSession(session)
                .questionText(truncate(chosen.get("questionText").trim(), 1000))
                .category(truncate(chosen.getOrDefault("category", "TECHNICAL"), 50))
                .expectedPoints(truncate(chosen.getOrDefault("expectedPoints", "Core concepts, trade-offs, and production examples"), 1000))
                .build());

        InterviewQuestionDetailsDto dto = InterviewQuestionDetailsDto.builder()
                .questionId(saved.getId())
                .questionText(saved.getQuestionText())
                .category(saved.getCategory())
                .difficulty(session.getDifficulty())
                .expectedPoints(saved.getExpectedPoints())
                .build();

        int totalCount = interviewQuestionRepository.findByInterviewSessionId(session.getId()).size();
        Map<String, Object> res = new HashMap<>();
        res.put("question", dto);
        res.put("questionCount", totalCount);
        res.put("aiProvider", aiServiceDispatcher.getActiveProviderName());
        return res;
    }

    private Map<String, Object> buildStudentContext(StudentProfile profile, Long studentId, int requestedCount) {
        List<String> studentSkills = studentSkillRepository.findByStudentProfileId(studentId).stream()
                .map(ss -> ss.getSkill().getName())
                .collect(Collectors.toList());

        List<String> githubTechs = new ArrayList<>();
        gitHubProfileRepository.findByStudentProfileId(studentId).ifPresent(ghProfile -> {
            List<GitHubRepository> repos = gitHubRepositoryRepository.findByGitHubProfileId(ghProfile.getId());
            for (GitHubRepository r : repos) {
                if (r.getLanguagesList() != null && !r.getLanguagesList().isBlank()) {
                    githubTechs.add(r.getLanguagesList());
                }
            }
        });

        List<String> skillGaps = skillGapRepository.findByStudentProfileId(studentId).stream()
                .map(sg -> sg.getSkill().getName())
                .collect(Collectors.toList());

        List<String> projects = projectRecommendationRepository.findByStudentProfileId(studentId).stream()
                .map(ProjectRecommendation::getTitle)
                .collect(Collectors.toList());

        List<String> pastQuestionTexts = interviewQuestionRepository.findByInterviewSessionStudentProfileId(studentId).stream()
                .map(InterviewQuestion::getQuestionText)
                .collect(Collectors.toList());

        Map<String, Object> context = new HashMap<>();
        context.put("targetCareer", profile.getTargetCareer());
        context.put("studentSkills", studentSkills);
        context.put("skillGaps", skillGaps);
        context.put("githubTechs", githubTechs);
        context.put("projects", projects);
        context.put("previouslyAskedQuestions", pastQuestionTexts);
        context.put("questionCount", requestedCount);
        return context;
    }

    private String truncate(String val, int maxLen) {
        if (val == null) return "";
        return val.length() <= maxLen ? val : val.substring(0, maxLen - 3) + "...";
    }
}
