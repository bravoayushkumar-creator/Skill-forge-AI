package com.skillforge.controller;

import com.skillforge.dto.AnswerSubmissionRequest;
import com.skillforge.dto.InterviewQuestionDetailsDto;
import com.skillforge.dto.InterviewSessionDetailsDto;
import com.skillforge.dto.InterviewStartRequest;
import com.skillforge.dto.MessageResponse;
import com.skillforge.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @PostMapping
    public ResponseEntity<?> startSession(@Valid @RequestBody InterviewStartRequest request) {
        try {
            InterviewSessionDetailsDto dto = interviewService.startSession(request);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/start")
    public ResponseEntity<?> startSessionById(@PathVariable("id") Long id) {
        try {
            InterviewSessionDetailsDto dto = interviewService.getSession(id);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSession(@PathVariable("id") Long id) {
        try {
            InterviewSessionDetailsDto dto = interviewService.getSession(id);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<?> getSessionQuestions(@PathVariable("id") Long id) {
        try {
            InterviewSessionDetailsDto dto = interviewService.getSession(id);
            return ResponseEntity.ok(dto.getQuestions());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/questions/{questionId}/answer")
    public ResponseEntity<?> answerQuestion(@PathVariable("id") Long id, @PathVariable("questionId") Long questionId, @RequestBody Map<String, String> body) {
        try {
            String answer = body.getOrDefault("answer", "");
            AnswerSubmissionRequest req = new AnswerSubmissionRequest();
            req.setAnswers(Map.of(questionId, answer));
            InterviewSessionDetailsDto dto = interviewService.submitAnswers(id, req);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/questions/{questionId}/evaluate")
    public ResponseEntity<?> evaluateSingleQuestion(
            @PathVariable("id") Long id,
            @PathVariable("questionId") Long questionId,
            @RequestBody Map<String, String> body) {
        try {
            String answer = body != null ? body.getOrDefault("answer", "") : "";
            return ResponseEntity.ok(interviewService.evaluateSingleQuestion(id, questionId, answer));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/next-question")
    public ResponseEntity<?> generateNextQuestion(
            @PathVariable("id") Long id,
            @RequestBody(required = false) Map<String, String> body) {
        try {
            return ResponseEntity.ok(interviewService.generateNextQuestion(id, body));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<?> submitAnswers(@PathVariable("id") Long id, @Valid @RequestBody AnswerSubmissionRequest request) {
        try {
            InterviewSessionDetailsDto dto = interviewService.submitAnswers(id, request);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Submission evaluation failed: " + e.getMessage()));
        }
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<?> completeSession(@PathVariable("id") Long id, @RequestBody(required = false) AnswerSubmissionRequest request) {
        try {
            if (request == null) {
                request = new AnswerSubmissionRequest();
            }
            InterviewSessionDetailsDto dto = interviewService.submitAnswers(id, request);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<InterviewSessionDetailsDto>> getHistory() {
        List<InterviewSessionDetailsDto> history = interviewService.getHistory();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/history")
    public ResponseEntity<List<InterviewSessionDetailsDto>> getHistoryAlias() {
        List<InterviewSessionDetailsDto> history = interviewService.getHistory();
        return ResponseEntity.ok(history);
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getInterviewStats() {
        return ResponseEntity.ok(interviewService.getInterviewStats());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSession(@PathVariable("id") Long id) {
        try {
            interviewService.deleteSession(id);
            return ResponseEntity.ok(new MessageResponse("Interview session deleted."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
