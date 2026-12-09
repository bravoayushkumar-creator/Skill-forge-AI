package com.skillforge.controller;

import com.skillforge.dto.MessageResponse;
import com.skillforge.dto.ResearchAnalysisResponseDto;
import com.skillforge.dto.ResearchPaperResponseDto;
import com.skillforge.entity.*;
import com.skillforge.repository.ResearchPaperAnalysisRepository;
import com.skillforge.service.ResearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/research")
public class ResearchController {

    @Autowired
    private ResearchService researchService;

    @Autowired
    private ResearchPaperAnalysisRepository researchPaperAnalysisRepository;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadPaper(@RequestParam("file") MultipartFile file) {
        try {
            ResearchPaper paper = researchService.uploadPaper(file);
            return ResponseEntity.ok(mapToDto(paper));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(new MessageResponse("File storage failed: " + e.getMessage()));
        }
    }

    @PostMapping("/import-text")
    public ResponseEntity<?> importPaperText(@RequestBody Map<String, String> payload) {
        try {
            ResearchPaper paper = researchService.importPaperText(payload.get("title"), payload.get("text"));
            return ResponseEntity.ok(mapToDto(paper));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(new MessageResponse("Text import failed: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ResearchPaperResponseDto>> getPapers() {
        List<ResearchPaperResponseDto> list = researchService.getPapers().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPaperDetails(@PathVariable("id") Long id) {
        try {
            ResearchPaper paper = researchService.getPaper(id);
            ResearchPaperAnalysis analysis = researchPaperAnalysisRepository.findByResearchPaperId(paper.getId()).orElse(null);

            Map<String, Object> response = new HashMap<>();
            response.put("paper", mapToDto(paper));
            response.put("analysis", mapAnalysisToDto(analysis));
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<?> analyzePaper(@PathVariable("id") Long id) {
        try {
            ResearchPaperAnalysis analysis = researchService.analyzePaper(id);
            return ResponseEntity.ok(mapAnalysisToDto(analysis));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Analysis failed: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePaper(@PathVariable("id") Long id) {
        try {
            researchService.deletePaper(id);
            return ResponseEntity.ok(new MessageResponse("Research paper deleted."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Notes APIs
    @PostMapping("/{id}/notes")
    public ResponseEntity<?> addNote(@PathVariable("id") Long id, @RequestBody Map<String, String> payload) {
        String content = payload.get("content");
        if (content == null || content.isBlank()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Note content cannot be empty."));
        }
        return ResponseEntity.ok(researchService.addNote(id, content));
    }

    @GetMapping("/{id}/notes")
    public ResponseEntity<List<ResearchPaperNote>> getNotes(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getNotes(id));
    }

    @DeleteMapping("/notes/{noteId}")
    public ResponseEntity<?> deleteNote(@PathVariable("noteId") Long noteId) {
        try {
            researchService.deleteNote(noteId);
            return ResponseEntity.ok(new MessageResponse("Note deleted."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Insights APIs
    @PostMapping("/{id}/insights")
    public ResponseEntity<?> saveInsight(@PathVariable("id") Long id, @RequestBody Map<String, String> payload) {
        String type = payload.get("insightType");
        String content = payload.get("content");
        return ResponseEntity.ok(researchService.saveInsight(id, type, content));
    }

    @GetMapping("/{id}/insights")
    public ResponseEntity<List<ResearchPaperInsight>> getInsights(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getInsights(id));
    }

    // Q&A APIs
    @PostMapping("/{id}/questions")
    public ResponseEntity<?> askQuestion(@PathVariable("id") Long id, @RequestBody Map<String, String> payload) {
        String question = payload.get("question");
        if (question == null || question.isBlank()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Question cannot be empty."));
        }
        return ResponseEntity.ok(researchService.askQuestion(id, question));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<List<ResearchPaperQuestion>> getQuestions(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getQuestions(id));
    }

    // Flashcards APIs
    @PostMapping("/{id}/flashcards")
    public ResponseEntity<List<ResearchFlashcard>> generateFlashcards(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.generateFlashcards(id));
    }

    @GetMapping("/{id}/flashcards")
    public ResponseEntity<List<ResearchFlashcard>> getFlashcards(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getFlashcards(id));
    }

    @PutMapping("/flashcards/{flashcardId}/review")
    public ResponseEntity<ResearchFlashcard> reviewFlashcard(@PathVariable("flashcardId") Long flashcardId, @RequestBody Map<String, Boolean> payload) {
        Boolean understood = payload.get("understood");
        return ResponseEntity.ok(researchService.reviewFlashcard(flashcardId, understood));
    }

    // Knowledge Check API
    @GetMapping("/{id}/knowledge-check")
    public ResponseEntity<List<Map<String, Object>>> generateKnowledgeCheck(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.generateKnowledgeCheck(id));
    }

    // Compare Papers API
    @PostMapping("/compare")
    public ResponseEntity<?> comparePapers(@RequestBody Map<String, Long> payload) {
        Long paperId1 = payload.get("paperId1");
        Long paperId2 = payload.get("paperId2");
        if (paperId1 == null || paperId2 == null) {
            return ResponseEntity.badRequest().body(new MessageResponse("Both paperId1 and paperId2 must be provided."));
        }
        return ResponseEntity.ok(researchService.comparePapers(paperId1, paperId2));
    }

    // Explain Selected Text API
    @PostMapping("/{id}/explain-text")
    public ResponseEntity<?> explainSelectedText(@PathVariable("id") Long id, @RequestBody Map<String, String> payload) {
        String selectedText = payload.get("selectedText");
        String mode = payload.get("mode");
        return ResponseEntity.ok(researchService.explainSelectedText(id, selectedText, mode));
    }

    // Smart Search API
    @GetMapping("/search")
    public ResponseEntity<List<Map<String, Object>>> searchPapers(@RequestParam("query") String query) {
        return ResponseEntity.ok(researchService.searchPapers(query));
    }

    // Bookmarks APIs
    @PostMapping("/{id}/bookmarks")
    public ResponseEntity<ResearchBookmark> addBookmark(@PathVariable("id") Long id, @RequestBody Map<String, String> payload) {
        String sectionName = payload.get("sectionName");
        String snippet = payload.get("paragraphSnippet");
        String noteText = payload.get("noteText");
        return ResponseEntity.ok(researchService.addBookmark(id, sectionName, snippet, noteText));
    }

    @GetMapping("/{id}/bookmarks")
    public ResponseEntity<List<ResearchBookmark>> getBookmarks(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getBookmarks(id));
    }

    @DeleteMapping("/bookmarks/{bookmarkId}")
    public ResponseEntity<?> deleteBookmark(@PathVariable("bookmarkId") Long bookmarkId) {
        try {
            researchService.deleteBookmark(bookmarkId);
            return ResponseEntity.ok(new MessageResponse("Bookmark deleted."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/insights/{insightId}")
    public ResponseEntity<?> deleteInsight(@PathVariable("insightId") Long insightId) {
        try {
            researchService.deleteInsight(insightId);
            return ResponseEntity.ok(new MessageResponse("Insight deleted."));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/{id}/citations")
    public ResponseEntity<Map<String, String>> getCitations(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getCitations(id));
    }

    // Reading Progress APIs
    @PutMapping("/{id}/reading-progress")
    public ResponseEntity<ResearchReadingProgress> updateReadingProgress(@PathVariable("id") Long id, @RequestBody Map<String, Object> payload) {
        Integer progressPercent = payload.get("progressPercent") != null ? ((Number) payload.get("progressPercent")).intValue() : 0;
        String lastReadSection = (String) payload.get("lastReadSection");
        return ResponseEntity.ok(researchService.updateReadingProgress(id, progressPercent, lastReadSection));
    }

    @GetMapping("/{id}/reading-progress")
    public ResponseEntity<ResearchReadingProgress> getReadingProgress(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getReadingProgress(id));
    }

    // Career Relevance & Study Plan APIs
    @GetMapping("/{id}/career-relevance")
    public ResponseEntity<Map<String, Object>> getCareerRelevance(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getCareerRelevance(id));
    }

    @GetMapping("/{id}/study-plan")
    public ResponseEntity<Map<String, Object>> getStudyPlan(@PathVariable("id") Long id) {
        return ResponseEntity.ok(researchService.getStudyPlan(id));
    }

    // Research Profile & Timeline APIs
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getResearchProfile() {
        return ResponseEntity.ok(researchService.getResearchProfile());
    }

    @GetMapping("/timeline")
    public ResponseEntity<List<Map<String, Object>>> getActivityTimeline() {
        return ResponseEntity.ok(researchService.getActivityTimeline());
    }

    private ResearchPaperResponseDto mapToDto(ResearchPaper paper) {
        return ResearchPaperResponseDto.builder()
                .id(paper.getId())
                .fileName(paper.getFileName())
                .mimeType(paper.getMimeType())
                .fileSize(paper.getFileSize())
                .status(paper.getStatus())
                .createdAt(paper.getCreatedAt())
                .build();
    }

    private ResearchAnalysisResponseDto mapAnalysisToDto(ResearchPaperAnalysis analysis) {
        if (analysis == null) return null;
        return ResearchAnalysisResponseDto.builder()
                .id(analysis.getId())
                .summary(analysis.getSummary())
                .objectives(analysis.getObjectives())
                .methodology(analysis.getMethodology())
                .findings(analysis.getFindings())
                .limitations(analysis.getLimitations())
                .paperComparison(analysis.getPaperComparison())
                .researchGapSuggestions(analysis.getResearchGapSuggestions())
                .build();
    }
}
