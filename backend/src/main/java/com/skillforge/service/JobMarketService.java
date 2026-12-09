package com.skillforge.service;

import com.skillforge.entity.*;
import com.skillforge.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class JobMarketService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentSkillRepository studentSkillRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private GitHubProfileRepository gitHubProfileRepository;

    @Autowired
    private GitHubRepositoryRepository gitHubRepositoryRepository;

    @Autowired
    private SkillGapRepository skillGapRepository;

    @Autowired
    private SavedJobRepository savedJobRepository;

    @Autowired
    private DailyActivityRepository dailyActivityRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private GamificationService gamificationService;

    private StudentProfile getAuthenticatedProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Error: Current authenticated user not found."));
        return studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Error: Student profile not found."));
    }

    private Set<String> collectStudentSkills(Long profileId) {
        Set<String> skills = new HashSet<>();

        studentSkillRepository.findByStudentProfileId(profileId)
                .forEach(ss -> addTokens(skills, ss.getSkill().getName()));

        resumeRepository.findByStudentProfileId(profileId)
                .forEach(r -> addTokens(skills, r.getDetectedSkills()));

        gitHubProfileRepository.findByStudentProfileId(profileId).ifPresent(gh -> {
            gitHubRepositoryRepository.findByGitHubProfileId(gh.getId())
                    .forEach(repo -> addTokens(skills, repo.getLanguagesList()));
        });

        return skills;
    }

    private void addTokens(Set<String> target, String csv) {
        if (csv == null || csv.isBlank()) return;
        for (String part : csv.split("[,;|]")) {
            String clean = part.trim().toLowerCase();
            if (!clean.isEmpty()) target.add(clean);
        }
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getMarketIntelligence(String careerParam) {
        StudentProfile profile = getAuthenticatedProfile();
        String career = (careerParam != null && !careerParam.isBlank()) ? careerParam.trim() : profile.getTargetCareer();

        Set<String> studentSkills = collectStudentSkills(profile.getId());
        List<String> studentGaps = skillGapRepository.findByStudentProfileId(profile.getId()).stream()
                .map(sg -> sg.getSkill().getName())
                .collect(Collectors.toList());

        List<Resume> resumes = resumeRepository.findByStudentProfileId(profile.getId());
        String githubUsername = gitHubProfileRepository.findByStudentProfileId(profile.getId())
                .map(GitHubProfile::getUsername)
                .orElse(null);

        Map<String, Object> roleData = buildRoleMarketProfile(career, studentSkills, profile.getYear());
        roleData.put("targetCareer", profile.getTargetCareer());
        roleData.put("studentSkillCount", studentSkills.size());
        roleData.put("studentTopGaps", studentGaps.stream().limit(5).collect(Collectors.toList()));

        Map<String, Object> profileSummary = new HashMap<>();
        profileSummary.put("name", profile.getName());
        profileSummary.put("degree", profile.getDegree());
        profileSummary.put("college", profile.getCollege());
        profileSummary.put("year", profile.getYear());
        profileSummary.put("targetCareer", profile.getTargetCareer());
        profileSummary.put("resumeCount", resumes.size());
        profileSummary.put("githubUrl", githubUsername != null ? "https://github.com/" + githubUsername : "");
        roleData.put("studentProfileSummary", profileSummary);

        return roleData;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSavedJobs() {
        StudentProfile profile = getAuthenticatedProfile();
        return savedJobRepository.findByStudentProfileIdOrderByUpdatedAtDesc(profile.getId()).stream()
                .map(this::mapSavedJob)
                .collect(Collectors.toList());
    }

    @Transactional
    public Map<String, Object> saveJob(Map<String, Object> payload) {
        StudentProfile profile = getAuthenticatedProfile();
        String title = str(payload.get("title"), "Software Engineer");
        String company = str(payload.get("company"), "Company");
        String salary = str(payload.get("salary"), "Competitive");
        String jobType = str(payload.get("jobType"), "Full Time");
        String careerRole = str(payload.get("careerRole"), profile.getTargetCareer());
        String status = str(payload.get("status"), "SAVED").toUpperCase();
        String requiredSkills = str(payload.get("requiredSkills"), "");
        String notes = str(payload.get("notes"), "");
        String officialDomain = str(payload.get("officialDomain"), "");
        String applyUrl = str(payload.get("applyUrl"), "");
        String applyMode = str(payload.get("applyMode"), "OFFICIAL_WEBSITE");
        Integer matchScore = payload.get("matchScore") instanceof Number n ? n.intValue() : 75;

        SavedJob job = savedJobRepository
                .findByStudentProfileIdAndTitleIgnoreCaseAndCompanyIgnoreCase(profile.getId(), title, company)
                .orElseGet(SavedJob::new);

        boolean isNew = job.getId() == null;
        job.setStudentProfile(profile);
        job.setTitle(title);
        job.setCompany(company);
        job.setSalary(salary);
        job.setJobType(jobType);
        job.setCareerRole(careerRole);
        job.setMatchScore(matchScore);
        job.setStatus(status);
        if (!officialDomain.isBlank()) job.setOfficialDomain(officialDomain);
        if (!applyUrl.isBlank()) job.setApplyUrl(applyUrl);
        if (!applyMode.isBlank()) job.setApplyMode(applyMode);
        if (!requiredSkills.isBlank()) job.setRequiredSkills(requiredSkills);
        if (!notes.isBlank()) job.setNotes(notes);
        if ("APPLIED".equals(status) && job.getAppliedAt() == null) {
            job.setAppliedAt(LocalDateTime.now());
            if (job.getApplicationRef() == null) {
                job.setApplicationRef(generateRef());
            }
        }

        SavedJob saved = savedJobRepository.save(job);

        if (isNew && "APPLIED".equals(status)) {
            try {
                gamificationService.awardXP(profile.getId(), "JOB_APPLIED", "JOB_MARKET", saved.getId(), 15,
                        "Applied to " + title + " at " + company);
            } catch (Exception ignored) {}
        }

        return mapSavedJob(saved);
    }

    @Transactional
    public Map<String, Object> applyToJob(
            String title,
            String company,
            String salary,
            String jobType,
            String careerRole,
            Integer matchScore,
            String requiredSkills,
            String officialDomain,
            String applyUrl,
            String applyMode,
            Long resumeId,
            String coverNote,
            String portfolioUrl,
            MultipartFile file
    ) throws IOException {
        StudentProfile profile = getAuthenticatedProfile();

        Long attachedResumeId = null;
        String attachedResumeName = null;

        if (file != null && !file.isEmpty()) {
            Resume uploaded = resumeService.uploadResume(file);
            try {
                resumeService.analyzeResume(uploaded.getId());
            } catch (Exception ignored) {}
            attachedResumeId = uploaded.getId();
            attachedResumeName = uploaded.getFileName();
        } else if (resumeId != null) {
            Resume existing = resumeService.getResume(resumeId);
            attachedResumeId = existing.getId();
            attachedResumeName = existing.getFileName();
        }

        String resolvedMode = (applyMode != null && !applyMode.isBlank()) ? applyMode : "DIRECT_IN_APP";
        if ("DIRECT_IN_APP".equals(resolvedMode) && attachedResumeId == null) {
            throw new IllegalArgumentException("Please select an existing resume or upload a PDF resume to apply.");
        }

        SavedJob job = savedJobRepository
                .findByStudentProfileIdAndTitleIgnoreCaseAndCompanyIgnoreCase(profile.getId(), title, company)
                .orElseGet(SavedJob::new);

        job.setStudentProfile(profile);
        job.setTitle(str(title, "Software Engineer"));
        job.setCompany(str(company, "Company"));
        job.setSalary(str(salary, "Competitive"));
        job.setJobType(str(jobType, "Full Time"));
        job.setCareerRole(str(careerRole, profile.getTargetCareer()));
        job.setMatchScore(matchScore != null ? matchScore : 75);
        job.setRequiredSkills(str(requiredSkills, ""));
        job.setOfficialDomain(str(officialDomain, ""));
        job.setApplyUrl(str(applyUrl, ""));
        job.setApplyMode(resolvedMode);
        job.setStatus("APPLIED");
        if (attachedResumeId != null) job.setResumeId(attachedResumeId);
        if (attachedResumeName != null) job.setResumeFileName(attachedResumeName);
        if (coverNote != null && !coverNote.isBlank()) job.setCoverNote(coverNote.trim());
        if (portfolioUrl != null && !portfolioUrl.isBlank()) job.setPortfolioUrl(portfolioUrl.trim());
        if (job.getApplicationRef() == null || job.getApplicationRef().isBlank()) {
            job.setApplicationRef(generateRef());
        }
        job.setAppliedAt(LocalDateTime.now());

        SavedJob saved = savedJobRepository.save(job);

        try {
            gamificationService.awardXP(profile.getId(), "JOB_APPLIED", "JOB_MARKET", saved.getId(), 20,
                    "Submitted application for " + saved.getTitle() + " @ " + saved.getCompany());
            dailyActivityRepository.save(DailyActivity.builder()
                    .studentProfile(profile)
                    .activityType("JOB_APPLIED")
                    .description("Applied to " + saved.getTitle() + " at " + saved.getCompany() + " (Ref: " + saved.getApplicationRef() + ")")
                    .xpEarned(20)
                    .build());
            notificationService.createNotification(
                    profile.getUser(),
                    "CAREER",
                    "Application Submitted Successfully",
                    "Applied to " + saved.getTitle() + " at " + saved.getCompany()
                            + (attachedResumeName != null ? " with resume: " + attachedResumeName : "")
                            + " (Ref: " + saved.getApplicationRef() + ").",
                    "JOB_MARKET",
                    saved.getId()
            );
        } catch (Exception ignored) {}

        Map<String, Object> result = mapSavedJob(saved);
        result.put("message", "Applied successfully! Reference ID: " + saved.getApplicationRef());
        result.put("xpEarned", 20);
        return result;
    }

    @Transactional
    public Map<String, Object> updateSavedJobStatus(Long id, String status, String notes) {
        StudentProfile profile = getAuthenticatedProfile();
        SavedJob job = savedJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Saved job not found."));
        if (!job.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Unauthorized access.");
        }
        if (status != null && !status.isBlank()) {
            String next = status.trim().toUpperCase();
            job.setStatus(next);
            if ("APPLIED".equals(next) && job.getAppliedAt() == null) {
                job.setAppliedAt(LocalDateTime.now());
                if (job.getApplicationRef() == null) job.setApplicationRef(generateRef());
            }
        }
        if (notes != null) {
            job.setNotes(notes);
        }
        return mapSavedJob(savedJobRepository.save(job));
    }

    @Transactional
    public void deleteSavedJob(Long id) {
        StudentProfile profile = getAuthenticatedProfile();
        SavedJob job = savedJobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Saved job not found."));
        if (!job.getStudentProfile().getId().equals(profile.getId())) {
            throw new RuntimeException("Unauthorized access.");
        }
        savedJobRepository.delete(job);
    }

    private String generateRef() {
        return "SF-APP-" + (100000 + new Random().nextInt(900000));
    }

    private Map<String, Object> mapSavedJob(SavedJob j) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", j.getId());
        m.put("title", j.getTitle());
        m.put("company", j.getCompany());
        m.put("salary", j.getSalary());
        m.put("jobType", j.getJobType());
        m.put("careerRole", j.getCareerRole());
        m.put("matchScore", j.getMatchScore());
        m.put("status", j.getStatus());
        m.put("requiredSkills", j.getRequiredSkills() != null ? j.getRequiredSkills() : "");
        m.put("notes", j.getNotes() != null ? j.getNotes() : "");
        m.put("officialDomain", j.getOfficialDomain() != null ? j.getOfficialDomain() : "");
        m.put("applyUrl", j.getApplyUrl() != null ? j.getApplyUrl() : "");
        m.put("applyMode", j.getApplyMode() != null ? j.getApplyMode() : "OFFICIAL_WEBSITE");
        m.put("resumeId", j.getResumeId());
        m.put("resumeFileName", j.getResumeFileName() != null ? j.getResumeFileName() : "");
        m.put("coverNote", j.getCoverNote() != null ? j.getCoverNote() : "");
        m.put("portfolioUrl", j.getPortfolioUrl() != null ? j.getPortfolioUrl() : "");
        m.put("applicationRef", j.getApplicationRef() != null ? j.getApplicationRef() : "");
        m.put("appliedAt", j.getAppliedAt());
        m.put("updatedAt", j.getUpdatedAt());
        return m;
    }

    private Map<String, Object> buildRoleMarketProfile(String career, Set<String> studentSkills, Integer studentYear) {
        String key = career.toLowerCase();
        boolean isJunior = studentYear == null || studentYear <= 4;
        List<Map<String, Object>> topSkills;
        List<Map<String, Object>> jobs;
        List<Map<String, Object>> companies;

        if (key.contains("frontend") || key.contains("react")) {
            topSkills = List.of(
                    skillDemand("React", 96, studentSkills),
                    skillDemand("TypeScript", 86, studentSkills),
                    skillDemand("JavaScript", 94, studentSkills),
                    skillDemand("Next.js", 80, studentSkills),
                    skillDemand("Tailwind CSS", 76, studentSkills),
                    skillDemand("Testing", 64, studentSkills)
            );
            jobs = new ArrayList<>(List.of(
                    job("Frontend Developer (React / TypeScript)", "Freshworks", "₹10-16 LPA", "Full Time", "NEW", 0, "0-2 Years", true, true, "SaaS Unicorn", "freshworks.com", "https://www.freshworks.com/company/careers/", List.of("React", "TypeScript", "Tailwind CSS"), studentSkills, isJunior),
                    job("Software Engineer Intern – Frontend", "Zepto", "₹45k-65k / mo", "Onsite", "HOT", 0, "Fresher / Intern", true, true, "Quick-Commerce Unicorn", "zeptonow.com", "https://www.zeptonow.com/careers", List.of("React", "JavaScript", "Tailwind CSS"), studentSkills, isJunior),
                    job("Frontend Product Engineer (Next.js)", "Vercel", "₹24-38 LPA", "Remote", "HOT", 1, "0-2 Years", false, true, "Global DevTools Startup", "vercel.com", "https://vercel.com/careers", List.of("React", "Next.js", "TypeScript"), studentSkills, isJunior),
                    job("UI Engineer – Open Source Studio", "Appsmith", "₹12-20 LPA", "Remote", "NEW", 1, "0-2 Years", true, true, "YC / Series B Startup", "appsmith.com", "https://www.appsmith.com/careers", List.of("React", "TypeScript", "JavaScript"), studentSkills, isJunior),
                    job("Frontend Engineer – Product UI", "Linear", "₹26-42 LPA", "Remote", "FEATURED", 1, "1-3 Years", false, true, "Global Product Startup", "linear.app", "https://linear.app/careers", List.of("TypeScript", "React", "Testing"), studentSkills, isJunior),
                    job("UI Engineer (TypeScript & React)", "Notion", "₹18-28 LPA", "Remote", "FEATURED", 2, "1-3 Years", false, true, "Global SaaS Unicorn", "notion.so", "https://www.notion.so/careers", List.of("TypeScript", "React", "Testing"), studentSkills, isJunior),
                    job("Software Engineer – Web Frontend", "Google", "₹24-38 LPA", "Hybrid", "HOT", 2, "0-2 Years", false, false, "Big Tech", "google.com", "https://www.google.com/about/careers/applications/", List.of("React", "TypeScript", "JavaScript"), studentSkills, isJunior),
                    job("Frontend Engineer – SaaS Billing UI", "Chargebee", "₹12-18 LPA", "Hybrid", null, 2, "0-2 Years", true, true, "SaaS Startup", "chargebee.com", "https://www.chargebee.com/careers/", List.of("React", "TypeScript", "Next.js"), studentSkills, isJunior),
                    job("Frontend Developer – Testing Cloud", "BrowserStack", "₹14-22 LPA", "Hybrid", "NEW", 1, "0-2 Years", true, true, "Indian SaaS Startup", "browserstack.com", "https://www.browserstack.com/careers", List.of("React", "JavaScript", "Testing"), studentSkills, isJunior),
                    job("React UI Engineer", "Postman", "₹16-26 LPA", "Hybrid", "FEATURED", 2, "0-2 Years", false, true, "API Unicorn Startup", "postman.com", "https://www.postman.com/company/careers/", List.of("React", "TypeScript", "JavaScript"), studentSkills, isJunior)
            ));
            companies = List.of(
                    company("Vercel", 4.8, 65, "VC", "vercel.com", "https://vercel.com/careers", true),
                    company("Appsmith", 4.6, 40, "AP", "appsmith.com", "https://www.appsmith.com/careers", true),
                    company("BrowserStack", 4.5, 110, "BS", "browserstack.com", "https://www.browserstack.com/careers", true),
                    company("Postman", 4.7, 130, "PM", "postman.com", "https://www.postman.com/company/careers/", true),
                    company("Freshworks", 4.2, 280, "FR", "freshworks.com", "https://www.freshworks.com/company/careers/", true),
                    company("Google", 4.6, 520, "GO", "google.com", "https://www.google.com/about/careers/applications/", false)
            );
        } else if (key.contains("full") || key.contains("mern")) {
            topSkills = List.of(
                    skillDemand("React", 92, studentSkills),
                    skillDemand("Node.js", 88, studentSkills),
                    skillDemand("TypeScript", 86, studentSkills),
                    skillDemand("PostgreSQL", 82, studentSkills),
                    skillDemand("Docker", 78, studentSkills),
                    skillDemand("AWS", 72, studentSkills)
            );
            jobs = new ArrayList<>(List.of(
                    job("Full Stack Developer – SDE 1", "Groww", "₹14-22 LPA", "Hybrid", "FEATURED", 0, "0-2 Years", true, true, "Fintech Unicorn", "groww.in", "https://groww.in/careers", List.of("React", "Java", "PostgreSQL", "Docker"), studentSkills, isJunior),
                    job("Full Stack Engineer (Supabase / PG)", "Supabase", "₹22-35 LPA", "Remote", "HOT", 0, "0-2 Years", false, true, "YC Open-Source Startup", "supabase.com", "https://supabase.com/careers", List.of("TypeScript", "React", "PostgreSQL", "Docker"), studentSkills, isJunior),
                    job("Full Stack Product Engineer", "Sprinto", "₹12-20 LPA", "Remote", "NEW", 1, "0-2 Years", true, true, "Series B Compliance Startup", "sprinto.com", "https://sprinto.com/careers/", List.of("React", "Node.js", "PostgreSQL", "TypeScript"), studentSkills, isJunior),
                    job("Full Stack Software Engineer", "Meesho", "₹12-18 LPA", "Full Time", "NEW", 1, "0-2 Years", true, true, "E-Commerce Unicorn", "meesho.io", "https://www.meesho.io/jobs", List.of("React", "Node.js", "AWS"), studentSkills, isJunior),
                    job("Full Stack Engineer – GraphQL Cloud", "Hasura", "₹16-26 LPA", "Remote", "FEATURED", 1, "0-2 Years", false, true, "Developer Startup", "hasura.io", "https://hasura.io/careers/", List.of("TypeScript", "React", "PostgreSQL", "Docker"), studentSkills, isJunior),
                    job("Full Stack Engineer (New Grad)", "Stripe", "₹25-36 LPA", "Remote", "HOT", 1, "Fresher / Intern", false, false, "Fintech Leader", "stripe.com", "https://stripe.com/jobs", List.of("React", "Node.js", "PostgreSQL", "TypeScript"), studentSkills, isJunior),
                    job("Software Engineer – Full Stack", "Urban Company", "₹14-22 LPA", "Hybrid", "NEW", 2, "0-2 Years", true, true, "Consumer Startup", "urbancompany.com", "https://careers.urbancompany.com/", List.of("React", "Node.js", "AWS"), studentSkills, isJunior),
                    job("Software Engineer – Full Stack", "Shopify", "₹22-34 LPA", "Remote", "HOT", 2, "1-3 Years", false, false, "Commerce Platform", "shopify.com", "https://www.shopify.com/careers", List.of("TypeScript", "React", "Docker", "PostgreSQL"), studentSkills, isJunior),
                    job("Product Engineer – MERN Stack", "Unacademy", "₹10-16 LPA", "Onsite", null, 3, "0-2 Years", true, true, "EdTech Startup", "unacademy.com", "https://unacademy.com/careers", List.of("React", "Node.js", "MongoDB"), studentSkills, isJunior),
                    job("Graduate Full Stack Developer", "Zoho", "₹7-12 LPA", "Onsite", "NEW", 1, "Fresher / Intern", false, false, "Indian SaaS Leader", "zoho.com", "https://www.zoho.com/careers/", List.of("Java", "React", "PostgreSQL"), studentSkills, isJunior)
            ));
            companies = List.of(
                    company("Supabase", 4.9, 55, "SB", "supabase.com", "https://supabase.com/careers", true),
                    company("Sprinto", 4.6, 48, "SP", "sprinto.com", "https://sprinto.com/careers/", true),
                    company("Groww", 4.5, 145, "GR", "groww.in", "https://groww.in/careers", true),
                    company("Hasura", 4.6, 52, "HS", "hasura.io", "https://hasura.io/careers/", true),
                    company("Stripe", 4.8, 200, "ST", "stripe.com", "https://stripe.com/jobs", false),
                    company("Meesho", 4.3, 180, "MS", "meesho.io", "https://www.meesho.io/jobs", true)
            );
        } else if (key.contains("data") || key.contains("ai") || key.contains("ml")) {
            topSkills = List.of(
                    skillDemand("Python", 97, studentSkills),
                    skillDemand("PyTorch", 89, studentSkills),
                    skillDemand("Machine Learning", 95, studentSkills),
                    skillDemand("SQL", 84, studentSkills),
                    skillDemand("Docker", 76, studentSkills),
                    skillDemand("AWS", 74, studentSkills)
            );
            jobs = new ArrayList<>(List.of(
                    job("ML Engineer (GenAI & RAG)", "Sarvam AI", "₹16-28 LPA", "Full Time", "HOT", 0, "0-2 Years", true, true, "Indian GenAI Startup", "sarvam.ai", "https://www.sarvam.ai/careers", List.of("Python", "PyTorch", "Docker"), studentSkills, isJunior),
                    job("AI Agent & Tooling Engineer", "Composio", "₹16-30 LPA", "Remote", "HOT", 0, "0-2 Years", true, true, "AI Agents Startup", "composio.dev", "https://composio.dev/careers", List.of("Python", "Docker", "AWS"), studentSkills, isJunior),
                    job("AI Search & LLM Engineer", "Perplexity AI", "₹30-55 LPA", "Remote", "FEATURED", 1, "1-3 Years", false, true, "Global AI Startup", "perplexity.ai", "https://www.perplexity.ai/hub/careers", List.of("Python", "PyTorch", "Machine Learning"), studentSkills, isJunior),
                    job("ML & Open-Source Engineer", "Hugging Face", "₹28-48 LPA", "Remote", "HOT", 1, "1-3 Years", false, true, "AI Hub Startup", "huggingface.co", "https://apply.workable.com/huggingface/", List.of("Python", "PyTorch", "Docker"), studentSkills, isJunior),
                    job("Data Scientist – Fintech Risk", "PhonePe", "₹15-24 LPA", "Hybrid", "FEATURED", 1, "0-2 Years", true, true, "Fintech Unicorn", "phonepe.com", "https://www.phonepe.com/careers/", List.of("Python", "SQL", "Machine Learning"), studentSkills, isJunior),
                    job("AI Engineer – Safety & Models", "Anthropic", "₹38-65 LPA", "Hybrid", "HOT", 2, "1-3 Years", false, true, "Frontier AI Lab", "anthropic.com", "https://www.anthropic.com/careers", List.of("Python", "PyTorch", "Machine Learning"), studentSkills, isJunior),
                    job("AI Engineer – LLMs & Agents", "Google DeepMind", "₹35-60 LPA", "Hybrid", "HOT", 2, "1-3 Years", false, false, "Big Tech AI Lab", "deepmind.google", "https://deepmind.google/careers/", List.of("Python", "PyTorch", "Machine Learning"), studentSkills, isJunior),
                    job("Data Scientist – Applied NLP", "Microsoft", "₹22-36 LPA", "Remote", "FEATURED", 2, "0-2 Years", false, false, "Big Tech", "careers.microsoft.com", "https://careers.microsoft.com/", List.of("Python", "Machine Learning", "SQL"), studentSkills, isJunior),
                    job("AI Research Intern / Engineer", "Krutrim", "₹14-24 LPA", "Onsite", "NEW", 1, "Fresher / Intern", true, true, "Indian AI Startup", "olakrutrim.com", "https://www.olakrutrim.com/careers", List.of("Python", "PyTorch", "AWS"), studentSkills, isJunior),
                    job("Data Science Intern / Junior Analyst", "Acko", "₹9-15 LPA", "Hybrid", "NEW", 1, "Fresher / Intern", true, true, "InsurTech Startup", "acko.com", "https://www.acko.com/careers/", List.of("Python", "SQL", "Machine Learning"), studentSkills, isJunior)
            ));
            companies = List.of(
                    company("Sarvam AI", 4.8, 60, "SA", "sarvam.ai", "https://www.sarvam.ai/careers", true),
                    company("Composio", 4.7, 35, "CM", "composio.dev", "https://composio.dev/careers", true),
                    company("Perplexity AI", 4.8, 70, "PX", "perplexity.ai", "https://www.perplexity.ai/hub/careers", true),
                    company("Hugging Face", 4.9, 85, "HF", "huggingface.co", "https://apply.workable.com/huggingface/", true),
                    company("Anthropic", 4.9, 120, "AN", "anthropic.com", "https://www.anthropic.com/careers", true),
                    company("Google DeepMind", 4.9, 180, "GD", "deepmind.google", "https://deepmind.google/careers/", false)
            );
        } else if (key.contains("devops") || key.contains("cloud")) {
            topSkills = List.of(
                    skillDemand("Kubernetes", 93, studentSkills),
                    skillDemand("Docker", 95, studentSkills),
                    skillDemand("AWS", 92, studentSkills),
                    skillDemand("Terraform", 88, studentSkills),
                    skillDemand("CI/CD", 85, studentSkills),
                    skillDemand("Linux", 82, studentSkills)
            );
            jobs = new ArrayList<>(List.of(
                    job("Platform / DevOps Engineer", "Myntra", "₹12-18 LPA", "Hybrid", "NEW", 0, "0-2 Years", true, true, "E-Commerce Startup", "careers.myntra.com", "https://careers.myntra.com/", List.of("Docker", "Kubernetes", "CI/CD"), studentSkills, isJunior),
                    job("Cloud & DevOps Engineer (Test Grid)", "LambdaTest", "₹11-18 LPA", "Hybrid", "HOT", 0, "0-2 Years", true, true, "SaaS Startup", "lambdatest.com", "https://www.lambdatest.com/career", List.of("Docker", "Kubernetes", "AWS", "Linux"), studentSkills, isJunior),
                    job("Cloud Infrastructure Engineer", "Nykaa", "₹10-16 LPA", "Hybrid", "NEW", 1, "0-2 Years", true, true, "Consumer Tech", "nykaa.com", "https://www.nykaa.com/careers", List.of("AWS", "Docker", "Linux"), studentSkills, isJunior),
                    job("SRE / Cloud Automation Engineer", "BrowserStack", "₹15-24 LPA", "Hybrid", "FEATURED", 1, "0-2 Years", true, true, "Indian SaaS Unicorn", "browserstack.com", "https://www.browserstack.com/careers", List.of("AWS", "Docker", "Terraform", "CI/CD"), studentSkills, isJunior),
                    job("Systems / SRE Engineer", "Cloudflare", "₹22-35 LPA", "Remote", "HOT", 1, "1-3 Years", false, false, "Edge Cloud Leader", "cloudflare.com", "https://www.cloudflare.com/careers/", List.of("Kubernetes", "Docker", "AWS", "Terraform"), studentSkills, isJunior),
                    job("DevOps Engineer – Terraform", "HashiCorp", "₹16-24 LPA", "Remote", "NEW", 2, "0-2 Years", false, false, "Infra Cloud Leader", "hashicorp.com", "https://www.hashicorp.com/careers", List.of("Terraform", "Docker", "Linux"), studentSkills, isJunior),
                    job("Cloud Security Engineer (AWS + K8s)", "Palo Alto Networks", "₹18-28 LPA", "Hybrid", "FEATURED", 2, "1-3 Years", false, false, "Security Leader", "jobs.paloaltonetworks.com", "https://jobs.paloaltonetworks.com/", List.of("AWS", "Kubernetes", "CI/CD"), studentSkills, isJunior),
                    job("Junior Cloud / DevOps Engineer", "Darwinbox", "₹9-15 LPA", "Onsite", "NEW", 1, "Fresher / Intern", true, true, "HRTech Unicorn Startup", "darwinbox.com", "https://darwinbox.com/careers", List.of("AWS", "Docker", "Linux"), studentSkills, isJunior)
            ));
            companies = List.of(
                    company("LambdaTest", 4.4, 75, "LT", "lambdatest.com", "https://www.lambdatest.com/career", true),
                    company("BrowserStack", 4.5, 110, "BS", "browserstack.com", "https://www.browserstack.com/careers", true),
                    company("Darwinbox", 4.3, 90, "DB", "darwinbox.com", "https://darwinbox.com/careers", true),
                    company("Cloudflare", 4.7, 160, "CF", "cloudflare.com", "https://www.cloudflare.com/careers/", false),
                    company("HashiCorp", 4.6, 140, "HC", "hashicorp.com", "https://www.hashicorp.com/careers", false),
                    company("Myntra", 4.2, 110, "MN", "careers.myntra.com", "https://careers.myntra.com/", true)
            );
        } else {
            topSkills = List.of(
                    skillDemand("Java", 95, studentSkills),
                    skillDemand("Spring Boot", 94, studentSkills),
                    skillDemand("PostgreSQL", 82, studentSkills),
                    skillDemand("Docker", 79, studentSkills),
                    skillDemand("AWS", 80, studentSkills),
                    skillDemand("Microservices", 88, studentSkills)
            );
            jobs = new ArrayList<>(List.of(
                    job("Java Backend Developer – SDE 1", "Razorpay", "₹15-24 LPA", "Full Time", "HOT", 0, "0-2 Years", true, true, "Fintech Unicorn", "razorpay.com", "https://razorpay.com/jobs/", List.of("Java", "Spring Boot", "Microservices", "PostgreSQL"), studentSkills, isJunior),
                    job("Backend Engineer – Payments Core", "Juspay", "₹14-22 LPA", "Onsite", "HOT", 0, "Fresher / Intern", true, true, "Payments Startup", "juspay.io", "https://juspay.io/careers", List.of("Java", "PostgreSQL", "Microservices"), studentSkills, isJunior),
                    job("Backend Engineer (Java / Spring Boot)", "Swiggy", "₹14-20 LPA", "Hybrid", "NEW", 1, "0-2 Years", true, true, "FoodTech Unicorn", "careers.swiggy.com", "https://careers.swiggy.com/", List.of("Java", "Spring Boot", "PostgreSQL"), studentSkills, isJunior),
                    job("Backend Developer – Trading Systems", "Zerodha", "₹16-28 LPA", "Hybrid", "FEATURED", 1, "0-2 Years", false, true, "Bootstrapped Fintech Startup", "zerodha.com", "https://zerodha.com/careers/", List.of("PostgreSQL", "Docker", "Linux", "Microservices"), studentSkills, isJunior),
                    job("Java Developer – Graduate / Intern", "Flipkart", "₹12-18 LPA", "Hybrid", "FEATURED", 1, "Fresher / Intern", true, false, "E-Commerce Giant", "flipkartcareers.com", "https://www.flipkartcareers.com/", List.of("Java", "Spring Boot", "SQL"), studentSkills, isJunior),
                    job("Java Backend Engineer – Fintech", "Slice", "₹12-19 LPA", "Hybrid", "NEW", 1, "0-2 Years", true, true, "Fintech Startup", "sliceit.com", "https://www.sliceit.com/careers", List.of("Java", "Spring Boot", "AWS", "PostgreSQL"), studentSkills, isJunior),
                    job("Java Microservices Engineer", "PhonePe", "₹18-26 LPA", "Remote", "FEATURED", 2, "1-3 Years", false, true, "Fintech Unicorn", "phonepe.com", "https://www.phonepe.com/careers/", List.of("Java", "Spring Boot", "Docker", "AWS"), studentSkills, isJunior),
                    job("Software Engineer – Backend Platform", "Atlassian", "₹22-35 LPA", "Remote", "HOT", 2, "0-2 Years", false, false, "Global SaaS", "atlassian.com", "https://www.atlassian.com/company/careers", List.of("Java", "AWS", "Docker", "Microservices"), studentSkills, isJunior),
                    job("Java Developer – Fintech Core", "CRED", "₹14-22 LPA", "Full Time", null, 2, "1-3 Years", false, true, "Fintech Unicorn", "careers.cred.club", "https://careers.cred.club/", List.of("Java", "Spring Boot", "Microservices"), studentSkills, isJunior),
                    job("Backend Engineer – Enterprise SaaS", "Keka", "₹9-14 LPA", "Onsite", "NEW", 1, "Fresher / Intern", true, true, "Growth HRTech Startup", "keka.com", "https://www.keka.com/careers", List.of("Java", "PostgreSQL", "REST API"), studentSkills, isJunior)
            ));
            companies = List.of(
                    company("Razorpay", 4.7, 180, "RZ", "razorpay.com", "https://razorpay.com/jobs/", true),
                    company("Juspay", 4.5, 95, "JP", "juspay.io", "https://juspay.io/careers", true),
                    company("Zerodha", 4.8, 45, "ZD", "zerodha.com", "https://zerodha.com/careers/", true),
                    company("PhonePe", 4.6, 210, "PP", "phonepe.com", "https://www.phonepe.com/careers/", true),
                    company("Swiggy", 4.3, 195, "SW", "careers.swiggy.com", "https://careers.swiggy.com/", true),
                    company("Atlassian", 4.8, 160, "AT", "atlassian.com", "https://www.atlassian.com/company/careers", false)
            );
        }

        // Sort jobs by best fit score descending, then freshest
        jobs.sort((a, b) -> {
            int cmp = Integer.compare(((Number) b.get("fitScore")).intValue(), ((Number) a.get("fitScore")).intValue());
            if (cmp != 0) return cmp;
            return Integer.compare(((Number) a.get("daysAgo")).intValue(), ((Number) b.get("daysAgo")).intValue());
        });

        long matchedCount = topSkills.stream().filter(s -> Boolean.TRUE.equals(s.get("hasSkill"))).count();
        int overallFit = topSkills.isEmpty() ? 50 : (int) Math.round(((double) matchedCount / topSkills.size()) * 100);

        Map<String, Object> out = new HashMap<>();
        out.put("career", career);
        out.put("overallSkillFit", overallFit);
        out.put("topSkills", topSkills);
        out.put("recentJobs", jobs);
        out.put("topCompanies", companies);
        out.put("trustedPortals", buildTrustedPortals(career));
        return out;
    }

    private List<Map<String, Object>> buildTrustedPortals(String career) {
        String encoded = java.net.URLEncoder.encode(career, java.nio.charset.StandardCharsets.UTF_8);
        String slug = career.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return List.of(
                portal("Wellfound (AngelList)", "wellfound.com", "Startup Jobs", "Seed to Series C startups with transparent salary & equity ranges.", "https://wellfound.com/jobs", "STARTUP"),
                portal("Y Combinator Startups", "workatastartup.com", "Startup Jobs", "Direct applications to YC-funded startups (Stripe, Razorpay, Groww alumni).", "https://www.workatastartup.com/jobs", "STARTUP"),
                portal("Instahyre", "instahyre.com", "Product Startups", "Curated high-growth Indian product & unicorn startup hiring.", "https://www.instahyre.com/", "STARTUP"),
                portal("Cutshort", "cutshort.io", "Startup & Tech", "AI-matched Indian startup tech roles with direct founder/recruiter chat.", "https://cutshort.io/jobs", "STARTUP"),
                portal("LinkedIn Jobs (Last 24h)", "linkedin.com", "Latest Jobs", "Pre-filtered latest " + career + " openings posted in the last 24 hours.", "https://www.linkedin.com/jobs/search/?keywords=" + encoded + "&f_TPR=r86400", "LATEST"),
                portal("Indeed India (Latest)", "in.indeed.com", "Latest Jobs", "Fresh " + career + " jobs sorted by most recent date.", "https://in.indeed.com/jobs?q=" + encoded + "&sort=date", "LATEST"),
                portal("Naukri Tech Jobs", "naukri.com", "Latest Jobs", "India's largest verified IT & software engineering hiring portal.", "https://www.naukri.com/" + slug + "-jobs", "LATEST"),
                portal("Internshala", "internshala.com", "Fresher & Interns", "Verified student internships and fresher software jobs with stipend info.", "https://internshala.com/internships/", "FRESHER"),
                portal("Unstop", "unstop.com", "Fresher & Campus", "Hackathon hiring challenges, off-campus drives & fresher roles.", "https://unstop.com/jobs", "FRESHER"),
                portal("Remote OK", "remoteok.com", "Remote Startups", "Verified global remote engineering jobs at startups worldwide.", "https://remoteok.com/remote-" + slug + "-jobs", "REMOTE"),
                portal("We Work Remotely", "weworkremotely.com", "Remote Startups", "Curated remote software engineering roles at product startups.", "https://weworkremotely.com/categories/remote-programming-jobs", "REMOTE"),
                portal("Arc.dev", "arc.dev", "Remote Startups", "Vetted remote developer roles at US & global startups.", "https://arc.dev/remote-jobs", "REMOTE")
        );
    }

    private Map<String, Object> portal(String name, String domain, String category, String description, String url, String badge) {
        Map<String, Object> p = new HashMap<>();
        p.put("name", name);
        p.put("domain", domain);
        p.put("category", category);
        p.put("description", description);
        p.put("url", url);
        p.put("badge", badge);
        p.put("verified", true);
        return p;
    }

    private Map<String, Object> company(String name, double rating, int openings, String logo, String officialDomain, String careersUrl, boolean isStartup) {
        Map<String, Object> c = new HashMap<>();
        c.put("name", name);
        c.put("rating", rating);
        c.put("openings", openings);
        c.put("logo", logo);
        c.put("officialDomain", officialDomain);
        c.put("careersUrl", careersUrl);
        c.put("isStartup", isStartup);
        c.put("verified", true);
        return c;
    }

    private Map<String, Object> skillDemand(String skill, int demand, Set<String> studentSkills) {
        String sLow = skill.toLowerCase();
        boolean hasSkill = studentSkills.stream().anyMatch(st -> st.equals(sLow) || st.contains(sLow) || sLow.contains(st));
        Map<String, Object> m = new HashMap<>();
        m.put("skill", skill);
        m.put("demand", demand);
        m.put("hasSkill", hasSkill);
        return m;
    }

    private Map<String, Object> job(
            String title, String company, String salary, String type, String tag, int daysAgo,
            String experienceLevel, boolean directApplySupported, boolean isStartup, String companyStage,
            String officialDomain, String applyUrl,
            List<String> reqSkills, Set<String> studentSkills, boolean isJuniorStudent) {
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String r : reqSkills) {
            String rLow = r.toLowerCase();
            boolean has = studentSkills.stream().anyMatch(st -> st.equals(rLow) || st.contains(rLow) || rLow.contains(st));
            if (has) matched.add(r); else missing.add(r);
        }
        int fit = reqSkills.isEmpty() ? 70 : (int) Math.round(((double) matched.size() / reqSkills.size()) * 100);
        boolean recommendedForProfile = fit >= 50 || (isJuniorStudent && (experienceLevel.contains("Fresher") || experienceLevel.contains("0-2")));
        Map<String, Object> m = new HashMap<>();
        m.put("title", title);
        m.put("company", company);
        m.put("salary", salary);
        m.put("type", type);
        m.put("tag", tag);
        m.put("daysAgo", daysAgo);
        m.put("experienceLevel", experienceLevel);
        m.put("directApplySupported", directApplySupported);
        m.put("isStartup", isStartup);
        m.put("companyStage", companyStage);
        m.put("officialDomain", officialDomain);
        m.put("applyUrl", applyUrl);
        m.put("verified", true);
        m.put("recommendedForProfile", recommendedForProfile);
        m.put("requiredSkills", reqSkills);
        m.put("matchedSkills", matched);
        m.put("missingSkills", missing);
        m.put("fitScore", fit);
        return m;
    }

    private String str(Object o, String def) {
        if (o == null) return def;
        String s = o.toString().trim();
        return s.isEmpty() ? def : s;
    }
}
