# SkillForge AI — Unified AI Career Intelligence & Skill Development Platform

SkillForge AI is a full-stack AI career intelligence platform built for university students, final-year job seekers, and early-career software developers. Instead of scattered tools for resumes, roadmaps, mock interviews, and study tracking, SkillForge AI connects everything into one continuous feedback loop:

```text
ANALYZE -> IDENTIFY -> LEARN -> BUILD -> PRACTICE -> TRACK -> RE-ANALYZE
```

It answers the core question every student faces:
**"Given my current skills, resume, GitHub repos, and target role — what exact skill, project, or practice target should I do today to get job-ready?"**

---

## 1. What SkillForge AI Does (13+ Integrated Modules)

1. **01 Profile & Secure Account (`JWT + BCrypt`)**: Manages student academic profile, target career track, XP/Level progression, and full personalization context.
2. **02 Resume Analyzer & Bullet Enhancer**: Parses uploaded PDF resumes (Apache PDFBox), computes a multi-category ATS score (Skills, Sections, Metrics, Action Verbs, Structure), flags missing role keywords, compares two resume versions, and rewrites weak bullet points with measurable impact.
3. **03 GitHub Profile & Recruiter Audit**: Syncs public GitHub repositories via the GitHub API, visualizes multi-language breakdown, generates AI READMEs and repository code audits, creates a Developer Persona, and drafts 1-click cold outreach pitches for recruiters or startup founders.
4. **04 Skill Gap & Career Intelligence**: Maps current student skills against target career benchmarks (`Java Backend Developer`, `Full-Stack Developer`, `Frontend Developer`, `Data Scientist / AI Engineer`, `DevOps Engineer`), ranks gap severity/priority, and runs quick skill diagnostics/proficiency upgrades.
5. **05 Personalized Learning Roadmap**: Generates ordered learning milestones matched to priority skill gaps with duration estimates, prerequisites, and completion progress synced to analytics.
6. **06 AI Project Recommendations & Mentor**: Recommends gap-closing portfolio projects with tech stacks, complexity levels, and an embedded interactive AI project mentor Q&A.
7. **07 AI Mock Interview Prep**: Conducts role-, difficulty-, and project-aware technical and behavioral interviews (supports voice TTS/STT + text), evaluates answers on 5 criteria with covered/missing key points and ideal model answers, tracks stats, and exports reports.
8. **08 Daily Targets & 30-Day Streak Heatmap**: Auto-generates daily targets from skill gaps, roadmap modules, and active projects (`AI Generate Today's Plan`); tracks full task lifecycle (`Start`, `Complete with Proof`, `Skip`, `Edit`), quick presets, 30-day consistency heatmap, XP rewards (`+20 XP`), and Markdown export.
9. **09 Gamification, Analytics & Badges**: Live 4-pillar Career Readiness breakdown (`Skills`, `Projects`, `Interview`, `Consistency`), XP transaction history, levels, and achievement badges.
10. **10 Research Paper Assistant**: Supports PDF upload and direct text/abstract import; delivers structured AI summaries, methodology/limitation breakdowns, evidence-grounded paper Q&A, flip flashcards with mastery tracking, study plan, APA/IEEE/BibTeX citations, paper comparison, and Markdown study guide export.
11. **11 Job Market Intelligence & Applied Tracker**: Displays role demand, salary trends, hiring hubs, verified company & startup portals, official application links, and an in-app PDF resume attachment + Reference ID tracker synced with notifications.
12. **12 Cover Letter AI**: Generates role- and company-tailored cover letters with ATS keyword match scoring, inline editing, XP reward, and saved history.
13. **13 Deep Focus Timer (Pomodoro)**: Persisted Pomodoro sprints linked directly to today's daily targets (or launched directly from any target card) with `+XP` rewards and daily focus minutes tracking.
14. **Global Full-Context AI Assistant**: Floating + embedded AI assistant connected directly to the student's live database snapshot (readiness pillars, resume score, GitHub, roadmap, targets, interviews, jobs, papers) alongside coding snippets, technical comparisons (`SQL vs NoSQL`, etc.), live clock/date, math/unit conversions, and public knowledge lookup.

---

## 2. Benefits for Students

- **Zero Fragmentation:** Resume ATS check, GitHub audit, DSA/tech interview practice, daily habit streaks, study papers, cover letters, and job tracking all share one live profile.
- **Clarity Over Guesswork:** Shows exact lowest-scoring readiness pillar and concrete next actions instead of generic career advice.
- **Consistency Habit Building:** 30-day heatmap, streaks, Pomodoro sprints, and XP rewards turn long-term placement prep into measurable daily wins.
- **Works With or Without Paid API Keys:** Runs smoothly offline/locally via deterministic fallback + curated engines, and upgrades automatically when `AI_API_KEY` (Gemini) is configured.

---

## 3. What Makes SkillForge AI Unique

1. **Closed Cross-Module Intelligence:** Completing a mock interview, finishing a roadmap step, or checking off a daily target automatically recalculates your `CareerAnalytics` readiness pillars, awards XP, updates streaks, and logs notifications.
2. **Full-Database Context in AI Assistant:** Unlike generic chatbots, SkillForge's assistant inspects your actual uploaded resume, GitHub metrics, pending today targets, skill gaps, and lowest pillar score to give concrete personalized solutions.
3. **Dual-Tier AI Dispatcher (`AIServiceDispatcher`):** Routes seamlessly to Google Gemini (`GeminiAIService`) when `AI_API_KEY` is provided and gracefully falls back to `FallbackAIService` + `GlobalAssistantEngine` so the platform never crashes due to missing or rate-limited API keys.
4. **Honest Verified Job Tracking:** Clearly distinguishes verified external company application portals (`Apply on Official Website`) from in-app resume attachment & tracking (`Applied Tracker`).

---

## 4. Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Frontend** | React 19, Vite 8, Tailwind CSS v4, React Router v7, Recharts, Lucide React, Axios |
| **Backend** | Java 17+, Spring Boot 3.2.2, Spring Security (Stateless JWT + BCrypt), Spring Data JPA / Hibernate, Apache PDFBox |
| **Database** | Persistent H2 file DB (`./data/skillforge`) by default locally; PostgreSQL 15 ready for Docker & Cloud |
| **DevOps & Deployment** | Multi-stage Dockerfiles (Nginx + JRE 17), Docker Compose with PostgreSQL healthchecks, `/api/health` readiness endpoint |

---

## 5. Getting Started & Deployment

### Option A: Run Locally (Zero Extra Setup)
1. **Start Backend** (`http://localhost:8081`, uses persistent H2 file DB at `backend/data/skillforge`):
   ```powershell
   cd backend
   .\build.ps1 spring-boot:run
   ```
2. **Start Frontend** (`http://localhost:5173`):
   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

### Option B: Run Full Stack with Docker Compose (PostgreSQL 15 + Backend + Nginx Frontend)
1. Copy `.env.example` to `.env` and set a strong `JWT_SECRET` (plus optional `AI_API_KEY` & `GITHUB_TOKEN`):
   ```bash
   cp .env.example .env
   docker compose up --build -d
   ```
2. Open `http://localhost:5173` (Backend health check: `http://localhost:8081/api/health`).

### Environment Variables Reference (`.env.example`)
- `PORT`: Backend port (default `8081`)
- `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `DATABASE_DRIVER`, `JPA_DIALECT`
- `JWT_SECRET`: Strong 64+ character secret key for production JWT signing
- `FRONTEND_URL`: Allowed CORS origin(s) (comma-separated supported)
- `VITE_API_URL`: Backend URL baked into frontend build
- `AI_API_KEY` *(optional)*: Google Gemini API key
- `GITHUB_TOKEN` *(optional)*: GitHub Personal Access Token for higher API rate limits

### Option C: Live Cloud Hosting (Free Tier — Render Backend + Vercel / GitHub Pages Frontend)
1. **Backend + PostgreSQL (`Render.com`)**:
   - Sign in at [render.com](https://render.com) with GitHub -> **New +** -> **Blueprint** -> select `bravoayushkumar-creator/Skill-forge-AI` (uses [`render.yaml`](render.yaml) automatically).
   - Once deployed, copy your live backend URL (e.g. `https://skillforge-backend.onrender.com`).
2. **Frontend (`Vercel` — Recommended)**:
   - Import `bravoayushkumar-creator/Skill-forge-AI` on Vercel with Root Directory = `frontend`, Framework = `Vite`, and Environment Variable `VITE_API_URL=https://skillforge-backend.onrender.com` ([`frontend/vercel.json`](frontend/vercel.json) handles React Router rewrites).
   - Update `FRONTEND_URL` on Render to include your Vercel domain for CORS.
3. *(Optional)* **Frontend on GitHub Pages**: Enable **Settings -> Pages -> Source: GitHub Actions**, add repo variable `VITE_API_URL` pointing to your Render backend URL, and run the **Deploy Frontend to GitHub Pages** workflow.

---

## 6. Verification

- **Backend Automated Tests:** `51/51` unit tests passing (`.\build.ps1 test`)
- **Backend Executable Package:** `.\build.ps1 package -DskipTests` (`BUILD SUCCESS`)
- **Frontend Production Build:** `npm run build` (`0` errors)
