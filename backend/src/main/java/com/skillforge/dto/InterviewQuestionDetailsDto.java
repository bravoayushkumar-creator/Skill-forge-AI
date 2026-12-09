package com.skillforge.dto;

import java.util.List;

public class InterviewQuestionDetailsDto {
    private Long questionId;
    private String questionText;
    private String category;
    private String difficulty;
    private String relatedSkill;
    private String expectedPoints;
    private String evaluationCriteria;
    private String studentAnswer;
    private String aiFeedback;
    private Integer score;
    private Integer technicalAccuracy;
    private Integer completeness;
    private Integer relevance;
    private Integer communication;
    private Integer clarity;
    private String strengths;
    private String weaknesses;
    private String improvementSuggestions;
    private List<String> coveredPoints;
    private List<String> missingPoints;
    private String idealAnswer;

    public InterviewQuestionDetailsDto() {}

    public InterviewQuestionDetailsDto(Long questionId, String questionText, String category, String difficulty,
                                      String relatedSkill, String expectedPoints, String evaluationCriteria,
                                      String studentAnswer, String aiFeedback, Integer score, Integer technicalAccuracy,
                                      Integer completeness, Integer relevance, Integer communication, Integer clarity,
                                      String strengths, String weaknesses, String improvementSuggestions,
                                      List<String> coveredPoints, List<String> missingPoints, String idealAnswer) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.category = category;
        this.difficulty = difficulty;
        this.relatedSkill = relatedSkill;
        this.expectedPoints = expectedPoints;
        this.evaluationCriteria = evaluationCriteria;
        this.studentAnswer = studentAnswer;
        this.aiFeedback = aiFeedback;
        this.score = score;
        this.technicalAccuracy = technicalAccuracy;
        this.completeness = completeness;
        this.relevance = relevance;
        this.communication = communication;
        this.clarity = clarity;
        this.strengths = strengths;
        this.weaknesses = weaknesses;
        this.improvementSuggestions = improvementSuggestions;
        this.coveredPoints = coveredPoints;
        this.missingPoints = missingPoints;
        this.idealAnswer = idealAnswer;
    }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getRelatedSkill() { return relatedSkill; }
    public void setRelatedSkill(String relatedSkill) { this.relatedSkill = relatedSkill; }

    public String getExpectedPoints() { return expectedPoints; }
    public void setExpectedPoints(String expectedPoints) { this.expectedPoints = expectedPoints; }

    public String getEvaluationCriteria() { return evaluationCriteria; }
    public void setEvaluationCriteria(String evaluationCriteria) { this.evaluationCriteria = evaluationCriteria; }

    public String getStudentAnswer() { return studentAnswer; }
    public void setStudentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; }

    public String getAiFeedback() { return aiFeedback; }
    public void setAiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public Integer getTechnicalAccuracy() { return technicalAccuracy; }
    public void setTechnicalAccuracy(Integer technicalAccuracy) { this.technicalAccuracy = technicalAccuracy; }

    public Integer getCompleteness() { return completeness; }
    public void setCompleteness(Integer completeness) { this.completeness = completeness; }

    public Integer getRelevance() { return relevance; }
    public void setRelevance(Integer relevance) { this.relevance = relevance; }

    public Integer getCommunication() { return communication; }
    public void setCommunication(Integer communication) { this.communication = communication; }

    public Integer getClarity() { return clarity; }
    public void setClarity(Integer clarity) { this.clarity = clarity; }

    public String getStrengths() { return strengths; }
    public void setStrengths(String strengths) { this.strengths = strengths; }

    public String getWeaknesses() { return weaknesses; }
    public void setWeaknesses(String weaknesses) { this.weaknesses = weaknesses; }

    public String getImprovementSuggestions() { return improvementSuggestions; }
    public void setImprovementSuggestions(String improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; }

    public List<String> getCoveredPoints() { return coveredPoints; }
    public void setCoveredPoints(List<String> coveredPoints) { this.coveredPoints = coveredPoints; }

    public List<String> getMissingPoints() { return missingPoints; }
    public void setMissingPoints(List<String> missingPoints) { this.missingPoints = missingPoints; }

    public String getIdealAnswer() { return idealAnswer; }
    public void setIdealAnswer(String idealAnswer) { this.idealAnswer = idealAnswer; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long questionId;
        private String questionText;
        private String category;
        private String difficulty;
        private String relatedSkill;
        private String expectedPoints;
        private String evaluationCriteria;
        private String studentAnswer;
        private String aiFeedback;
        private Integer score;
        private Integer technicalAccuracy;
        private Integer completeness;
        private Integer relevance;
        private Integer communication;
        private Integer clarity;
        private String strengths;
        private String weaknesses;
        private String improvementSuggestions;
        private List<String> coveredPoints;
        private List<String> missingPoints;
        private String idealAnswer;

        public Builder questionId(Long questionId) { this.questionId = questionId; return this; }
        public Builder questionText(String questionText) { this.questionText = questionText; return this; }
        public Builder category(String category) { this.category = category; return this; }
        public Builder difficulty(String difficulty) { this.difficulty = difficulty; return this; }
        public Builder relatedSkill(String relatedSkill) { this.relatedSkill = relatedSkill; return this; }
        public Builder expectedPoints(String expectedPoints) { this.expectedPoints = expectedPoints; return this; }
        public Builder evaluationCriteria(String evaluationCriteria) { this.evaluationCriteria = evaluationCriteria; return this; }
        public Builder studentAnswer(String studentAnswer) { this.studentAnswer = studentAnswer; return this; }
        public Builder aiFeedback(String aiFeedback) { this.aiFeedback = aiFeedback; return this; }
        public Builder score(Integer score) { this.score = score; return this; }
        public Builder technicalAccuracy(Integer technicalAccuracy) { this.technicalAccuracy = technicalAccuracy; return this; }
        public Builder completeness(Integer completeness) { this.completeness = completeness; return this; }
        public Builder relevance(Integer relevance) { this.relevance = relevance; return this; }
        public Builder communication(Integer communication) { this.communication = communication; return this; }
        public Builder clarity(Integer clarity) { this.clarity = clarity; return this; }
        public Builder strengths(String strengths) { this.strengths = strengths; return this; }
        public Builder weaknesses(String weaknesses) { this.weaknesses = weaknesses; return this; }
        public Builder improvementSuggestions(String improvementSuggestions) { this.improvementSuggestions = improvementSuggestions; return this; }
        public Builder coveredPoints(List<String> coveredPoints) { this.coveredPoints = coveredPoints; return this; }
        public Builder missingPoints(List<String> missingPoints) { this.missingPoints = missingPoints; return this; }
        public Builder idealAnswer(String idealAnswer) { this.idealAnswer = idealAnswer; return this; }

        public InterviewQuestionDetailsDto build() {
            return new InterviewQuestionDetailsDto(questionId, questionText, category, difficulty, relatedSkill,
                    expectedPoints, evaluationCriteria, studentAnswer, aiFeedback, score, technicalAccuracy,
                    completeness, relevance, communication, clarity, strengths, weaknesses, improvementSuggestions,
                    coveredPoints, missingPoints, idealAnswer);
        }
    }
}
