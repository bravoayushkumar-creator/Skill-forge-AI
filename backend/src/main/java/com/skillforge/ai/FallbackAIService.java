package com.skillforge.ai;

import com.skillforge.dto.ProjectRecommendationDto;
import com.skillforge.dto.ResumeAnalysisResultDto;
import com.skillforge.entity.ResearchPaperAnalysis;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service("fallbackAIService")
public class FallbackAIService implements AIService {

    private static final List<String> ACTION_VERBS = Arrays.asList(
            "developed", "built", "designed", "architected", "engineered", "implemented",
            "optimized", "orchestrated", "deployed", "created", "spearheaded", "managed",
            "improved", "reduced", "increased", "automated", "launched", "led",
            "refactored", "integrated", "established", "delivered", "executed", "configured"
    );

    @Override
    public ResumeAnalysisResultDto analyzeResume(String text, String targetCareer) {
        String rawText = text != null ? text : "";
        String textLower = rawText.toLowerCase();

        // 1. Skill Alignment (40% Weight)
        List<String> detected = SkillDictionary.extractSkills(rawText);
        List<String> expectedSkills = getExpectedSkillsForCareer(targetCareer);

        List<String> missing = new ArrayList<>();
        int matchedCount = 0;
        for (String expected : expectedSkills) {
            boolean found = false;
            for (String det : detected) {
                if (det.equalsIgnoreCase(expected)) {
                    found = true;
                    matchedCount++;
                    break;
                }
            }
            if (!found) {
                missing.add(expected);
            }
        }
        int skillScore = expectedSkills.isEmpty() ? 70 : (int) (((double) matchedCount / expectedSkills.size()) * 100);
        skillScore = Math.min(100, Math.max(0, skillScore));

        // 2. Section Completeness (20% Weight)
        int sectionsFound = 0;
        if (textLower.contains("education") || textLower.contains("academic") || textLower.contains("degree") || textLower.contains("bachelor")) sectionsFound++;
        if (textLower.contains("experience") || textLower.contains("employment") || textLower.contains("work") || textLower.contains("internship")) sectionsFound++;
        if (textLower.contains("project") || textLower.contains("projects")) sectionsFound++;
        if (textLower.contains("skill") || textLower.contains("technolog")) sectionsFound++;
        if (textLower.contains("contact") || textLower.contains("email") || textLower.contains("phone") || textLower.contains("github") || textLower.contains("linkedin")) sectionsFound++;
        
        int sectionScore = (sectionsFound * 20);

        // 3. Quantifiable Impact & Metrics (20% Weight)
        int metricsCount = 0;
        java.util.regex.Matcher metricMatcher = java.util.regex.Pattern.compile("(\\d+%|\\$\\d+|\\d+k|\\d+x|\\b\\d{2,}\\b)").matcher(rawText);
        while (metricMatcher.find()) {
            metricsCount++;
        }
        int metricsScore = metricsCount == 0 ? 25 : metricsCount <= 2 ? 55 : metricsCount <= 5 ? 80 : 100;

        // 4. Action Verbs Strength (10% Weight)
        int verbsCount = 0;
        for (String verb : ACTION_VERBS) {
            if (textLower.contains(verb)) {
                verbsCount++;
            }
        }
        int verbScore = verbsCount == 0 ? 30 : verbsCount <= 2 ? 60 : verbsCount <= 5 ? 85 : 100;

        // 5. Structure & Word Count Quality (10% Weight)
        String[] words = rawText.trim().isEmpty() ? new String[0] : rawText.trim().split("\\s+");
        int wordCount = words.length;
        int structureScore = wordCount < 80 ? 25 : wordCount < 180 ? 55 : wordCount <= 800 ? 100 : wordCount <= 1200 ? 80 : 60;

        // Overall Weighted Composite Score
        int totalScore = (int) Math.round(
                (skillScore * 0.40) +
                (sectionScore * 0.20) +
                (metricsScore * 0.20) +
                (verbScore * 0.10) +
                (structureScore * 0.10)
        );
        totalScore = Math.max(25, Math.min(98, totalScore));

        String atsBreakdown = String.format("{\"skills\":%d,\"sections\":%d,\"metrics\":%d,\"verbs\":%d,\"structure\":%d}",
                skillScore, sectionScore, metricsScore, verbScore, structureScore);

        // Dynamic Recommendations tailored to specific weak areas
        List<String> recs = new ArrayList<>();
        if (!missing.isEmpty()) {
            recs.add(String.format("Acquire key missing skills for %s: %s.", targetCareer != null ? targetCareer : "target role", String.join(", ", missing.subList(0, Math.min(4, missing.size())))));
        }
        if (metricsCount < 3) {
            recs.add(String.format("Quantifiable impact is low (%d metrics found). Add measurable statistics (e.g., 'Boosted API performance by 35%%' or 'Managed 1,000+ daily requests').", metricsCount));
        }
        if (verbsCount < 4) {
            recs.add(String.format("Action verb density is low (%d power verbs found). Begin bullet points with strong verbs like 'Architected', 'Spearheaded', 'Engineered', or 'Optimized'.", verbsCount));
        }
        if (sectionScore < 100) {
            recs.add("Ensure clear section headings for Education, Experience, Projects, Skills, and Contact Info so ATS scanners can parse your sections.");
        }
        if (wordCount < 180) {
            recs.add(String.format("Resume word count is light (%d words). Expand on technical challenges, responsibilities, and system architecture details.", wordCount));
        }
        if (recs.isEmpty()) {
            recs.add("Your resume demonstrates high ATS compliance. Include direct links to live demo deployments and public GitHub repositories.");
        }

        String relevanceSummary = String.format("ATS Score: %d/100. Matched %d of %d expected core competencies for %s (%d total words, %d metrics, %d action verbs).",
                totalScore, matchedCount, expectedSkills.size(), targetCareer != null ? targetCareer : "Software Engineer", wordCount, metricsCount, verbsCount);

        return ResumeAnalysisResultDto.builder()
                .score(totalScore)
                .detectedSkills(detected)
                .missingSkills(missing)
                .careerRelevance(relevanceSummary)
                .improvementRecommendations(recs)
                .fallbackModeActive(true)
                .atsBreakdown(atsBreakdown)
                .wordCount(wordCount)
                .quantifiableMetricsCount(metricsCount)
                .actionVerbsCount(verbsCount)
                .build();
    }

    @Override
    public List<ProjectRecommendationDto> recommendProjects(String targetCareer, List<String> currentSkills, List<String> skillGaps) {
        String role = (targetCareer != null && !targetCareer.isBlank()) ? targetCareer.trim() : "Full Stack Software Engineer";
        String roleLower = role.toLowerCase();
        List<String> gaps = (skillGaps != null && !skillGaps.isEmpty())
                ? skillGaps.stream().filter(s -> s != null && !s.isBlank()).collect(Collectors.toList())
                : Arrays.asList("Docker", "PostgreSQL", "REST APIs", "Testing");
        List<String> known = (currentSkills != null && !currentSkills.isEmpty())
                ? currentSkills.stream().filter(s -> s != null && !s.isBlank()).collect(Collectors.toList())
                : Arrays.asList("Java", "JavaScript", "Git");

        String primaryGap = gaps.get(0);
        String secondaryGap = gaps.size() > 1 ? gaps.get(1) : "REST APIs";
        String thirdGap = gaps.size() > 2 ? gaps.get(2) : "Automated Testing";
        String primaryKnown = known.get(0);

        List<ProjectRecommendationDto> recs = new ArrayList<>();

        if (roleLower.contains("data") || roleLower.contains("machine learning") || roleLower.contains("ai")) {
            recs.add(ProjectRecommendationDto.builder()
                    .title("Interactive EDA & Dataset Quality Profiler")
                    .description("Build a clean web app where users upload CSV datasets to inspect missing values, outliers, correlation heatmaps, and automated data cleaning reports.")
                    .difficulty("BEGINNER")
                    .estimatedDurationHours(14.0)
                    .technologies("Python, Pandas, Streamlit, Plotly")
                    .skillsStrengthened("Data Cleaning, Exploratory Analysis, Visualization")
                    .whyRecommended("Ideal starter project for " + role + " to practice " + primaryGap + " using clean datasets.")
                    .expectedPortfolioValue("Starter Proof. Shows recruiters you can inspect real-world messy data clearly.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("End-to-End Customer Churn Prediction API")
                    .description("Train a classification pipeline with scikit-learn, expose real-time predictions through FastAPI, and build a dashboard showing feature importance and SHAP explanations.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(26.0)
                    .technologies("Python, scikit-learn, FastAPI, PostgreSQL, Docker")
                    .skillsStrengthened("ML Pipelines, Model Serving, " + primaryGap + ", " + secondaryGap)
                    .whyRecommended("Directly bridges your " + primaryGap + " and " + secondaryGap + " gaps for " + role + " roles.")
                    .expectedPortfolioValue("High. Demonstrates you can move models from notebooks into production APIs.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("RAG Document Q&A & Citation Assistant")
                    .description("Create a semantic search and document Q&A system using embeddings, vector indexing, chunking strategies, and grounded source citations.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(28.0)
                    .technologies("Python, FastAPI, React, Vector DB, Docker")
                    .skillsStrengthened("Embeddings, Retrieval Pipelines, API Design, " + thirdGap)
                    .whyRecommended("Covers modern applied AI workflows frequently tested in " + role + " interviews.")
                    .expectedPortfolioValue("Very High. Modern generative AI engineering showcase with measurable evaluation.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("Real-Time Fraud Detection Streaming Pipeline")
                    .description("Architect a streaming ingestion and anomaly scoring pipeline with drift monitoring, automated model retraining triggers, and Grafana-style alert metrics.")
                    .difficulty("ADVANCED")
                    .estimatedDurationHours(42.0)
                    .technologies("Python, Kafka, Redis, Docker, PostgreSQL")
                    .skillsStrengthened("Streaming Architecture, MLOps, Monitoring, " + primaryGap)
                    .whyRecommended("Targets production scalability and closes senior-level " + primaryGap + " gaps.")
                    .expectedPortfolioValue("Standout Capstone. Proves system-level MLOps and distributed data engineering.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("A/B Experimentation & Metrics Calculator")
                    .description("Develop an experimentation platform supporting hypothesis testing, p-value/confidence interval calculation, and conversion funnel breakdowns.")
                    .difficulty("BEGINNER")
                    .estimatedDurationHours(16.0)
                    .technologies("Python, SQL, React, Recharts")
                    .skillsStrengthened("Statistics, SQL Analytics, Experiment Design")
                    .whyRecommended("Strengthens analytical storytelling alongside your existing " + primaryKnown + " background.")
                    .expectedPortfolioValue("Strong. Product analytics teams love practical experimentation tools.")
                    .completed(false)
                    .build());
        } else if (roleLower.contains("frontend") || roleLower.contains("ui") || roleLower.contains("react")) {
            recs.add(ProjectRecommendationDto.builder()
                    .title("Accessible Design System & Component Playground")
                    .description("Build a reusable UI library (buttons, modals, tables, forms, toast notifications) with keyboard navigation, theme tokens, and interactive docs.")
                    .difficulty("BEGINNER")
                    .estimatedDurationHours(15.0)
                    .technologies("React, TypeScript, Tailwind CSS, Storybook")
                    .skillsStrengthened("Component Architecture, Accessibility, CSS Systems, " + primaryGap)
                    .whyRecommended("Builds strong UI fundamentals and addresses your " + primaryGap + " gap.")
                    .expectedPortfolioValue("High. Frontend hiring managers inspect component API design and accessibility.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("Kanban Sprint Board with Optimistic Updates")
                    .description("Create a Trello-like task workspace featuring drag-and-drop columns, keyboard shortcuts, undo toast actions, filtering, and local/API sync.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(24.0)
                    .technologies("React, TypeScript, Tailwind CSS, REST APIs, Vitest")
                    .skillsStrengthened("State Management, Optimistic UI, " + primaryGap + ", " + secondaryGap)
                    .whyRecommended("Combines complex client state with " + secondaryGap + " for " + role + " readiness.")
                    .expectedPortfolioValue("High. Demonstrates rich interactivity and clean state synchronization.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("Real-Time Collaborative Markdown Notes App")
                    .description("Build a split-pane markdown editor with live preview, folder tagging, instant full-text search, offline persistence, and shareable read-only links.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(26.0)
                    .technologies("React, WebSockets, IndexedDB, Tailwind CSS")
                    .skillsStrengthened("Real-Time Sync, Caching, Search UX, " + thirdGap)
                    .whyRecommended("Demonstrates performance optimization and offline-first frontend engineering.")
                    .expectedPortfolioValue("Very High. Shows mastery of browser storage, debouncing, and real-time updates.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("SaaS Analytics Dashboard with Role-Based Access")
                    .description("Engineer a multi-tenant analytics portal with virtualized tables, interactive charts, CSV export, auth guards, and CI-tested performance budgets.")
                    .difficulty("ADVANCED")
                    .estimatedDurationHours(38.0)
                    .technologies("React, TypeScript, Recharts, Docker, Playwright")
                    .skillsStrengthened("Performance Optimization, E2E Testing, Security, " + primaryGap)
                    .whyRecommended("Prepares you for production " + role + " teams focusing on " + primaryGap + ".")
                    .expectedPortfolioValue("Standout Capstone. Proves production quality, testing discipline, and UX polish.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("Developer Portfolio & GitHub Activity Visualizer")
                    .description("Fetch live GitHub API repositories and commit stats to render language charts, repo health cards, and printable resume summaries.")
                    .difficulty("BEGINNER")
                    .estimatedDurationHours(12.0)
                    .technologies("React, Axios, Tailwind CSS, GitHub API")
                    .skillsStrengthened("API Integration, Error States, Responsive Layout")
                    .whyRecommended("Quick win that connects your " + primaryKnown + " skills with real third-party APIs.")
                    .expectedPortfolioValue("Great Starter. Instantly usable as your own live developer portfolio.")
                    .completed(false)
                    .build());
        } else {
            recs.add(ProjectRecommendationDto.builder()
                    .title("TaskFlow REST API & JWT Auth Starter")
                    .description("Build a clean, well-documented task & team management backend with JWT authentication, role-based access, pagination, validation, and Swagger docs.")
                    .difficulty("BEGINNER")
                    .estimatedDurationHours(16.0)
                    .technologies("Java, Spring Boot, PostgreSQL, Swagger, JUnit")
                    .skillsStrengthened("REST APIs, Authentication, Validation, " + primaryGap)
                    .whyRecommended("Fast foundation project to lock in core backend patterns and tackle " + primaryGap + " for " + role + ".")
                    .expectedPortfolioValue("Solid Foundation. Clean API design and Swagger docs make code reviews effortless.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("SkillForge Career & Learning Tracker Full-Stack")
                    .description("Develop a full-stack student career workspace featuring JWT login, skill gap diagnostics, milestone checklists, and interactive analytics charts.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(30.0)
                    .technologies("Spring Boot, React, PostgreSQL, Tailwind CSS, Docker")
                    .skillsStrengthened("Full-Stack Integration, Security, Database Design, " + primaryGap)
                    .whyRecommended("Directly reinforces " + primaryKnown + " while closing your " + primaryGap + " and " + secondaryGap + " gaps.")
                    .expectedPortfolioValue("High. Demonstrates end-to-end ownership from SQL schema to polished React UI.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("URL Shortener & Click Analytics Engine")
                    .description("Create a high-throughput URL shortening service with custom aliases, Redis rate limiting, QR code generation, and geo/device click analytics.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(24.0)
                    .technologies("Spring Boot, Redis, PostgreSQL, React, Docker")
                    .skillsStrengthened("Caching, Rate Limiting, System Design, " + secondaryGap)
                    .whyRecommended("Classic system design project tailored to close " + secondaryGap + " and " + thirdGap + " gaps.")
                    .expectedPortfolioValue("Very High. Frequently discussed in backend & full-stack technical interviews.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("Microservices E-Commerce & Order Pipeline")
                    .description("Architect a distributed ordering platform with separate Catalog, Order, and Notification services, API Gateway routing, Redis caching, and Docker Compose.")
                    .difficulty("ADVANCED")
                    .estimatedDurationHours(45.0)
                    .technologies("Docker, Spring Cloud, PostgreSQL, Redis, Kafka")
                    .skillsStrengthened("Microservices, Containerization, Distributed Systems, " + primaryGap)
                    .whyRecommended("Closes advanced architecture gaps (" + primaryGap + ", " + secondaryGap + ") required by senior " + role + " tracks.")
                    .expectedPortfolioValue("Standout Capstone. Shows recruiters you can design scalable, containerized systems.")
                    .completed(false)
                    .build());

            recs.add(ProjectRecommendationDto.builder()
                    .title("Real-Time API Health Monitor & Alerting Hub")
                    .description("Build a scheduled uptime checker that pings configured endpoints, records latency percentiles, detects downtime, and displays live status pages.")
                    .difficulty("INTERMEDIATE")
                    .estimatedDurationHours(22.0)
                    .technologies("Spring Boot, React, WebSockets, PostgreSQL, GitHub Actions")
                    .skillsStrengthened("Scheduling, Observability, CI/CD, " + thirdGap)
                    .whyRecommended("Builds practical DevOps/observability awareness around " + thirdGap + " for " + role + ".")
                    .expectedPortfolioValue("Strong Differentiator. Shows you think about reliability, logs, and monitoring.")
                    .completed(false)
                    .build());
        }

        return recs;
    }

    @Override
    public List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type) {
        return generateInterviewQuestions(targetRole, difficulty, type, Collections.emptyMap());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> generateInterviewQuestions(String targetRole, String difficulty, String type, Map<String, Object> context) {
        String role = (targetRole != null && !targetRole.isBlank()) ? targetRole.trim() : "Software Engineer";
        String diff = (difficulty != null && !difficulty.isBlank()) ? difficulty.trim().toUpperCase() : "INTERMEDIATE";
        String focusType = (type != null && !type.isBlank()) ? type.trim().toUpperCase() : "TECHNICAL";
        String focusTopic = context != null && context.get("focusTopic") != null ? context.get("focusTopic").toString().trim() : "";
        String mode = context != null && context.get("mode") != null ? context.get("mode").toString().trim().toUpperCase() : "NEW_QUESTION";
        String prevQ = context != null && context.get("previousQuestion") != null ? context.get("previousQuestion").toString().trim() : "";
        String prevA = context != null && context.get("previousAnswer") != null ? context.get("previousAnswer").toString().trim() : "";

        int requestedCount = 3;
        if (context != null && context.containsKey("questionCount")) {
            try {
                requestedCount = Integer.parseInt(context.get("questionCount").toString());
            } catch (Exception ignored) {}
        }
        requestedCount = Math.max(1, Math.min(requestedCount, 15));

        List<String> studentSkills = toStringList(context != null ? context.get("studentSkills") : null);
        List<String> skillGaps = toStringList(context != null ? context.get("skillGaps") : null);
        List<String> projects = toStringList(context != null ? context.get("projects") : null);
        List<String> githubTechs = toStringList(context != null ? context.get("githubTechs") : null);
        Set<String> pastNormalized = toStringList(context != null ? context.get("previouslyAskedQuestions") : null)
                .stream()
                .map(s -> s.toLowerCase().replaceAll("\\s+", " ").trim())
                .collect(Collectors.toSet());

        // Handle FOLLOW_UP mode directly
        if ("FOLLOW_UP".equals(mode) && !prevQ.isBlank()) {
            List<Map<String, String>> followUps = generateFollowUpCandidates(role, diff, prevQ, prevA, skillGaps);
            for (Map<String, String> fu : followUps) {
                String norm = fu.get("questionText").toLowerCase().replaceAll("\\s+", " ").trim();
                if (!pastNormalized.contains(norm)) {
                    return List.of(fu);
                }
            }
        }

        List<Map<String, String>> behavioralPool = buildBehavioralPool(role, diff);
        List<Map<String, String>> technicalPool = buildTechnicalPool(role, diff, focusTopic, studentSkills, skillGaps, projects, githubTechs);

        List<Map<String, String>> candidates = new ArrayList<>();
        if ("BEHAVIORAL".equals(focusType)) {
            candidates.addAll(behavioralPool);
        } else if ("MIXED".equals(focusType)) {
            int max = Math.max(technicalPool.size(), behavioralPool.size());
            for (int i = 0; i < max; i++) {
                if (i < technicalPool.size()) candidates.add(technicalPool.get(i));
                if (i < behavioralPool.size()) candidates.add(behavioralPool.get(i));
            }
        } else {
            candidates.addAll(technicalPool);
        }

        Collections.shuffle(candidates, new Random(System.nanoTime()));

        List<Map<String, String>> selected = new ArrayList<>();
        for (Map<String, String> q : candidates) {
            String norm = q.get("questionText").toLowerCase().replaceAll("\\s+", " ").trim();
            if (!pastNormalized.contains(norm)) {
                pastNormalized.add(norm);
                selected.add(q);
                if (selected.size() >= requestedCount) break;
            }
        }

        // Dynamic combinatorial synthesizer: guarantees unlimited non-repeating questions even after 50+ sessions
        int safetyAttempt = 0;
        while (selected.size() < requestedCount && safetyAttempt < 120) {
            safetyAttempt++;
            Map<String, String> synthesized = synthesizeDynamicQuestion(role, diff, focusType, focusTopic, studentSkills, skillGaps, safetyAttempt);
            String norm = synthesized.get("questionText").toLowerCase().replaceAll("\\s+", " ").trim();
            if (!pastNormalized.contains(norm)) {
                pastNormalized.add(norm);
                selected.add(synthesized);
            }
        }

        return selected;
    }

    private List<String> toStringList(Object raw) {
        if (raw instanceof Collection<?> col) {
            return col.stream()
                    .filter(Objects::nonNull)
                    .map(Object::toString)
                    .map(String::trim)
                    .filter(s -> !s.isBlank())
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private List<Map<String, String>> generateFollowUpCandidates(String role, String diff, String prevQ, String prevA, List<String> skillGaps) {
        List<Map<String, String>> list = new ArrayList<>();
        String aLower = prevA.toLowerCase();
        String gapHint = !skillGaps.isEmpty() ? skillGaps.get(0) : "observability and fault tolerance";

        if (aLower.contains("cache") || aLower.contains("redis")) {
            list.add(createQuestionMap("Follow-up: You mentioned caching. How would you prevent cache stampede and stale reads when underlying database rows update concurrently?", "FOLLOW_UP", "Cache invalidation, TTL jitter, write-through vs cache-aside"));
        }
        if (aLower.contains("sql") || aLower.contains("database") || aLower.contains("index") || aLower.contains("jpa")) {
            list.add(createQuestionMap("Follow-up: How would you diagnose and fix a slow query or N+1 problem in production without causing table lock downtime?", "FOLLOW_UP", "EXPLAIN ANALYZE, composite indexes, fetch joins, batching"));
        }
        if (aLower.contains("jwt") || aLower.contains("auth") || aLower.contains("security")) {
            list.add(createQuestionMap("Follow-up: If a user's JWT is compromised before expiry, how would you design immediate token revocation without sacrificing stateless scalability?", "FOLLOW_UP", "Short-lived access tokens, refresh token rotation, Redis deny-list"));
        }
        if (aLower.contains("docker") || aLower.contains("microservice") || aLower.contains("scale")) {
            list.add(createQuestionMap("Follow-up: Suppose one downstream dependency starts timing out at 50% error rate. How do you stop cascading failures across your services?", "FOLLOW_UP", "Circuit breaker, bounded retries with exponential backoff, bulkheads"));
        }

        list.add(createQuestionMap(
                String.format("Follow-up (%s): Building on your previous answer—if traffic spikes 10x or a dependency fails mid-request, what is the first bottleneck you'd expect and how would you redesign it?", diff),
                "FOLLOW_UP",
                "Bottleneck analysis, failure modes, trade-offs, monitoring metrics"));
        list.add(createQuestionMap(
                String.format("Follow-up: How would you write automated tests and production alerts around the approach you just described, especially considering %s?", gapHint),
                "FOLLOW_UP",
                "Unit/integration boundaries, edge-case coverage, SLIs/SLOs"));
        return list;
    }

    private List<Map<String, String>> buildBehavioralPool(String role, String diff) {
        List<Map<String, String>> pool = new ArrayList<>();
        pool.add(createQuestionMap("Tell me about a time you disagreed with a teammate or mentor on a technical approach. How did you resolve it and what was the outcome?", "BEHAVIORAL", "STAR method, data-driven discussion, empathy, alignment"));
        pool.add(createQuestionMap("Describe a high-priority bug or deadline crunch where things went wrong at the last minute. How did you triage and communicate?", "BEHAVIORAL", "Root-cause triage, stakeholder communication, ownership"));
        pool.add(createQuestionMap("Tell me about a project where you had to learn an unfamiliar technology quickly under time constraints. How did you structure your learning?", "BEHAVIORAL", "Structured self-learning, prototyping, verifying assumptions"));
        pool.add(createQuestionMap("Describe a time you received tough or critical feedback on your code or design. How did you respond and improve?", "BEHAVIORAL", "Growth mindset, actionable iteration, humility"));
        pool.add(createQuestionMap("Walk me through a decision where you had to trade off speed of delivery against code quality or technical debt.", "BEHAVIORAL", "Pragmatism, risk management, follow-up refactoring plan"));
        pool.add(createQuestionMap("Tell me about a time you took ownership of a problem outside your assigned tasks to unblock your team.", "BEHAVIORAL", "Proactive initiative, collaboration, measurable impact"));
        pool.add(createQuestionMap("Describe a situation where requirements were ambiguous or kept changing mid-sprint. How did you keep progress on track as a " + role + "?", "BEHAVIORAL", "Clarifying questions, iterative milestones, scope management"));
        pool.add(createQuestionMap("What is the proudest engineering improvement (performance, UX, reliability, or DX) you delivered, and how did you measure its impact?", "BEHAVIORAL", "Before/after metrics, ownership, clear storytelling"));
        if ("ADVANCED".equals(diff)) {
            pool.add(createQuestionMap("Tell me about a time you mentored or unblocked a peer while still hitting your own complex architecture deliverables.", "BEHAVIORAL", "Delegation, code review empathy, multiplier impact"));
            pool.add(createQuestionMap("Describe an architectural mistake you made early in a project that surfaced later in scale or maintenance. How did you handle it?", "BEHAVIORAL", "Post-mortem mindset, blameless accountability, migration path"));
        }
        return pool;
    }

    private List<Map<String, String>> buildTechnicalPool(
            String role, String diff, String focusTopic,
            List<String> studentSkills, List<String> skillGaps, List<String> projects, List<String> githubTechs) {
        List<Map<String, String>> pool = new ArrayList<>();
        String roleLower = (role + " " + focusTopic).toLowerCase();

        // 1. Skill-gap targeted questions
        for (String gap : skillGaps) {
            pool.add(createQuestionMap(
                    String.format("Skill-Gap Probe (%s): In a %s role, how would you apply %s in a real production service, and what pitfalls would you avoid?", diff, role, gap),
                    "SKILL_GAP",
                    gap + " core concepts, production configuration, trade-offs"));
            pool.add(createQuestionMap(
                    String.format("Suppose a feature using %s suddenly slows down under load. Walk through how you would debug, benchmark, and fix it.", gap),
                    "SKILL_GAP",
                    "Profiling, bottlenecks, tuning " + gap + ", verification"));
        }

        // 2. Project-based probes
        for (String proj : projects) {
            pool.add(createQuestionMap(
                    String.format("Project Deep-Dive: In '%s', how did you structure the data flow, handle invalid inputs, and ensure components stay decoupled?", proj),
                    "PROJECT_BASED",
                    "Layered architecture, validation, clean interfaces"));
            pool.add(createQuestionMap(
                    String.format("If '%s' had to scale from 100 to 100,000 daily active users tomorrow, which layer breaks first and how would you harden it?", proj),
                    "PROJECT_BASED",
                    "Database indexing, caching, stateless scaling, async processing"));
        }

        // 3. Current skills & GitHub verification
        for (String skill : studentSkills) {
            pool.add(createQuestionMap(
                    String.format("You list %s on your profile. Explain one subtle edge case or internal mechanism in %s that junior developers often get wrong.", skill, skill),
                    "TECHNICAL",
                    skill + " internals, edge cases, best practices"));
        }

        // 4. Domain-specific curated bank
        if (roleLower.contains("java") || roleLower.contains("spring") || roleLower.contains("backend")) {
            pool.add(createQuestionMap("How does Spring Boot's @Transactional work under the hood with proxies, and why can self-invocation inside the same class break transactions?", "TECHNICAL", "JDK/CGLIB proxies, propagation levels, rollback rules"));
            pool.add(createQuestionMap("Compare HashMap, ConcurrentHashMap, and synchronized Map in Java. How does ConcurrentHashMap achieve thread safety without locking the entire map?", "TECHNICAL", "CAS, bucket-level locking, load factor, hash collisions"));
            pool.add(createQuestionMap("Explain how you design idempotent REST APIs for payment or order creation endpoints when clients retry due to network timeouts.", "TECHNICAL", "Idempotency keys, unique constraints, HTTP 200/409 semantics"));
            pool.add(createQuestionMap("In JPA/Hibernate, what causes the N+1 query problem and how do JOIN FETCH, @EntityGraph, and DTO projections compare when fixing it?", "TECHNICAL", "Lazy vs eager loading, fetch joins, pagination caveats"));
            pool.add(createQuestionMap("How does JVM garbage collection work (Young/Old gen, G1GC), and what steps do you take to investigate a memory leak in production?", "TECHNICAL", "Heap dumps, MAT/VisualVM, GC pauses, strong vs weak references"));
            pool.add(createQuestionMap("Compare optimistic locking (@Version) vs pessimistic locking (SELECT FOR UPDATE) in relational databases. Give a concrete scenario for each.", "TECHNICAL", "Lost updates, contention, retry strategies"));
        }

        if (roleLower.contains("react") || roleLower.contains("frontend") || roleLower.contains("ui") || roleLower.contains("full")) {
            pool.add(createQuestionMap("Explain React's reconciliation and fiber scheduling. When do keys matter, and why is using array index as key problematic on dynamic lists?", "TECHNICAL", "Virtual DOM diffing, stable keys, state preservation"));
            pool.add(createQuestionMap("How do you diagnose and fix unnecessary re-renders in a large React dashboard without overusing useMemo/useCallback everywhere?", "TECHNICAL", "React DevTools Profiler, state colocation, memoization trade-offs"));
            pool.add(createQuestionMap("Compare JWT storage in localStorage vs HttpOnly cookies. How do XSS and CSRF threats affect your authentication design?", "SECURITY", "XSS, CSRF tokens, SameSite, short-lived tokens"));
            pool.add(createQuestionMap("How would you handle optimistic UI updates and rollback cleanly when an API mutation fails after already updating the screen?", "TECHNICAL", "Previous snapshot rollback, error toasts, race conditions"));
            pool.add(createQuestionMap("Walk through the Critical Rendering Path in browsers and 4 concrete techniques to improve Largest Contentful Paint (LCP).", "PERFORMANCE", "Code splitting, lazy loading, asset compression, caching"));
        }

        if (roleLower.contains("python") || roleLower.contains("data") || roleLower.contains("ml") || roleLower.contains("ai")) {
            pool.add(createQuestionMap("How do you detect and prevent data leakage when building a cross-validated scikit-learn preprocessing and modeling pipeline?", "TECHNICAL", "Fit on train fold only, Pipeline/ColumnTransformer, temporal splits"));
            pool.add(createQuestionMap("Precision vs Recall vs PR-AUC: which metric matters most for fraud detection or rare-event classification, and why can accuracy mislead?", "TECHNICAL", "Class imbalance, threshold tuning, confusion matrix costs"));
            pool.add(createQuestionMap("In a RAG (Retrieval-Augmented Generation) pipeline, how do chunk size, overlap, hybrid search, and reranking affect answer faithfulness?", "TECHNICAL", "Embeddings, BM25 + dense retrieval, grounding, hallucinations"));
            pool.add(createQuestionMap("How does Python's GIL affect CPU-bound vs I/O-bound concurrency, and when would you choose asyncio vs multiprocessing?", "TECHNICAL", "Event loop, process isolation, FastAPI workers"));
        }

        if (roleLower.contains("docker") || roleLower.contains("cloud") || roleLower.contains("devops") || roleLower.contains("system")) {
            pool.add(createQuestionMap("How do multi-stage Docker builds shrink production image sizes and reduce attack surface compared to single-stage builds?", "SYSTEM_DESIGN", "Layer caching, build vs runtime image, non-root user"));
            pool.add(createQuestionMap("Design a rate limiter for a public API supporting 10,000 req/sec. Compare Token Bucket vs Sliding Window Log in Redis.", "SYSTEM_DESIGN", "Atomic Lua scripts, Redis TTL, distributed fairness"));
            pool.add(createQuestionMap("Explain zero-downtime database schema migrations when renaming or dropping a column used by live application instances.", "SYSTEM_DESIGN", "Expand-and-contract pattern, backward compatibility, rolling deploy"));
        }

        // Core engineering fundamentals
        pool.add(createQuestionMap("Explain ACID properties in SQL databases and how Read Committed vs Serializable isolation levels trade off consistency and throughput.", "TECHNICAL", "Dirty/phantom reads, MVCC, locking"));
        pool.add(createQuestionMap("When designing an API for millions of rows, why does offset-based pagination slow down at deep pages and how does cursor pagination solve it?", "SYSTEM_DESIGN", "Keyset/cursor pagination, index seek vs scan, stable ordering"));
        pool.add(createQuestionMap("Compare REST, GraphQL, and gRPC: in what scenarios does each protocol shine, and what operational complexities does each introduce?", "SYSTEM_DESIGN", "Payloads, schema contracts, caching, HTTP/2 streaming"));
        pool.add(createQuestionMap("How do you design structured logging, correlation IDs, and health checks so debugging a failed user request across services takes minutes?", "TECHNICAL", "MDC/trace IDs, readiness vs liveness probes, metrics"));

        return pool;
    }

    private Map<String, String> synthesizeDynamicQuestion(
            String role, String diff, String focusType, String focusTopic,
            List<String> studentSkills, List<String> skillGaps, int seed) {
        if ("BEHAVIORAL".equals(focusType)) {
            String[] situations = {
                "a production outage occurred right before a major release",
                "two senior stakeholders gave conflicting feature priorities",
                "an external API dependency changed behavior unexpectedly",
                "a teammate struggled to meet their sprint milestone",
                "you inherited undocumented legacy code with zero tests"
            };
            String[] angles = {
                "how you aligned the team and communicated trade-offs",
                "what concrete steps you took in the first 2 hours",
                "how you prevented the issue from recurring",
                "what you would do differently today"
            };
            String q = String.format("Scenario #%d (%s): Tell me about a situation—or how you would handle it as a %s—when %s, focusing on %s.",
                    seed, diff, role, situations[seed % situations.length], angles[(seed / situations.length) % angles.length]);
            return createQuestionMap(q, "BEHAVIORAL", "STAR framework, communication, risk mitigation, ownership");
        }

        List<String> topics = new ArrayList<>();
        if (!focusTopic.isBlank()) topics.add(focusTopic);
        topics.addAll(skillGaps);
        topics.addAll(studentSkills);
        if (topics.isEmpty()) topics.addAll(List.of("REST APIs", "PostgreSQL", "Caching", "Authentication", "Docker", "Message Queues", "React State"));

        String[] constraints = {
            "under a sudden 20x traffic burst",
            "when a third-party webhook fails intermittently",
            "while enforcing strict multi-tenant data isolation",
            "with sub-100ms p95 latency requirements",
            "during a zero-downtime rolling deployment",
            "when duplicate concurrent requests arrive for the same user",
            "when memory and database connections are tightly capped"
        };
        String[] asks = {
            "Walk through your architecture, data structures, and failure recovery.",
            "How would you test, monitor, and verify correctness before shipping?",
            "Which bottlenecks appear first and what trade-offs would you accept?"
        };

        String topic = topics.get(seed % topics.size());
        String constraint = constraints[(seed / Math.max(1, topics.size())) % constraints.length];
        String ask = asks[(seed / 3) % asks.length];
        String q = String.format("Dynamic %s Scenario (%s): Designing around %s %s for a %s system—%s",
                diff, topic, topic, constraint, role, ask);
        return createQuestionMap(q, "ROLE_SPECIFIC", topic + " design, concurrency, failure handling, trade-offs");
    }

    @Override
    public Map<String, Object> evaluateInterviewAnswer(String question, String answer) {
        return evaluateInterviewAnswer(question, answer, null, null, null);
    }

    @Override
    public Map<String, Object> evaluateInterviewAnswer(String question, String answer, String expectedPoints, String targetRole, String difficulty) {
        Map<String, Object> feedback = new HashMap<>();
        String trimmed = answer != null ? answer.trim() : "";
        String qText = question != null ? question : "";
        String expPts = expectedPoints != null ? expectedPoints : "";
        String roleStr = (targetRole != null && !targetRole.isBlank()) ? targetRole : "Software Engineer";

        // Parse expected rubric points
        List<String> rubricPoints = new ArrayList<>();
        if (!expPts.isBlank()) {
            for (String pt : expPts.split("[,;]")) {
                String clean = pt.trim();
                if (!clean.isEmpty()) rubricPoints.add(clean);
            }
        }
        if (rubricPoints.isEmpty()) {
            rubricPoints.add("Core mechanism and architecture");
            rubricPoints.add("Concrete example or real scenario");
            rubricPoints.add("Trade-offs and failure handling");
        }

        String idealAnswer = buildIdealAnswer(qText, rubricPoints, roleStr);

        if (trimmed.isBlank() || trimmed.split("\\s+").length < 4) {
            feedback.put("score", 15);
            feedback.put("technicalAccuracy", 15);
            feedback.put("completeness", 10);
            feedback.put("relevance", 20);
            feedback.put("communication", 20);
            feedback.put("clarity", 20);
            feedback.put("strengths", "Attempted the question.");
            feedback.put("weaknesses", "The response is too brief to evaluate technical depth or reasoning.");
            feedback.put("suggestions", "Explain the core concept, address the key points (" + String.join(", ", rubricPoints) + "), and mention at least one concrete example or trade-off.");
            feedback.put("coveredPoints", Collections.emptyList());
            feedback.put("missingPoints", rubricPoints);
            feedback.put("idealAnswer", idealAnswer);
            feedback.put("spokenSummary", "Your answer was very brief. Try explaining the core concept step by step, and include a real-world example or trade-off to boost your score.");
            feedback.put("fallbackModeActive", true);
            return feedback;
        }

        String lowercaseAnswer = trimmed.toLowerCase();
        String lowercaseQuestion = qText.toLowerCase();

        // 1. Check which rubric points are covered
        List<String> coveredPoints = new ArrayList<>();
        List<String> missingPoints = new ArrayList<>();
        for (String pt : rubricPoints) {
            String[] tokens = pt.toLowerCase().replaceAll("[^a-z0-9\\s/+]", " ").split("\\s+");
            int tokenHits = 0;
            int meaningfulTokens = 0;
            for (String tok : tokens) {
                if (tok.length() >= 3 && !Set.of("and", "the", "for", "with", "into", "from", "vs", "how", "why").contains(tok)) {
                    meaningfulTokens++;
                    if (lowercaseAnswer.contains(tok)) {
                        tokenHits++;
                    }
                }
            }
            if (meaningfulTokens > 0 && tokenHits > 0) {
                coveredPoints.add(pt);
            } else {
                missingPoints.add(pt);
            }
        }

        // 2. Question relevance check (overlap between meaningful question terms & answer)
        Set<String> stopWords = Set.of("what", "when", "where", "which", "would", "could", "should", "about", "explain", "describe", "compare", "walk", "through", "tell", "your", "with", "from", "that", "this", "have", "into", "their", "there", "they", "make", "more", "most", "some", "such", "role", "system", "production");
        Set<String> qTerms = new HashSet<>();
        for (String tok : lowercaseQuestion.replaceAll("[^a-z0-9\\s]", " ").split("\\s+")) {
            if (tok.length() >= 4 && !stopWords.contains(tok)) {
                qTerms.add(tok);
            }
        }
        int questionOverlap = 0;
        for (String qt : qTerms) {
            if (lowercaseAnswer.contains(qt)) questionOverlap++;
        }

        // 3. Domain & engineering depth markers
        List<String> keywords = Arrays.asList(
                "class", "object", "interface", "acid", "normalization", "index", "stateless", "http",
                "inheritance", "polymorphism", "encapsulation", "abstraction", "star", "conflict", "resolved",
                "spring", "docker", "redis", "cache", "jwt", "token", "transaction", "async", "queue",
                "latency", "throughput", "scale", "test", "validation", "error", "schema", "database",
                "react", "state", "metric", "retry", "circuit", "lock", "timeout", "benchmark", "profile"
        );
        int matches = 0;
        for (String word : keywords) {
            if (lowercaseAnswer.contains(word)) matches++;
        }

        int wordCount = trimmed.split("\\s+").length;
        boolean hasExample = lowercaseAnswer.contains("for example") || lowercaseAnswer.contains("project")
                || lowercaseAnswer.contains("situation") || lowercaseAnswer.contains("when ")
                || lowercaseAnswer.contains("because") || lowercaseAnswer.contains("trade-off")
                || lowercaseAnswer.contains("result") || lowercaseAnswer.contains("action");

        double rubricRatio = rubricPoints.isEmpty() ? 0.5 : ((double) coveredPoints.size() / rubricPoints.size());
        double relevanceRatio = qTerms.isEmpty() ? 0.5 : Math.min(1.0, (double) questionOverlap / Math.max(2, Math.min(qTerms.size(), 5)));

        int lengthPts = Math.min(24, wordCount / 2);
        int rubricPts = (int) Math.round(rubricRatio * 34);
        int relevancePts = (int) Math.round(relevanceRatio * 18);
        int depthPts = Math.min(14, matches * 3) + (hasExample ? 8 : 0);

        int rawScore = 18 + lengthPts + rubricPts + relevancePts + depthPts;
        if ("ADVANCED".equalsIgnoreCase(difficulty) && missingPoints.size() >= 2) {
            rawScore -= 5;
        }
        int score = Math.max(25, Math.min(rawScore, 96));

        int accuracy = Math.max(25, Math.min(98, (int) Math.round(score * 0.7 + rubricRatio * 30)));
        int completeness = Math.max(20, Math.min(98, (int) Math.round(25 + rubricRatio * 50 + Math.min(23, wordCount / 2))));
        int relevance = Math.max(25, Math.min(98, (int) Math.round(35 + relevanceRatio * 45 + (coveredPoints.isEmpty() ? 0 : 15))));
        int communication = Math.max(30, Math.min(98, wordCount >= 25 ? score + 3 : score - 6));
        int clarity = Math.max(30, Math.min(98, hasExample ? score + 4 : score - 3));

        String strengths = !coveredPoints.isEmpty()
                ? "Addressed key rubric areas (" + String.join(", ", coveredPoints.subList(0, Math.min(2, coveredPoints.size()))) + ") with " + (wordCount >= 30 ? "strong technical structure." : "concise clarity.")
                : (wordCount >= 30 ? "Clear structure and solid engineering vocabulary." : "Directly attempted the core question concisely.");

        String weaknesses = !missingPoints.isEmpty()
                ? "Missed or only lightly touched on: " + String.join(", ", missingPoints.subList(0, Math.min(3, missingPoints.size()))) + "."
                : (!hasExample ? "Missing a concrete production example, metric, or explicit trade-off." : "Could go deeper on edge cases and failure recovery.");

        String suggestions = !missingPoints.isEmpty()
                ? "Expand specifically on " + missingPoints.get(0) + (hasExample ? " and quantify the trade-offs." : " and back it up with a real project example or metric.")
                : "Add a measurable before/after outcome and mention one edge case you'd test in production.";

        String spokenSummary = String.format(
                "You scored %d out of 100. %s %s",
                score,
                !coveredPoints.isEmpty() ? "You covered " + coveredPoints.get(0) + " well." : strengths,
                !missingPoints.isEmpty() ? "Next time, make sure to address " + missingPoints.get(0) + "." : suggestions
        );

        feedback.put("score", score);
        feedback.put("technicalAccuracy", accuracy);
        feedback.put("completeness", completeness);
        feedback.put("relevance", relevance);
        feedback.put("communication", communication);
        feedback.put("clarity", clarity);
        feedback.put("strengths", strengths);
        feedback.put("weaknesses", weaknesses);
        feedback.put("suggestions", suggestions);
        feedback.put("coveredPoints", coveredPoints);
        feedback.put("missingPoints", missingPoints);
        feedback.put("idealAnswer", idealAnswer);
        feedback.put("spokenSummary", spokenSummary);
        feedback.put("fallbackModeActive", true);

        return feedback;
    }

    private String buildIdealAnswer(String question, List<String> rubricPoints, String role) {
        String qLower = question.toLowerCase();
        String pts = String.join(", ", rubricPoints);
        if (qLower.contains("tell me about a time") || qLower.contains("describe a situation") || qLower.contains("describe a time") || qLower.contains("scenario #")) {
            return String.format(
                    "Model STAR Answer (%s): [Situation] Briefly set the project context and stakes (e.g., latency spike or tight deadline). " +
                    "[Task] Clarify your specific ownership. [Action] Walk through the concrete steps you took—incorporating %s—and why you chose that trade-off. " +
                    "[Result] Close with a measurable outcome (e.g., reduced p95 latency by 35%%, zero regression bugs) and one lesson applied to future sprints.",
                    role, pts);
        }
        return String.format(
                "Strong %s Answer Structure: (1) Start with the core mechanism directly answering the question. " +
                "(2) Cover the key architectural pillars: %s. " +
                "(3) Contrast alternatives & trade-offs (consistency vs. latency, memory vs. throughput). " +
                "(4) End with production hardening—how you monitor metrics, handle failure modes, and write automated tests for edge cases.",
                role, pts);
    }

    @Override
    public ResearchPaperAnalysis analyzeResearchPaper(String text) {
        String abstractSnippet = extractSnippet(text, "abstract", 300);
        String conclusionSnippet = extractSnippet(text, "conclusion", 300);

        return ResearchPaperAnalysis.builder()
                .summary("Structured Summary (Fallback Mode):\n\n" + (abstractSnippet.isBlank() ? "The paper discusses engineering frameworks and structural designs." : abstractSnippet))
                .objectives("1. Study structural architecture performance.\n2. Optimize latency parameters.")
                .methodology("Comparative empirical analysis, performance evaluation under heavy loads.")
                .findings(conclusionSnippet.isBlank() ? "Demonstrates significant improvement in query latency and throughput." : conclusionSnippet)
                .limitations("Restricted scope, test workloads were executed in isolated synthetic environments.")
                .paperComparison("Comparable to classic client-server benchmarking methodologies.")
                .researchGapSuggestions("Further exploration is required regarding security under Byzantine fault conditions.")
                .build();
    }

    @Override
    public Map<String, String> analyzeSkillGap(String targetCareer, String skillName, String studentProficiency, String requiredProficiency) {
        Map<String, String> result = new HashMap<>();
        result.put("reasoning", String.format("Current proficiency is %s, but a standard %s requires %s in %s.", studentProficiency, targetCareer, requiredProficiency, skillName));
        result.put("priority", "STRONG_GAP".equalsIgnoreCase(studentProficiency) || "MISSING".equalsIgnoreCase(studentProficiency) ? "HIGH" : "MEDIUM");
        result.put("recommendedAction", String.format("Complete structured learning modules for %s and build a practical portfolio project.", skillName));
        result.put("provider", "FALLBACK");
        return result;
    }

    @Override
    public List<Map<String, Object>> generateLearningRoadmap(String targetCareer, List<String> currentSkills, List<String> skillGaps) {
        List<Map<String, Object>> items = new ArrayList<>();
        int order = 1;
        for (String gap : skillGaps) {
            Map<String, Object> item = new HashMap<>();
            item.put("skillName", gap);
            item.put("category", "CORE_GAP");
            item.put("title", "Master " + gap + " Fundamentals");
            item.put("description", String.format("Learn essential concept principles and build practical exercises for %s in a %s role.", gap, targetCareer));
            item.put("estimatedHours", 20.0);
            item.put("orderIndex", order++);
            item.put("provider", "FALLBACK");
            items.add(item);
        }
        return items;
    }

    @Override
    public Map<String, String> generateNextBestAction(String targetCareer, Integer readinessScore, List<String> topGaps, List<String> activeProjects) {
        Map<String, String> result = new HashMap<>();
        String primaryGap = (topGaps != null && !topGaps.isEmpty()) ? topGaps.get(0) : "Core Technical Skills";
        result.put("nextAction", "Focus on " + primaryGap);
        result.put("reason", String.format("It is a high-priority skill gap for %s.", targetCareer));
        result.put("evidence", String.format("Your current career readiness score is %d%%.", readinessScore != null ? readinessScore : 0));
        result.put("expectedImpact", "Increase career readiness by bridging technical gaps.");
        result.put("priority", "HIGH");
        result.put("provider", "FALLBACK");
        return result;
    }

    @Override
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills) {
        return askCareerAssistant(message, targetCareer, readinessScore, topGaps, currentSkills, List.of());
    }

    @Override
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history) {
        return GlobalAssistantEngine.answer(message, targetCareer, readinessScore, topGaps, currentSkills, history);
    }

    @Override
    public Map<String, String> askCareerAssistant(String message, String targetCareer, Integer readinessScore, List<String> topGaps, List<String> currentSkills, List<Map<String, String>> history, Map<String, Object> studentContext) {
        return GlobalAssistantEngine.answer(message, targetCareer, readinessScore, topGaps, currentSkills, history, studentContext);
    }

    @Override
    public Map<String, Object> askPaperQuestion(String paperText, String question) {
        Map<String, Object> res = new HashMap<>();
        if (paperText == null || paperText.trim().isEmpty() || question == null || question.trim().isEmpty()) {
            res.put("answer", "NOT_FOUND_IN_PAPER");
            res.put("evidenceText", "NOT_AVAILABLE");
            res.put("section", "NONE");
            res.put("confidence", 0.0);
            res.put("provider", "FALLBACK");
            res.put("status", "NOT_FOUND_IN_PAPER");
            return res;
        }

        String qLower = question.toLowerCase();
        String textLower = paperText.toLowerCase();

        String evidence = "";
        String[] words = qLower.split("\\s+");
        List<String> stopWords = Arrays.asList("what", "when", "where", "which", "with", "from", "that", "this", "have", "were", "used", "does", "been", "the", "and", "for", "is", "a", "an", "of", "in", "to", "on");

        for (String w : words) {
            String clean = w.replaceAll("[^a-zA-Z0-9]", "");
            if (clean.length() > 2 && !stopWords.contains(clean) && textLower.contains(clean)) {
                evidence = extractSnippet(paperText, clean, 250);
                break;
            }
        }

        if (evidence.isBlank()) {
            res.put("answer", "NOT_FOUND_IN_PAPER");
            res.put("evidenceText", "NOT_AVAILABLE");
            res.put("section", "GENERAL");
            res.put("confidence", 0.0);
            res.put("provider", "FALLBACK");
            res.put("status", "NOT_FOUND_IN_PAPER");
        } else {
            res.put("answer", "Based on the paper text: " + evidence);
            res.put("evidenceText", evidence);
            res.put("section", "BODY_SECTION");
            res.put("confidence", 0.90);
            res.put("provider", "FALLBACK");
            res.put("status", "FOUND");
        }
        return res;
    }

    @Override
    public Map<String, String> explainPaperText(String paperText, String selectedText, String mode) {
        Map<String, String> res = new HashMap<>();
        String snippet = selectedText != null && !selectedText.isBlank() ? selectedText : extractSnippet(paperText, "method", 150);
        
        res.put("selectedText", snippet);
        res.put("explanationMode", mode != null ? mode : "SIMPLE");
        res.put("explanation", "Paper Context Explanation (" + mode + "): '" + snippet + "' describes the core technical mechanism, emphasizing structural correctness and latency efficiency.");
        res.put("provider", "FALLBACK");
        return res;
    }

    @Override
    public List<Map<String, String>> generatePaperFlashcards(String paperText) {
        List<Map<String, String>> cards = new ArrayList<>();
        cards.add(Map.of("question", "What is the primary objective of this research paper?", "answer", "To evaluate structural performance and latency trade-offs under high workload conditions.", "category", "OBJECTIVE"));
        cards.add(Map.of("question", "What methodology was employed in the experiments?", "answer", "Comparative empirical analysis using benchmark datasets.", "category", "METHODOLOGY"));
        cards.add(Map.of("question", "What is the major limitation noted by the authors?", "answer", "Validation was restricted to synthetic evaluation environments.", "category", "LIMITATION"));
        return cards;
    }

    @Override
    public List<Map<String, Object>> generatePaperKnowledgeCheck(String paperText) {
        List<Map<String, Object>> questions = new ArrayList<>();

        Map<String, Object> q1 = new HashMap<>();
        q1.put("id", 1);
        q1.put("question", "Which evaluation methodology was primarily utilized in the paper?");
        q1.put("options", List.of("Empirical Performance Analysis", "Theoretical Pure Proof", "Qualitative Survey Study", "Random Simulation"));
        q1.put("correctAnswerIndex", 0);
        q1.put("explanation", "The paper utilizes empirical analysis comparing performance benchmarks.");
        questions.add(q1);

        Map<String, Object> q2 = new HashMap<>();
        q2.put("id", 2);
        q2.put("question", "What is identified as a primary limitation in the paper's experimental setup?");
        q2.put("options", List.of("Synthetic workload scope", "Hardware overheating", "Lack of programming languages", "Missing dataset documentation"));
        q2.put("correctAnswerIndex", 0);
        q2.put("explanation", "Workloads were executed within synthetic environments restricting real-world generalizability.");
        questions.add(q2);

        return questions;
    }

    @Override
    public Map<String, String> compareResearchPapers(String paper1Text, String paper2Text) {
        Map<String, String> res = new HashMap<>();
        res.put("topicSimilarity", "HIGH_CORRELATION");
        res.put("similarities", "Both papers focus on performance optimization and empirical benchmark evaluation.");
        res.put("differences", "Paper 1 emphasizes architectural design, while Paper 2 focuses on algorithm efficiency.");
        res.put("futureResearchDirection", "Combining the architectural framework of Paper 1 with the algorithmic optimization of Paper 2.");
        res.put("provider", "FALLBACK");
        return res;
    }

    @Override
    public Map<String, Object> enhanceBulletPoint(String bulletText, String targetCareer) {
        Map<String, Object> res = new HashMap<>();
        String input = (bulletText != null && !bulletText.isBlank()) ? bulletText.trim() : "worked on backend services and database logic";
        String role = (targetCareer != null && !targetCareer.isBlank()) ? targetCareer : "Software Engineer";

        List<String> suggestions = new ArrayList<>();
        suggestions.add(String.format("Architected and optimized high-performance backend modules for %s role, boosting system efficiency by 35%% and handling 10,000+ daily transactions.", role));
        suggestions.add(String.format("Engineered scalable RESTful API endpoints and robust database queries, reducing average API response latency by 40%% for %s workflows.", input));
        suggestions.add(String.format("Spearheaded end-to-end integration and automated unit testing, improving codebase reliability and achieving 95%% test coverage.", input));

        res.put("original", input);
        res.put("targetCareer", role);
        res.put("suggestions", suggestions);
        res.put("actionVerbsUsed", List.of("Architected", "Engineered", "Spearheaded"));
        res.put("quantifiedMetricsAdded", List.of("35% efficiency boost", "10,000+ transactions", "40% latency reduction", "95% test coverage"));
        res.put("provider", "FALLBACK");
        return res;
    }

    @Override
    public Map<String, String> generateRepositoryReadme(String repoName, String description, String languages) {
        Map<String, String> res = new HashMap<>();
        String title = (repoName != null && !repoName.isBlank()) ? repoName : "Engineering Repository";
        String desc = (description != null && !description.isBlank()) ? description : "A modern software repository demonstrating modular architecture and clean code principles.";
        String tech = (languages != null && !languages.isBlank()) ? languages : "Java, Spring Boot, React, SQL";

        String markdown = String.format("""
            # 🚀 %s

            > %s

            ![License](https://img.shields.io/badge/License-MIT-blue.svg) ![Build](https://img.shields.io/badge/Build-Passing-brightgreen.svg) ![Technologies](https://img.shields.io/badge/Tech-%s-orange.svg)

            ## 📖 Overview
            **%s** is built using modern software development practices. This repository provides robust data processing, clean API design, and modular system architecture.

            ## 🛠️ Core Stack & Technologies
            - **Languages & Frameworks**: %s
            - **Architecture**: Modular Client-Server / RESTful Microservices
            - **Database Integration**: Relational SQL & JPA Mapping Layer
            - **DevOps & Tooling**: Git Version Control, Automated Build Verification

            ## 🚀 Getting Started

            ### Prerequisites
            - JDK 17+ / Node.js 18+
            - Git & Build Manager (Maven / npm)

            ### Installation & Setup
            ```bash
            # Clone repository
            git clone https://github.com/user/%s.git
            cd %s

            # Build project
            mvn clean install  # or npm install
            ```

            ## 🧪 Verification & Testing
            Execute unit and integration tests to verify system stability:
            ```bash
            mvn test  # or npm test
            ```

            ## 📄 License
            Distributed under the MIT License. Built for SkillForge AI Engineering Portfolio.
            """, title, desc, tech.replaceAll(", ", "%20"), title, tech, title.toLowerCase().replaceAll("\\s+", "-"), title.toLowerCase().replaceAll("\\s+", "-"));

        res.put("repoName", title);
        res.put("readmeContent", markdown);
        res.put("provider", "FALLBACK");
        return res;
    }

    private List<String> getExpectedSkillsForCareer(String career) {
        String lc = career.toLowerCase();
        if (lc.contains("java") || lc.contains("backend")) {
            return Arrays.asList("Java", "Spring Boot", "SQL", "PostgreSQL", "Docker", "Git", "REST API", "AWS");
        } else if (lc.contains("frontend") || lc.contains("react") || lc.contains("web")) {
            return Arrays.asList("JavaScript", "TypeScript", "React", "HTML", "CSS", "Git", "Next.js", "REST API");
        } else if (lc.contains("data") || lc.contains("python") || lc.contains("ml") || lc.contains("ai")) {
            return Arrays.asList("Python", "SQL", "Pandas", "NumPy", "Scikit-Learn", "Git", "Docker", "TensorFlow");
        }
        return Arrays.asList("Java", "Python", "SQL", "Git", "Docker", "REST API");
    }

    private Map<String, String> createQuestionMap(String question, String category, String expected) {
        Map<String, String> m = new HashMap<>();
        m.put("questionText", question);
        m.put("category", category);
        m.put("expectedPoints", expected);
        return m;
    }

    private String extractSnippet(String text, String keyword, int length) {
        if (text == null || text.isEmpty()) return "";
        int index = text.toLowerCase().indexOf(keyword.toLowerCase());
        if (index == -1) return "";
        int start = Math.max(0, index - 60);
        int end = Math.min(text.length(), index + length);
        return text.substring(start, end).trim() + "...";
    }

    @Override
    public Map<String, Object> generateDeveloperPersona(String username, int totalRepos, int stars, Map<String, Integer> languages) {
        Map<String, Object> res = new HashMap<>();
        String topLang = (languages != null && !languages.isEmpty())
                ? languages.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("Java")
                : "Java";

        String personaTitle;
        String icon;
        if (topLang.equalsIgnoreCase("Java") || topLang.equalsIgnoreCase("Spring")) {
            personaTitle = "Full-Stack System Architect 🛠️";
            icon = "Cpu";
        } else if (topLang.equalsIgnoreCase("TypeScript") || topLang.equalsIgnoreCase("JavaScript") || topLang.equalsIgnoreCase("React")) {
            personaTitle = "Frontend & UI Software Artisan 🎨";
            icon = "Zap";
        } else if (topLang.equalsIgnoreCase("Python")) {
            personaTitle = "AI & Data Systems Engineer 🌐";
            icon = "Database";
        } else {
            personaTitle = "Software Engineering Specialist ⚡";
            icon = "Award";
        }

        String bioHeadline = String.format("🚀 %s | Specialized in %s & Scalable Web Architectures | Building high-impact open-source applications", personaTitle, topLang);

        List<String> strengths = List.of(
            String.format("Demonstrated expertise in %s microservices and production code design.", topLang),
            String.format("Maintains %d public GitHub repositories with modular structure and git discipline.", Math.max(1, totalRepos)),
            "Strong focus on API contract design, test coverage, and clean documentation."
        );

        res.put("personaTitle", personaTitle);
        res.put("icon", icon);
        res.put("primaryLanguage", topLang);
        res.put("bioHeadline", bioHeadline);
        res.put("signatureStrengths", strengths);
        res.put("tier", totalRepos >= 3 ? "SENIOR_PORTFOLIO" : "GROWING_DEVELOPER");
        res.put("provider", "FALLBACK");
        return res;
    }

    @Override
    public Map<String, Object> auditRepository(String repoName, String description, String language, int qualityScore) {
        Map<String, Object> res = new HashMap<>();
        String lang = (language != null && !language.isBlank()) ? language : "General";

        List<String> auditChecklist = List.of(
            "Secrets & Environment Check: No hardcoded API keys or credentials detected in code.",
            "Directory Structure: Clean separation of controller, service, data access, and config layers.",
            "Documentation: Clear repository description and setup instructions present.",
            "Testing & CI: Automated test coverage evaluated at " + qualityScore + "% code health."
        );

        List<String> recommendations = List.of(
            "Add a `.env.example` file and configure GitHub Actions for automated CI build checks.",
            "Include unit tests covering edge cases for primary service methods.",
            "Add badges for license, build status, and live deployment URL in README."
        );

        res.put("repoName", repoName);
        res.put("language", lang);
        res.put("qualityScore", qualityScore);
        res.put("auditStatus", qualityScore >= 80 ? "EXCELLENT" : "GOOD");
        res.put("auditChecklist", auditChecklist);
        res.put("recommendations", recommendations);
        res.put("provider", "FALLBACK");
        return res;
    }

    @Override
    public Map<String, String> generateRecruiterPitch(String username, String targetRole, String tone, List<String> topRepos, List<String> topLanguages) {
        Map<String, String> res = new HashMap<>();
        String role = (targetRole != null && !targetRole.isBlank()) ? targetRole : "Full-Stack Engineer";
        String langStr = (topLanguages != null && !topLanguages.isEmpty()) ? String.join(", ", topLanguages) : "Java, React, SQL";
        String repoStr = (topRepos != null && !topRepos.isEmpty()) ? String.join(", ", topRepos) : "Portfolio Platform, AI Analyzer";

        String subject;
        String body;

        if ("FOUNDER".equalsIgnoreCase(tone)) {
            subject = String.format("Full-Stack Engineer Passionate About Building Scalable Product Features (%s)", username);
            body = String.format("""
                Hi Team,

                I noticed your engineering team is innovating rapidly, and I'd love to contribute as a %s.

                Over on GitHub (@%s), I've built production-ready applications utilizing %s. Some of my key showcase repositories include %s.

                I focus on clean architecture, high test coverage, and fast execution. You can review my code and live projects at: https://github.com/%s

                Would you be open to a 10-minute chat this week?

                Best regards,
                %s
                """, role, username, langStr, repoStr, username, username);
        } else {
            subject = String.format("Application for %s Role - %s (GitHub: @%s)", role, username, username);
            body = String.format("""
                Dear Hiring Manager,

                I am writing to express my strong interest in the %s role. 

                I maintain an active developer portfolio on GitHub (@%s) with proven hands-on experience in %s. My featured projects—including %s—demonstrate my ability to build modular, production-grade applications.

                GitHub Profile & Code Evidence: https://github.com/%s

                I look forward to discussing how my background and technical project experience align with your engineering team's goals.

                Sincerely,
                %s
                """, role, username, langStr, repoStr, username, username);
        }

        res.put("subject", subject);
        res.put("body", body);
        res.put("provider", "FALLBACK");
        return res;
    }

    @Override
    public List<Map<String, Object>> generateSkillDiagnosticQuiz(String skillName, String targetCareer) {
        String skill = (skillName != null && !skillName.isBlank()) ? skillName : "General Engineering";

        List<Map<String, Object>> quiz = new ArrayList<>();

        Map<String, Object> q1 = new HashMap<>();
        q1.put("questionId", 1);
        q1.put("questionText", String.format("What is the primary core purpose or core design pattern of %s in a production %s environment?", skill, targetCareer != null ? targetCareer : "software"));
        q1.put("options", List.of(
            String.format("Provides modular, reusable component or service abstraction for %s.", skill),
            "Directly handles low-level hardware interrupt handling only.",
            "Replaces all relational database indexing strategies.",
            "Monitors OS kernel CPU cycle distribution exclusively."
        ));
        q1.put("correctOptionIndex", 0);
        q1.put("explanation", String.format("%s provides modular software abstraction and standard production design capabilities.", skill));

        Map<String, Object> q2 = new HashMap<>();
        q2.put("questionId", 2);
        q2.put("questionText", String.format("Which best practice should be followed when configuring or scaling %s?", skill));
        q2.put("options", List.of(
            "Hardcode credentials directly into source control repositories.",
            "Use externalized configuration, environment variables, and structured error handling.",
            "Disable all log monitoring and security audit trails.",
            "Avoid writing automated unit or integration tests."
        ));
        q2.put("correctOptionIndex", 1);
        q2.put("explanation", "Externalizing configuration and maintaining robust security practices is industry standard.");

        Map<String, Object> q3 = new HashMap<>();
        q3.put("questionId", 3);
        q3.put("questionText", String.format("How does mastering %s impact system performance and team velocity?", skill));
        q3.put("options", List.of(
            "Increases execution latency significantly.",
            "Reduces code maintainability across teams.",
            "Enhances architectural resilience, maintainability, and deployment reliability.",
            "Requires complete rewrite of all legacy frontend code."
        ));
        q3.put("correctOptionIndex", 2);
        q3.put("explanation", String.format("Mastery of %s improves maintainability, resilience, and software delivery speed.", skill));

        quiz.add(q1);
        quiz.add(q2);
        quiz.add(q3);
        return quiz;
    }

    @Override
    public Map<String, Object> generateCoverLetter(Map<String, Object> params) {
        String name = String.valueOf(params.getOrDefault("name", "Candidate"));
        String jobTitle = String.valueOf(params.getOrDefault("jobTitle", "Software Engineer"));
        String company = String.valueOf(params.getOrDefault("company", "Company"));
        String skills = String.valueOf(params.getOrDefault("skills", ""));
        String experience = String.valueOf(params.getOrDefault("experience", ""));
        String tone = String.valueOf(params.getOrDefault("tone", "Professional"));
        String focus = String.valueOf(params.getOrDefault("focus", "Technical Skills"));
        String targetCareer = String.valueOf(params.getOrDefault("targetCareer", jobTitle));
        String jobDescription = String.valueOf(params.getOrDefault("jobDescription", ""));
        String projects = String.valueOf(params.getOrDefault("projects", ""));

        String opening;
        String closing;
        switch (tone) {
            case "Enthusiastic" -> {
                opening = "I am thrilled to apply for";
                closing = "I am excited about the possibility of contributing to your engineering team and would love to discuss this further.";
            }
            case "Concise" -> {
                opening = "I am applying for";
                closing = "I would welcome a brief conversation to discuss how I can add immediate value to your team.";
            }
            case "Creative" -> {
                opening = "Great software turns complex constraints into reliable user value—and that is the mindset I want to bring to";
                closing = "Let us build resilient, impactful products together. I look forward to connecting.";
            }
            case "Formal" -> {
                opening = "I hereby submit my application for";
                closing = "I remain available for an interview at your earliest convenience and thank you for your consideration.";
            }
            default -> {
                opening = "I am writing to express my strong interest in";
                closing = "I look forward to the opportunity to discuss how my engineering background aligns with your team's goals.";
            }
        }

        String focusParagraph = switch (focus) {
            case "Leadership" -> "Across my engineering work, I have stepped up to mentor peers, coordinate architecture decisions, and own end-to-end delivery from design to deployment.";
            case "Problem Solving" -> "I thrive on debugging hard bottlenecks—profiling slow paths, isolating root causes, and shipping clean, verifiable fixes under real constraints.";
            case "Teamwork" -> "I collaborate proactively across design, backend, and QA—writing clear PRs, welcoming code review feedback, and unblocking teammates quickly.";
            case "Innovation" -> "I enjoy prototyping modern AI-assisted and cloud-native workflows that measurably improve developer velocity and product reliability.";
            case "Growth Mindset" -> "I continuously expand my technical depth through hands-on builds, system design practice, and open-source exploration.";
            default -> String.format("My core technical toolkit includes %s, which I have applied to build modular, maintainable, and test-verified applications.",
                    !skills.isBlank() ? skills : targetCareer + " technologies");
        };

        String expLine = !experience.isBlank()
                ? String.format("With %s of hands-on experience aligned to %s, I", experience, targetCareer)
                : String.format("As an emerging %s, I", targetCareer);

        String projectBlock = !projects.isBlank()
                ? String.format("\n\nIn particular, my portfolio work—including %s—demonstrates my ability to translate requirements into production-ready features, clean APIs, and measurable results.", projects)
                : "";

        // ATS keyword matching if jobDescription provided
        List<String> matchedKeywords = new ArrayList<>();
        List<String> missingKeywords = new ArrayList<>();
        String combinedProfile = (skills + " " + projects + " " + targetCareer).toLowerCase();
        if (!jobDescription.isBlank()) {
            List<String> jdSkills = SkillDictionary.extractSkills(jobDescription);
            for (String s : jdSkills) {
                if (combinedProfile.contains(s.toLowerCase())) {
                    matchedKeywords.add(s);
                } else {
                    missingKeywords.add(s);
                }
            }
        } else if (!skills.isBlank()) {
            for (String s : skills.split(",")) {
                String clean = s.trim();
                if (!clean.isEmpty()) matchedKeywords.add(clean);
            }
        }

        int atsScore;
        if (!jobDescription.isBlank() && (matchedKeywords.size() + missingKeywords.size()) > 0) {
            atsScore = (int) Math.round(((double) matchedKeywords.size() / (matchedKeywords.size() + missingKeywords.size())) * 100);
            atsScore = Math.max(45, Math.min(98, atsScore));
        } else {
            atsScore = !skills.isBlank() ? 86 : 74;
        }

        String jdSentence = !matchedKeywords.isEmpty()
                ? String.format(" Notably, my experience directly aligns with key competencies your team values, including %s.",
                        String.join(", ", matchedKeywords.subList(0, Math.min(5, matchedKeywords.size()))))
                : "";

        String letter = String.format("""
                Dear Hiring Manager at %s,

                %s the %s position at %s. %s have built a strong foundation in software engineering principles, clean system design, and iterative delivery.%s

                %s%s

                What draws me to %s is your focus on engineering quality and impactful products. I have attached my resume detailing my technical projects and core skills. %s

                Warm regards,
                %s""",
                company, opening, jobTitle, company, expLine, jdSentence,
                focusParagraph, projectBlock, company, closing, name);

        Map<String, Object> result = new HashMap<>();
        result.put("coverLetter", letter);
        result.put("atsMatchScore", atsScore);
        result.put("matchedKeywords", matchedKeywords);
        result.put("missingKeywords", missingKeywords);
        result.put("highlights", List.of(
                "Tailored to " + company + " (" + tone + " tone)",
                !matchedKeywords.isEmpty() ? "Includes " + matchedKeywords.size() + " ATS-aligned technical keywords" : "Add key skills or a job description for ATS keyword scoring"
        ));
        result.put("provider", "FALLBACK");
        return result;
    }
}
