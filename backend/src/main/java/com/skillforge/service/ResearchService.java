package com.skillforge.service;

import com.skillforge.ai.AIService;
import com.skillforge.ai.SkillDictionary;
import com.skillforge.entity.*;
import com.skillforge.repository.*;
import com.skillforge.util.PdfTextExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResearchService {

    private static final Logger logger = LoggerFactory.getLogger(ResearchService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private ResearchPaperRepository researchPaperRepository;

    @Autowired
    private ResearchPaperAnalysisRepository researchPaperAnalysisRepository;

    @Autowired
    private ResearchPaperNoteRepository researchPaperNoteRepository;

    @Autowired
    private ResearchPaperInsightRepository researchPaperInsightRepository;

    @Autowired
    private ResearchPaperQuestionRepository researchPaperQuestionRepository;

    @Autowired
    private ResearchFlashcardRepository researchFlashcardRepository;

    @Autowired
    private ResearchBookmarkRepository researchBookmarkRepository;

    @Autowired
    private ResearchReadingProgressRepository researchReadingProgressRepository;

    @Autowired
    private PdfTextExtractor pdfTextExtractor;

    @Autowired
    private AIService aiService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private GamificationService gamificationService;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    private final Path fileStorageLocation = Paths.get("uploads/research").toAbsolutePath().normalize();

    public ResearchService() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded research papers will be stored.", ex);
        }
    }

    private User getAuthenticatedUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
    }

    @Transactional
    public ResearchPaper uploadPaper(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Invalid file. Uploaded PDF file cannot be empty.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.equalsIgnoreCase("application/pdf")) {
            throw new IllegalArgumentException("Invalid file format. Only PDF research papers are allowed.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Invalid file extension. Only .pdf papers are allowed.");
        }

        // Limit size to 10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds the 10MB limit.");
        }

        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        String safeFileName = originalFilename.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        String fileStorageId = UUID.randomUUID().toString() + "_" + safeFileName;
        Path targetLocation = this.fileStorageLocation.resolve(fileStorageId);
        Files.copy(file.getInputStream(), targetLocation);

        ResearchPaper paper = ResearchPaper.builder()
                .studentProfile(profile)
                .fileName(originalFilename)
                .fileStorageId(fileStorageId)
                .mimeType(contentType)
                .fileSize(file.getSize())
                .status("PENDING")
                .build();

        ResearchPaper saved = researchPaperRepository.save(paper);

        // Award XP using idempotency protection
        gamificationService.awardXP(profile.getId(), "RESEARCH_UPLOADED", "RESEARCH", saved.getId(), 10, "Uploaded research paper: " + originalFilename);

        // Persistent notification
        notificationService.createNotification(
                user,
                "RESEARCH",
                "Research Paper Uploaded",
                "Your paper '" + originalFilename + "' has been uploaded. Trigger analysis to generate scientific insights.",
                "RESEARCH",
                saved.getId()
        );

        return saved;
    }

    public List<ResearchPaper> getPapers() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
        return researchPaperRepository.findByStudentProfileId(profile.getId());
    }

    public ResearchPaper getPaper(Long id) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        ResearchPaper paper = researchPaperRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Error: Research paper record not found."));

        if (!paper.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Error: Unauthorized access to research paper.");
        }
        return paper;
    }

    @Transactional
    public ResearchPaper importPaperText(String title, String rawText) throws IOException {
        if (rawText == null || rawText.trim().length() < 40) {
            throw new IllegalArgumentException("Please paste at least 40 characters of paper abstract or text.");
        }
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        String cleanTitle = (title != null && !title.isBlank()) ? title.trim() : "Research Excerpt";
        if (!cleanTitle.toLowerCase().endsWith(".txt")) {
            cleanTitle = cleanTitle + ".txt";
        }
        String safeFileName = cleanTitle.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
        String fileStorageId = UUID.randomUUID().toString() + "_" + safeFileName;
        Path targetLocation = this.fileStorageLocation.resolve(fileStorageId);
        byte[] bytes = rawText.trim().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        Files.write(targetLocation, bytes);

        ResearchPaper paper = ResearchPaper.builder()
                .studentProfile(profile)
                .fileName(cleanTitle)
                .fileStorageId(fileStorageId)
                .mimeType("text/plain")
                .fileSize((long) bytes.length)
                .status("PENDING")
                .build();

        ResearchPaper saved = researchPaperRepository.save(paper);
        gamificationService.awardXP(profile.getId(), "RESEARCH_UPLOADED", "RESEARCH", saved.getId(), 10, "Imported research text: " + cleanTitle);
        return saved;
    }

    private String readPaperText(ResearchPaper paper) {
        Path filePath = this.fileStorageLocation.resolve(paper.getFileStorageId());
        if (!Files.exists(filePath)) {
            return "";
        }
        try {
            if ("text/plain".equalsIgnoreCase(paper.getMimeType()) || paper.getFileStorageId().toLowerCase().endsWith(".txt")) {
                return Files.readString(filePath, java.nio.charset.StandardCharsets.UTF_8);
            }
            byte[] fileBytes = Files.readAllBytes(filePath);
            try (org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.Loader.loadPDF(fileBytes)) {
                return new org.apache.pdfbox.text.PDFTextStripper().getText(document);
            }
        } catch (Exception e) {
            logger.error("Failed to extract text from paper file storage {}: {}", paper.getFileStorageId(), e.getMessage());
            return "";
        }
    }

    @Transactional
    public ResearchPaperAnalysis analyzePaper(Long id) {
        ResearchPaper paper = getPaper(id);

        if ("ANALYZING".equals(paper.getStatus())) {
            logger.info("Paper {} is already currently being analyzed. Preventing duplicate concurrent processing.", id);
            return researchPaperAnalysisRepository.findByResearchPaperId(id).orElse(null);
        }

        paper.setStatus("ANALYZING");
        researchPaperRepository.save(paper);

        try {
            researchPaperAnalysisRepository.findByResearchPaperId(paper.getId())
                    .ifPresent(researchPaperAnalysisRepository::delete);

            String text = readPaperText(paper);
            if (text.isBlank()) {
                text = "INSUFFICIENT_INFORMATION: Extracted PDF content was empty or unreadable.";
            }

            ResearchPaperAnalysis analysis = aiService.analyzeResearchPaper(text);
            analysis.setResearchPaper(paper);

            ResearchPaperAnalysis saved = researchPaperAnalysisRepository.save(analysis);

            paper.setStatus("COMPLETED");
            researchPaperRepository.save(paper);

            // Award XP with idempotency check
            gamificationService.awardXP(paper.getStudentProfile().getId(), "RESEARCH_ANALYZED", "RESEARCH", paper.getId(), 50, "Analyzed research paper: " + paper.getFileName());

            // Persistent Notification
            notificationService.createNotification(
                    paper.getStudentProfile().getUser(),
                    "RESEARCH",
                    "Research Analysis Completed",
                    "Scientific breakdown generated for '" + paper.getFileName() + "'. Objectives, methodology, and gaps are ready.",
                    "RESEARCH",
                    paper.getId()
            );

            return saved;
        } catch (Exception e) {
            paper.setStatus("FAILED");
            researchPaperRepository.save(paper);
            throw new RuntimeException("Research analysis failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public void deletePaper(Long id) {
        ResearchPaper paper = getPaper(id);

        try {
            Path filePath = this.fileStorageLocation.resolve(paper.getFileStorageId());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            logger.warn("Could not delete file storage for paper id {}: {}", id, e.getMessage());
        }

        researchPaperAnalysisRepository.findByResearchPaperId(paper.getId())
                .ifPresent(researchPaperAnalysisRepository::delete);

        researchPaperRepository.delete(paper);
    }

    // Notes Management
    @Transactional
    public ResearchPaperNote addNote(Long paperId, String content) {
        ResearchPaper paper = getPaper(paperId);
        ResearchPaperNote note = ResearchPaperNote.builder()
                .researchPaper(paper)
                .studentProfile(paper.getStudentProfile())
                .content(content)
                .build();
        return researchPaperNoteRepository.save(note);
    }

    public List<ResearchPaperNote> getNotes(Long paperId) {
        getPaper(paperId);
        return researchPaperNoteRepository.findByResearchPaperIdOrderByCreatedAtDesc(paperId);
    }

    @Transactional
    public void deleteNote(Long noteId) {
        User user = getAuthenticatedUser();
        ResearchPaperNote note = researchPaperNoteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Error: Note not found."));

        if (!note.getStudentProfile().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized access to note.");
        }
        researchPaperNoteRepository.delete(note);
    }

    // Insights Management
    @Transactional
    public ResearchPaperInsight saveInsight(Long paperId, String insightType, String content) {
        ResearchPaper paper = getPaper(paperId);
        ResearchPaperInsight insight = ResearchPaperInsight.builder()
                .researchPaper(paper)
                .studentProfile(paper.getStudentProfile())
                .insightType(insightType != null ? insightType : "KEY_CONCEPT")
                .content(content)
                .build();
        return researchPaperInsightRepository.save(insight);
    }

    public List<ResearchPaperInsight> getInsights(Long paperId) {
        getPaper(paperId);
        return researchPaperInsightRepository.findByResearchPaperIdOrderByCreatedAtDesc(paperId);
    }

    // Paper Q&A
    @Transactional
    public ResearchPaperQuestion askQuestion(Long paperId, String questionText) {
        ResearchPaper paper = getPaper(paperId);
        String paperText = readPaperText(paper);

        Map<String, Object> aiRes = aiService.askPaperQuestion(paperText, questionText);

        ResearchPaperQuestion q = ResearchPaperQuestion.builder()
                .researchPaper(paper)
                .studentProfile(paper.getStudentProfile())
                .question(questionText)
                .answer((String) aiRes.getOrDefault("answer", "NOT_FOUND_IN_PAPER"))
                .evidenceText((String) aiRes.getOrDefault("evidenceText", "NOT_AVAILABLE"))
                .section((String) aiRes.getOrDefault("section", "GENERAL"))
                .confidence(aiRes.get("confidence") != null ? ((Number) aiRes.get("confidence")).doubleValue() : 0.95)
                .provider((String) aiRes.getOrDefault("provider", "FALLBACK"))
                .build();

        return researchPaperQuestionRepository.save(q);
    }

    public List<ResearchPaperQuestion> getQuestions(Long paperId) {
        getPaper(paperId);
        return researchPaperQuestionRepository.findByResearchPaperIdOrderByCreatedAtDesc(paperId);
    }

    // Dynamic Flashcards
    @Transactional
    public List<ResearchFlashcard> generateFlashcards(Long paperId) {
        ResearchPaper paper = getPaper(paperId);
        String paperText = readPaperText(paper);

        List<Map<String, String>> cardMaps = aiService.generatePaperFlashcards(paperText);
        List<ResearchFlashcard> created = new ArrayList<>();

        for (Map<String, String> m : cardMaps) {
            ResearchFlashcard card = ResearchFlashcard.builder()
                    .researchPaper(paper)
                    .studentProfile(paper.getStudentProfile())
                    .question(m.get("question"))
                    .answer(m.get("answer"))
                    .category(m.get("category"))
                    .reviewed(false)
                    .understood(false)
                    .build();
            created.add(researchFlashcardRepository.save(card));
        }

        return created;
    }

    public List<ResearchFlashcard> getFlashcards(Long paperId) {
        getPaper(paperId);
        return researchFlashcardRepository.findByResearchPaperIdOrderByCreatedAtDesc(paperId);
    }

    @Transactional
    public ResearchFlashcard reviewFlashcard(Long flashcardId, Boolean understood) {
        User user = getAuthenticatedUser();
        ResearchFlashcard card = researchFlashcardRepository.findById(flashcardId)
                .orElseThrow(() -> new RuntimeException("Error: Flashcard not found."));

        if (!card.getStudentProfile().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized access to flashcard.");
        }

        card.setReviewed(true);
        card.setUnderstood(understood != null ? understood : true);
        return researchFlashcardRepository.save(card);
    }

    // Dynamic Knowledge Check
    public List<Map<String, Object>> generateKnowledgeCheck(Long paperId) {
        ResearchPaper paper = getPaper(paperId);
        String paperText = readPaperText(paper);
        return aiService.generatePaperKnowledgeCheck(paperText);
    }

    // Paper Comparison
    public Map<String, String> comparePapers(Long paperId1, Long paperId2) {
        ResearchPaper paper1 = getPaper(paperId1);
        ResearchPaper paper2 = getPaper(paperId2);

        String text1 = readPaperText(paper1);
        String text2 = readPaperText(paper2);

        return aiService.compareResearchPapers(text1, text2);
    }

    // Explain Selected Text
    public Map<String, String> explainSelectedText(Long paperId, String selectedText, String mode) {
        ResearchPaper paper = getPaper(paperId);
        String text = readPaperText(paper);
        return aiService.explainPaperText(text, selectedText, mode);
    }

    // Smart Search
    public List<Map<String, Object>> searchPapers(String query) {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<ResearchPaper> papers = researchPaperRepository.findByStudentProfileId(profile.getId());
        List<Map<String, Object>> results = new ArrayList<>();

        String qLower = query != null ? query.toLowerCase() : "";

        for (ResearchPaper p : papers) {
            String text = readPaperText(p);
            if (text.toLowerCase().contains(qLower) || p.getFileName().toLowerCase().contains(qLower)) {
                Map<String, Object> item = new HashMap<>();
                item.put("paperId", p.getId());
                item.put("fileName", p.getFileName());
                item.put("matchedSnippet", text.isEmpty() ? p.getFileName() : extractSnippet(text, qLower, 200));
                results.add(item);
            }
        }

        return results;
    }

    // Bookmarks
    @Transactional
    public ResearchBookmark addBookmark(Long paperId, String sectionName, String snippet, String noteText) {
        ResearchPaper paper = getPaper(paperId);
        ResearchBookmark bookmark = ResearchBookmark.builder()
                .researchPaper(paper)
                .studentProfile(paper.getStudentProfile())
                .sectionName(sectionName != null ? sectionName : "GENERAL")
                .paragraphSnippet(snippet)
                .noteText(noteText)
                .build();
        return researchBookmarkRepository.save(bookmark);
    }

    public List<ResearchBookmark> getBookmarks(Long paperId) {
        getPaper(paperId);
        return researchBookmarkRepository.findByResearchPaperIdOrderByCreatedAtDesc(paperId);
    }

    @Transactional
    public void deleteBookmark(Long bookmarkId) {
        User user = getAuthenticatedUser();
        ResearchBookmark bm = researchBookmarkRepository.findById(bookmarkId)
                .orElseThrow(() -> new RuntimeException("Error: Bookmark not found."));
        if (!bm.getStudentProfile().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized access to bookmark.");
        }
        researchBookmarkRepository.delete(bm);
    }

    @Transactional
    public void deleteInsight(Long insightId) {
        User user = getAuthenticatedUser();
        ResearchPaperInsight insight = researchPaperInsightRepository.findById(insightId)
                .orElseThrow(() -> new RuntimeException("Error: Insight not found."));
        if (!insight.getStudentProfile().getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Error: Unauthorized access to insight.");
        }
        researchPaperInsightRepository.delete(insight);
    }

    // Reading Progress
    @Transactional
    public ResearchReadingProgress updateReadingProgress(Long paperId, Integer progressPercent, String lastReadSection) {
        ResearchPaper paper = getPaper(paperId);
        ResearchReadingProgress progress = researchReadingProgressRepository.findByResearchPaperId(paperId)
                .orElseGet(() -> ResearchReadingProgress.builder()
                        .researchPaper(paper)
                        .studentProfile(paper.getStudentProfile())
                        .progressPercent(0)
                        .build());

        progress.setProgressPercent(progressPercent != null ? Math.min(100, Math.max(0, progressPercent)) : progress.getProgressPercent());
        progress.setLastReadSection(lastReadSection != null ? lastReadSection : progress.getLastReadSection());
        return researchReadingProgressRepository.save(progress);
    }

    public ResearchReadingProgress getReadingProgress(Long paperId) {
        getPaper(paperId);
        return researchReadingProgressRepository.findByResearchPaperId(paperId)
                .orElse(null);
    }

    // Career Relevance, Citations & Study Plan
    public Map<String, Object> getCareerRelevance(Long paperId) {
        ResearchPaper paper = getPaper(paperId);
        StudentProfile profile = paper.getStudentProfile();
        String text = readPaperText(paper);

        List<String> extractedTechs = SkillDictionary.extractSkills(text);
        if (extractedTechs.isEmpty()) {
            extractedTechs = List.of("Algorithm Optimization", "Empirical Evaluation", "System Architecture");
        }

        Set<String> studentSkills = studentSkillRepository.findByStudentProfileId(profile.getId()).stream()
                .map(ss -> ss.getSkill().getName().toLowerCase().trim())
                .collect(Collectors.toSet());

        List<String> matched = new ArrayList<>();
        List<String> learnNext = new ArrayList<>();
        for (String tech : extractedTechs) {
            if (studentSkills.contains(tech.toLowerCase())) {
                matched.add(tech);
            } else {
                learnNext.add(tech);
            }
        }

        int alignmentScore = extractedTechs.isEmpty() ? 65 : Math.min(98, Math.max(40, 45 + (int) Math.round(((double) matched.size() / extractedTechs.size()) * 50)));

        Map<String, Object> res = new HashMap<>();
        res.put("targetCareer", profile.getTargetCareer());
        res.put("paperFileName", paper.getFileName());
        res.put("alignmentScore", alignmentScore);
        res.put("careerRelevance", String.format(
                "The concepts and technologies detected in '%s' (%s) align directly with %s interviews, system design, and portfolio engineering.",
                paper.getFileName(),
                String.join(", ", extractedTechs.subList(0, Math.min(4, extractedTechs.size()))),
                profile.getTargetCareer()));
        res.put("relevantTechnologies", extractedTechs);
        res.put("matchedStudentSkills", matched);
        res.put("learnNextSkills", learnNext);
        return res;
    }

    public Map<String, String> getCitations(Long paperId) {
        ResearchPaper paper = getPaper(paperId);
        String text = readPaperText(paper);
        String rawName = paper.getFileName().replaceAll("\\.(pdf|txt)$", "").replaceAll("[_\\-]+", " ").trim();

        String title = rawName;
        if (!text.isBlank()) {
            for (String line : text.split("\\r?\\n")) {
                String clean = line.trim();
                if (clean.length() >= 12 && clean.length() <= 160 && !clean.toLowerCase().startsWith("arxiv") && !clean.toLowerCase().startsWith("http")) {
                    title = clean;
                    break;
                }
            }
        }

        String year = String.valueOf(java.time.LocalDate.now().getYear());
        java.util.regex.Matcher ym = java.util.regex.Pattern.compile("\\b(20[12]\\d)\\b").matcher(text.length() > 800 ? text.substring(0, 800) : text);
        if (ym.find()) year = ym.group(1);

        String bibKey = rawName.toLowerCase().replaceAll("[^a-z0-9]", "");
        if (bibKey.length() > 14) bibKey = bibKey.substring(0, 14);
        if (bibKey.isEmpty()) bibKey = "paper" + paperId;

        Map<String, String> citations = new HashMap<>();
        citations.put("title", title);
        citations.put("year", year);
        citations.put("apa", String.format("Author(s). (%s). %s. Retrieved from SkillForge Research Library.", year, title));
        citations.put("ieee", String.format("Author(s), \"%s,\" %s.", title, year));
        citations.put("mla", String.format("Author(s). \"%s.\" %s.", title, year));
        citations.put("bibtex", String.format("@article{%s%s,\n  title={%s},\n  author={Author(s)},\n  year={%s},\n  note={Analyzed via SkillForge AI Research Assistant}\n}", bibKey, year, title, year));
        return citations;
    }

    public Map<String, Object> getStudyPlan(Long paperId) {
        ResearchPaper paper = getPaper(paperId);
        Map<String, Object> plan = new HashMap<>();
        plan.put("paperId", paper.getId());
        plan.put("fileName", paper.getFileName());
        plan.put("type", "AI_RECOMMENDED_STUDY_PLAN");

        List<Map<String, String>> days = new ArrayList<>();
        days.add(Map.of("day", "Day 1", "focus", "Understand Problem Statement and Executive Summary"));
        days.add(Map.of("day", "Day 2", "focus", "Deep Dive into Research Methodology and Empirical Setup"));
        days.add(Map.of("day", "Day 3", "focus", "Analyze Key Findings, Experimental Charts and Results"));
        days.add(Map.of("day", "Day 4", "focus", "Examine Limitations and Explicit Research Gaps"));
        days.add(Map.of("day", "Day 5", "focus", "Complete Research Knowledge Check and Practice Flashcards"));

        plan.put("schedule", days);
        return plan;
    }

    // Research Profile & Timeline
    public Map<String, Object> getResearchProfile() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<ResearchPaper> papers = researchPaperRepository.findByStudentProfileId(profile.getId());
        Map<String, Object> res = new HashMap<>();
        res.put("papersUploaded", papers.size());
        res.put("papersAnalyzed", papers.stream().filter(p -> "COMPLETED".equals(p.getStatus())).count());
        res.put("notesCount", researchPaperNoteRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId()).size());
        res.put("insightsCount", researchPaperInsightRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId()).size());
        res.put("questionsAsked", researchPaperQuestionRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId()).size());
        res.put("targetCareer", profile.getTargetCareer());
        return res;
    }

    public List<Map<String, Object>> getActivityTimeline() {
        User user = getAuthenticatedUser();
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));

        List<ResearchPaper> papers = researchPaperRepository.findByStudentProfileId(profile.getId());
        List<Map<String, Object>> timeline = new ArrayList<>();

        for (ResearchPaper p : papers) {
            Map<String, Object> item = new HashMap<>();
            item.put("paperId", p.getId());
            item.put("type", "PAPER_UPLOADED");
            item.put("title", "Uploaded " + p.getFileName());
            item.put("timestamp", p.getCreatedAt());
            timeline.add(item);
        }

        timeline.sort((a, b) -> ((LocalDateTime) b.get("timestamp")).compareTo((LocalDateTime) a.get("timestamp")));
        return timeline;
    }

    private String extractSnippet(String text, String keyword, int length) {
        if (text == null) return "";
        int index = text.toLowerCase().indexOf(keyword);
        if (index == -1) return "";
        return text.substring(index, Math.min(index + length, text.length())).trim() + "...";
    }
}
