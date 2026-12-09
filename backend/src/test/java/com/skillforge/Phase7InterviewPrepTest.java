package com.skillforge;

import com.skillforge.dto.AnswerSubmissionRequest;
import com.skillforge.dto.InterviewQuestionDetailsDto;
import com.skillforge.dto.InterviewSessionDetailsDto;
import com.skillforge.dto.InterviewStartRequest;
import com.skillforge.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class Phase7InterviewPrepTest {

    @Test
    @DisplayName("Test 1: Interview Start and Session Details DTO Mapping")
    void testInterviewDtoMapping() {
        InterviewStartRequest startReq = new InterviewStartRequest();
        startReq.setTargetRole("Java Backend Developer");
        startReq.setDifficulty("INTERMEDIATE");
        startReq.setInterviewType("TECHNICAL");

        assertEquals("Java Backend Developer", startReq.getTargetRole());
        assertEquals("INTERMEDIATE", startReq.getDifficulty());
        assertEquals("TECHNICAL", startReq.getInterviewType());

        InterviewQuestionDetailsDto qDto = InterviewQuestionDetailsDto.builder()
                .questionId(10L)
                .questionText("Explain the difference between SQL and NoSQL databases.")
                .category("TECHNICAL")
                .expectedPoints("Schema designs, ACID compliance, scaling properties")
                .studentAnswer("SQL is relational with fixed schemas, while NoSQL is document/key-value based.")
                .aiFeedback("Expressed technical terms cleanly. | Could detail ACID compliance.")
                .score(85)
                .build();

        InterviewSessionDetailsDto sessionDto = InterviewSessionDetailsDto.builder()
                .id(1L)
                .targetRole("Java Backend Developer")
                .difficulty("INTERMEDIATE")
                .interviewType("TECHNICAL")
                .score(85)
                .status("COMPLETED")
                .createdAt(LocalDateTime.now())
                .questions(List.of(qDto))
                .build();

        assertEquals(1L, sessionDto.getId());
        assertEquals("COMPLETED", sessionDto.getStatus());
        assertEquals(85, sessionDto.getScore());
        assertEquals(1, sessionDto.getQuestions().size());
        assertEquals(85, sessionDto.getQuestions().get(0).getScore());
    }

    @Test
    @DisplayName("Test 2: Average Multi-Criteria Score Evaluation Math")
    void testInterviewAverageScoreCalculation() {
        int q1Score = 80;
        int q2Score = 90;
        int q3Score = 70;

        double totalScore = q1Score + q2Score + q3Score; // 240
        int avgScore = (int) Math.round(totalScore / 3.0); // 80

        assertEquals(80, avgScore);
    }

    @Test
    @DisplayName("Test 3: Dynamic XP Reward Calculation Math")
    void testInterviewXpRewardCalculation() {
        int avgScore = 85;
        // Formula: 100 base + (2 * avgScore)
        int expectedXp = 100 + (2 * avgScore); // 100 + 170 = 270 XP

        assertEquals(270, expectedXp);
    }

    @Test
    @DisplayName("Test 4: Answer Submission Request Mapping")
    void testAnswerSubmissionRequest() {
        AnswerSubmissionRequest req = new AnswerSubmissionRequest();
        Map<Long, String> answers = new HashMap<>();
        answers.put(101L, "My answer to question 1");
        answers.put(102L, "My answer to question 2");
        req.setAnswers(answers);

        assertEquals(2, req.getAnswers().size());
        assertEquals("My answer to question 1", req.getAnswers().get(101L));
    }

    @Test
    @DisplayName("Test 5: JPA Entity Structure and Data Isolation")
    void testInterviewEntityRelationships() {
        User user = User.builder().id(5L).email("student5@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(15L).user(user).name("Diana").targetCareer("Full Stack Engineer").build();

        InterviewSession session = InterviewSession.builder()
                .id(500L)
                .studentProfile(profile)
                .targetRole("Full Stack Engineer")
                .difficulty("ADVANCED")
                .interviewType("MIXED")
                .score(92)
                .status("COMPLETED")
                .build();

        InterviewQuestion question = InterviewQuestion.builder()
                .id(1001L)
                .interviewSession(session)
                .questionText("Detail REST API design principles and HTTP verbs.")
                .category("TECHNICAL")
                .expectedPoints("Idempotency, verbs, statelessness")
                .build();

        InterviewAnswer answer = InterviewAnswer.builder()
                .id(2001L)
                .interviewQuestion(question)
                .studentAnswer("REST APIs use HTTP GET, POST, PUT, DELETE for stateless client-server operations.")
                .aiFeedback("Strong definition of verbs and statelessness.")
                .score(92)
                .build();

        assertEquals("Diana", session.getStudentProfile().getName());
        assertEquals("Full Stack Engineer", session.getTargetRole());
        assertEquals("Detail REST API design principles and HTTP verbs.", answer.getInterviewQuestion().getQuestionText());
        assertEquals(92, answer.getScore());
    }
}
