package com.skillforge.ai;

import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.entity.ResearchPaperAnalysis;
import java.util.List;
import java.util.Map;

public interface AIService {
    ResumeAnalysisResultDto analyzeResume(String text, String targetCareer);
    
    List<ProjectRecommendationDto> recommendProjects(String targetCareer, List<String> currentSkills, List<String> skillGaps);
    
    List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type);

    default List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type, Map<String, Object> context) {
        return generateInterviewQuestions(targetRole, difficulty, type);
    }
    
    Map<String, Object> evaluateInterviewAnswer(String question, String answer);

    default Map<String, Object> evaluateInterviewAnswer(String question, String answer, String expectedPoints, String targetRole, String difficulty) {
        return evaluateInterviewAnswer(question, answer);
    }
    
    ResearchPaperAnalysis analyzeResearchPaper(String text);

    Map<String, String> analyzeSkillGap(String targetCareer, String skillName, String studentProficiency, String requiredProficiency);

    List<Map<String, Object>> generateLearningRoadmap(String targetCareer, List<String> currentSkills, List<String> skillGaps);

    Map<String, String> generateNextBestAction(String targetCareer, Integer readinessScore, List<String> topGaps, List<String> activeProjects);

    Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills);

    default Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history) {
        return askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills);
    }

    default Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history, Map<String, Object> studentContext) {
        return askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills, history);
    }

    Map<String, Object> askPaperQuestion(String paperText, String question);

    Map<String, String> explainPaperText(String paperText, String selectedText, String mode);

    List<Map<String, String>> generatePaperFlashcards(String paperText);

    List<Map<String, Object>> generatePaperKnowledgeCheck(String paperText);

    Map<String, Object> enhanceBulletPoint(String bulletText, String targetCareer);

    Map<String, String> generateRepositoryReadme(String repoName, String description, String languages);

    Map<String, String> compareResearchPapers(String paper1Text, String paper2Text);

    Map<String, Object> generateDeveloperPersona(String username, int totalRepos, int stars, Map<String, Integer> languages);

    Map<String, Object> auditRepository(String repoName, String description, String language, int qualityScore);

    Map<String, String> generateRecruiterPitch(String username, String targetRole, String tone, List<String> topRepos, List<String> topLanguages);

    List<Map<String, Object>> generateSkillDiagnosticQuiz(String skillName, String targetCareer);

    default Map<String, Object> generateCoverLetter(Map<String, Object> params) {
        return java.util.Collections.emptyMap();
    }
}
