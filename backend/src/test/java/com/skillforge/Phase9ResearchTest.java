package com.skillforge;

import com.skillforge.ai.FallbackAIService;
import com.skillforge.dto.ResearchAnalysisResponseDto;
import com.skillforge.dto.ResearchPaperResponseDto;
import com.skillforge.entity.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class Phase9ResearchTest {

    @Test
    @DisplayName("Test 1: Research Paper DTO Mapping")
    void testResearchPaperDtoMapping() {
        LocalDateTime now = LocalDateTime.now();
        ResearchPaperResponseDto dto = ResearchPaperResponseDto.builder()
                .id(1L)
                .fileName("deep_learning_attention.pdf")
                .mimeType("application/pdf")
                .fileSize(204800L)
                .status("COMPLETED")
                .createdAt(now)
                .build();

        assertEquals(1L, dto.getId());
        assertEquals("deep_learning_attention.pdf", dto.getFileName());
        assertEquals("application/pdf", dto.getMimeType());
        assertEquals(204800L, dto.getFileSize());
        assertEquals("COMPLETED", dto.getStatus());
        assertEquals(now, dto.getCreatedAt());
    }

    @Test
    @DisplayName("Test 2: Research Analysis Response DTO Mapping")
    void testResearchAnalysisResponseDtoMapping() {
        ResearchAnalysisResponseDto dto = ResearchAnalysisResponseDto.builder()
                .id(10L)
                .summary("Comprehensive analysis of Transformer architectures.")
                .objectives("Evaluate self-attention mechanism efficiency.")
                .methodology("Comparative empirical benchmark across 5 translation tasks.")
                .findings("Self-attention reduces training time by 40% while raising BLEU score.")
                .limitations("Requires significant GPU memory for very long sequence lengths.")
                .paperComparison("Outperforms traditional RNNs and LSTMs in speed and accuracy.")
                .researchGapSuggestions("Explore linear-time attention approximations for sequence length > 10,000.")
                .build();

        assertEquals(10L, dto.getId());
        assertTrue(dto.getSummary().contains("Transformer architectures"));
        assertTrue(dto.getFindings().contains("BLEU score"));
        assertTrue(dto.getResearchGapSuggestions().contains("linear-time attention"));
    }

    @Test
    @DisplayName("Test 3: Research Paper Entity & Profile Association")
    void testResearchPaperEntityAssociation() {
        User user = User.builder().id(9L).email("researcher@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(30L).user(user).name("Dr. Alice").targetCareer("AI Research Scientist").build();

        ResearchPaper paper = ResearchPaper.builder()
                .id(100L)
                .studentProfile(profile)
                .fileName("quantum_computing_algorithms.pdf")
                .fileStorageId("uuid_1234_paper.pdf")
                .mimeType("application/pdf")
                .fileSize(512000L)
                .status("COMPLETED")
                .build();

        assertEquals("Dr. Alice", paper.getStudentProfile().getName());
        assertEquals("AI Research Scientist", paper.getStudentProfile().getTargetCareer());
        assertEquals("quantum_computing_algorithms.pdf", paper.getFileName());
        assertEquals("COMPLETED", paper.getStatus());
    }

    @Test
    @DisplayName("Test 4: Research Analysis Entity Mapping")
    void testResearchAnalysisEntityMapping() {
        ResearchPaper paper = ResearchPaper.builder().id(101L).fileName("graph_neural_networks.pdf").build();

        ResearchPaperAnalysis analysis = ResearchPaperAnalysis.builder()
                .id(200L)
                .researchPaper(paper)
                .summary("Survey of GNNs in drug discovery.")
                .objectives("Map molecular structures to biological affinity.")
                .methodology("Message passing neural networks with edge features.")
                .findings("High predictive power for binding affinity.")
                .limitations("Scalability challenges on ultra-large graphs.")
                .paperComparison("Compares favorably against 3D CNN baselines.")
                .researchGapSuggestions("Develop dynamic graph rewiring strategies.")
                .build();

        assertEquals(101L, analysis.getResearchPaper().getId());
        assertEquals("graph_neural_networks.pdf", analysis.getResearchPaper().getFileName());
        assertEquals("Survey of GNNs in drug discovery.", analysis.getSummary());
        assertEquals("Develop dynamic graph rewiring strategies.", analysis.getResearchGapSuggestions());
    }

    @Test
    @DisplayName("Test 5: Research Activity Log and XP Generation")
    void testResearchActivityLogging() {
        User user = User.builder().id(12L).email("student12@skillforge.ai").build();
        StudentProfile profile = StudentProfile.builder().id(35L).user(user).name("Bob").currentXp(150).currentLevel(2).build();

        int uploadXp = 10;
        int analysisXp = 50;

        profile.setCurrentXp(profile.getCurrentXp() + uploadXp + analysisXp);

        DailyActivity activity = DailyActivity.builder()
                .studentProfile(profile)
                .activityType("RESEARCH_ANALYZED")
                .description("Analyzed research paper: transformer_advancements.pdf")
                .xpEarned(analysisXp)
                .build();

        assertEquals(210, profile.getCurrentXp());
        assertEquals("RESEARCH_ANALYZED", activity.getActivityType());
        assertEquals(50, activity.getXpEarned());
    }

    @Test
    @DisplayName("Test 6: Source-Grounded Paper Q&A and Anti-Hallucination Guard")
    void testSourceGroundedPaperQAAndAntiHallucination() {
        FallbackAIService fallback = new FallbackAIService();
        
        // Case A: Paper text contains the requested concept
        String paperText = "This paper presents a novel Transformer model evaluated on the ImageNet dataset using top-1 accuracy.";
        Map<String, Object> foundRes = fallback.askPaperQuestion(paperText, "What dataset was used?");
        assertEquals("FOUND", foundRes.get("status"));
        assertTrue(foundRes.get("evidenceText").toString().toLowerCase().contains("imagenet"));

        // Case B: Paper text does NOT contain requested topic -> anti-hallucination return
        Map<String, Object> notFoundRes = fallback.askPaperQuestion(paperText, "What is the quantum state vector dimension?");
        assertEquals("NOT_FOUND_IN_PAPER", notFoundRes.get("status"));
        assertEquals("NOT_FOUND_IN_PAPER", notFoundRes.get("answer"));
        assertEquals("NOT_AVAILABLE", notFoundRes.get("evidenceText"));
    }

    @Test
    @DisplayName("Test 7: Research Paper Note & Saved Insight Entities")
    void testResearchPaperNoteAndInsightEntities() {
        ResearchPaper paper = ResearchPaper.builder().id(50L).fileName("cloud_containers.pdf").build();
        StudentProfile profile = StudentProfile.builder().id(10L).name("Charlie").build();

        ResearchPaperNote note = ResearchPaperNote.builder()
                .id(1L)
                .researchPaper(paper)
                .studentProfile(profile)
                .content("Key takeaway: Docker cgroups limit CPU utilization under spike loads.")
                .build();

        ResearchPaperInsight insight = ResearchPaperInsight.builder()
                .id(2L)
                .researchPaper(paper)
                .studentProfile(profile)
                .insightType("METHODOLOGY")
                .content("Used Kubernetes HPA with custom Prometheus metrics.")
                .build();

        assertEquals("Charlie", note.getStudentProfile().getName());
        assertTrue(note.getContent().contains("Docker cgroups"));
        assertEquals("METHODOLOGY", insight.getInsightType());
        assertTrue(insight.getContent().contains("Kubernetes HPA"));
    }

    @Test
    @DisplayName("Test 8: Research Flashcard & Bookmark Entities")
    void testResearchFlashcardAndBookmarkEntities() {
        ResearchPaper paper = ResearchPaper.builder().id(77L).fileName("distributed_consensus.pdf").build();

        ResearchFlashcard card = ResearchFlashcard.builder()
                .id(1L)
                .researchPaper(paper)
                .question("What consensus algorithm is analyzed?")
                .answer("Raft consensus protocol.")
                .category("METHODOLOGY")
                .reviewed(true)
                .understood(true)
                .build();

        ResearchBookmark bookmark = ResearchBookmark.builder()
                .id(2L)
                .researchPaper(paper)
                .sectionName("SECTION 4: EVALUATION")
                .paragraphSnippet("Throughput scaled linearly up to 100 nodes.")
                .noteText("Check for scale bottleneck beyond 100 nodes.")
                .build();

        assertTrue(card.getReviewed());
        assertTrue(card.getUnderstood());
        assertEquals("Raft consensus protocol.", card.getAnswer());
        assertEquals("SECTION 4: EVALUATION", bookmark.getSectionName());
    }

    @Test
    @DisplayName("Test 9: Paper Comparison and Reading Progress")
    void testPaperComparisonAndReadingProgress() {
        FallbackAIService fallback = new FallbackAIService();
        Map<String, String> comparison = fallback.compareResearchPapers("Paper 1 text on latency", "Paper 2 text on throughput");

        assertEquals("HIGH_CORRELATION", comparison.get("topicSimilarity"));
        assertTrue(comparison.get("similarities").contains("performance optimization"));

        ResearchReadingProgress progress = ResearchReadingProgress.builder()
                .id(5L)
                .progressPercent(75)
                .lastReadSection("SECTION 3: RESULTS")
                .build();

        assertEquals(75, progress.getProgressPercent());
        assertEquals("SECTION 3: RESULTS", progress.getLastReadSection());
    }
}
