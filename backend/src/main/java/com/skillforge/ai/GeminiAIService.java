package com.skillforge.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.entity.ResearchPaperAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@Service("geminiAIService")
public class GeminiAIService implements AIService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiAIService.class);

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:gemini-1.5-flash}")
    private String modelName;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private String getResolvedApiKey() {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return apiKey.trim();
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.trim().isEmpty()) {
            return envKey.trim();
        }
        envKey = System.getenv("AI_API_KEY");
        if (envKey != null && !envKey.trim().isEmpty()) {
            return envKey.trim();
        }
        return "";
    }

    private String cleanJsonResponse(String raw) {
        if (raw == null) return "{}";
        String trimmed = raw.trim();
        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.substring(7);
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(3);
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3);
        }
        return trimmed.trim();
    }

    private String callGemini(String prompt) {
        String key = getResolvedApiKey();
        if (key.isEmpty()) {
            throw new RuntimeException("GEMINI_API_KEY environment variable is not configured.");
        }

        String model = (modelName != null && !modelName.trim().isEmpty()) ? modelName.trim() : "gemini-1.5-flash";
        String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + key;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> textPart = new HashMap<>();
        textPart.put("text", prompt);

        Map<String, Object> parts = new HashMap<>();
        parts.put("parts", List.of(textPart));

        Map<String, Object> contents = new HashMap<>();
        contents.put("contents", List.of(parts));

        Map<String, Object> responseSchema = new HashMap<>();
        responseSchema.put("responseMimeType", "application/json");
        contents.put("generationConfig", responseSchema);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(contents, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                JsonNode candidateText = root.path("candidates").get(0).path("content").path("parts").get(0).path("text");
                return cleanJsonResponse(candidateText.asText());
            }
        } catch (HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden e) {
            logger.error("Gemini API authentication error (HTTP {}). Check GEMINI_API_KEY validity.", e.getStatusCode().value());
            throw new RuntimeException("Gemini API authentication failed (HTTP " + e.getStatusCode().value() + ")");
        } catch (HttpClientErrorException.TooManyRequests e) {
            logger.warn("Gemini API rate limit exceeded (HTTP 429). Falling back gracefully.");
            throw new RuntimeException("Gemini API rate limit exceeded (HTTP 429)");
        } catch (Exception e) {
            logger.error("Error communicating with Gemini API (Model: {}): {}", model, e.getMessage());
            throw new RuntimeException("Gemini API invocation failed: " + e.getMessage());
        }
        throw new RuntimeException("Empty response received from Gemini API.");
    }

    @Override
    public ResumeAnalysisResultDto analyzeResume(String text, String targetCareer) {
        String prompt = "You are an AI resume parser for SkillForge AI. Analyze this resume text for a target career of '" + targetCareer + "'.\n" +
                "Do NOT invent student information not present in the text.\n" +
                "Extract details and format strictly as a JSON object matching this schema:\n" +
                "{\n" +
                "  \"score\": 85,\n" +
                "  \"detectedSkills\": [\"Java\", \"SQL\"],\n" +
                "  \"missingSkills\": [\"Spring Boot\"],\n" +
                "  \"careerRelevance\": \"Description of relevance...\",\n" +
                "  \"improvementRecommendations\": [\"Add Spring projects\"],\n" +
                "  \"atsBreakdown\": \"{\\\"skills\\\":80,\\\"sections\\\":90,\\\"metrics\\\":70,\\\"verbs\\\":85,\\\"structure\\\":90}\",\n" +
                "  \"wordCount\": 350,\n" +
                "  \"quantifiableMetricsCount\": 4,\n" +
                "  \"actionVerbsCount\": 6\n" +
                "}\n\n" +
                "Resume Text:\n" + text;

        try {
            String rawJson = callGemini(prompt);
            ResumeAnalysisResultDto dto = objectMapper.readValue(rawJson, ResumeAnalysisResultDto.class);
            dto.setFallbackModeActive(false);
            return dto;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini resume analysis response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ProjectRecommendationDto> recommendProjects(String targetCareer, List<String> currentSkills, List<String> skillGaps) {
        String prompt = "You are a senior software architect. Recommend 5 software projects (1 BEGINNER, 2 INTERMEDIATE, 2 ADVANCED) for a student aiming to be a " + targetCareer + ".\n" +
                "Current student skills: " + String.join(", ", currentSkills) + ".\n" +
                "Skill gaps: " + String.join(", ", skillGaps) + ".\n" +
                "Return strictly a JSON array of objects matching this schema:\n" +
                "[\n" +
                "  {\n" +
                "    \"title\": \"Project Title\",\n" +
                "    \"description\": \"Description...\",\n" +
                "    \"difficulty\": \"BEGINNER|INTERMEDIATE|ADVANCED\",\n" +
                "    \"estimatedDurationHours\": 35.5,\n" +
                "    \"technologies\": \"Java, Docker\",\n" +
                "    \"skillsStrengthened\": \"List of skills...\",\n" +
                "    \"whyRecommended\": \"Detailed explanation...\",\n" +
                "    \"expectedPortfolioValue\": \"Why this project helps get a job...\",\n" +
                "    \"completed\": false\n" +
                "  }\n" +
                "]";

        try {
            String rawJson = callGemini(prompt);
            ProjectRecommendationDto[] dtos = objectMapper.readValue(rawJson, ProjectRecommendationDto[].class);
            return Arrays.asList(dtos);
        } catch (Exception e) {
            logger.error("Failed to parse Gemini project recommendations response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type) {
        return generateInterviewQuestions(targetRole, difficulty, type, Collections.emptyMap());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type, Map<String, Object> context) {
        int count = 3;
        if (context != null && context.containsKey("questionCount")) {
            try {
                count = Integer.parseInt(context.get("questionCount").toString());
            } catch (Exception ignored) {}
        }
        count = Math.max(1, Math.min(count, 15));

        String skills = context != null && context.containsKey("studentSkills") ? context.get("studentSkills").toString() : "None";
        String gaps = context != null && context.containsKey("skillGaps") ? context.get("skillGaps").toString() : "None";
        String github = context != null && context.containsKey("githubTechs") ? context.get("githubTechs").toString() : "None";
        String projects = context != null && context.containsKey("projects") ? context.get("projects").toString() : "None";
        String pastQs = context != null && context.containsKey("previouslyAskedQuestions") ? context.get("previouslyAskedQuestions").toString() : "None";
        String focusTopic = context != null && context.containsKey("focusTopic") && context.get("focusTopic") != null
                ? context.get("focusTopic").toString() : "General";
        String mode = context != null && context.containsKey("mode") && context.get("mode") != null
                ? context.get("mode").toString() : "NEW_QUESTION";
        String prevQ = context != null && context.containsKey("previousQuestion") && context.get("previousQuestion") != null
                ? context.get("previousQuestion").toString() : "";
        String prevA = context != null && context.containsKey("previousAnswer") && context.get("previousAnswer") != null
                ? context.get("previousAnswer").toString() : "";

        String followUpBlock = "FOLLOW_UP".equalsIgnoreCase(mode) && !prevQ.isBlank()
                ? "FOLLOW-UP MODE: Ask a probing follow-up question digging deeper into the candidate's previous answer.\n" +
                  "Previous Question: " + prevQ + "\nCandidate Answer: " + prevA + "\n\n"
                : "";

        String prompt = "You are an expert technical interviewer. Generate " + count + " unique mock interview questions for the role: " + targetRole + " (Difficulty: " + difficulty + ", Type: " + type + ", Focus Topic: " + focusTopic + ").\n" +
                "Do NOT invent student achievements not in their profile.\n" +
                followUpBlock +
                "Student Context:\n" +
                "- Current Skills: " + skills + "\n" +
                "- Key Technical Gaps: " + gaps + "\n" +
                "- GitHub Technologies: " + github + "\n" +
                "- Portfolio Projects: " + projects + "\n\n" +
                "CRITICAL REPETITION CONTROL: Do NOT repeat or paraphrase any of these previously asked questions:\n" +
                pastQs + "\n\n" +
                "Return strictly a JSON array of objects matching this schema:\n" +
                "[\n" +
                "  {\n" +
                "    \"questionText\": \"Question...\",\n" +
                "    \"category\": \"TECHNICAL|BEHAVIORAL|ROLE_SPECIFIC|PROJECT_BASED|SKILL_GAP\",\n" +
                "    \"difficulty\": \"" + difficulty + "\",\n" +
                "    \"relatedSkill\": \"Skill name\",\n" +
                "    \"expectedPoints\": \"Point 1, Point 2\",\n" +
                "    \"evaluationCriteria\": \"Criteria description\"\n" +
                "  }\n" +
                "]";

        try {
            String rawJson = callGemini(prompt);
            List<Map<String, String>> result = objectMapper.readValue(rawJson, List.class);
            for (Map<String, String> qMap : result) {
                qMap.put("provider", "REAL_GEMINI");
            }
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini interview questions: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<String, Object> evaluateInterviewAnswer(String question, String answer) {
        return evaluateInterviewAnswer(question, answer, null, null, null);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> evaluateInterviewAnswer(String question, String answer, String expectedPoints, String targetRole, String difficulty) {
        String prompt = "Evaluate the student's mock interview answer for technical accuracy, completeness, relevance, communication, and clarity.\n" +
                (targetRole != null && !targetRole.isBlank() ? "Target Role: " + targetRole + "\n" : "") +
                (difficulty != null && !difficulty.isBlank() ? "Difficulty: " + difficulty + "\n" : "") +
                "Question: " + question + "\n" +
                (expectedPoints != null && !expectedPoints.isBlank() ? "Expected Key Points / Rubric: " + expectedPoints + "\n" : "") +
                "Answer: " + answer + "\n\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"score\": 80,\n" +
                "  \"technicalAccuracy\": 85,\n" +
                "  \"completeness\": 80,\n" +
                "  \"relevance\": 90,\n" +
                "  \"communication\": 85,\n" +
                "  \"clarity\": 85,\n" +
                "  \"strengths\": \"Details of strengths...\",\n" +
                "  \"weaknesses\": \"Details of weaknesses...\",\n" +
                "  \"suggestions\": \"Improvement suggestions...\",\n" +
                "  \"coveredPoints\": [\"Point addressed\"],\n" +
                "  \"missingPoints\": [\"Point missed\"],\n" +
                "  \"idealAnswer\": \"Concise model answer demonstrating senior-level clarity and trade-offs.\",\n" +
                "  \"spokenSummary\": \"Concise 2-sentence spoken feedback suitable for audio playback.\"\n" +
                "}";

        try {
            String rawJson = callGemini(prompt);
            Map<String, Object> result = objectMapper.readValue(rawJson, Map.class);
            result.put("fallbackModeActive", false);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini interview answer evaluation: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public ResearchPaperAnalysis analyzeResearchPaper(String text) {
        String prompt = "Analyze the following research paper text. Breakdown and extract detailed scientific elements.\n" +
                "Do NOT invent information not present in the text.\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"summary\": \"Brief summary...\",\n" +
                "  \"objectives\": \"Objectives...\",\n" +
                "  \"methodology\": \"Methodology...\",\n" +
                "  \"findings\": \"Findings...\",\n" +
                "  \"limitations\": \"Limitations...\",\n" +
                "  \"paperComparison\": \"Comparison to current state...\",\n" +
                "  \"researchGapSuggestions\": \"New research directions...\"\n" +
                "}\n\n" +
                "Paper Text Snippet:\n" + text.substring(0, Math.min(8000, text.length()));

        try {
            String rawJson = callGemini(prompt);
            return objectMapper.readValue(rawJson, ResearchPaperAnalysis.class);
        } catch (Exception e) {
            logger.error("Failed to parse Gemini research paper analysis: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> analyzeSkillGap(String targetCareer, String skillName, String studentProficiency, String requiredProficiency) {
        String prompt = "You are a career intelligence AI. Analyze a skill gap for a student aiming to be a " + targetCareer + ".\n" +
                "Skill: " + skillName + "\n" +
                "Current Student Proficiency: " + studentProficiency + "\n" +
                "Required Career Proficiency: " + requiredProficiency + "\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"reasoning\": \"Detailed reasoning why this gap matters for " + targetCareer + "...\",\n" +
                "  \"priority\": \"HIGH|MEDIUM|LOW\",\n" +
                "  \"recommendedAction\": \"Specific learning or project action...\"\n" +
                "}";

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini skill gap analysis: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> generateLearningRoadmap(String targetCareer, List<String> currentSkills, List<String> skillGaps) {
        String prompt = "You are an educational AI curriculum designer. Generate a structured learning roadmap for a student aiming to be a " + targetCareer + ".\n" +
                "Current Skills: " + String.join(", ", currentSkills) + "\n" +
                "Skill Gaps: " + String.join(", ", skillGaps) + "\n" +
                "Return strictly a JSON array of objects matching this schema:\n" +
                "[\n" +
                "  {\n" +
                "    \"skillName\": \"Skill Name\",\n" +
                "    \"category\": \"CORE_GAP|ADVANCED_TOPIC\",\n" +
                "    \"title\": \"Topic Title\",\n" +
                "    \"description\": \"Detailed description of topic...\",\n" +
                "    \"estimatedHours\": 15.0,\n" +
                "    \"orderIndex\": 1\n" +
                "  }\n" +
                "]";

        try {
            String rawJson = callGemini(prompt);
            List<Map<String, Object>> list = objectMapper.readValue(rawJson, List.class);
            for (Map<String, Object> item : list) {
                item.put("provider", "REAL_GEMINI");
            }
            return list;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini learning roadmap response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> generateNextBestAction(String targetCareer, Integer readinessScore, List<String> topGaps, List<String> activeProjects) {
        String prompt = "You are a career mentor AI. Analyze student data and recommend the single Next Best Action.\n" +
                "Target Career: " + targetCareer + "\n" +
                "Current Career Readiness Score: " + readinessScore + "%\n" +
                "Top Skill Gaps: " + String.join(", ", topGaps != null ? topGaps : List.of()) + "\n" +
                "Active Projects: " + String.join(", ", activeProjects != null ? activeProjects : List.of()) + "\n" +
                "Do NOT invent student scores, skills, or completion percentages.\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"nextAction\": \"Action title...\",\n" +
                "  \"reason\": \"Factual reason based on top gaps...\",\n" +
                "  \"evidence\": \"Evidence from current profile...\",\n" +
                "  \"expectedImpact\": \"Impact on career readiness...\",\n" +
                "  \"priority\": \"HIGH|MEDIUM|LOW\"\n" +
                "}";

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini Next Best Action response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills) {
        return askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills, List.of());
    }

    @Override
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history) {
        return askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills, history, Map.of());
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history, Map<String, Object> studentContext) {
        String nowStr = java.time.ZonedDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy hh:mm a z"));
        StringBuilder historyText = new StringBuilder();
        if (history != null && !history.isEmpty()) {
            int start = Math.max(0, history.size() - 6);
            for (int i = start; i < history.size(); i++) {
                Map<String, String> turn = history.get(i);
                historyText.append(turn.getOrDefault("sender", "user"))
                        .append(": ")
                        .append(turn.getOrDefault("text", ""))
                        .append("\n");
            }
        }
        String ctxJson = "";
        try {
            if (studentContext != null && !studentContext.isEmpty()) {
                ctxJson = objectMapper.writeValueAsString(studentContext);
            }
        } catch (Exception ignored) {}
        String prompt = "You are SkillForge AI Assistant — a helpful, 100% accurate global AI assistant AND personal career mentor.\n" +
                "Answer ANY question the user asks accurately and directly (general knowledge, live date/time, math, unit conversions, coding, DSA, AI/ML, system design, study help, OR personal SkillForge diagnostics & solutions).\n" +
                "When the user asks about their own profile, scores, resume, GitHub, roadmap, targets, interviews, jobs, or research papers, cite exact numbers and names from Student Context below.\n" +
                "Match the user's language style (English or Hinglish if they ask in Hinglish) cleanly.\n" +
                "Current Server Date & Time: " + nowStr + "\n" +
                "Student Target Career: " + (targetCareer != null ? targetCareer : "Software Engineer") + "\n" +
                "Readiness Score: " + (readinessScore != null ? readinessScore : 50) + "%\n" +
                "Top Skill Gaps: " + (topGaps != null && !topGaps.isEmpty() ? String.join(", ", topGaps) : "None recorded") + "\n" +
                "Current Skills: " + (currentSkills != null && !currentSkills.isEmpty() ? String.join(", ", currentSkills) : "None recorded") + "\n" +
                (!ctxJson.isEmpty() ? "Complete Live Student Context JSON: " + ctxJson + "\n" : "") +
                (historyText.length() > 0 ? "Recent Conversation:\n" + historyText : "") +
                "User Question: " + message + "\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"answer\": \"Clear, direct, 100% accurate answer tailored to the user's question...\"\n" +
                "}";

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini career assistant response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> askPaperQuestion(String paperText, String question) {
        String prompt = "Answer the student's question strictly grounded in the provided research paper text.\n" +
                "Anti-Hallucination Rule: If the information is NOT present in the text, set answer to 'NOT_FOUND_IN_PAPER'.\n" +
                "Question: " + question + "\n\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"answer\": \"Detailed paper-grounded answer or NOT_FOUND_IN_PAPER\",\n" +
                "  \"evidenceText\": \"Exact or summarized quote from text\",\n" +
                "  \"section\": \"METHODOLOGY|RESULTS|ABSTRACT|GENERAL\",\n" +
                "  \"confidence\": 0.95,\n" +
                "  \"status\": \"FOUND|NOT_FOUND_IN_PAPER\"\n" +
                "}\n\n" +
                "Paper Text Snippet:\n" + paperText.substring(0, Math.min(8000, paperText.length()));

        try {
            String rawJson = callGemini(prompt);
            Map<String, Object> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini paper Q&A response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> explainPaperText(String paperText, String selectedText, String mode) {
        String prompt = "Explain the selected snippet from the research paper for a student in " + mode + " mode.\n" +
                "Selected Snippet: " + selectedText + "\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"selectedText\": \"" + selectedText + "\",\n" +
                "  \"explanationMode\": \"" + mode + "\",\n" +
                "  \"explanation\": \"Detailed explanation...\"\n" +
                "}\n\n" +
                "Paper Context Snippet:\n" + paperText.substring(0, Math.min(4000, paperText.length()));

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini explain paper text response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> generatePaperFlashcards(String paperText) {
        String prompt = "Generate 3 study flashcards based strictly on the provided research paper text.\n" +
                "Return strictly a JSON array matching this schema:\n" +
                "[\n" +
                "  {\n" +
                "    \"question\": \"Question...\",\n" +
                "    \"answer\": \"Answer...\",\n" +
                "    \"category\": \"CONCEPT|METHODOLOGY|FINDING|TERMINOLOGY\"\n" +
                "  }\n" +
                "]\n\n" +
                "Paper Text Snippet:\n" + paperText.substring(0, Math.min(8000, paperText.length()));

        try {
            String rawJson = callGemini(prompt);
            List<Map<String, String>> result = objectMapper.readValue(rawJson, List.class);
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini flashcards response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> generatePaperKnowledgeCheck(String paperText) {
        String prompt = "Generate 2 dynamic multiple-choice quiz questions based strictly on the provided research paper text.\n" +
                "Return strictly a JSON array matching this schema:\n" +
                "[\n" +
                "  {\n" +
                "    \"id\": 1,\n" +
                "    \"question\": \"Question...\",\n" +
                "    \"options\": [\"Option A\", \"Option B\", \"Option C\", \"Option D\"],\n" +
                "    \"correctAnswerIndex\": 0,\n" +
                "    \"explanation\": \"Explanation...\"\n" +
                "  }\n" +
                "]\n\n" +
                "Paper Text Snippet:\n" + paperText.substring(0, Math.min(8000, paperText.length()));

        try {
            String rawJson = callGemini(prompt);
            List<Map<String, Object>> result = objectMapper.readValue(rawJson, List.class);
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini knowledge check response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> compareResearchPapers(String paper1Text, String paper2Text) {
        String prompt = "Compare the following two research papers. Identify key similarities, differences, and potential research directions.\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"topicSimilarity\": \"HIGH_CORRELATION|MODERATE|LOW\",\n" +
                "  \"similarities\": \"Detailed similarities...\",\n" +
                "  \"differences\": \"Detailed differences...\",\n" +
                "  \"futureResearchDirection\": \"Suggested directions...\"\n" +
                "}\n\n" +
                "Paper 1 Text Snippet:\n" + paper1Text.substring(0, Math.min(4000, paper1Text.length())) + "\n\n" +
                "Paper 2 Text Snippet:\n" + paper2Text.substring(0, Math.min(4000, paper2Text.length()));

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini paper comparison response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> enhanceBulletPoint(String bulletText, String targetCareer) {
        String prompt = "You are a senior resume editor and technical recruiter. Rewrite the following resume bullet point for a target career of '" + targetCareer + "'.\n" +
                "Provide 3 quantified, high-impact bullet point rewrites starting with strong action verbs.\n" +
                "Original Bullet: " + bulletText + "\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"original\": \"" + bulletText + "\",\n" +
                "  \"targetCareer\": \"" + targetCareer + "\",\n" +
                "  \"suggestions\": [\"Rewrite 1...\", \"Rewrite 2...\", \"Rewrite 3...\"],\n" +
                "  \"actionVerbsUsed\": [\"Architected\", \"Engineered\", \"Spearheaded\"],\n" +
                "  \"quantifiedMetricsAdded\": [\"35% performance boost\", \"10k users\"]\n" +
                "}";

        try {
            String rawJson = callGemini(prompt);
            Map<String, Object> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini bullet point enhancer response: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> generateRepositoryReadme(String repoName, String description, String languages) {
        String prompt = "You are a senior technical writer and open-source maintainer. Write a complete, professional, Markdown-formatted README.md for this GitHub repository:\n" +
                "Repository Name: " + repoName + "\n" +
                "Description: " + description + "\n" +
                "Technologies / Languages: " + languages + "\n\n" +
                "Include overview, tech badges, features list, installation instructions, setup code snippets, and testing guide.\n" +
                "Return strictly a JSON object matching this schema:\n" +
                "{\n" +
                "  \"repoName\": \"" + repoName + "\",\n" +
                "  \"readmeContent\": \"# Markdown README text here...\"\n" +
                "}";

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.error("Failed to parse Gemini README generator response: {}, falling back", e.getMessage());
            return new FallbackAIService().generateRepositoryReadme(repoName, description, languages);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> generateDeveloperPersona(String username, int totalRepos, int stars, Map<String, Integer> languages) {
        String prompt = String.format("""
            You are a tech recruiter and software engineering architect. Analyze the developer profile:
            Username: %s
            Total Repositories: %d
            Total Stars: %d
            Languages: %s

            Generate an AI Developer Persona JSON matching this exact schema:
            {
              "personaTitle": "Full-Stack System Architect 🛠️",
              "icon": "Cpu",
              "primaryLanguage": "Java",
              "bioHeadline": "🚀 Full-Stack Architect | Java & Spring Specialist",
              "signatureStrengths": ["Strength 1...", "Strength 2...", "Strength 3..."],
              "tier": "SENIOR_PORTFOLIO"
            }
            """, username, totalRepos, stars, languages != null ? languages.toString() : "{}");

        try {
            String rawJson = callGemini(prompt);
            Map<String, Object> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.warn("Failed Gemini developer persona generation ({}), using fallback", e.getMessage());
            return new FallbackAIService().generateDeveloperPersona(username, totalRepos, stars, languages);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> auditRepository(String repoName, String description, String language, int qualityScore) {
        String prompt = String.format("""
            Audit this repository for code structure, security best practices, and architecture:
            Repository: %s
            Description: %s
            Language: %s
            Code Quality Score: %d/100

            Return strictly JSON matching this schema:
            {
              "repoName": "%s",
              "language": "%s",
              "qualityScore": %d,
              "auditStatus": "EXCELLENT",
              "auditChecklist": ["Check 1...", "Check 2...", "Check 3..."],
              "recommendations": ["Rec 1...", "Rec 2...", "Rec 3..."]
            }
            """, repoName, description, language, qualityScore, repoName, language != null ? language : "Java", qualityScore);

        try {
            String rawJson = callGemini(prompt);
            Map<String, Object> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.warn("Failed Gemini repo audit ({}), using fallback", e.getMessage());
            return new FallbackAIService().auditRepository(repoName, description, language, qualityScore);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, String> generateRecruiterPitch(String username, String targetRole, String tone, List<String> topRepos, List<String> topLanguages) {
        String prompt = String.format("""
            Generate a personalized recruiter email pitch for developer @%s seeking a %s role. Tone: %s.
            Top Repos: %s
            Languages: %s

            Return strictly JSON matching this schema:
            {
              "subject": "Email Subject Line",
              "body": "Hi Team, \\n\\nFull email body text here..."
            }
            """, username, targetRole, tone, topRepos != null ? String.join(", ", topRepos) : "Portfolio", topLanguages != null ? String.join(", ", topLanguages) : "Java");

        try {
            String rawJson = callGemini(prompt);
            Map<String, String> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.warn("Failed Gemini recruiter pitch ({}), using fallback", e.getMessage());
            return new FallbackAIService().generateRecruiterPitch(username, targetRole, tone, topRepos, topLanguages);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> generateSkillDiagnosticQuiz(String skillName, String targetCareer) {
        String prompt = String.format("""
            Generate a 3-question diagnostic micro-quiz for technical skill: %s for career role: %s.
            Return strictly JSON array matching this schema:
            [
              {
                "questionId": 1,
                "questionText": "Question 1 text...",
                "options": ["Option A", "Option B", "Option C", "Option D"],
                "correctOptionIndex": 0,
                "explanation": "Explanation why Option A is correct."
              }
            ]
            """, skillName, targetCareer);

        try {
            String rawJson = callGemini(prompt);
            List<Map<String, Object>> result = objectMapper.readValue(rawJson, List.class);
            return result;
        } catch (Exception e) {
            logger.warn("Failed Gemini diagnostic quiz ({}), using fallback", e.getMessage());
            return new FallbackAIService().generateSkillDiagnosticQuiz(skillName, targetCareer);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> generateCoverLetter(Map<String, Object> params) {
        String name = String.valueOf(params.getOrDefault("name", "Candidate"));
        String jobTitle = String.valueOf(params.getOrDefault("jobTitle", "Software Engineer"));
        String company = String.valueOf(params.getOrDefault("company", "Company"));
        String skills = String.valueOf(params.getOrDefault("skills", ""));
        String experience = String.valueOf(params.getOrDefault("experience", "Fresher / Student"));
        String tone = String.valueOf(params.getOrDefault("tone", "Professional"));
        String focus = String.valueOf(params.getOrDefault("focus", "Technical Skills"));
        String targetCareer = String.valueOf(params.getOrDefault("targetCareer", jobTitle));
        String jobDescription = String.valueOf(params.getOrDefault("jobDescription", ""));
        String projects = String.valueOf(params.getOrDefault("projects", ""));

        String prompt = String.format("""
            Write a tailored, ATS-optimized cover letter. Do NOT invent fake jobs or metrics not given.
            Candidate Name: %s
            Target Role: %s at %s
            Career Track: %s
            Experience Level: %s
            Verified Skills: %s
            Portfolio Projects: %s
            Tone: %s
            Key Focus Area: %s
            Job Description Snippet: %s

            Return strictly a JSON object:
            {
              "coverLetter": "Full formatted cover letter text...",
              "atsMatchScore": 85,
              "matchedKeywords": ["keyword1", "keyword2"],
              "missingKeywords": ["keyword3"],
              "highlights": ["Tip 1", "Tip 2"]
            }
            """, name, jobTitle, company, targetCareer, experience, skills, projects, tone, focus,
                jobDescription.length() > 1500 ? jobDescription.substring(0, 1500) : jobDescription);

        try {
            String rawJson = callGemini(prompt);
            Map<String, Object> result = objectMapper.readValue(rawJson, Map.class);
            result.put("provider", "REAL_GEMINI");
            return result;
        } catch (Exception e) {
            logger.warn("Failed Gemini cover letter ({}), using fallback", e.getMessage());
            return new FallbackAIService().generateCoverLetter(params);
        }
    }
}
