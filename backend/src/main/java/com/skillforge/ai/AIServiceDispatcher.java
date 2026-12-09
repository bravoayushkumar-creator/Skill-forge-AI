package com.skillforge.ai;

import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.entity.ResearchPaperAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
@Primary
public class AIServiceDispatcher implements AIService {

    private static final Logger logger = LoggerFactory.getLogger(AIServiceDispatcher.class);

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Autowired
    @Qualifier("geminiAIService")
    private AIService geminiAIService;

    @Autowired
    @Qualifier("fallbackAIService")
    private AIService fallbackAIService;

    public boolean isApiKeyConfigured() {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            return true;
        }
        String envKey = System.getenv("GEMINI_API_KEY");
        if (envKey != null && !envKey.trim().isEmpty()) {
            return true;
        }
        envKey = System.getenv("AI_API_KEY");
        return envKey != null && !envKey.trim().isEmpty();
    }

    public String getActiveProviderName() {
        return isApiKeyConfigured() ? "REAL_GEMINI" : "FALLBACK";
    }

    @Override
    public ResumeAnalysisResultDto analyzeResume(String text, String targetCareer) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Executing AI Resume Analysis via Gemini API...");
                return geminiAIService.analyzeResume(text, targetCareer);
            } catch (Exception e) {
                logger.warn("Gemini Resume Analysis failed; falling back to local engine. Error: {}", e.getMessage());
            }
        } else {
            logger.info("GEMINI_API_KEY not configured. Using Fallback Engine for Resume Analysis.");
        }
        return fallbackAIService.analyzeResume(text, targetCareer);
    }

    @Override
    public List<ProjectRecommendationDto> recommendProjects(String targetCareer, List<String> currentSkills, List<String> skillGaps) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Project Recommendations via Gemini API...");
                return geminiAIService.recommendProjects(targetCareer, currentSkills, skillGaps);
            } catch (Exception e) {
                logger.warn("Gemini Project Recommendations failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.recommendProjects(targetCareer, currentSkills, skillGaps);
    }

    @Override
    public List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Mock Questions via Gemini API...");
                return geminiAIService.generateInterviewQuestions(targetRole, difficulty, type);
            } catch (Exception e) {
                logger.warn("Gemini Interview Generation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateInterviewQuestions(targetRole, difficulty, type);
    }

    @Override
    public List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type, Map<String, Object> context) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Context-Aware Mock Questions via Gemini API...");
                return geminiAIService.generateInterviewQuestions(targetRole, difficulty, type, context);
            } catch (Exception e) {
                logger.warn("Gemini Interview Generation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateInterviewQuestions(targetRole, difficulty, type, context);
    }

    @Override
    public Map<String, Object> evaluateInterviewAnswer(String question, String answer) {
        return evaluateInterviewAnswer(question, answer, null, null, null);
    }

    @Override
    public Map<String, Object> evaluateInterviewAnswer(String question, String answer, String expectedPoints, String targetRole, String difficulty) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Evaluating Interview Answer via Gemini API...");
                return geminiAIService.evaluateInterviewAnswer(question, answer, expectedPoints, targetRole, difficulty);
            } catch (Exception e) {
                logger.warn("Gemini Interview Evaluation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.evaluateInterviewAnswer(question, answer, expectedPoints, targetRole, difficulty);
    }

    @Override
    public ResearchPaperAnalysis analyzeResearchPaper(String text) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Analyzing Research Paper via Gemini API...");
                return geminiAIService.analyzeResearchPaper(text);
            } catch (Exception e) {
                logger.warn("Gemini Research Paper Analysis failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.analyzeResearchPaper(text);
    }

    @Override
    public Map<String, String> analyzeSkillGap(String targetCareer, String skillName, String studentProficiency, String requiredProficiency) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Analyzing Skill Gap via Gemini API...");
                return geminiAIService.analyzeSkillGap(targetCareer, skillName, studentProficiency, requiredProficiency);
            } catch (Exception e) {
                logger.warn("Gemini Skill Gap Analysis failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.analyzeSkillGap(targetCareer, skillName, studentProficiency, requiredProficiency);
    }

    @Override
    public List<Map<String, Object>> generateLearningRoadmap(String targetCareer, List<String> currentSkills, List<String> skillGaps) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Learning Roadmap via Gemini API...");
                return geminiAIService.generateLearningRoadmap(targetCareer, currentSkills, skillGaps);
            } catch (Exception e) {
                logger.warn("Gemini Learning Roadmap Generation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateLearningRoadmap(targetCareer, currentSkills, skillGaps);
    }

    @Override
    public Map<String, String> generateNextBestAction(String targetCareer, Integer readinessScore, List<String> topGaps, List<String> activeProjects) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Next Best Action via Gemini API...");
                return geminiAIService.generateNextBestAction(targetCareer, readinessScore, topGaps, activeProjects);
            } catch (Exception e) {
                logger.warn("Gemini Next Best Action Generation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateNextBestAction(targetCareer, readinessScore, topGaps, activeProjects);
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
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history, Map<String, Object> studentContext) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Executing AI Assistant chat query via Gemini API...");
                return geminiAIService.askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills, history, studentContext);
            } catch (Exception e) {
                logger.warn("Gemini AI Assistant failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills, history, studentContext);
    }

    @Override
    public Map<String, Object> askPaperQuestion(String paperText, String question) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Asking Paper Q&A via Gemini API...");
                return geminiAIService.askPaperQuestion(paperText, question);
            } catch (Exception e) {
                logger.warn("Gemini Paper Q&A failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.askPaperQuestion(paperText, question);
    }

    @Override
    public Map<String, String> explainPaperText(String paperText, String selectedText, String mode) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Explaining Paper Text via Gemini API...");
                return geminiAIService.explainPaperText(paperText, selectedText, mode);
            } catch (Exception e) {
                logger.warn("Gemini Explain Paper Text failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.explainPaperText(paperText, selectedText, mode);
    }

    @Override
    public List<Map<String, String>> generatePaperFlashcards(String paperText) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Paper Flashcards via Gemini API...");
                return geminiAIService.generatePaperFlashcards(paperText);
            } catch (Exception e) {
                logger.warn("Gemini Flashcards Generation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generatePaperFlashcards(paperText);
    }

    @Override
    public List<Map<String, Object>> generatePaperKnowledgeCheck(String paperText) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Paper Knowledge Check via Gemini API...");
                return geminiAIService.generatePaperKnowledgeCheck(paperText);
            } catch (Exception e) {
                logger.warn("Gemini Knowledge Check Generation failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generatePaperKnowledgeCheck(paperText);
    }

    @Override
    public Map<String, String> compareResearchPapers(String paper1Text, String paper2Text) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Comparing Research Papers via Gemini API...");
                return geminiAIService.compareResearchPapers(paper1Text, paper2Text);
            } catch (Exception e) {
                logger.warn("Gemini Paper Comparison failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.compareResearchPapers(paper1Text, paper2Text);
    }

    @Override
    public Map<String, Object> enhanceBulletPoint(String bulletText, String targetCareer) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Enhancing Resume Bullet Point via Gemini API...");
                return geminiAIService.enhanceBulletPoint(bulletText, targetCareer);
            } catch (Exception e) {
                logger.warn("Gemini Bullet Enhancer failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.enhanceBulletPoint(bulletText, targetCareer);
    }

    @Override
    public Map<String, String> generateRepositoryReadme(String repoName, String description, String languages) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating AI README for Repository via Gemini API...");
                return geminiAIService.generateRepositoryReadme(repoName, description, languages);
            } catch (Exception e) {
                logger.warn("Gemini README Generator failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateRepositoryReadme(repoName, description, languages);
    }

    @Override
    public Map<String, Object> generateDeveloperPersona(String username, int totalRepos, int stars, Map<String, Integer> languages) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating AI Developer Persona via Gemini API...");
                return geminiAIService.generateDeveloperPersona(username, totalRepos, stars, languages);
            } catch (Exception e) {
                logger.warn("Gemini Developer Persona failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateDeveloperPersona(username, totalRepos, stars, languages);
    }

    @Override
    public Map<String, Object> auditRepository(String repoName, String description, String language, int qualityScore) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Auditing Repository via Gemini API...");
                return geminiAIService.auditRepository(repoName, description, language, qualityScore);
            } catch (Exception e) {
                logger.warn("Gemini Repo Audit failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.auditRepository(repoName, description, language, qualityScore);
    }

    @Override
    public Map<String, String> generateRecruiterPitch(String username, String targetRole, String tone, List<String> topRepos, List<String> topLanguages) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Recruiter Email Pitch via Gemini API...");
                return geminiAIService.generateRecruiterPitch(username, targetRole, tone, topRepos, topLanguages);
            } catch (Exception e) {
                logger.warn("Gemini Recruiter Pitch failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateRecruiterPitch(username, targetRole, tone, topRepos, topLanguages);
    }

    @Override
    public List<Map<String, Object>> generateSkillDiagnosticQuiz(String skillName, String targetCareer) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Skill Diagnostic Micro-Quiz via Gemini API...");
                return geminiAIService.generateSkillDiagnosticQuiz(skillName, targetCareer);
            } catch (Exception e) {
                logger.warn("Gemini Diagnostic Quiz failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateSkillDiagnosticQuiz(skillName, targetCareer);
    }

    @Override
    public Map<String, Object> generateCoverLetter(Map<String, Object> params) {
        if (isApiKeyConfigured()) {
            try {
                logger.info("Generating Cover Letter via Gemini API...");
                return geminiAIService.generateCoverLetter(params);
            } catch (Exception e) {
                logger.warn("Gemini Cover Letter failed; falling back. Error: {}", e.getMessage());
            }
        }
        return fallbackAIService.generateCoverLetter(params);
    }
}
