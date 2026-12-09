import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api from '../services/api';
import AiChatWidget from '../components/AiChatWidget';
import PomodoroTimer from '../components/PomodoroTimer';
import {
  Trophy,
  Flame,
  Award,
  BookOpen,
  FolderKanban,
  MessageSquareText,
  CheckCircle2,
  Clock,
  ArrowRight,
  Sparkles,
  TrendingUp,
  Target,
  Zap,
  Activity,
  ChevronRight,
  AlertCircle,
  Compass,
  FileText,
  GitBranch,
  Layers,
  Gauge,
  Radio,
  Briefcase,
  BookMarked,
  Plus,
  RefreshCw,
  ShieldCheck,
  PenLine,
  Timer
} from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, BarChart, Bar } from 'recharts';

export default function Dashboard() {
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [analytics, setAnalytics] = useState(null);
  const [gamification, setGamification] = useState(null);
  const [savedJobs, setSavedJobs] = useState([]);
  const [focusToday, setFocusToday] = useState(null);
  const [researchProfile, setResearchProfile] = useState(null);
  const [aiStatus, setAiStatus] = useState(null);

  const [quickTargetTitle, setQuickTargetTitle] = useState('');
  const [addingTarget, setAddingTarget] = useState(false);
  const [generatingPlan, setGeneratingPlan] = useState(false);

  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    window.scrollTo(0, 0);
    fetchAllDashboardData();
  }, []);

  const fetchAllDashboardData = async () => {
    try {
      const [dbRes, analRes, gamRes, jobsRes, focusRes, resProfRes, aiRes] = await Promise.allSettled([
        api.get('/api/dashboard'),
        api.get('/api/analytics'),
        api.get('/api/gamification'),
        api.get('/api/job-market/saved'),
        api.get('/api/focus-sessions/today'),
        api.get('/api/research/profile'),
        api.get('/api/auth/ai-status'),
      ]);

      if (dbRes.status === 'fulfilled') setData(dbRes.value.data);
      else setError('Unable to fetch dashboard data. Please verify backend connection.');

      if (analRes.status === 'fulfilled') setAnalytics(analRes.value.data);
      if (gamRes.status === 'fulfilled') setGamification(gamRes.value.data);
      if (jobsRes.status === 'fulfilled') setSavedJobs(jobsRes.value.data || []);
      if (focusRes.status === 'fulfilled') setFocusToday(focusRes.value.data);
      if (resProfRes.status === 'fulfilled') setResearchProfile(resProfRes.value.data);
      if (aiRes.status === 'fulfilled') setAiStatus(aiRes.value.data);
    } catch {
      setError('Unable to fetch dashboard data. Please verify backend connection.');
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  const handleRefresh = () => {
    setRefreshing(true);
    fetchAllDashboardData();
  };

  const handleToggleTarget = async (id, currentStatus) => {
    const nextStatus = currentStatus === 'COMPLETED' ? 'NOT_STARTED' : 'COMPLETED';
    try {
      await api.patch(`/api/targets/${id}/status`, { status: nextStatus });
      fetchAllDashboardData();
    } catch {}
  };

  const handleQuickAddTarget = async (e) => {
    e.preventDefault();
    if (!quickTargetTitle.trim()) return;
    setAddingTarget(true);
    try {
      await api.post('/api/targets', {
        title: quickTargetTitle.trim(),
        targetType: 'LEARNING',
        targetDate: new Date().toISOString().split('T')[0],
      });
      setQuickTargetTitle('');
      fetchAllDashboardData();
    } catch {} finally {
      setAddingTarget(false);
    }
  };

  const handleGenerateDailyPlan = async () => {
    setGeneratingPlan(true);
    try {
      await api.post('/api/daily-targets/generate');
      fetchAllDashboardData();
    } catch {} finally {
      setGeneratingPlan(false);
    }
  };

  const getGreeting = () => {
    const hour = new Date().getHours();
    if (hour < 12) return 'Good Morning';
    if (hour < 18) return 'Good Afternoon';
    return 'Good Evening';
  };

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[70vh] gap-4">
        <div className="relative flex items-center justify-center">
          <div className="w-16 h-16 rounded-full border-4 border-blue-200 border-t-blue-600 animate-spin" />
          <Compass className="w-6 h-6 text-blue-600 absolute animate-pulse" />
        </div>
        <p className="text-xs font-bold text-gray-600 dark:text-gray-300 font-mono tracking-wider uppercase">
          Initializing SkillForge AI Career Intelligence...
        </p>
      </div>
    );
  }

  if (error || !data) {
    return (
      <div className="bg-red-50 dark:bg-red-950/20 border border-red-200 dark:border-red-900/50 p-6 rounded-2xl text-red-700 dark:text-red-300 flex items-center gap-3">
        <AlertCircle className="w-6 h-6 shrink-0 text-red-500" />
        <div>
          <h4 className="font-bold text-sm">Dashboard Connection Warning</h4>
          <p className="text-xs mt-1">{error || 'Could not retrieve data from backend.'}</p>
          <button onClick={fetchAllDashboardData} className="mt-3 text-xs bg-red-600 text-white font-semibold px-4 py-2 rounded-xl hover:bg-red-700 transition-colors shadow-sm">
            Retry Connection
          </button>
        </div>
      </div>
    );
  }

  const {
    student = {},
    careerReadiness = 0,
    skills = [],
    skillGaps = [],
    roadmap = [],
    projectRecommendation = [],
    interview = [],
    dailyTargets = [],
    consistency = 0,
    achievements = [],
    recentActivity = [],
    aiInsight = 'Upload your resume or connect GitHub to unlock personalized career diagnostics.'
  } = data;

  const activeProvider = aiStatus?.provider || 'FALLBACK';
  const targetCareer = student.targetCareer || 'Java Backend Developer';

  // Real metrics derived from backend responses
  const unlockedBadgesCount = achievements.filter(a => a.unlocked).length;
  const totalBadgesCount = achievements.length;
  const currentLevel = gamification?.level ?? student.currentLevel ?? 1;
  const levelTitle = gamification?.title || 'Aspiring Engineer';
  const totalXp = gamification?.totalXp ?? student.currentXp ?? 0;
  const xpProgressPct = Math.round(gamification?.progressPercentage ?? 0);
  const appliedCount = savedJobs.filter(j => j.status === 'APPLIED' || j.status === 'INTERVIEWING' || j.status === 'OFFER').length;
  const completedTargetsToday = dailyTargets.filter(t => t.status === 'COMPLETED').length;
  const focusMinutesToday = focusToday?.todayFocusMinutes ?? 0;
  const focusSessionsToday = focusToday?.sessionsCount ?? 0;

  // Readiness circular SVG math
  const radius = 48;
  const circumference = 2 * Math.PI * radius;
  const strokeDashoffset = circumference - (careerReadiness / 100) * circumference;

  const skillsScore = analytics?.skillsScore ?? 0;
  const projectsScore = analytics?.projectsScore ?? 0;
  const interviewScore = analytics?.interviewScore ?? 0;
  const consistencyScore = analytics?.consistencyScore ?? 0;

  const pillarBars = [
    { name: 'Skills', score: skillsScore, weight: '35%', route: '/skill-gap' },
    { name: 'Projects', score: projectsScore, weight: '25%', route: '/project-recommendations' },
    { name: 'Interview', score: interviewScore, weight: '25%', route: '/interview-prep' },
    { name: 'Consistency', score: consistencyScore, weight: '15%', route: '/daily-targets' },
  ];

  // Top 3 Priorities
  const topGaps = skillGaps.slice(0, 3);
  const highestPriorityGap = topGaps.length > 0 ? topGaps[0] : null;

  // Dynamic Next Best Action based on real user progress
  const nextBestAction = (() => {
    if (skills.length === 0) {
      return {
        badge: 'STEP 1 • PROFILE CALIBRATION',
        title: 'Upload Your Resume or Sync GitHub Profile',
        reason: 'We have not detected your technical skills yet. Uploading a PDF resume or connecting GitHub immediately calculates your skill gaps and job match %.',
        impact: '+20 Points potential boost after skill extraction',
        cta: 'Analyze Resume Now',
        route: '/resume-analyzer',
        secondaryCta: 'Sync GitHub',
        secondaryRoute: '/github-analyzer',
      };
    }
    if (roadmap.length === 0 && skillGaps.length > 0) {
      return {
        badge: 'STEP 2 • ROADMAP ACTIVATION',
        title: `Generate Your ${targetCareer} Learning Roadmap`,
        reason: `We identified ${skillGaps.length} skill gap(s), led by ${highestPriorityGap?.skillName || 'core skills'}. Generate a structured milestone roadmap.`,
        impact: '+12 Points to Career Readiness Score',
        cta: 'Build Roadmap',
        route: '/learning-roadmap',
      };
    }
    if (highestPriorityGap && !projectRecommendation.some(p => p.completed)) {
      return {
        badge: 'HIGH PRIORITY • PORTFOLIO EVIDENCE',
        title: `Build a ${highestPriorityGap.skillName} Portfolio Project`,
        reason: aiInsight,
        impact: '+15 Points & +200 XP upon project completion',
        cta: 'View Project Specs',
        route: '/project-recommendations',
      };
    }
    if (!interview.some(i => i.status === 'COMPLETED')) {
      return {
        badge: 'HIGH PRIORITY • INTERVIEW READINESS',
        title: `Take an AI Voice Mock Interview for ${targetCareer}`,
        reason: 'Mock interviews account for 25% of your Career Readiness Score and provide rubric-level strengths & model answers.',
        impact: '+15 to +25 Points & up to 300 XP',
        cta: 'Start Mock Interview',
        route: '/interview-prep',
      };
    }
    return {
      badge: 'CAREER ACCELERATION',
      title: `Apply to Top Profile-Matched ${targetCareer} Roles`,
      reason: `Your readiness is ${careerReadiness}% with ${skills.length} verified skills. Start submitting direct applications with your resume.`,
      impact: '+20 XP per verified application',
      cta: 'Open Verified Jobs',
      route: '/job-market',
    };
  })();

  // Journey stages
  const journeyStages = [
    { id: 'profile', name: 'PROFILE', label: 'Student Profile', route: '/profile', completed: !!(student.name && student.college && student.targetCareer) },
    { id: 'skills', name: 'SKILLS', label: `${skills.length} Verified`, route: '/resume-analyzer', completed: skills.length > 0 },
    { id: 'learning', name: 'LEARNING', label: roadmap.length ? `${roadmap.filter(r => r.status === 'COMPLETED').length}/${roadmap.length} Done` : 'Adaptive Roadmap', route: '/learning-roadmap', completed: roadmap.some(r => r.status === 'COMPLETED') },
    { id: 'projects', name: 'PROJECTS', label: projectRecommendation.length ? `${projectRecommendation.filter(p => p.completed).length} Built` : 'AI Projects', route: '/project-recommendations', completed: projectRecommendation.some(p => p.completed) },
    { id: 'interview', name: 'INTERVIEW', label: interview.length ? `${interview.length} Session(s)` : 'Mock Interview', route: '/interview-prep', completed: interview.some(i => i.score > 0) },
    { id: 'jobs', name: 'JOB READY', label: appliedCount > 0 ? `${appliedCount} Applied` : 'Apply & Track', route: '/job-market', completed: careerReadiness >= 75 || appliedCount > 0 },
  ];

  // Real trajectory label
  const trajectoryLabel = careerReadiness >= 75
    ? 'Interview & Job Ready'
    : careerReadiness >= 40
    ? 'Active Acceleration'
    : skills.length > 0
    ? 'Foundation Built'
    : 'Awaiting Calibration';

  return (
    <div className="space-y-6 max-w-[1400px] mx-auto pb-10">

      {/* ==================== 1. BRANDED HEADER & QUICK LAUNCHPAD ==================== */}
      <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4 border-b border-gray-200/80 dark:border-gray-800/80 pb-5">
        <div>
          <div className="flex items-center gap-2.5 flex-wrap">
            <span className="text-[11px] font-mono font-bold uppercase tracking-widest text-blue-600 dark:text-blue-400 bg-blue-50 dark:bg-blue-950/60 border border-blue-200 dark:border-blue-800/60 px-3 py-1 rounded-full">
              SKILLFORGE AI • CAREER COMMAND CENTER
            </span>
            <span className={`text-[10px] font-bold font-mono px-2.5 py-0.5 rounded-full border ${
              activeProvider === 'REAL_GEMINI'
                ? 'bg-emerald-50 dark:bg-emerald-950/60 border-emerald-300 dark:border-emerald-700 text-emerald-800 dark:text-emerald-200'
                : 'bg-amber-50 dark:bg-amber-950/60 border-amber-300 dark:border-amber-700 text-amber-800 dark:text-amber-200'
            }`}>
              {activeProvider === 'REAL_GEMINI' ? '✨ Gemini LLM Engine' : '⚡ Heuristic AI Engine'}
            </span>
          </div>

          <h1 className="text-2xl sm:text-3xl font-black text-gray-900 dark:text-white tracking-tight mt-2">
            {getGreeting()}, {student.name || 'Student'}!
          </h1>
          <p className="text-xs sm:text-sm text-gray-500 dark:text-gray-400 mt-0.5 flex items-center gap-2 flex-wrap">
            <span>Career Goal: <strong className="text-gray-900 dark:text-gray-100 font-semibold">{targetCareer}</strong></span>
            {student.college && <span className="text-gray-400">• {student.degree} (Year {student.year})</span>}
          </p>
        </div>

        {/* Header Action Shortcuts */}
        <div className="flex items-center gap-2 flex-wrap">
          <Link to="/resume-analyzer" className="text-xs font-bold bg-blue-600 hover:bg-blue-700 text-white px-3.5 py-2 rounded-xl shadow-sm transition-all flex items-center gap-1.5">
            <FileText className="w-3.5 h-3.5" /> Resume
          </Link>
          <Link to="/github-analyzer" className="text-xs font-bold bg-slate-900 hover:bg-slate-800 dark:bg-slate-700 text-white px-3.5 py-2 rounded-xl shadow-sm transition-all flex items-center gap-1.5">
            <GitBranch className="w-3.5 h-3.5" /> GitHub
          </Link>
          <Link to="/interview-prep" className="text-xs font-bold bg-indigo-600 hover:bg-indigo-700 text-white px-3.5 py-2 rounded-xl shadow-sm transition-all flex items-center gap-1.5">
            <MessageSquareText className="w-3.5 h-3.5" /> AI Interview
          </Link>
          <Link to="/job-market" className="text-xs font-bold bg-emerald-600 hover:bg-emerald-700 text-white px-3.5 py-2 rounded-xl shadow-sm transition-all flex items-center gap-1.5">
            <Briefcase className="w-3.5 h-3.5" /> Verified Jobs
          </Link>
          <Link to="/cover-letter" className="text-xs font-bold bg-purple-600 hover:bg-purple-700 text-white px-3.5 py-2 rounded-xl shadow-sm transition-all flex items-center gap-1.5">
            <PenLine className="w-3.5 h-3.5" /> Cover Letter
          </Link>
          <button
            type="button"
            onClick={handleRefresh}
            title="Refresh Dashboard"
            className={`p-2 rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 text-gray-600 dark:text-gray-300 transition-all ${refreshing ? 'animate-spin' : ''}`}
          >
            <RefreshCw className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* ==================== 2. LIVE KPI COMMAND STRIP (4 CARDS) ==================== */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <Link to="/analytics-badges" className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-indigo-400 p-4 rounded-2xl shadow-sm transition-all group">
          <div className="flex items-center justify-between">
            <span className="text-[10px] font-mono font-bold uppercase text-indigo-600 dark:text-indigo-400">Level {currentLevel} • {levelTitle}</span>
            <Trophy className="w-4 h-4 text-amber-500" />
          </div>
          <div className="text-2xl font-black text-gray-900 dark:text-white mt-1">{totalXp} XP</div>
          <div className="w-full h-1.5 bg-gray-100 dark:bg-gray-700 rounded-full overflow-hidden mt-2">
            <div className="h-full bg-gradient-to-r from-indigo-500 to-blue-500 rounded-full" style={{ width: `${Math.min(100, xpProgressPct)}%` }} />
          </div>
          <div className="text-[10px] text-gray-500 mt-1.5 flex justify-between">
            <span>{unlockedBadgesCount}/{totalBadgesCount} Badges</span>
            <span className="text-indigo-600 font-bold group-hover:underline">{xpProgressPct}% to Lv.{currentLevel + 1}</span>
          </div>
        </Link>

        <Link to="/skill-gap" className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-blue-400 p-4 rounded-2xl shadow-sm transition-all group">
          <div className="flex items-center justify-between">
            <span className="text-[10px] font-mono font-bold uppercase text-blue-600 dark:text-blue-400">Skills & Gaps</span>
            <Award className="w-4 h-4 text-blue-500" />
          </div>
          <div className="text-2xl font-black text-gray-900 dark:text-white mt-1">{skills.length} Verified</div>
          <div className="text-[11px] text-gray-500 mt-2 flex items-center justify-between">
            <span className={skillGaps.length > 0 ? 'text-amber-600 font-bold' : 'text-emerald-600 font-bold'}>
              {skillGaps.length > 0 ? `${skillGaps.length} Gap(s) Found` : 'Run Gap Scan'}
            </span>
            <span className="text-blue-600 font-bold group-hover:underline">Diagnose →</span>
          </div>
        </Link>

        <Link to="/job-market" className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-emerald-400 p-4 rounded-2xl shadow-sm transition-all group">
          <div className="flex items-center justify-between">
            <span className="text-[10px] font-mono font-bold uppercase text-emerald-600 dark:text-emerald-400">Job Applications</span>
            <ShieldCheck className="w-4 h-4 text-emerald-500" />
          </div>
          <div className="text-2xl font-black text-gray-900 dark:text-white mt-1">{appliedCount} Applied</div>
          <div className="text-[11px] text-gray-500 mt-2 flex items-center justify-between">
            <span>{savedJobs.length} Total Tracked</span>
            <span className="text-emerald-600 font-bold group-hover:underline">Apply Hub →</span>
          </div>
        </Link>

        <Link to="/focus-timer" className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-orange-400 p-4 rounded-2xl shadow-sm transition-all group">
          <div className="flex items-center justify-between">
            <span className="text-[10px] font-mono font-bold uppercase text-orange-600 dark:text-orange-400">Focus & Streak</span>
            <Flame className="w-4 h-4 text-orange-500 fill-current" />
          </div>
          <div className="text-2xl font-black text-gray-900 dark:text-white mt-1">{consistency}d Streak</div>
          <div className="text-[11px] text-gray-500 mt-2 flex items-center justify-between">
            <span>{focusMinutesToday}m focus ({focusSessionsToday} sprints)</span>
            <span className="text-orange-600 font-bold group-hover:underline">Timer →</span>
          </div>
        </Link>
      </div>

      {/* ==================== 3. HERO READINESS SCORE & AI CAREER COMPASS ==================== */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-stretch">

        {/* HERO: CAREER READINESS SCORE METER (4 COLS) */}
        <div className="lg:col-span-4 bg-gradient-to-br from-slate-900 via-indigo-950 to-slate-900 text-white p-6 rounded-3xl shadow-xl border border-slate-800/80 relative overflow-hidden flex flex-col justify-between">
          <div className="absolute top-0 right-0 w-48 h-48 bg-blue-500/10 rounded-full blur-3xl pointer-events-none" />

          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <Gauge className="w-4 h-4 text-blue-400" />
              <span className="text-[11px] font-mono uppercase font-bold tracking-widest text-blue-300">
                CAREER READINESS
              </span>
            </div>
            <span className={`text-[10px] font-bold uppercase px-2.5 py-1 rounded-full ${
              careerReadiness >= 75
                ? 'bg-emerald-500/20 text-emerald-300 border border-emerald-500/30'
                : careerReadiness >= 50
                ? 'bg-blue-500/20 text-blue-300 border border-blue-500/30'
                : 'bg-amber-500/20 text-amber-300 border border-amber-500/30'
            }`}>
              {careerReadiness >= 75 ? 'Job Ready' : careerReadiness >= 50 ? 'On Track' : 'Foundational'}
            </span>
          </div>

          <div className="my-5 flex items-center justify-center gap-5">
            <div className="relative w-32 h-32 flex items-center justify-center shrink-0">
              <svg className="w-full h-full transform -rotate-90" viewBox="0 0 120 120">
                <circle cx="60" cy="60" r={radius} className="text-slate-800 stroke-current" strokeWidth="10" fill="transparent" />
                <circle
                  cx="60" cy="60" r={radius}
                  className="text-blue-500 stroke-current transition-all duration-1000 ease-out"
                  strokeWidth="10"
                  strokeDasharray={circumference}
                  strokeDashoffset={strokeDashoffset}
                  strokeLinecap="round"
                  fill="transparent"
                />
              </svg>
              <div className="absolute text-center">
                <span className="text-3xl font-black font-mono tracking-tight text-white block">
                  {careerReadiness}%
                </span>
                <span className="text-[9px] text-slate-400 uppercase font-mono tracking-widest font-bold">
                  Readiness
                </span>
              </div>
            </div>

            {/* Live 4-Pillar Mini Bars */}
            <div className="flex-1 space-y-2 text-[11px]">
              {pillarBars.map((p) => (
                <div key={p.name}>
                  <div className="flex justify-between font-bold text-slate-300 mb-0.5">
                    <span>{p.name} <span className="text-[9px] text-slate-500">({p.weight})</span></span>
                    <span className="text-cyan-300">{p.score}%</span>
                  </div>
                  <div className="w-full h-1.5 bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-gradient-to-r from-blue-500 to-cyan-400 rounded-full transition-all duration-700" style={{ width: `${p.score}%` }} />
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="pt-3 border-t border-slate-800/80 flex items-center justify-between text-xs text-slate-400">
            <span className="truncate">Target: <strong className="text-white font-semibold">{targetCareer}</strong></span>
            <Link to="/analytics-badges" className="text-blue-400 hover:text-blue-300 font-bold flex items-center gap-1 shrink-0">
              Full Analytics <ChevronRight className="w-3.5 h-3.5" />
            </Link>
          </div>
        </div>

        {/* PRIMARY: AI CAREER COMPASS DIAGNOSTIC (8 COLS) */}
        <div className="lg:col-span-8 bg-white dark:bg-gray-800/95 border border-gray-200/90 dark:border-gray-700/90 p-6 rounded-3xl shadow-sm flex flex-col justify-between">
          <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
            <div className="flex items-center gap-3">
              <div className="p-2.5 rounded-2xl bg-blue-50 dark:bg-blue-950/60 border border-blue-200 dark:border-blue-800/60 text-blue-600 dark:text-blue-400">
                <Compass className="w-6 h-6" />
              </div>
              <div>
                <div className="flex items-center gap-2">
                  <h3 className="text-base font-extrabold text-gray-900 dark:text-white">AI Career Compass</h3>
                  <span className="text-[10px] font-mono font-bold bg-blue-100 dark:bg-blue-900/60 text-blue-700 dark:text-blue-300 px-2.5 py-0.5 rounded-full">
                    LIVE DIAGNOSTICS
                  </span>
                </div>
                <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Real-time Breakdown Across Skills, Projects, Interviews & Research</p>
              </div>
            </div>

            <span className="text-xs font-mono font-bold px-3 py-1 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-full border border-gray-200 dark:border-gray-600">
              Stage: {trajectoryLabel}
            </span>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 my-2">
            <div className="bg-gray-50/80 dark:bg-gray-900/60 p-4 rounded-2xl border border-gray-100 dark:border-gray-700/80">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-mono font-bold text-gray-400 uppercase tracking-wider">CAREER ALIGNMENT</span>
                <Radio className="w-3.5 h-3.5 text-blue-500 animate-pulse" />
              </div>
              <h4 className="text-sm font-bold text-gray-900 dark:text-white mt-1.5">{targetCareer}</h4>
              <span className="text-[11px] text-blue-600 dark:text-blue-400 font-semibold mt-1.5 inline-block">
                {skills.length} Verified Profile Skill(s)
              </span>
            </div>

            <div className="bg-gray-50/80 dark:bg-gray-900/60 p-4 rounded-2xl border border-gray-100 dark:border-gray-700/80">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-mono font-bold text-gray-400 uppercase tracking-wider">PRIMARY FOCUS GAP</span>
                <AlertCircle className="w-3.5 h-3.5 text-amber-500" />
              </div>
              <h4 className="text-sm font-bold text-gray-900 dark:text-white mt-1.5">
                {highestPriorityGap ? highestPriorityGap.skillName : (skills.length === 0 ? 'Resume / GitHub Needed' : 'All Core Skills Verified')}
              </h4>
              <span className="text-[11px] text-amber-600 dark:text-amber-400 font-semibold mt-1.5 inline-block">
                {highestPriorityGap ? `${highestPriorityGap.gapSeverity || 'HIGH'} Priority Gap` : 'Run Gap Scan Anytime'}
              </span>
            </div>

            <div className="bg-gray-50/80 dark:bg-gray-900/60 p-4 rounded-2xl border border-gray-100 dark:border-gray-700/80">
              <div className="flex items-center justify-between">
                <span className="text-[10px] font-mono font-bold text-gray-400 uppercase tracking-wider">PORTFOLIO & PRACTICE</span>
                <TrendingUp className="w-3.5 h-3.5 text-emerald-500" />
              </div>
              <h4 className="text-sm font-bold text-gray-900 dark:text-white mt-1.5">
                {interview.filter(i => i.status === 'COMPLETED').length} Mocks • {researchProfile?.papersUploaded ?? 0} Papers
              </h4>
              <span className="text-[11px] text-emerald-600 dark:text-emerald-400 font-semibold mt-1.5 inline-block">
                {projectRecommendation.filter(p => p.completed).length} / {projectRecommendation.length} Projects Built
              </span>
            </div>
          </div>

          {/* Verified Skills Chips Strip */}
          {skills.length > 0 && (
            <div className="flex flex-wrap items-center gap-1.5 pt-2">
              <span className="text-[10px] font-bold uppercase text-gray-400 mr-1">Verified Skills:</span>
              {skills.slice(0, 8).map((s, idx) => (
                <span key={idx} className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300 border border-blue-200 dark:border-blue-800">
                  {s.name}
                </span>
              ))}
              {skills.length > 8 && (
                <Link to="/skill-gap" className="text-[10px] font-bold text-blue-600 hover:underline">
                  +{skills.length - 8} more
                </Link>
              )}
            </div>
          )}

          <div className="pt-3 mt-2 border-t border-gray-100 dark:border-gray-700/80 flex items-center justify-between text-xs">
            <p className="text-gray-600 dark:text-gray-300 font-medium italic text-xs">
              "Diagnostic: {highestPriorityGap ? `Closing your ${highestPriorityGap.skillName} gap will produce the fastest readiness boost.` : aiInsight}"
            </p>
            <Link to="/skill-gap" className="text-xs font-bold text-blue-600 dark:text-blue-400 hover:underline shrink-0 ml-4">
              Explore Diagnostics →
            </Link>
          </div>
        </div>

      </div>

      {/* ==================== 4. ADAPTIVE AI NEXT BEST ACTION ==================== */}
      <div className="bg-gradient-to-r from-blue-600 via-indigo-600 to-purple-700 text-white p-6 rounded-3xl shadow-xl flex flex-col md:flex-row items-start md:items-center justify-between gap-6 relative overflow-hidden">
        <div className="absolute right-0 top-0 w-64 h-64 bg-white/10 rounded-full blur-3xl pointer-events-none" />

        <div className="flex items-start gap-4">
          <div className="p-3 bg-white/20 backdrop-blur-md text-white rounded-2xl shrink-0 mt-1 shadow-inner">
            <Sparkles className="w-6 h-6 fill-current animate-pulse" />
          </div>
          <div>
            <div className="flex items-center gap-2 flex-wrap">
              <span className="text-[10px] font-mono font-bold uppercase tracking-widest bg-white/20 backdrop-blur-md px-3 py-1 rounded-full text-white">
                {nextBestAction.badge}
              </span>
              <span className="text-[10px] font-bold bg-amber-400 text-slate-950 px-2.5 py-0.5 rounded-full">
                RECOMMENDED NEXT
              </span>
            </div>

            <h3 className="text-xl sm:text-2xl font-black mt-2 tracking-tight">
              {nextBestAction.title}
            </h3>
            <p className="text-blue-100 text-xs sm:text-sm mt-1 max-w-2xl leading-relaxed">
              {nextBestAction.reason}
            </p>
            <p className="text-blue-200 text-xs mt-1 font-mono">
              ⚡ Expected Impact: {nextBestAction.impact}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-2.5 shrink-0 flex-wrap">
          {nextBestAction.secondaryCta && (
            <Link
              to={nextBestAction.secondaryRoute}
              className="bg-white/15 hover:bg-white/25 text-white border border-white/30 font-extrabold text-xs px-5 py-3 rounded-2xl transition-all"
            >
              {nextBestAction.secondaryCta}
            </Link>
          )}
          <Link
            to={nextBestAction.route}
            className="bg-white text-blue-700 hover:bg-blue-50 font-extrabold text-xs px-6 py-3.5 rounded-2xl shadow-lg transition-all flex items-center gap-2 hover:scale-[1.02]"
          >
            {nextBestAction.cta} <ArrowRight className="w-4 h-4" />
          </Link>
        </div>
      </div>

      {/* ==================== 5. CAREER JOURNEY MAP ==================== */}
      <div className="bg-white dark:bg-gray-800/95 border border-gray-200/90 dark:border-gray-700/90 p-6 rounded-3xl shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
              <Layers className="w-5 h-5 text-blue-600" /> Career Journey Map
            </h3>
            <p className="text-xs text-gray-500 dark:text-gray-400">Click any stage to jump straight to that module</p>
          </div>
          <span className="text-xs font-mono font-bold text-blue-600 dark:text-blue-400 bg-blue-50 dark:bg-blue-950/40 px-3 py-1 rounded-full border border-blue-200 dark:border-blue-800/60">
            Stage {journeyStages.filter(s => s.completed).length} of 6 Completed
          </span>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-6 gap-3 pt-1">
          {journeyStages.map((stage, idx) => (
            <div
              key={stage.id}
              onClick={() => navigate(stage.route)}
              className={`p-3.5 rounded-2xl border transition-all cursor-pointer group flex flex-col justify-between ${
                stage.completed
                  ? 'bg-blue-50/60 dark:bg-blue-950/30 border-blue-200 dark:border-blue-800/80 hover:border-blue-400'
                  : 'bg-gray-50/60 dark:bg-gray-900/40 border-gray-200 dark:border-gray-700/60 hover:border-gray-400'
              }`}
            >
              <div className="flex items-center justify-between mb-2">
                <span className="text-[10px] font-mono font-extrabold text-gray-400 group-hover:text-blue-600 transition-colors">
                  0{idx + 1}
                </span>
                {stage.completed ? (
                  <CheckCircle2 className="w-4 h-4 text-emerald-500 fill-emerald-100 dark:fill-emerald-950" />
                ) : (
                  <Clock className="w-4 h-4 text-gray-400" />
                )}
              </div>
              <div>
                <h4 className="text-xs font-bold text-gray-900 dark:text-white group-hover:text-blue-600 dark:group-hover:text-blue-400 transition-colors">
                  {stage.name}
                </h4>
                <p className="text-[10px] text-gray-500 dark:text-gray-400 mt-0.5 line-clamp-1">{stage.label}</p>
              </div>
              <div className="mt-3 pt-2 border-t border-gray-200/50 dark:border-gray-700/50 flex items-center justify-between text-[9px] font-bold">
                <span className={stage.completed ? 'text-emerald-600 dark:text-emerald-400' : 'text-amber-600 dark:text-amber-400'}>
                  {stage.completed ? 'DONE' : 'NEXT UP'}
                </span>
                <ArrowRight className="w-3 h-3 text-gray-400 group-hover:translate-x-0.5 transition-transform" />
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* ==================== 6. SKILL INTELLIGENCE & TRACKED JOBS / PRIORITIES ==================== */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

        {/* SKILL INTELLIGENCE MATRIX */}
        <div className="lg:col-span-2 bg-white dark:bg-gray-800/95 border border-gray-200/90 dark:border-gray-700/90 p-6 rounded-3xl shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                <Award className="w-5 h-5 text-blue-600" /> Skill Gap Intelligence
              </h3>
              <p className="text-xs text-gray-500 dark:text-gray-400">Current vs Required Industry Proficiency Diagnostic</p>
            </div>
            <Link to="/skill-gap" className="text-xs text-blue-600 dark:text-blue-400 font-bold hover:underline">
              Full Gap Diagnostic →
            </Link>
          </div>

          <div className="space-y-3 pt-1">
            {skillGaps.length > 0 ? (
              skillGaps.slice(0, 4).map((gap, i) => (
                <div key={i} className="p-3.5 rounded-2xl border border-gray-100 dark:border-gray-700/80 bg-gray-50/50 dark:bg-gray-900/40 space-y-2">
                  <div className="flex items-center justify-between text-xs">
                    <span className="font-bold text-gray-900 dark:text-white text-sm">{gap.skillName}</span>
                    <div className="flex items-center gap-2">
                      <span className="text-[10px] font-bold uppercase px-2.5 py-0.5 rounded-full bg-red-100 dark:bg-red-950/60 text-red-700 dark:text-red-300">
                        Gap: {gap.gapSeverity || 'HIGH'}
                      </span>
                      <span className="text-[10px] text-gray-500 font-mono">Priority: {gap.priority || 'HIGH'}</span>
                    </div>
                  </div>

                  <div className="grid grid-cols-3 gap-2 text-[11px] font-medium pt-1">
                    <div>
                      <span className="text-gray-400 text-[10px] block">CURRENT LEVEL</span>
                      <span className="font-bold text-gray-800 dark:text-gray-200">{gap.currentProficiency}</span>
                    </div>
                    <div>
                      <span className="text-gray-400 text-[10px] block">REQUIRED LEVEL</span>
                      <span className="font-bold text-blue-600 dark:text-blue-400">{gap.requiredProficiency}</span>
                    </div>
                    <div>
                      <span className="text-gray-400 text-[10px] block">RECOMMENDED ACTION</span>
                      <span className="text-gray-600 dark:text-gray-300 line-clamp-1">{gap.recommendedAction || 'Complete Milestone'}</span>
                    </div>
                  </div>
                </div>
              ))
            ) : (
              <div className="text-center py-8 text-xs text-gray-500 space-y-3 bg-gray-50/50 dark:bg-gray-900/30 rounded-2xl border border-dashed border-gray-200 dark:border-gray-700">
                <p>No skill gap intelligence processed yet.</p>
                <div className="flex justify-center gap-2">
                  <Link to="/resume-analyzer" className="px-3.5 py-1.5 bg-blue-600 text-white rounded-xl font-bold">
                    Upload Resume
                  </Link>
                  <Link to="/skill-gap" className="px-3.5 py-1.5 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-blue-600 dark:text-blue-400 rounded-xl font-bold">
                    Run Gap Scan
                  </Link>
                </div>
              </div>
            )}
          </div>
        </div>

        {/* TRACKED APPLICATIONS & TOP PRIORITIES */}
        <div className="bg-white dark:bg-gray-800/95 border border-gray-200/90 dark:border-gray-700/90 p-6 rounded-3xl shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
              <Briefcase className="w-5 h-5 text-emerald-600" /> Recent Applications
            </h3>
            <Link to="/job-market" className="text-xs font-bold text-emerald-600 hover:underline">
              Apply Hub →
            </Link>
          </div>

          <div className="space-y-2.5">
            {savedJobs.length > 0 ? (
              savedJobs.slice(0, 3).map((job) => (
                <div key={job.id} className="p-3 rounded-2xl border border-gray-100 dark:border-gray-700 bg-gray-50 dark:bg-gray-900/50">
                  <div className="flex items-center justify-between gap-2">
                    <h4 className="text-xs font-extrabold text-gray-900 dark:text-white truncate">{job.title}</h4>
                    <span className="text-[9px] font-bold px-2 py-0.5 rounded-full bg-emerald-100 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300 shrink-0">
                      {job.status}
                    </span>
                  </div>
                  <p className="text-[11px] text-gray-500 mt-0.5">{job.company} • {job.matchScore || 75}% Match</p>
                </div>
              ))
            ) : topGaps.length > 0 ? (
              topGaps.map((gap, i) => (
                <div key={i} className="p-3 rounded-2xl border border-gray-100 dark:border-gray-700 bg-gray-50 dark:bg-gray-900/50 flex items-start gap-3">
                  <div className="w-7 h-7 rounded-xl bg-blue-600 text-white font-mono font-bold text-xs flex items-center justify-center shrink-0">
                    0{i + 1}
                  </div>
                  <div className="flex-1 min-w-0">
                    <h4 className="text-xs font-extrabold text-gray-900 dark:text-white truncate">{gap.skillName}</h4>
                    <p className="text-[11px] text-gray-500 line-clamp-1">{gap.reason || `Required for ${targetCareer}`}</p>
                  </div>
                </div>
              ))
            ) : (
              <div className="p-5 border border-dashed border-gray-200 dark:border-gray-700 rounded-2xl text-center text-xs text-gray-500 space-y-2">
                <p>No job applications tracked yet.</p>
                <Link to="/job-market" className="text-emerald-600 font-bold underline block">
                  Browse Verified & Startup Jobs
                </Link>
              </div>
            )}
          </div>
        </div>

      </div>

      {/* ==================== 7. AI MENTOR CHAT + FOCUS TIMER & ANALYTICS ==================== */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

        {/* Workspace AI Assistant Chat Widget */}
        <div className="lg:col-span-2">
          <AiChatWidget
            embedded={true}
            targetCareer={targetCareer}
            readinessScore={careerReadiness}
          />
        </div>

        {/* POMODORO COMPACT + PROGRESS TREND */}
        <div className="space-y-6 flex flex-col justify-between">
          <PomodoroTimer compact={true} />

          {/* Historical Score Trend Chart */}
          <div className="bg-white dark:bg-gray-800/90 border border-gray-200/80 dark:border-gray-700/80 p-5 rounded-3xl shadow-sm flex-1 flex flex-col justify-between">
            <div className="flex items-center justify-between mb-2">
              <h3 className="text-xs font-bold text-gray-900 dark:text-white flex items-center gap-1.5">
                <TrendingUp className="w-4 h-4 text-blue-600" /> Progress History
              </h3>
              <span className="text-[10px] text-gray-500 font-mono">Score Snapshots</span>
            </div>

            <div className="h-36 w-full mt-2">
              {analytics?.history && analytics.history.length > 0 ? (
                <ResponsiveContainer width="100%" height="100%">
                  <LineChart data={analytics.history}>
                    <CartesianGrid strokeDasharray="3 3" stroke="#374151" opacity={0.15} />
                    <XAxis dataKey="date" stroke="#9CA3AF" fontSize={9} tickLine={false} />
                    <YAxis domain={[0, 100]} stroke="#9CA3AF" fontSize={9} tickLine={false} />
                    <Tooltip contentStyle={{ backgroundColor: '#1F2937', borderColor: '#374151', color: '#fff', fontSize: '11px' }} />
                    <Line type="monotone" dataKey="score" stroke="#2563EB" strokeWidth={2.5} activeDot={{ r: 5 }} />
                  </LineChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-full">
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={pillarBars} barSize={22}>
                      <CartesianGrid strokeDasharray="3 3" stroke="#374151" opacity={0.15} />
                      <XAxis dataKey="name" stroke="#9CA3AF" fontSize={9} tickLine={false} />
                      <YAxis domain={[0, 100]} stroke="#9CA3AF" fontSize={9} tickLine={false} />
                      <Tooltip contentStyle={{ backgroundColor: '#1F2937', borderColor: '#374151', color: '#fff', fontSize: '11px' }} />
                      <Bar dataKey="score" fill="#3B82F6" radius={[5, 5, 0, 0]} />
                    </BarChart>
                  </ResponsiveContainer>
                </div>
              )}
            </div>
          </div>
        </div>

      </div>

      {/* ==================== 8. TODAY'S TARGETS (INLINE ADD & AI PLAN) + INTELLIGENCE FEED ==================== */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">

        {/* DAILY TARGETS CHECKLIST */}
        <div className="bg-white dark:bg-gray-800/90 border border-gray-200/80 dark:border-gray-700/80 p-6 rounded-3xl shadow-sm space-y-4">
          <div className="flex items-center justify-between gap-2 flex-wrap">
            <div>
              <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                <Target className="w-5 h-5 text-blue-600" /> Today's Targets ({completedTargetsToday}/{dailyTargets.length})
              </h3>
              <p className="text-xs text-gray-500 dark:text-gray-400">Quick-add or auto-generate your daily tasks</p>
            </div>
            <div className="flex items-center gap-2">
              <button
                type="button"
                onClick={handleGenerateDailyPlan}
                disabled={generatingPlan}
                className="text-[11px] font-bold px-2.5 py-1.5 rounded-xl bg-indigo-50 dark:bg-indigo-950/40 text-indigo-700 dark:text-indigo-300 border border-indigo-200 dark:border-indigo-800 flex items-center gap-1 disabled:opacity-50"
              >
                <Sparkles className="w-3 h-3" /> {generatingPlan ? 'Generating…' : 'AI Plan'}
              </button>
              <Link to="/daily-targets" className="text-xs text-blue-600 dark:text-blue-400 font-bold hover:underline">
                Manage →
              </Link>
            </div>
          </div>

          <form onSubmit={handleQuickAddTarget} className="flex gap-2">
            <input
              type="text"
              value={quickTargetTitle}
              onChange={(e) => setQuickTargetTitle(e.target.value)}
              placeholder="Quick add today's goal (e.g. Solve 2 DSA problems)..."
              className="flex-1 px-3 py-2 text-xs border border-gray-200 dark:border-gray-700 rounded-xl bg-gray-50 dark:bg-gray-900 focus:ring-2 focus:ring-blue-500 focus:outline-none"
            />
            <button
              type="submit"
              disabled={addingTarget || !quickTargetTitle.trim()}
              className="px-3.5 py-2 bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white rounded-xl text-xs font-bold flex items-center gap-1"
            >
              <Plus className="w-3.5 h-3.5" /> Add
            </button>
          </form>

          <div className="space-y-2 max-h-52 overflow-y-auto pr-1">
            {dailyTargets && dailyTargets.length > 0 ? (
              dailyTargets.map((target) => (
                <div
                  key={target.id}
                  onClick={() => handleToggleTarget(target.id, target.status)}
                  className="flex items-center gap-3 p-3 rounded-xl border border-gray-100 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700/60 cursor-pointer transition-colors"
                >
                  <input
                    type="checkbox"
                    checked={target.status === 'COMPLETED'}
                    onChange={() => {}}
                    className="h-4 w-4 text-blue-600 rounded border-gray-300 focus:ring-blue-500 cursor-pointer"
                  />
                  <span className={`text-xs font-semibold flex-1 ${target.status === 'COMPLETED' ? 'line-through text-gray-400' : 'text-gray-800 dark:text-gray-200'}`}>
                    {target.title}
                  </span>
                  <span className="text-[9px] font-bold uppercase px-2 py-0.5 rounded-full bg-gray-100 dark:bg-gray-700 text-gray-500 dark:text-gray-300">
                    {target.targetType || 'TASK'}
                  </span>
                </div>
              ))
            ) : (
              <div className="text-center py-6 text-xs text-gray-500">
                Click <strong>AI Plan</strong> above or add your own target to start your streak!
              </div>
            )}
          </div>
        </div>

        {/* INTELLIGENCE FEED / ACTIVITY STREAM */}
        <div className="bg-white dark:bg-gray-800/90 border border-gray-200/80 dark:border-gray-700/80 p-6 rounded-3xl shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                <Activity className="w-5 h-5 text-blue-600" /> Intelligence Feed
              </h3>
              <p className="text-xs text-gray-500 dark:text-gray-400">Real-Time XP & Activity Stream</p>
            </div>
            <Link to="/analytics-badges" className="text-xs font-bold text-blue-600 hover:underline">
              XP Ledger →
            </Link>
          </div>

          <div className="space-y-2.5 max-h-64 overflow-y-auto pr-1">
            {recentActivity && recentActivity.length > 0 ? (
              recentActivity.slice(0, 6).map((act, i) => (
                <div key={i} className="p-3 rounded-xl border border-gray-100 dark:border-gray-700/80 bg-gray-50/50 dark:bg-gray-900/40 text-xs flex items-start justify-between gap-3">
                  <div className="flex items-start gap-2.5">
                    <div className="w-2 h-2 rounded-full bg-blue-600 mt-1.5 shrink-0" />
                    <div>
                      <span className="font-bold text-blue-600 dark:text-blue-400 text-[10px] block uppercase font-mono">{act.type}</span>
                      <p className="text-gray-800 dark:text-gray-200 text-xs mt-0.5">{act.description}</p>
                    </div>
                  </div>
                  {act.xpEarned > 0 && (
                    <span className="text-[10px] font-extrabold text-emerald-600 bg-emerald-50 dark:bg-emerald-950/40 px-2 py-0.5 rounded-full shrink-0">
                      +{act.xpEarned} XP
                    </span>
                  )}
                </div>
              ))
            ) : (
              <div className="p-6 text-center text-xs text-gray-500">
                Activity log will record actions as you upload resumes, solve targets, practice interviews, and apply to jobs.
              </div>
            )}
          </div>
        </div>

      </div>

    </div>
  );
}
