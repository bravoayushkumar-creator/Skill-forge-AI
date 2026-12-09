package com.skillforge.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * High-accuracy multi-domain Assistant Engine:
 * 1) Full student database Q&A & actionable diagnostics across all SkillForge modules
 * 2) Live time/date, safe math & unit conversions
 * 3) Coding/algorithm solutions, technical comparisons (X vs Y), & word-boundary CS/AI knowledge base
 * 4) General factual world knowledge via Wikipedia REST & DuckDuckGo Instant Answer
 */
public final class GlobalAssistantEngine {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final RestTemplate REST = createTimeoutRestTemplate();

    private static final List<TopicEntry> KNOWLEDGE_BASE = List.of(
        new TopicEntry(List.of("javascript", "event loop", "promise", "async", "await", "closure", "typescript", "ecmascript"),
            "**JavaScript & Async Mechanics:**\n• **Event Loop:** Call stack runs synchronous code -> Microtask queue (`Promise.then`, `await`) drains next -> Macrotask queue (`setTimeout`, DOM events) runs after.\n• **Closures:** A function retaining lexical access to outer scope variables even after the outer function finishes.\n• **TypeScript:** Adds static type safety at compile time to catch shape/null bugs before runtime."),
        new TopicEntry(List.of("java", "oop", "jvm", "garbage collector", "collections", "stream api", "multithreading", "hashmap"),
            "**Java & OOP Core Guide:**\n• **4 OOP Pillars:** Encapsulation (private fields + getters/setters), Inheritance (`extends`), Polymorphism (overloading/overriding), Abstraction (interfaces & abstract classes).\n• **Collections:** `ArrayList` (O(1) index read), `HashMap` (O(1) avg lookup), `ConcurrentHashMap` (thread-safe).\n• **Modern Java:** Streams (`filter`, `map`, `collect`), `Optional`, records, and Virtual Threads (Java 21+)."),
        new TopicEntry(List.of("spring boot", "spring", "microservice", "hibernate", "jpa", "dependency injection", "ioc"),
            "**Spring Boot & Backend Architecture:**\n• **Core:** IoC container + Dependency Injection (`@RestController`, `@Service`, `@Repository`).\n• **Data Layer:** Spring Data JPA / Hibernate; avoid N+1 queries with `JOIN FETCH` or `@EntityGraph`.\n• **Production:** `@Valid` request validation, `@RestControllerAdvice` global error handling, stateless JWT auth, and `/api/health` readiness probes."),
        new TopicEntry(List.of("jwt", "oauth", "authentication", "authorization", "bcrypt", "cors", "bearer token"),
            "**Authentication & API Security:**\n• **JWT Flow:** Login verifies BCrypt password hash -> backend signs JWT (`Header.Payload.Signature`) -> frontend sends `Authorization: Bearer <token>` on each API call.\n• **CORS:** Server declares allowed origins/methods/headers via `Access-Control-Allow-Origin`.\n• **Security Rule:** Store passwords with BCrypt, secrets in env vars, never inside client code."),
        new TopicEntry(List.of("rest api", "restful", "http", "graphql", "status code", "webhook"),
            "**REST APIs & HTTP Reference:**\n• **Methods:** `GET` (read), `POST` (create), `PUT` (full replace), `PATCH` (partial update), `DELETE` (remove).\n• **Key Status Codes:** `200` OK, `201` Created, `400` Bad Request, `401` Unauthorized, `403` Forbidden, `404` Not Found, `429` Too Many Requests, `500` Internal Error.\n• **Webhooks vs Polling:** Webhooks push events immediately to your callback URL; polling checks repeatedly on a timer."),
        new TopicEntry(List.of("react", "usestate", "useeffect", "usememo", "virtual dom", "jsx", "tailwind", "vite"),
            "**React & Modern Frontend Guide:**\n• **Hooks:** `useState` for state, `useEffect` for side effects/fetches, `useMemo`/`useCallback` to prevent wasted re-renders.\n• **Performance:** Lazy-load routes (`React.lazy` + `Suspense`), use stable `key` props in lists, and minimize top-level state churn."),
        new TopicEntry(List.of("sql", "postgresql", "postgres", "mysql", "database", "acid", "indexing", "normalization", "foreign key"),
            "**Relational Databases & SQL:**\n• **ACID Properties:** Atomicity (all or nothing), Consistency (valid constraints), Isolation (concurrent safety), Durability (committed writes persist).\n• **Indexing:** B-Tree indexes speed up `WHERE`/`JOIN` queries from O(n) scan to O(log n) lookup at a modest write cost.\n• **Optimization:** Select only needed columns, inspect `EXPLAIN ANALYZE`, and normalize schema to 3NF before selective denormalization."),
        new TopicEntry(List.of("dsa", "data structure", "algorithm", "leetcode", "dynamic programming", "graph", "binary tree", "big o", "sliding window", "recursion"),
            "**DSA & Coding Interview Roadmap:**\n1. **Foundations:** Arrays, HashMap/HashSet, Two Pointers, Sliding Window.\n2. **Linear & Search:** Binary Search (sorted space + binary search on answer), Stacks/Monotonic Stack, Queues, Linked Lists.\n3. **Trees & Graphs:** BFS, DFS, BST validation, Heaps/PriorityQueue, Topological Sort, Dijkstra.\n4. **DP:** Identify state + recurrence -> memoize top-down -> convert to bottom-up table. Always state Time & Space Big-O!"),
        new TopicEntry(List.of("system design", "scalability", "load balancer", "redis", "caching", "kafka", "cap theorem", "sharding", "cdn"),
            "**System Design Core Building Blocks:**\n• **Scale Compute:** Stateless API nodes behind a Load Balancer (Nginx/ALB).\n• **Cut Latency:** Cache hot reads in Redis (Cache-Aside) + serve static assets via CDN.\n• **Decouple Spikes:** Push heavy work to Kafka/RabbitMQ queues.\n• **Scale Data:** Read replicas for reads; horizontal sharding for high write volume.\n• **CAP Theorem:** Under network partition (P), choose Consistency (CP) or Availability (AP)."),
        new TopicEntry(List.of("docker", "kubernetes", "ci/cd", "devops", "container", "nginx"),
            "**DevOps, Docker & Deployment:**\n• **Docker:** Multi-stage `Dockerfile` builds lean production images; `docker-compose` wires frontend, backend, and Postgres with healthchecks.\n• **CI/CD:** Automate `test -> build -> scan -> deploy` on Git push."),
        new TopicEntry(List.of("machine learning", "deep learning", "data science", "rag", "llm", "transformer", "neural network", "overfitting", "precision", "recall", "pandas", "scikit", "pytorch", "random forest"),
            "**Data Science, ML & GenAI Core Guide:**\n• **Generalization:** Prevent overfitting via k-fold cross-validation, L1/L2 regularization, early stopping, or dropout.\n• **Evaluation:** Use Precision, Recall, F1, and PR-AUC on imbalanced datasets rather than accuracy alone.\n• **GenAI & RAG:** Retrieval-Augmented Generation indexes documents into vectors, retrieves top matching chunks, and grounds LLM answers in verified context."),
        new TopicEntry(List.of("star method", "behavioral", "hr interview", "mock interview"),
            "**Interview Execution Framework:**\n• **Behavioral (STAR):** **S**ituation (brief context), **T**ask (your responsibility), **A**ction (specific steps *you* built/decided), **R**esult (measured metric).\n• **Technical Rounds:** Clarify constraints -> discuss brute-force -> optimize complexity -> write clean code -> test edge cases.\n• Use SkillForge **07 AI Interview Prep** (`/interview-prep`) to practice with timed rounds & ideal answers!"),
        new TopicEntry(List.of("salary", "package", "ctc", "negotiation", "cold email", "linkedin", "cover letter", "internship", "fresher"),
            "**Career & Job Search Strategy:**\n• **High-Reply Cold Outreach:** Keep it under 120 words — 1 tailored hook + 2 quantified builds/results + GitHub/live demo link + clear ask.\n• **Tools in SkillForge:** Find verified links & direct apply in **11 Job Market Intel** (`/job-market`) and generate ATS-matched letters in **12 Cover Letter AI** (`/cover-letter`).")
    );

    private static final List<ComparisonEntry> COMPARISONS = List.of(
        new ComparisonEntry("sql", "nosql",
            "**SQL vs NoSQL:**\n• **SQL (PostgreSQL/MySQL):** Fixed schema, relational tables & JOINs, full **ACID** transactions, vertical + read-replica scaling. Best for finance, auth, and relational apps.\n• **NoSQL (MongoDB/Redis/DynamoDB):** Flexible document/key-value model, fast horizontal scaling, eventual consistency (varies by DB). Best for caching, logs, and unstructured feeds."),
        new ComparisonEntry("java", "python",
            "**Java vs Python:**\n• **Java:** Statically typed, compiled to JVM bytecode, much faster raw throughput & strong enterprise Spring Boot ecosystem.\n• **Python:** Dynamically typed, concise syntax, unbeatable ecosystem for Data Science, AI/ML (PyTorch, Pandas, Scikit-learn) and rapid scripting."),
        new ComparisonEntry("rest", "graphql",
            "**REST vs GraphQL:**\n• **REST:** Multiple resource endpoints (`/users`, `/orders`), native HTTP caching, simple tooling, occasional over/under-fetching.\n• **GraphQL:** Single endpoint where client specifies exact nested fields, zero over-fetching, strongly typed schema, slightly more server caching setup."),
        new ComparisonEntry("stack", "queue",
            "**Stack vs Queue:**\n• **Stack (LIFO):** Last-In, First-Out (`push`, `pop`, `peek`). Used for recursion call stack, undo history, balanced parentheses, monotonic stack.\n• **Queue (FIFO):** First-In, First-Out (`enqueue`, `dequeue`). Used for BFS level-order traversal, task scheduling, message buffers."),
        new ComparisonEntry("hashmap", "concurrenthashmap",
            "**HashMap vs ConcurrentHashMap (Java):**\n• **HashMap:** Not thread-safe (concurrent writes can corrupt state), allows 1 `null` key and `null` values, fastest in single-threaded code.\n• **ConcurrentHashMap:** Thread-safe using CAS + bucket-level locking (high concurrency), does NOT allow `null` keys or values."),
        new ComparisonEntry("process", "thread",
            "**Process vs Thread:**\n• **Process:** Independent execution unit with its own isolated memory space (heavyweight context switch, IPC needed to communicate).\n• **Thread:** Lightweight unit inside a process sharing heap memory & resources (fast switching, requires synchronization/locks to prevent race conditions)."),
        new ComparisonEntry("tcp", "udp",
            "**TCP vs UDP:**\n• **TCP:** Connection-oriented (3-way handshake), guaranteed ordered delivery, retransmissions, flow control (HTTP, SSH, SQL).\n• **UDP:** Connectionless, minimal header, no delivery guarantee, ultra-low latency (video streaming, VoIP, DNS, online gaming)."),
        new ComparisonEntry("http", "https",
            "**HTTP vs HTTPS:**\n• **HTTP:** Plaintext over TCP (port 80) — vulnerable to sniffing and MITM tampering.\n• **HTTPS:** HTTP encrypted over **TLS/SSL** (port 443) — guarantees encryption, integrity, and server identity via digital certificates."),
        new ComparisonEntry("jwt", "session",
            "**JWT vs Server Session:**\n• **JWT (Stateless):** Signed token held by client; backend verifies signature without DB lookup; ideal for microservices/APIs (harder instant revocation without blocklist).\n• **Session (Stateful):** Server stores session ID in Redis/DB and sends cookie; trivial instant logout/revocation; requires shared session store at scale."),
        new ComparisonEntry("overfitting", "underfitting",
            "**Overfitting vs Underfitting (ML):**\n• **Overfitting (High Variance):** Model memorizes training noise -> high train score, poor test/validation score. Fix: more data, regularization (L1/L2), dropout, simpler model.\n• **Underfitting (High Bias):** Model is too simple to capture patterns -> poor train AND test score. Fix: richer features, higher capacity model, reduce regularization."),
        new ComparisonEntry("supervised", "unsupervised",
            "**Supervised vs Unsupervised Learning:**\n• **Supervised:** Trained on labeled `(X, y)` pairs for Classification & Regression (Random Forest, Logistic Regression, ResNet).\n• **Unsupervised:** Finds structure in unlabeled data `X` via Clustering (K-Means, DBSCAN) or Dimensionality Reduction (PCA)."),
        new ComparisonEntry("bfs", "dfs",
            "**BFS vs DFS:**\n• **BFS (Breadth-First Search):** Uses a Queue, explores level-by-level, guarantees shortest path in unweighted graphs.\n• **DFS (Depth-First Search):** Uses Recursion/Stack, dives deep along each branch; ideal for cycle detection, topological sort, backtracking, and connected components."),
        new ComparisonEntry("abstract class", "interface",
            "**Abstract Class vs Interface (Java):**\n• **Abstract Class:** Single inheritance (`extends`), can hold instance state/fields & constructors plus abstract/concrete methods (\"is-a\" base).\n• **Interface:** Multiple implementation (`implements`), defines a capability contract (with `default`/`static` helpers and constants, no instance fields)."),
        new ComparisonEntry("get", "post",
            "**HTTP GET vs POST:**\n• **GET:** Read-only, idempotent, parameters in URL query string, cacheable, no request body.\n• **POST:** Submits payload in body to create/process resources, non-idempotent, never cached by default."),
        new ComparisonEntry("array", "linked list",
            "**Array vs Linked List:**\n• **Array:** Contiguous memory, O(1) random access by index, cache-friendly, O(n) middle insert/delete.\n• **Linked List:** Non-contiguous nodes with pointers, O(n) access, O(1) insert/delete when node reference is already known, extra pointer memory.")
    );

    private GlobalAssistantEngine() {}

    private static RestTemplate createTimeoutRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2500);
        factory.setReadTimeout(2500);
        return new RestTemplate(factory);
    }

    public static Map<String, String> answer(
            String message,
            String targetCareer,
            Integer readinessScore,
            List<String> topGaps,
            List<String> currentSkills,
            List<Map<String, String>> history
    ) {
        return answer(message, targetCareer, readinessScore, topGaps, currentSkills, history, Map.of());
    }

    public static Map<String, String> answer(
            String message,
            String targetCareer,
            Integer readinessScore,
            List<String> topGaps,
            List<String> currentSkills,
            List<Map<String, String>> history,
            Map<String, Object> ctx
    ) {
        String raw = message != null ? message.trim() : "";
        String lower = raw.toLowerCase(Locale.ROOT);

        String career = str(ctx, "targetCareer", targetCareer != null && !targetCareer.isBlank() ? targetCareer : "Software Engineer");
        int readiness = num(ctx, "readinessScore", readinessScore != null ? readinessScore : 50);
        List<String> gaps = listOrDefault(ctx, "topGaps", topGaps);
        List<String> skills = listOrDefault(ctx, "currentSkills", currentSkills);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("provider", "GLOBAL_AI");

        // Follow-up resolution ("explain more", "example", "aur batao", "how")
        if (isFollowUpQuery(lower) && history != null && !history.isEmpty()) {
            String prev = findPreviousSubstantiveTopic(history);
            if (!prev.isEmpty() && !prev.equalsIgnoreCase(raw)) {
                return answer(prev + " example and detailed steps", career, readiness, gaps, skills, List.of(), ctx);
            }
        }

        // 1. Live Time / Date / Day
        if (isTimeOrDateQuery(lower)) {
            response.put("answer", formatCurrentDateTime());
            return response;
        }

        // 2. Unit conversions & factorial & safe math evaluation
        String conv = tryConvertUnits(lower);
        if (conv != null) {
            response.put("answer", conv);
            return response;
        }
        String math = tryEvaluateMath(raw);
        if (math != null) {
            response.put("answer", math);
            return response;
        }

        // 3. Conversational greetings / identity / help
        String convReply = tryConversationalReply(lower, career, readiness, ctx);
        if (convReply != null) {
            response.put("answer", convReply);
            return response;
        }

        // 4. Exact Student Database Queries & Personalized Diagnostic Solutions
        String personalReply = tryFullDatabaseReply(lower, career, readiness, gaps, skills, ctx);
        if (personalReply != null) {
            response.put("answer", personalReply);
            return response;
        }

        // 5. Pairwise Comparison Handler ("difference between X and Y", "X vs Y")
        String compReply = tryComparisonReply(lower);
        if (compReply != null) {
            response.put("answer", compReply);
            return response;
        }

        // 6. Code / Algorithm Implementation Helper ("write binary search", "reverse linked list code", etc.)
        String codeReply = tryCodeSnippetReply(lower);
        if (codeReply != null) {
            response.put("answer", codeReply);
            return response;
        }

        // 7. Word-Boundary Curated Technical / CS / Data Science Knowledge Base
        String kbReply = matchKnowledgeBase(lower);
        if (kbReply != null) {
            response.put("answer", kbReply);
            return response;
        }

        // 8. Live Global World Knowledge Lookup (Wikipedia REST + DuckDuckGo Instant Answer)
        String webFact = lookupPublicKnowledge(raw);
        if (webFact != null) {
            response.put("answer", webFact);
            return response;
        }

        // 9. Exact Question-Aware Actionable Solution Fallback
        response.put("answer", buildStructuredTailoredAnswer(raw, career, readiness, gaps, ctx));
        return response;
    }

    // ==================== 100% STUDENT DATA & SOLUTION QUERIES ====================

    private static String tryFullDatabaseReply(
            String lower,
            String career,
            int readiness,
            List<String> gaps,
            List<String> skills,
            Map<String, Object> ctx
    ) {
        boolean authed = Boolean.TRUE.equals(ctx.get("authenticated"));
        String name = str(ctx, "studentName", "Student");
        String gapsText = gaps.isEmpty() ? "None detected (or run 04 Skill Gap analysis)" : String.join(", ", gaps);
        String skillsText = skills.isEmpty() ? "No skills extracted yet (upload Resume or connect GitHub)" : String.join(", ", skills);

        // Full Status / Diagnostic / "What is my solution to improve?"
        if (lower.contains("full status") || lower.contains("overall status") || lower.contains("complete summary")
                || lower.contains("mera status") || lower.contains("mera profile") || lower.contains("about me")
                || lower.contains("who am i") || lower.contains("my profile") || lower.contains("summary of my")) {
            return formatFullStudentSummary(name, career, readiness, skillsText, gapsText, ctx, authed);
        }

        // Personalized Solution / How to improve / Reach 90%
        if ((lower.contains("solution") || lower.contains("improve my readiness") || lower.contains("how can i improve")
                || lower.contains("kya karna chahiye") || lower.contains("kya padhna") || lower.contains("what should i do next")
                || lower.contains("next best action") || lower.contains("boost my score") || lower.contains("reach 90") || lower.contains("reach 85"))
                && !lower.contains("resume")) {
            return buildActionableDiagnosticSolution(name, career, readiness, gaps, ctx, authed);
        }

        // Readiness score / pillar breakdown
        if (lower.contains("readiness") || lower.contains("my score") || lower.contains("kitna score")
                || (lower.contains("ready") && (lower.contains("role") || lower.contains("am i") || lower.contains("job")))) {
            int sScore = num(ctx, "skillsScore", 0);
            int pScore = num(ctx, "projectsScore", 0);
            int iScore = num(ctx, "interviewScore", 0);
            int cScore = num(ctx, "consistencyScore", 0);
            return String.format(
                "**%s — Career Readiness Breakdown for %s: %d%%**\n" +
                "• **Skills Alignment:** %d%% | **Projects:** %d%% | **Interview:** %d%% | **Consistency:** %d%%\n" +
                "• **Priority Gaps:** %s\n\n" +
                "%s",
                name, career, readiness, sScore, pScore, iScore, cScore, gapsText,
                buildWeakestPillarSolution(sScore, pScore, iScore, cScore, gaps, ctx)
            );
        }

        // Resume & ATS data
        if (lower.contains("resume") || lower.contains("ats") || lower.contains("cv")) {
            int rCount = num(ctx, "resumesCount", 0);
            if (authed && rCount > 0) {
                String file = str(ctx, "latestResumeFile", "Resume");
                int rScore = num(ctx, "latestResumeScore", 0);
                String missing = str(ctx, "resumeMissingSkills", "");
                String sugg = str(ctx, "resumeSuggestions", "");
                return String.format(
                    "**Your Latest Resume (`%s`) — ATS Score: %d/100**\n" +
                    "• **Detected Skills:** %s\n" +
                    "• **Missing Keywords:** %s\n" +
                    "• **Recommended Fixes:** %s\n" +
                    "• **Next Step:** Use **02 Resume Analyzer** -> Bullet Enhancer to rewrite weak lines with metrics.",
                    file, rScore, skillsText,
                    missing.isBlank() ? gapsText : missing,
                    sugg.isBlank() ? "Add quantified metrics (% faster, users served) and GitHub demo links." : sugg
                );
            }
            return String.format(
                "**Resume Strategy for %s:**\n" +
                "You currently have **0 resumes uploaded** in your profile.\n" +
                "1. Upload your PDF in **02 Resume Analyzer** (`/resume-analyzer`) to extract skills & get an ATS score.\n" +
                "2. Include quantifiable metrics (*\"Cut latency by 35%%\"*) and highlight **%s**.",
                career, skillsText
            );
        }

        // Skill Gaps & What to learn next
        if ((lower.contains("skill") && (lower.contains("my") || lower.contains("learn") || lower.contains("gap") || lower.contains("missing") || lower.contains("next") || lower.contains("kaun")))
                || lower.contains("what should i learn")) {
            return String.format(
                "**Skill Intelligence for %s (%s):**\n" +
                "• **Your Current Skills:** %s\n" +
                "• **Skill Gaps to Close First:** %s\n" +
                "• **Exact Solution:** Open **04 Skill Gap** (`/skill-gap`) to run diagnostics on **%s**, then generate a study schedule in **05 Learning Roadmap** (`/learning-roadmap`).",
                name, career, skillsText, gapsText, gaps.isEmpty() ? career : gaps.get(0)
            );
        }

        // GitHub stats
        if (lower.contains("github") || lower.contains("repo") || lower.contains("repositories")) {
            String ghUser = str(ctx, "githubUsername", "");
            if (authed && !ghUser.isBlank()) {
                return String.format(
                    "**Your GitHub Profile (`@%s`):**\n" +
                    "• **Public Repos:** %d | **Total Stars:** %d\n" +
                    "• **Code Quality Score:** %d%% | **Recruiter Readiness:** %d%%\n" +
                    "• **Solution to Level Up:** Open **03 GitHub Analyzer** (`/github-analyzer`) to generate AI READMEs and run a Recruiter Audit on your pinned projects.",
                    ghUser, num(ctx, "githubReposCount", 0), num(ctx, "githubStars", 0),
                    num(ctx, "githubQualityScore", 0), num(ctx, "githubRecruiterScore", 0)
                );
            }
            return "No GitHub account is synced yet. Open **03 GitHub Analyzer** (`/github-analyzer`) and enter your username to extract repo languages, code quality score, AI READMEs, and recruiter pitches!";
        }

        // Daily Targets & Streak & Focus Timer
        if (lower.contains("my target") || lower.contains("today's target") || lower.contains("today target")
                || lower.contains("aaj ke target") || lower.contains("my streak") || lower.contains("streak")
                || lower.contains("focus time") || lower.contains("pomodoro")) {
            int curStreak = num(ctx, "currentStreak", 0);
            int bestStreak = num(ctx, "longestStreak", 0);
            int tDone = num(ctx, "todayTargetsCompleted", 0);
            int tTotal = num(ctx, "todayTargetsTotal", 0);
            int fMins = num(ctx, "todayFocusMinutes", 0);
            List<String> pending = listOrDefault(ctx, "pendingTodayTargets", List.of());
            String pendingText = pending.isEmpty() ? "All targets completed or none added yet!" : String.join(" | ", pending);
            return String.format(
                "**Daily Targets, Streak & Focus Summary (%s):**\n" +
                "• **Current Streak:** %d days (Best: %d days)\n" +
                "• **Today's Targets:** %d/%d completed\n" +
                "• **Pending Today:** %s\n" +
                "• **Deep Focus Today:** %d minutes (%d sessions)\n" +
                "• **Solution:** Complete 1 pending target in **08 Daily Targets** (+20 XP) or run a 25m sprint in **13 Focus Timer**.",
                name, curStreak, bestStreak, tDone, tTotal, pendingText, fMins, num(ctx, "todayFocusSessions", 0)
            );
        }

        // Learning Roadmap
        if (lower.contains("roadmap") || lower.contains("study plan") || lower.contains("what topic next") || lower.contains("padhna")) {
            int rmTotal = num(ctx, "roadmapTotal", 0);
            int rmDone = num(ctx, "roadmapCompleted", 0);
            List<String> nextItems = listOrDefault(ctx, "nextRoadmapItems", List.of());
            if (authed && rmTotal > 0) {
                return String.format(
                    "**Your Learning Roadmap Progress (%d/%d Completed):**\n" +
                    "• **Next Pending Modules:** %s\n" +
                    "• **Solution:** Start the first pending module in **05 Personalized Learning** (`/learning-roadmap`) and track daily progress in **08 Daily Targets**.",
                    rmDone, rmTotal, nextItems.isEmpty() ? "All modules completed!" : String.join(" -> ", nextItems)
                );
            }
            return String.format(
                "You haven't generated a personalized roadmap yet for **%s**. Open **05 Personalized Learning** (`/learning-roadmap`) and click **Generate Roadmap** to get ordered milestones matched to your gaps (%s).",
                career, gapsText
            );
        }

        // Projects
        if (lower.contains("my project") || (lower.contains("project") && (lower.contains("should") || lower.contains("build") || lower.contains("recommend") || lower.contains("portfolio")))) {
            int pTotal = num(ctx, "projectsTotal", 0);
            int pDone = num(ctx, "projectsCompleted", 0);
            List<String> active = listOrDefault(ctx, "activeProjects", List.of());
            if (authed && pTotal > 0) {
                return String.format(
                    "**Your Portfolio Projects (%d/%d Completed):**\n" +
                    "• **Active Recommendations:** %s\n" +
                    "• **Solution:** Pick the top active project in **06 Project Recommendations** (`/project-recommendations`), push milestones to GitHub, and mark it complete to boost your Projects Score.",
                    pDone, pTotal, active.isEmpty() ? "All current projects completed!" : String.join(" | ", active)
                );
            }
            return String.format(
                "**Best Portfolio Project for %s:**\nBuild an end-to-end app solving a real problem using **%s** and closing **%s** — complete with auth, tests, Docker, and live deployment. Generate custom project blueprints in **06 Project Recommendations**.",
                career, skillsText, gapsText
            );
        }

        // Mock Interviews
        if (lower.contains("my interview") || (lower.contains("interview") && (lower.contains("score") || lower.contains("history") || lower.contains("stats") || lower.contains("prep")))) {
            int iTotal = num(ctx, "interviewsTotal", 0);
            int iAvg = num(ctx, "interviewsAvgScore", 0);
            return String.format(
                "**Your AI Interview Performance (%s):**\n" +
                "• **Sessions Taken:** %d | **Average Score:** %d%%\n" +
                "• **Exact Solution:** Practice 1 targeted session in **07 AI Interview Prep** (`/interview-prep`) focusing on **%s**, use the STAR method for behavioral prompts, and compare your response with the ideal model answer.",
                name, iTotal, iAvg, gaps.isEmpty() ? career : gaps.get(0)
            );
        }

        // Saved / Applied Jobs & Cover Letters
        if (lower.contains("my job") || lower.contains("applied") || lower.contains("saved job") || lower.contains("cover letter")) {
            int saved = num(ctx, "savedJobsCount", 0);
            int applied = num(ctx, "appliedJobsCount", 0);
            int letters = num(ctx, "coverLettersCount", 0);
            List<String> recentJobs = listOrDefault(ctx, "recentJobTitles", List.of());
            return String.format(
                "**Your Applications & Outreach Summary:**\n" +
                "• **Saved Jobs:** %d | **Applied:** %d | **Cover Letters Generated:** %d\n" +
                "• **Recent Tracked Roles:** %s\n" +
                "• **Next Action:** Browse verified startup & role links in **11 Job Market Intel** (`/job-market`) and attach your uploaded resume when applying.",
                saved, applied, letters, recentJobs.isEmpty() ? "None yet" : String.join(", ", recentJobs)
            );
        }

        // Research Papers
        if (lower.contains("research paper") || lower.contains("my paper") || lower.contains("uploaded paper")) {
            int papers = num(ctx, "researchPapersCount", 0);
            List<String> names = listOrDefault(ctx, "recentPaperNames", List.of());
            return String.format(
                "**Your Research Assistant Library:**\n" +
                "• **Papers Loaded:** %d (%s)\n" +
                "• **Tip:** Open **10 Research Assistant** (`/research-assistant`) to study flashcards, generate citations (APA/IEEE/BibTeX), and check career relevance.",
                papers, names.isEmpty() ? "None yet" : String.join(", ", names)
            );
        }

        return null;
    }

    private static String formatFullStudentSummary(String name, String career, int readiness, String skillsText, String gapsText, Map<String, Object> ctx, boolean authed) {
        if (!authed) {
            return String.format("Currently running in guest preview for **%s** (Readiness: **%d%%**). Log in so I can read your exact Resume, GitHub, Roadmap, Streak, and Interview records.", career, readiness);
        }
        String college = str(ctx, "college", "");
        String degree = str(ctx, "degree", "");
        return String.format(
            "**%s — Complete SkillForge Profile & Status**\n" +
            "• **Education:** %s %s | **Level %d (%d XP)**\n" +
            "• **Target Role:** %s | **Career Readiness: %d%%**\n" +
            "• **Pillars:** Skills %d%% • Projects %d%% • Interview %d%% • Consistency %d%%\n" +
            "• **Skills:** %s\n" +
            "• **Priority Gaps:** %s\n" +
            "• **Resume:** %s (%d/100) | **GitHub:** %s\n" +
            "• **Roadmap:** %d/%d done | **Projects:** %d/%d done | **Interviews:** %d (avg %d%%)\n" +
            "• **Today:** %d/%d targets done • Streak %d days • Focus %d min • Saved/Applied Jobs %d/%d",
            name, degree, college.isBlank() ? "" : "@ " + college,
            num(ctx, "level", 1), num(ctx, "xp", 0),
            career, readiness,
            num(ctx, "skillsScore", 0), num(ctx, "projectsScore", 0), num(ctx, "interviewScore", 0), num(ctx, "consistencyScore", 0),
            skillsText, gapsText,
            str(ctx, "latestResumeFile", "None uploaded"), num(ctx, "latestResumeScore", 0),
            str(ctx, "githubUsername", "").isBlank() ? "Not connected" : "@" + str(ctx, "githubUsername", ""),
            num(ctx, "roadmapCompleted", 0), num(ctx, "roadmapTotal", 0),
            num(ctx, "projectsCompleted", 0), num(ctx, "projectsTotal", 0),
            num(ctx, "interviewsTotal", 0), num(ctx, "interviewsAvgScore", 0),
            num(ctx, "todayTargetsCompleted", 0), num(ctx, "todayTargetsTotal", 0),
            num(ctx, "currentStreak", 0), num(ctx, "todayFocusMinutes", 0),
            num(ctx, "savedJobsCount", 0), num(ctx, "appliedJobsCount", 0)
        );
    }

    private static String buildActionableDiagnosticSolution(String name, String career, int readiness, List<String> gaps, Map<String, Object> ctx, boolean authed) {
        if (!authed) {
            return String.format("Action Plan for **%s**: 1) Upload Resume -> 2) Connect GitHub -> 3) Close top skill gaps -> 4) Build 1 portfolio project -> 5) Practice AI Mock Interviews.", career);
        }
        int s = num(ctx, "skillsScore", 0);
        int p = num(ctx, "projectsScore", 0);
        int i = num(ctx, "interviewScore", 0);
        int c = num(ctx, "consistencyScore", 0);
        return String.format(
            "**Personalized Improvement Plan for %s (%s • Currently %d%% Ready):**\n\n%s\n\n" +
            "• **Daily Action:** Finish your %d pending target(s) in **08 Daily Targets** and log a 25m session in **13 Focus Timer**.",
            name, career, readiness,
            buildWeakestPillarSolution(s, p, i, c, gaps, ctx),
            Math.max(0, num(ctx, "todayTargetsTotal", 0) - num(ctx, "todayTargetsCompleted", 0))
        );
    }

    private static String buildWeakestPillarSolution(int s, int p, int i, int c, List<String> gaps, Map<String, Object> ctx) {
        String topGap = gaps.isEmpty() ? "core role skills" : gaps.get(0);
        List<String> steps = new ArrayList<>();
        if (s <= p && s <= i && s <= c) {
            steps.add("1. **Highest-Impact Fix (Skills " + s + "%):** Run diagnostics & upgrade **" + topGap + "** in **04 Skill Gap**, and finish your next module in **05 Learning Roadmap**.");
        } else if (p <= s && p <= i && p <= c) {
            steps.add("1. **Highest-Impact Fix (Projects " + p + "%):** Sync your GitHub in **03 GitHub Analyzer** and complete a recommended build in **06 Project Recommendations**.");
        } else if (i <= s && i <= p && i <= c) {
            steps.add("1. **Highest-Impact Fix (Interview " + i + "%):** Complete 2 practice rounds in **07 AI Interview Prep** covering **" + topGap + "** + STAR behavioral answers.");
        } else {
            steps.add("1. **Highest-Impact Fix (Consistency " + c + "%):** Complete at least 1 daily target with proof in **08 Daily Targets** to grow your streak.");
        }
        if (num(ctx, "resumesCount", 0) == 0) {
            steps.add("2. **Resume Missing:** Upload your resume in **02 Resume Analyzer** to unlock ATS scoring & bullet optimization.");
        } else if (num(ctx, "latestResumeScore", 100) < 75) {
            steps.add("2. **Resume Boost (" + num(ctx, "latestResumeScore", 0) + "/100):** Add quantified metrics and missing keywords in **02 Resume Analyzer**.");
        }
        if (steps.size() == 1) {
            steps.add("2. **Keep Momentum:** Practice timed mock interviews + apply to verified roles in **11 Job Market Intel**.");
        }
        return String.join("\n", steps);
    }

    // ==================== PAIRWISE COMPARISONS & CODE HELPERS ====================

    private static String tryComparisonReply(String lower) {
        if (!lower.contains(" vs ") && !lower.contains("difference between") && !lower.contains("compare ")) {
            return null;
        }
        for (ComparisonEntry entry : COMPARISONS) {
            if (containsWord(lower, entry.termA) && containsWord(lower, entry.termB)) {
                return entry.answer;
            }
        }
        // Fallback: try parsing "X vs Y" or "difference between X and Y" via Wikipedia
        Matcher m = Pattern.compile("(?:difference between|compare)\\s+(.+?)\\s+(?:and|vs)\\s+(.+?)[?!.]*$").matcher(lower);
        if (!m.find()) {
            m = Pattern.compile("(.+?)\\s+vs\\s+(.+?)[?!.]*$").matcher(lower);
            if (!m.find()) return null;
        }
        String a = m.group(1).trim();
        String b = m.group(2).trim();
        String sumA = lookupPublicKnowledge(a);
        String sumB = lookupPublicKnowledge(b);
        if (sumA != null && sumB != null) {
            return sumA + "\n\n---\n\n" + sumB;
        }
        return null;
    }

    private static String tryCodeSnippetReply(String lower) {
        boolean asksCode = lower.contains("code") || lower.contains("write") || lower.contains("implement") || lower.contains("program") || lower.contains("snippet") || lower.contains("syntax");
        if (!asksCode) return null;

        if (lower.contains("binary search")) {
            return "**Binary Search (Java — O(log n) Time, O(1) Space):**\n```java\nint binarySearch(int[] arr, int target) {\n    int l = 0, r = arr.length - 1;\n    while (l <= r) {\n        int mid = l + (r - l) / 2;\n        if (arr[mid] == target) return mid;\n        if (arr[mid] < target) l = mid + 1;\n        else r = mid - 1;\n    }\n    return -1;\n}\n```";
        }
        if (lower.contains("two sum")) {
            return "**Two Sum (Java — O(n) Time & Space):**\n```java\nint[] twoSum(int[] nums, int target) {\n    Map<Integer, Integer> seen = new HashMap<>();\n    for (int i = 0; i < nums.length; i++) {\n        int need = target - nums[i];\n        if (seen.containsKey(need)) return new int[]{seen.get(need), i};\n        seen.put(nums[i], i);\n    }\n    return new int[]{};\n}\n```";
        }
        if (lower.contains("reverse") && lower.contains("linked list")) {
            return "**Reverse Linked List (Iterative — O(n) Time, O(1) Space):**\n```java\nListNode reverseList(ListNode head) {\n    ListNode prev = null, curr = head;\n    while (curr != null) {\n        ListNode next = curr.next;\n        curr.next = prev;\n        prev = curr;\n        curr = next;\n    }\n    return prev;\n}\n```";
        }
        if (lower.contains("palindrome")) {
            return "**Check Palindrome (Two Pointers — O(n) Time, O(1) Space):**\n```java\nboolean isPalindrome(String s) {\n    int l = 0, r = s.length() - 1;\n    while (l < r) {\n        if (s.charAt(l++) != s.charAt(r--)) return false;\n    }\n    return true;\n}\n```";
        }
        if (lower.contains("spring") && (lower.contains("controller") || lower.contains("api"))) {
            return "**Spring Boot REST Controller Example:**\n```java\n@RestController\n@RequestMapping(\"/api/items\")\npublic class ItemController {\n    @GetMapping\n    public ResponseEntity<List<String>> list() {\n        return ResponseEntity.ok(List.of(\"Sample\"));\n    }\n}\n```";
        }
        if (lower.contains("second highest") && lower.contains("salary")) {
            return "**SQL Second Highest Salary:**\n```sql\nSELECT MAX(salary) AS second_highest\nFROM employees\nWHERE salary < (SELECT MAX(salary) FROM employees);\n```";
        }
        return null;
    }

    // ==================== WORD-BOUNDARY KB MATCHER ====================

    private static String matchKnowledgeBase(String lower) {
        TopicEntry best = null;
        int bestScore = 0;
        for (TopicEntry entry : KNOWLEDGE_BASE) {
            int score = 0;
            for (String kw : entry.keywords) {
                if (containsWord(lower, kw)) {
                    score += kw.contains(" ") ? 3 : 2;
                }
            }
            if (score > bestScore) {
                bestScore = score;
                best = entry;
            }
        }
        return best != null ? best.answer : null;
    }

    private static boolean containsWord(String text, String term) {
        Pattern p = Pattern.compile("(?<![a-z0-9])" + Pattern.quote(term) + "(?![a-z0-9])");
        return p.matcher(text).find();
    }

    // ==================== CONVERSATION, TIME, UNITS & MATH ====================

    private static boolean isFollowUpQuery(String lower) {
        if (lower.length() > 45) return false;
        return lower.matches("^(more|explain more|details|example|give example|how|why|elaborate|continue|aur batao|detail me|in hindi|short me).*");
    }

    private static String findPreviousSubstantiveTopic(List<Map<String, String>> history) {
        for (int i = history.size() - 1; i >= 0; i--) {
            Map<String, String> turn = history.get(i);
            String sender = String.valueOf(turn.getOrDefault("sender", ""));
            String text = String.valueOf(turn.getOrDefault("text", "")).trim();
            if ("user".equalsIgnoreCase(sender) && !text.isEmpty() && !isFollowUpQuery(text.toLowerCase(Locale.ROOT))) {
                return text;
            }
        }
        return "";
    }

    private static boolean isTimeOrDateQuery(String lower) {
        if (lower.contains("time complexity") || lower.contains("full time") || lower.contains("part time")) {
            return false;
        }
        boolean asksTime = containsWord(lower, "time") || lower.contains("samay") || lower.contains("kitne baje") || containsWord(lower, "clock");
        boolean asksDate = lower.contains("today's date") || lower.contains("todays date") || lower.contains("what date")
                || lower.contains("tarikh") || lower.contains("what day") || lower.equals("date") || lower.contains("current date");
        return asksTime || asksDate;
    }

    private static String formatCurrentDateTime() {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.systemDefault());
        return String.format(
            "Current Local Time: **%s** (%s)\nDate: **%s**",
            now.format(DateTimeFormatter.ofPattern("hh:mm:ss a")),
            now.getZone().getId(),
            now.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"))
        );
    }

    private static String tryConversationalReply(String lower, String career, int readiness, Map<String, Object> ctx) {
        String name = str(ctx, "studentName", "");
        String hiPrefix = name.isBlank() ? "Hello!" : "Hello **" + name + "**!";
        if (lower.matches("^(hi|hello|hey|hii+|namaste|hola|good morning|good afternoon|good evening)[!. ]*$")
                || lower.contains("kaise ho") || lower.contains("how are you")) {
            return String.format(
                "%s I'm your **SkillForge Global AI Assistant**. I know your full SkillForge progress and can also answer general, coding, math, and technical questions!\n\n" +
                "Your active goal: **%s** (**%d%% Ready**). Try asking: *\"What is my full status?\"*, *\"How is my resume?\"*, *\"Explain REST vs GraphQL\"*, or *\"What is quantum computing?\"*",
                hiPrefix, career, readiness
            );
        }
        if (lower.matches("^(thanks|thank you|thx|shukriya|dhanyawad|ok|okay|cool|nice|great)[!. ]*$")) {
            return "You're welcome! Ask me anything anytime — whether about your SkillForge data, coding problems, or general knowledge.";
        }
        if (lower.contains("who are you") || lower.contains("what can you do") || lower.contains("tum kaun") || lower.contains("kya kar sakte")) {
            return String.format(
                "I'm **SkillForge Global AI Assistant** — connected directly to your profile, resumes, GitHub, skill gaps, roadmap, projects, daily targets, streaks, mock interviews, jobs, and research library!\n\n" +
                "• **Your Data & Solutions:** \"My full status\", \"How do I reach 90%% readiness?\", \"My today targets\"\n" +
                "• **Coding & Comparisons:** \"Write binary search\", \"SQL vs NoSQL\", \"Explain JWT\"\n" +
                "• **Math, Conversions & Time:** \"18%% of 45000\", \"10 km to miles\", \"What is time now?\"\n" +
                "• **World Knowledge:** Ask any topic (e.g., \"What is quantum computing?\", \"Who invented Linux?\")"
            );
        }
        return null;
    }

    private static String tryConvertUnits(String lower) {
        Matcher m = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(km|kilometer|kilometers|miles?|kg|kilograms?|lbs?|pounds?|gb|mb|kb|hours?|hrs?|minutes?|mins?|c|celsius|f|fahrenheit)\\s+(?:to|in)\\s+(km|kilometer|kilometers|miles?|kg|kilograms?|lbs?|pounds?|gb|mb|kb|hours?|hrs?|minutes?|mins?|c|celsius|f|fahrenheit)\\b").matcher(lower);
        if (!m.find()) return null;

        double val = Double.parseDouble(m.group(1));
        String from = normalizeUnit(m.group(2));
        String to = normalizeUnit(m.group(3));

        Double out = null;
        if (from.equals("km") && to.equals("mi")) out = val * 0.621371;
        else if (from.equals("mi") && to.equals("km")) out = val * 1.60934;
        else if (from.equals("kg") && to.equals("lb")) out = val * 2.20462;
        else if (from.equals("lb") && to.equals("kg")) out = val / 2.20462;
        else if (from.equals("c") && to.equals("f")) out = (val * 9.0 / 5.0) + 32.0;
        else if (from.equals("f") && to.equals("c")) out = (val - 32.0) * 5.0 / 9.0;
        else if (from.equals("hr") && to.equals("min")) out = val * 60.0;
        else if (from.equals("min") && to.equals("hr")) out = val / 60.0;
        else if (from.equals("gb") && to.equals("mb")) out = val * 1024.0;
        else if (from.equals("mb") && to.equals("gb")) out = val / 1024.0;
        else if (from.equals("mb") && to.equals("kb")) out = val * 1024.0;
        else if (from.equals("kb") && to.equals("mb")) out = val / 1024.0;

        if (out == null) return null;
        return String.format("%s %s = **%s %s**", formatNum(val), from.toUpperCase(), formatNum(out), to.toUpperCase());
    }

    private static String normalizeUnit(String u) {
        if (u.startsWith("km") || u.startsWith("kilometer")) return "km";
        if (u.startsWith("mile")) return "mi";
        if (u.startsWith("kg") || u.startsWith("kilogram")) return "kg";
        if (u.startsWith("lb") || u.startsWith("pound")) return "lb";
        if (u.equals("c") || u.startsWith("celsius")) return "c";
        if (u.equals("f") || u.startsWith("fahrenheit")) return "f";
        if (u.startsWith("hour") || u.startsWith("hr")) return "hr";
        if (u.startsWith("min")) return "min";
        return u;
    }

    private static String tryEvaluateMath(String raw) {
        String lower = raw.toLowerCase(Locale.ROOT).trim();

        // Factorial: "5!" or "factorial of 6"
        Matcher fac = Pattern.compile("(?:factorial\\s+(?:of\\s+)?(\\d{1,2})|^(\\d{1,2})!$)").matcher(lower);
        if (fac.find()) {
            int n = Integer.parseInt(fac.group(1) != null ? fac.group(1) : fac.group(2));
            if (n <= 20) {
                long f = 1;
                for (int i = 2; i <= n; i++) f *= i;
                return String.format("%d! = **%d**", n, f);
            }
        }

        Matcher pct = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*%\\s*of\\s*(\\d+(?:\\.\\d+)?)").matcher(lower);
        if (pct.find()) {
            double p = Double.parseDouble(pct.group(1));
            double base = Double.parseDouble(pct.group(2));
            return String.format("%s%% of %s = **%s**", formatNum(p), formatNum(base), formatNum((p / 100.0) * base));
        }

        String strictExpr = lower
                .replaceAll("^(what is|calculate|eval|solve|compute|kitna hoga)\\s+", "")
                .replaceAll("[?=]+$", "")
                .replace("sqrt(", "s(")
                .replaceAll("\\s+", "");

        if (!strictExpr.matches("^[0-9.+\\-*/^()s]+$") || !strictExpr.matches(".*[+\\-*/^s].*")) {
            return null;
        }
        if (strictExpr.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            return null;
        }
        try {
            double res = new MathParser(strictExpr).parse();
            if (Double.isNaN(res) || Double.isInfinite(res)) return null;
            return String.format("Calculation Result: **%s**", formatNum(res));
        } catch (Exception e) {
            return null;
        }
    }

    // ==================== WIKIPEDIA & DUCKDUCKGO LOOKUP ====================

    private static String lookupPublicKnowledge(String rawQuery) {
        String topic = extractCleanSearchTopic(rawQuery);
        if (topic.length() < 2) return null;

        try {
            String encodedQ = URLEncoder.encode(topic, StandardCharsets.UTF_8);
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "SkillForgeAI/1.0 (Educational Career Platform)");
            HttpEntity<Void> req = new HttpEntity<>(headers);

            String searchUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=" + encodedQ + "&utf8=&format=json&srlimit=3";
            ResponseEntity<String> searchRes = REST.exchange(searchUrl, HttpMethod.GET, req, String.class);
            if (searchRes.getStatusCode() == HttpStatus.OK && searchRes.getBody() != null) {
                JsonNode searchNode = MAPPER.readTree(searchRes.getBody()).path("query").path("search");
                if (searchNode.isArray()) {
                    for (JsonNode hit : searchNode) {
                        String title = hit.path("title").asText("");
                        if (title.isBlank()) continue;
                        String encodedTitle = URLEncoder.encode(title.replace(" ", "_"), StandardCharsets.UTF_8);
                        String summaryUrl = "https://en.wikipedia.org/api/rest_v1/page/summary/" + encodedTitle;
                        try {
                            ResponseEntity<String> sumRes = REST.exchange(summaryUrl, HttpMethod.GET, req, String.class);
                            if (sumRes.getStatusCode() == HttpStatus.OK && sumRes.getBody() != null) {
                                JsonNode sumJson = MAPPER.readTree(sumRes.getBody());
                                String extract = sumJson.path("extract").asText("").trim();
                                String type = sumJson.path("type").asText("");
                                if (!extract.isBlank() && !"disambiguation".equalsIgnoreCase(type)) {
                                    if (extract.length() > 540) {
                                        int cut = extract.lastIndexOf('.', 540);
                                        extract = (cut > 150) ? extract.substring(0, cut + 1) : extract.substring(0, 540) + "...";
                                    }
                                    return "**" + title + "**\n" + extract;
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                }
            }
        } catch (Exception ignored) {}

        try {
            String encodedQ = URLEncoder.encode(topic, StandardCharsets.UTF_8);
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "SkillForgeAI/1.0");
            ResponseEntity<String> ddgRes = REST.exchange(
                    "https://api.duckduckgo.com/?q=" + encodedQ + "&format=json&no_html=1&skip_disambig=1",
                    HttpMethod.GET,
                    new HttpEntity<>(headers),
                    String.class
            );
            if (ddgRes.getStatusCode() == HttpStatus.OK && ddgRes.getBody() != null) {
                JsonNode ddg = MAPPER.readTree(ddgRes.getBody());
                String ans = ddg.path("Answer").asText("").trim();
                String abs = ddg.path("AbstractText").asText("").trim();
                String heading = ddg.path("Heading").asText("").trim();
                String text = !ans.isBlank() ? ans : abs;
                if (!text.isBlank()) {
                    return (!heading.isBlank() ? "**" + heading + "**\n" : "") + text;
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    private static String extractCleanSearchTopic(String raw) {
        String cleaned = raw.trim()
                .replaceAll("(?i)^(what is|what are|who is|who was|where is|when was|define|explain|tell me about|can you explain|please explain|how does|how do|kya hai|kaun hai|batao)\\s+(?:a\\s+|an\\s+|the\\s+)?", "")
                .replaceAll("[?!.]+$", "")
                .replaceAll("(?i)\\s+(work|works|mean|means|ki paribhasha)$", "")
                .trim();
        return cleaned.isEmpty() ? raw.trim() : cleaned;
    }

    private static String buildStructuredTailoredAnswer(String question, String career, int readiness, List<String> gaps, Map<String, Object> ctx) {
        String cleanTopic = extractCleanSearchTopic(question);
        String gapHint = !gaps.isEmpty() ? gaps.get(0) : "system architecture";
        return String.format(
            "I checked your SkillForge workspace & knowledge base for **\"%s\"** (%s • %d%% Ready):\n\n" +
            "• **Topic Focus:** Break *%s* down into definition, key mechanism, and 1 hands-on example.\n" +
            "• **Quick Tip:** For deeper multi-paragraph open-ended reasoning, you can add a Gemini `AI_API_KEY` in `.env`, or paste notes into **10 Research Assistant** to generate flashcards & Q&A.\n" +
            "• **Your Next Skill Priority:** **%s**",
            question, career, readiness, cleanTopic, gapHint
        );
    }

    // ==================== HELPERS ====================

    private static String str(Map<String, Object> map, String key, String def) {
        Object v = map != null ? map.get(key) : null;
        if (v == null) return def;
        String s = v.toString().trim();
        return s.isEmpty() ? def : s;
    }

    private static int num(Map<String, Object> map, String key, int def) {
        Object v = map != null ? map.get(key) : null;
        if (v instanceof Number n) return n.intValue();
        try {
            return v != null ? Integer.parseInt(v.toString()) : def;
        } catch (Exception e) {
            return def;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> listOrDefault(Map<String, Object> map, String key, List<String> fallback) {
        Object v = map != null ? map.get(key) : null;
        if (v instanceof List<?> list && !list.isEmpty()) {
            List<String> out = new ArrayList<>();
            for (Object o : list) if (o != null) out.add(o.toString());
            return out;
        }
        return fallback != null ? fallback : List.of();
    }

    private static String formatNum(double val) {
        if (Math.abs(val - Math.rint(val)) < 1e-9 && Math.abs(val) < 1e15) {
            return String.valueOf((long) Math.rint(val));
        }
        return String.format(Locale.US, "%.4f", val).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private record TopicEntry(List<String> keywords, String answer) {}
    private record ComparisonEntry(String termA, String termB, String answer) {}

    private static final class MathParser {
        private final String str;
        private int pos = -1;
        private int ch;

        MathParser(String str) { this.str = str; }

        void nextChar() { ch = (++pos < str.length()) ? str.charAt(pos) : -1; }

        boolean eat(int charToEat) {
            while (ch == ' ') nextChar();
            if (ch == charToEat) {
                nextChar();
                return true;
            }
            return false;
        }

        double parse() {
            nextChar();
            double x = parseExpression();
            if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char) ch);
            return x;
        }

        double parseExpression() {
            double x = parseTerm();
            for (;;) {
                if (eat('+')) x += parseTerm();
                else if (eat('-')) x -= parseTerm();
                else return x;
            }
        }

        double parseTerm() {
            double x = parseFactor();
            for (;;) {
                if (eat('*')) x *= parseFactor();
                else if (eat('/')) x /= parseFactor();
                else return x;
            }
        }

        double parseFactor() {
            if (eat('+')) return parseFactor();
            if (eat('-')) return -parseFactor();

            double x;
            int startPos = this.pos;
            if (eat('(')) {
                x = parseExpression();
                if (!eat(')')) throw new RuntimeException("Missing ')'");
            } else if (eat('s')) {
                if (!eat('(')) throw new RuntimeException("Expected '(' after sqrt");
                x = Math.sqrt(parseExpression());
                if (!eat(')')) throw new RuntimeException("Missing ')'");
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                x = Double.parseDouble(str.substring(startPos, this.pos));
            } else {
                throw new RuntimeException("Unexpected char: " + (char) ch);
            }

            if (eat('^')) x = Math.pow(x, parseFactor());
            return x;
        }
    }
}
