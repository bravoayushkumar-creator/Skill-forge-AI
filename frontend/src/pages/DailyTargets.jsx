import React, { useState, useEffect, useMemo } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import {
  Target,
  Plus,
  Flame,
  CheckCircle,
  CheckCircle2,
  Clock,
  Trash2,
  Calendar,
  Sparkles,
  Play,
  SkipForward,
  Edit3,
  RotateCcw,
  Timer,
  Award,
  TrendingUp,
  Zap,
  Search,
  Download,
  ChevronLeft,
  ChevronRight,
  X,
  FileCheck2,
  BookOpen,
  Code2,
  Briefcase,
  Activity
} from 'lucide-react';

const TARGET_TYPES = [
  { value: 'LEARNING', label: 'Learning Topic' },
  { value: 'CODING', label: 'Coding / DSA Practice' },
  { value: 'PROJECT', label: 'Project Milestone' },
  { value: 'INTERVIEW', label: 'Mock Interview Prep' },
  { value: 'PRACTICE', label: 'Skill Gap Practice' },
  { value: 'REVIEW', label: 'Concept Review' },
];

const QUICK_PRESETS = [
  {
    label: 'Solve 2 DSA Problems',
    title: 'Solve 2 Medium DSA Problems (Arrays / Trees)',
    description: 'Write clean O(n) solutions, analyze time/space complexity, and note patterns.',
    targetType: 'CODING',
    priority: 'HIGH',
    estimatedDuration: 45,
  },
  {
    label: '1 AI Mock Interview',
    title: 'Complete 1 Technical & STAR Mock Interview',
    description: 'Practice structured answers in AI Interview Prep and review feedback.',
    targetType: 'INTERVIEW',
    priority: 'HIGH',
    estimatedDuration: 30,
  },
  {
    label: 'GitHub Project Commit',
    title: 'Ship 1 Feature / Refactor & Push to GitHub',
    description: 'Build an incremental milestone on your portfolio project with clean commits.',
    targetType: 'PROJECT',
    priority: 'HIGH',
    estimatedDuration: 60,
  },
  {
    label: 'Revise Core CS Topic',
    title: 'Revise DBMS, OS, or Spring Boot Core Concepts',
    description: 'Review flashcards and summarize key takeaways in your own words.',
    targetType: 'REVIEW',
    priority: 'MEDIUM',
    estimatedDuration: 30,
  },
];

const PRIORITY_STYLES = {
  HIGH: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-300 border-red-200 dark:border-red-800',
  MEDIUM: 'bg-amber-100 text-amber-700 dark:bg-amber-900/30 dark:text-amber-300 border-amber-200 dark:border-amber-800',
  LOW: 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300 border-slate-200 dark:border-slate-700',
};

const TYPE_STYLES = {
  LEARNING: 'bg-blue-50 text-blue-700 dark:bg-blue-900/30 dark:text-blue-300',
  CODING: 'bg-violet-50 text-violet-700 dark:bg-violet-900/30 dark:text-violet-300',
  PROJECT: 'bg-emerald-50 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-300',
  INTERVIEW: 'bg-rose-50 text-rose-700 dark:bg-rose-900/30 dark:text-rose-300',
  PRACTICE: 'bg-indigo-50 text-indigo-700 dark:bg-indigo-900/30 dark:text-indigo-300',
  REVIEW: 'bg-teal-50 text-teal-700 dark:bg-teal-900/30 dark:text-teal-300',
};

const toDateString = (d) => {
  const year = d.getFullYear();
  const month = String(d.getMonth() + 1).padStart(2, '0');
  const day = String(d.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

export default function DailyTargets() {
  const navigate = useNavigate();
  const todayStr = useMemo(() => toDateString(new Date()), []);

  const [targets, setTargets] = useState([]);
  const [progress, setProgress] = useState(null);
  const [consistency, setConsistency] = useState(null);
  const [activities, setActivities] = useState([]);
  const [focusToday, setFocusToday] = useState({ sessionsCount: 0, todayFocusMinutes: 0 });

  // Form states (Create or Edit)
  const [editingId, setEditingId] = useState(null);
  const [title, setTitle] = useState('');
  const [description, setDescription] = useState('');
  const [targetType, setTargetType] = useState('LEARNING');
  const [priority, setPriority] = useState('MEDIUM');
  const [estimatedDuration, setEstimatedDuration] = useState(30);

  // View & Filter states
  const [selectedDate, setSelectedDate] = useState(todayStr);
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [searchQuery, setSearchQuery] = useState('');

  // Completion Proof Modal state
  const [completingTarget, setCompletingTarget] = useState(null);
  const [completionEvidence, setCompletionEvidence] = useState('');

  // Loading & feedback states
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [generatingPlan, setGeneratingPlan] = useState(false);
  const [busyId, setBusyId] = useState(null);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    fetchAllData();
  }, [selectedDate]);

  const fetchAllData = async () => {
    setError('');
    try {
      const [tRes, pRes, cRes, hRes, fRes] = await Promise.allSettled([
        api.get(`/api/daily-targets?date=${selectedDate}`),
        api.get(`/api/daily-targets/progress?date=${selectedDate}`),
        api.get('/api/consistency'),
        api.get('/api/consistency/history'),
        api.get('/api/focus-sessions/today'),
      ]);

      if (tRes.status === 'fulfilled') {
        setTargets(Array.isArray(tRes.value.data) ? tRes.value.data : []);
      }
      if (pRes.status === 'fulfilled') {
        setProgress(pRes.value.data);
      }
      if (cRes.status === 'fulfilled') {
        setConsistency(cRes.value.data);
      } else {
        // Fallback to /api/targets/streak if needed
        try {
          const sRes = await api.get('/api/targets/streak');
          setConsistency(sRes.data);
        } catch {}
      }
      if (hRes.status === 'fulfilled' && Array.isArray(hRes.value.data)) {
        setActivities(hRes.value.data);
      }
      if (fRes.status === 'fulfilled' && fRes.value.data) {
        setFocusToday({
          sessionsCount: fRes.value.data.sessionsCount || 0,
          todayFocusMinutes: fRes.value.data.todayFocusMinutes || 0,
        });
      }
    } catch {
      setError('Failed to load targets or streak metrics.');
    } finally {
      setLoading(false);
    }
  };

  const resetForm = () => {
    setEditingId(null);
    setTitle('');
    setDescription('');
    setTargetType('LEARNING');
    setPriority('MEDIUM');
    setEstimatedDuration(30);
  };

  const handleSaveTarget = async (e) => {
    e.preventDefault();
    if (!title.trim()) return;

    setSubmitting(true);
    setError('');
    setSuccess('');

    const payload = {
      title: title.trim(),
      description: description.trim() || title.trim(),
      targetType,
      category: targetType,
      priority,
      estimatedDuration: Number(estimatedDuration) || 30,
      targetDate: selectedDate,
    };

    try {
      if (editingId) {
        await api.put(`/api/daily-targets/${editingId}`, payload);
        setSuccess('Target updated successfully!');
      } else {
        await api.post('/api/daily-targets', payload);
        setSuccess('Daily target added to your plan!');
      }
      resetForm();
      await fetchAllData();
    } catch {
      setError(editingId ? 'Failed to update target.' : 'Failed to create target.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleApplyPreset = (preset) => {
    setEditingId(null);
    setTitle(preset.title);
    setDescription(preset.description);
    setTargetType(preset.targetType);
    setPriority(preset.priority);
    setEstimatedDuration(preset.estimatedDuration);
  };

  const handleStartEdit = (target) => {
    setEditingId(target.id);
    setTitle(target.title || '');
    setDescription(target.description || '');
    setTargetType(target.targetType || 'LEARNING');
    setPriority(target.priority || 'MEDIUM');
    setEstimatedDuration(target.estimatedDuration || 30);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const handleStartTarget = async (id) => {
    setBusyId(id);
    setError('');
    setSuccess('');
    try {
      await api.post(`/api/daily-targets/${id}/start`);
      setSuccess('Target moved to In Progress — stay focused!');
      await fetchAllData();
    } catch {
      setError('Could not start target.');
    } finally {
      setBusyId(null);
    }
  };

  const openCompleteModal = (target) => {
    setCompletingTarget(target);
    setCompletionEvidence(target.completionEvidence || '');
  };

  const handleConfirmComplete = async (e) => {
    e.preventDefault();
    if (!completingTarget) return;

    setBusyId(completingTarget.id);
    setError('');
    setSuccess('');
    try {
      await api.post(`/api/daily-targets/${completingTarget.id}/complete`, {
        completionEvidence: completionEvidence.trim() || null,
      });
      setSuccess(`Completed "${completingTarget.title}"! +20 XP earned & streak updated.`);
      setCompletingTarget(null);
      setCompletionEvidence('');
      await fetchAllData();
    } catch {
      setError('Failed to mark target as completed.');
    } finally {
      setBusyId(null);
    }
  };

  const handleSkipTarget = async (id) => {
    setBusyId(id);
    setError('');
    setSuccess('');
    try {
      await api.post(`/api/daily-targets/${id}/skip`);
      setSuccess('Target marked as skipped.');
      await fetchAllData();
    } catch {
      setError('Failed to skip target.');
    } finally {
      setBusyId(null);
    }
  };

  const handleResetStatus = async (id) => {
    setBusyId(id);
    setError('');
    setSuccess('');
    try {
      await api.patch(`/api/daily-targets/${id}/status`, { status: 'NOT_STARTED' });
      setSuccess('Target reopened to Pending.');
      await fetchAllData();
    } catch {
      setError('Failed to update target status.');
    } finally {
      setBusyId(null);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this target?')) return;
    setBusyId(id);
    try {
      await api.delete(`/api/daily-targets/${id}`);
      setSuccess('Target deleted.');
      await fetchAllData();
    } catch {
      setError('Deletion failed.');
    } finally {
      setBusyId(null);
    }
  };

  const handleGenerateDailyPlan = async () => {
    setGeneratingPlan(true);
    setError('');
    setSuccess('');
    try {
      const res = await api.post('/api/daily-targets/generate');
      setSelectedDate(todayStr);
      setSuccess(`Generated ${res.data?.length || 0} personalized daily targets from your skill gaps, roadmap & projects!`);
      await fetchAllData();
    } catch {
      setError('Failed to generate daily plan.');
    } finally {
      setGeneratingPlan(false);
    }
  };

  const handleShiftDate = (days) => {
    const parts = selectedDate.split('-').map(Number);
    const d = new Date(parts[0], parts[1] - 1, parts[2]);
    d.setDate(d.getDate() + days);
    setSelectedDate(toDateString(d));
  };

  const handleExportMarkdown = () => {
    const lines = [
      `# Daily Targets Plan (${selectedDate})`,
      '',
      `- Current Streak: ${consistency?.currentStreak ?? 0} days (Longest: ${consistency?.longestStreak ?? 0} days)`,
      `- Completion: ${completedCount}/${totalCount} (${completionPct}%)`,
      '',
      '## Targets',
      ...targets.map((t) => {
        const mark = t.status === 'COMPLETED' ? 'x' : ' ';
        const meta = `[${t.priority || 'MEDIUM'} • ${t.targetType || 'LEARNING'} • ${t.estimatedDuration || 30}m • ${t.status}]`;
        const proof = t.completionEvidence ? `\n  - Proof/Notes: ${t.completionEvidence}` : '';
        return `- [${mark}] **${t.title}** ${meta}${proof}`;
      }),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/markdown;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `skillforge-targets-${selectedDate}.md`;
    a.click();
    URL.revokeObjectURL(url);
  };

  // Derived daily metrics
  const totalCount = progress?.totalTargets ?? targets.length;
  const completedCount =
    progress?.completedTargets ?? targets.filter((t) => t.status === 'COMPLETED').length;
  const inProgressCount = targets.filter((t) => t.status === 'IN_PROGRESS').length;
  const pendingOnlyCount = targets.filter((t) => t.status === 'NOT_STARTED' || t.status === 'PENDING').length;
  const skippedCount =
    progress?.skippedTargets ?? targets.filter((t) => t.status === 'SKIPPED').length;
  const completionPct =
    progress?.completionPercentage ?? (totalCount === 0 ? 0 : Math.round((completedCount / totalCount) * 100));

  const totalPlannedMinutes = targets.reduce((sum, t) => sum + (Number(t.estimatedDuration) || 30), 0);
  const completedMinutes = targets
    .filter((t) => t.status === 'COMPLETED')
    .reduce((sum, t) => sum + (Number(t.estimatedDuration) || 30), 0);

  // Filtered checklist
  const filteredTargets = useMemo(() => {
    return targets.filter((t) => {
      if (statusFilter === 'PENDING' && !['NOT_STARTED', 'PENDING'].includes(t.status)) return false;
      if (statusFilter === 'IN_PROGRESS' && t.status !== 'IN_PROGRESS') return false;
      if (statusFilter === 'COMPLETED' && t.status !== 'COMPLETED') return false;
      if (statusFilter === 'SKIPPED' && t.status !== 'SKIPPED') return false;
      if (typeFilter !== 'ALL' && t.targetType !== typeFilter) return false;
      if (searchQuery.trim()) {
        const q = searchQuery.toLowerCase();
        const hay = `${t.title || ''} ${t.description || ''} ${t.sourceModule || ''}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }, [targets, statusFilter, typeFilter, searchQuery]);

  // 30-day heatmap derived from DailyActivity records
  const { heatmapDays, todayXp, activeLast7Days } = useMemo(() => {
    const byDate = {};
    activities.forEach((act) => {
      if (!act?.activityDate) return;
      const dateKey = String(act.activityDate).slice(0, 10);
      if (!byDate[dateKey]) {
        byDate[dateKey] = { count: 0, xp: 0 };
      }
      byDate[dateKey].count += 1;
      byDate[dateKey].xp += Number(act.xpEarned) || 0;
    });

    const days = [];
    const base = new Date();
    for (let i = 29; i >= 0; i--) {
      const d = new Date(base);
      d.setDate(base.getDate() - i);
      const key = toDateString(d);
      const stat = byDate[key] || { count: 0, xp: 0 };
      days.push({
        date: key,
        label: d.toLocaleDateString(undefined, { month: 'short', day: 'numeric' }),
        count: stat.count,
        xp: stat.xp,
        isToday: key === todayStr,
      });
    }

    const active7 = days.slice(-7).filter((d) => d.count > 0).length;
    const todayEarnedXp = byDate[todayStr]?.xp || 0;
    return { heatmapDays: days, todayXp: todayEarnedXp, activeLast7Days: active7 };
  }, [activities, todayStr]);

  // Streak milestone calculation
  const currentStreak = consistency?.currentStreak ?? 0;
  const longestStreak = consistency?.longestStreak ?? 0;
  const nextMilestone = currentStreak < 7 ? 7 : currentStreak < 14 ? 14 : currentStreak < 30 ? 30 : 60;
  const milestonePct = Math.min(100, Math.round((currentStreak / nextMilestone) * 100));
  const activeToday = consistency?.lastActiveDate === todayStr || completedCount > 0;

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {success && (
        <div className="bg-green-50 dark:bg-green-950/30 border-l-4 border-green-500 p-4 rounded-xl text-sm text-green-700 dark:text-green-300 flex items-center justify-between">
          <span>{success}</span>
          <button onClick={() => setSuccess('')} className="text-xs font-bold opacity-70 hover:opacity-100">Dismiss</button>
        </div>
      )}

      {error && (
        <div className="bg-red-50 dark:bg-red-950/30 border-l-4 border-red-500 p-4 rounded-xl text-sm text-red-700 dark:text-red-300 flex items-center justify-between">
          <span>{error}</span>
          <button onClick={() => setError('')} className="text-xs font-bold opacity-70 hover:opacity-100">Dismiss</button>
        </div>
      )}

      {/* ==================== TOP KPI STRIP ==================== */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        {/* 1. Streak Hero Card */}
        <div className="bg-gradient-to-br from-orange-500 via-red-500 to-rose-600 text-white p-5 rounded-2xl shadow-md flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-[11px] font-bold bg-white/20 px-2.5 py-0.5 rounded-full uppercase tracking-wide">
              Streak Engine
            </span>
            <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${activeToday ? 'bg-emerald-400/25 text-white' : 'bg-black/20 text-orange-100'}`}>
              {activeToday ? 'Active Today' : '1 Task Needed Today'}
            </span>
          </div>
          <div className="mt-3">
            <div className="flex items-baseline gap-2">
              <Flame className="w-7 h-7 fill-current shrink-0" />
              <span className="text-3xl font-extrabold">{currentStreak} Days</span>
            </div>
            <p className="text-xs text-orange-100 mt-1">
              Best: {longestStreak} days • Last active: {consistency?.lastActiveDate || 'Start today!'}
            </p>
          </div>
          <div className="mt-3">
            <div className="flex justify-between text-[10px] font-semibold text-orange-100 mb-1">
              <span>Next Badge: {nextMilestone}-Day Streak</span>
              <span>{currentStreak}/{nextMilestone}</span>
            </div>
            <div className="h-1.5 bg-white/25 rounded-full overflow-hidden">
              <div className="h-full bg-white rounded-full transition-all duration-500" style={{ width: `${milestonePct}%` }} />
            </div>
          </div>
        </div>

        {/* 2. Daily Progress Card */}
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-gray-500 dark:text-gray-400 uppercase tracking-wide">
              Selected Day Progress
            </span>
            <span className="text-xs font-bold text-blue-600 dark:text-blue-400 bg-blue-50 dark:bg-blue-950/40 px-2 py-0.5 rounded-full">
              {completionPct}%
            </span>
          </div>
          <div className="mt-3">
            <div className="text-2xl font-extrabold text-gray-900 dark:text-white">
              {completedCount} <span className="text-sm font-medium text-gray-400">/ {totalCount} Targets</span>
            </div>
            <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
              Study effort: {completedMinutes} / {totalPlannedMinutes} min planned
            </p>
          </div>
          <div className="mt-3">
            <div className="h-2 bg-gray-100 dark:bg-gray-700 rounded-full overflow-hidden">
              <div
                className="h-full bg-gradient-to-r from-blue-500 to-indigo-600 rounded-full transition-all duration-500"
                style={{ width: `${completionPct}%` }}
              />
            </div>
            <div className="flex justify-between text-[10px] text-gray-500 mt-1.5">
              <span>{inProgressCount} in progress</span>
              <span>+{todayXp} XP earned today</span>
            </div>
          </div>
        </div>

        {/* 3. Consistency Score Card */}
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-gray-500 dark:text-gray-400 uppercase tracking-wide">
              Consistency Rate
            </span>
            <TrendingUp className="w-4 h-4 text-emerald-500" />
          </div>
          <div className="mt-3">
            <div className="text-2xl font-extrabold text-gray-900 dark:text-white">
              {consistency?.consistencyPercentage ?? 0}%
            </div>
            <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
              {consistency?.activeDays ?? 0} active days out of {consistency?.eligibleDays ?? 1} tracked
            </p>
          </div>
          <div className="mt-3 flex items-center gap-2 text-xs font-medium text-emerald-600 dark:text-emerald-400 bg-emerald-50 dark:bg-emerald-950/30 px-2.5 py-1.5 rounded-lg">
            <Award className="w-4 h-4 shrink-0" />
            <span>{activeLast7Days}/7 active days this week</span>
          </div>
        </div>

        {/* 4. Deep Focus Sprint Card */}
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm flex flex-col justify-between">
          <div className="flex items-center justify-between">
            <span className="text-xs font-bold text-gray-500 dark:text-gray-400 uppercase tracking-wide">
              Today’s Deep Focus
            </span>
            <Timer className="w-4 h-4 text-indigo-500" />
          </div>
          <div className="mt-3">
            <div className="text-2xl font-extrabold text-gray-900 dark:text-white">
              {focusToday.todayFocusMinutes} <span className="text-sm font-medium text-gray-400">mins</span>
            </div>
            <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
              {focusToday.sessionsCount} Pomodoro focus {focusToday.sessionsCount === 1 ? 'session' : 'sessions'} logged today
            </p>
          </div>
          <button
            type="button"
            onClick={() => navigate('/focus-timer')}
            className="mt-3 w-full py-1.5 px-3 bg-indigo-50 hover:bg-indigo-100 dark:bg-indigo-950/40 dark:hover:bg-indigo-900/50 text-indigo-700 dark:text-indigo-300 rounded-lg text-xs font-bold flex items-center justify-center gap-1.5 transition-colors"
          >
            <Zap className="w-3.5 h-3.5" /> Launch Focus Timer
          </button>
        </div>
      </div>

      {/* ==================== 30-DAY CONSISTENCY HEATMAP ==================== */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2 mb-4">
          <div>
            <h3 className="text-sm font-bold flex items-center gap-2 text-gray-900 dark:text-white">
              <Activity className="w-4 h-4 text-emerald-500" /> 30-Day Consistency Heatmap
            </h3>
            <p className="text-xs text-gray-500 dark:text-gray-400">
              Click any day square to inspect targets for that date. Complete targets or focus sprints to keep your grid green.
            </p>
          </div>
          <div className="flex items-center gap-1.5 text-[11px] text-gray-500">
            <span>Less</span>
            <span className="w-3 h-3 rounded-sm bg-gray-100 dark:bg-gray-700 border border-gray-200 dark:border-gray-600" />
            <span className="w-3 h-3 rounded-sm bg-emerald-200 dark:bg-emerald-900" />
            <span className="w-3 h-3 rounded-sm bg-emerald-400 dark:bg-emerald-600" />
            <span className="w-3 h-3 rounded-sm bg-emerald-600 dark:bg-emerald-400" />
            <span>More</span>
          </div>
        </div>

        <div className="grid grid-cols-10 sm:grid-cols-15 md:grid-cols-30 gap-1.5">
          {heatmapDays.map((day) => {
            let colorClass = 'bg-gray-100 dark:bg-gray-700/70 border-gray-200 dark:border-gray-700';
            if (day.count === 1) colorClass = 'bg-emerald-200 dark:bg-emerald-900/80 border-emerald-300 dark:border-emerald-700';
            else if (day.count === 2) colorClass = 'bg-emerald-400 dark:bg-emerald-600 border-emerald-500';
            else if (day.count >= 3) colorClass = 'bg-emerald-600 dark:bg-emerald-400 border-emerald-700';

            const isSelected = day.date === selectedDate;
            return (
              <button
                key={day.date}
                type="button"
                onClick={() => setSelectedDate(day.date)}
                title={`${day.label}: ${day.count} activities (+${day.xp} XP)`}
                className={`h-7 rounded-md border text-[10px] font-bold flex items-center justify-center transition-transform hover:scale-105 ${colorClass} ${
                  isSelected ? 'ring-2 ring-blue-600 ring-offset-1 dark:ring-offset-gray-800' : ''
                } ${day.count >= 2 ? 'text-white dark:text-gray-900' : 'text-gray-500 dark:text-gray-400'}`}
              >
                {Number(day.date.slice(8))}
              </button>
            );
          })}
        </div>
      </div>

      {/* ==================== MAIN WORKSPACE: CREATE/EDIT + TARGET CHECKLIST ==================== */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* LEFT PANEL: CREATE / EDIT TARGET & QUICK PRESETS */}
        <div className="lg:col-span-1 space-y-5">
          {/* Quick Student Presets */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-3">
            <h3 className="text-xs font-bold uppercase tracking-wider text-gray-500 dark:text-gray-400 flex items-center gap-1.5">
              <Zap className="w-3.5 h-3.5 text-amber-500" /> Quick Goal Templates
            </h3>
            <div className="grid grid-cols-1 gap-2">
              {QUICK_PRESETS.map((preset) => (
                <button
                  key={preset.label}
                  type="button"
                  onClick={() => handleApplyPreset(preset)}
                  className="text-left px-3 py-2 rounded-xl border border-gray-200 dark:border-gray-700 hover:border-blue-400 hover:bg-blue-50/50 dark:hover:bg-blue-950/20 transition-colors flex items-center justify-between"
                >
                  <div>
                    <p className="text-xs font-semibold text-gray-800 dark:text-gray-100">{preset.label}</p>
                    <p className="text-[10px] text-gray-500">{preset.targetType} • {preset.estimatedDuration}m • {preset.priority}</p>
                  </div>
                  <Plus className="w-3.5 h-3.5 text-blue-600 shrink-0" />
                </button>
              ))}
            </div>
          </div>

          {/* Create / Edit Form */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold flex items-center gap-2 text-gray-900 dark:text-white">
                {editingId ? (
                  <>
                    <Edit3 className="w-4 h-4 text-amber-500" /> Edit Target
                  </>
                ) : (
                  <>
                    <Plus className="w-4 h-4 text-blue-600" /> Create Daily Target
                  </>
                )}
              </h3>
              {editingId && (
                <button
                  type="button"
                  onClick={resetForm}
                  className="text-xs text-gray-500 hover:text-gray-700 font-semibold"
                >
                  Cancel Edit
                </button>
              )}
            </div>

            <form onSubmit={handleSaveTarget} className="space-y-3.5">
              <div>
                <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                  Target Title / Action
                </label>
                <input
                  type="text"
                  required
                  value={title}
                  onChange={(e) => setTitle(e.target.value)}
                  placeholder="e.g. Implement JWT Refresh Token Flow"
                  className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 text-xs"
                />
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                  Notes / Checklist Details <span className="text-gray-400 font-normal">(Optional)</span>
                </label>
                <textarea
                  rows={2}
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  placeholder="Chapters, LeetCode problems, or deliverable details..."
                  className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 text-xs resize-none"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                    Category
                  </label>
                  <select
                    value={targetType}
                    onChange={(e) => setTargetType(e.target.value)}
                    className="block w-full px-2.5 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 text-xs"
                  >
                    {TARGET_TYPES.map((t) => (
                      <option key={t.value} value={t.value}>{t.label}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                    Est. Duration
                  </label>
                  <select
                    value={estimatedDuration}
                    onChange={(e) => setEstimatedDuration(Number(e.target.value))}
                    className="block w-full px-2.5 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 text-xs"
                  >
                    <option value={15}>15 mins</option>
                    <option value={25}>25 mins</option>
                    <option value={30}>30 mins</option>
                    <option value={45}>45 mins</option>
                    <option value={60}>60 mins</option>
                    <option value={90}>90 mins</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                  Priority Level
                </label>
                <div className="grid grid-cols-3 gap-2">
                  {['HIGH', 'MEDIUM', 'LOW'].map((p) => (
                    <button
                      key={p}
                      type="button"
                      onClick={() => setPriority(p)}
                      className={`py-1.5 rounded-lg text-xs font-bold border transition-all ${
                        priority === p
                          ? PRIORITY_STYLES[p] + ' ring-1 ring-offset-1 dark:ring-offset-gray-800'
                          : 'border-gray-200 dark:border-gray-700 text-gray-500 hover:bg-gray-50 dark:hover:bg-gray-700/50'
                      }`}
                    >
                      {p}
                    </button>
                  ))}
                </div>
              </div>

              <button
                type="submit"
                disabled={submitting || !title.trim()}
                className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-bold transition-colors disabled:bg-blue-400"
              >
                {submitting
                  ? editingId ? 'Saving Changes...' : 'Creating Goal...'
                  : editingId ? 'Save Updated Target' : 'Add to Daily Plan (+20 XP on Done)'}
              </button>
            </form>
          </div>
        </div>

        {/* RIGHT PANEL: TARGET CHECKLIST */}
        <div className="lg:col-span-2 space-y-5">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 sm:p-6 rounded-2xl shadow-sm space-y-4">
            {/* Header & Actions */}
            <div className="flex flex-col xl:flex-row justify-between items-start xl:items-center gap-4 border-b border-gray-200 dark:border-gray-700 pb-4">
              <div>
                <h3 className="text-base font-bold flex items-center gap-2 text-gray-900 dark:text-white">
                  <Target className="w-5 h-5 text-blue-600" /> Target Checklist
                  {selectedDate === todayStr && (
                    <span className="text-[10px] font-bold bg-blue-100 text-blue-700 dark:bg-blue-900/40 dark:text-blue-300 px-2 py-0.5 rounded-full">
                      TODAY
                    </span>
                  )}
                </h3>
                <p className="text-xs text-gray-500 mt-0.5">
                  Start targets, focus with Pomodoro sprints, and log completion proof to earn +20 XP & grow readiness.
                </p>
              </div>

              <div className="flex items-center gap-2 flex-wrap">
                <button
                  type="button"
                  onClick={handleGenerateDailyPlan}
                  disabled={generatingPlan}
                  className="flex items-center gap-1.5 px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-xs font-bold shadow-sm disabled:opacity-50"
                >
                  <Sparkles className="w-3.5 h-3.5" />
                  {generatingPlan ? 'Generating…' : 'AI Generate Today’s Plan'}
                </button>

                <button
                  type="button"
                  onClick={handleExportMarkdown}
                  disabled={targets.length === 0}
                  title="Export checklist to Markdown"
                  className="flex items-center gap-1 px-2.5 py-1.5 border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700 rounded-lg text-xs font-semibold disabled:opacity-40"
                >
                  <Download className="w-3.5 h-3.5" /> Export
                </button>

                <div className="flex items-center border border-gray-200 dark:border-gray-700 rounded-lg overflow-hidden">
                  <button
                    type="button"
                    onClick={() => handleShiftDate(-1)}
                    className="p-1.5 hover:bg-gray-100 dark:hover:bg-gray-700 text-gray-600 dark:text-gray-300"
                    title="Previous day"
                  >
                    <ChevronLeft className="w-4 h-4" />
                  </button>
                  <div className="flex items-center px-2 gap-1.5 bg-white dark:bg-gray-800">
                    <Calendar className="w-3.5 h-3.5 text-gray-400" />
                    <input
                      type="date"
                      value={selectedDate}
                      onChange={(e) => setSelectedDate(e.target.value)}
                      className="py-1 bg-transparent text-xs font-semibold focus:outline-none"
                    />
                  </div>
                  <button
                    type="button"
                    onClick={() => handleShiftDate(1)}
                    className="p-1.5 hover:bg-gray-100 dark:hover:bg-gray-700 text-gray-600 dark:text-gray-300"
                    title="Next day"
                  >
                    <ChevronRight className="w-4 h-4" />
                  </button>
                </div>

                {selectedDate !== todayStr && (
                  <button
                    type="button"
                    onClick={() => setSelectedDate(todayStr)}
                    className="px-2.5 py-1.5 bg-blue-50 text-blue-700 dark:bg-blue-900/30 dark:text-blue-300 rounded-lg text-xs font-bold"
                  >
                    Today
                  </button>
                )}
              </div>
            </div>

            {/* Filter & Search Bar */}
            <div className="flex flex-col sm:flex-row gap-3 justify-between items-stretch sm:items-center">
              <div className="flex items-center gap-1.5 flex-wrap">
                {[
                  { key: 'ALL', label: `All (${targets.length})` },
                  { key: 'PENDING', label: `Pending (${pendingOnlyCount})` },
                  { key: 'IN_PROGRESS', label: `In Progress (${inProgressCount})` },
                  { key: 'COMPLETED', label: `Done (${completedCount})` },
                  { key: 'SKIPPED', label: `Skipped (${skippedCount})` },
                ].map((tab) => (
                  <button
                    key={tab.key}
                    type="button"
                    onClick={() => setStatusFilter(tab.key)}
                    className={`px-2.5 py-1 rounded-lg text-[11px] font-bold transition-colors ${
                      statusFilter === tab.key
                        ? 'bg-gray-900 text-white dark:bg-blue-600'
                        : 'bg-gray-100 dark:bg-gray-700/60 text-gray-600 dark:text-gray-300 hover:bg-gray-200 dark:hover:bg-gray-700'
                    }`}
                  >
                    {tab.label}
                  </button>
                ))}
              </div>

              <div className="flex items-center gap-2">
                <select
                  value={typeFilter}
                  onChange={(e) => setTypeFilter(e.target.value)}
                  className="px-2.5 py-1.5 border border-gray-200 dark:border-gray-700 rounded-lg dark:bg-gray-700 text-xs font-medium"
                >
                  <option value="ALL">All Categories</option>
                  {TARGET_TYPES.map((t) => (
                    <option key={t.value} value={t.value}>{t.label}</option>
                  ))}
                </select>

                <div className="relative flex-1 sm:w-44">
                  <Search className="w-3.5 h-3.5 text-gray-400 absolute left-2.5 top-2" />
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="Search targets..."
                    className="w-full pl-8 pr-2.5 py-1.5 border border-gray-200 dark:border-gray-700 rounded-lg dark:bg-gray-700 text-xs"
                  />
                </div>
              </div>
            </div>

            {/* Targets List */}
            <div className="space-y-3 max-h-[540px] overflow-y-auto pr-1">
              {filteredTargets.length > 0 ? (
                filteredTargets.map((target) => {
                  const isCompleted = target.status === 'COMPLETED';
                  const isInProgress = target.status === 'IN_PROGRESS';
                  const isSkipped = target.status === 'SKIPPED';
                  const isBusy = busyId === target.id;
                  const pKey = (target.priority || 'MEDIUM').toUpperCase();
                  const tKey = (target.targetType || 'LEARNING').toUpperCase();

                  return (
                    <div
                      key={target.id}
                      className={`p-4 border rounded-xl transition-all ${
                        isCompleted
                          ? 'border-emerald-200 dark:border-emerald-900/50 bg-emerald-50/30 dark:bg-emerald-950/10'
                          : isInProgress
                          ? 'border-blue-300 dark:border-blue-800 bg-blue-50/40 dark:bg-blue-950/20 shadow-sm'
                          : isSkipped
                          ? 'border-gray-200 dark:border-gray-700 bg-gray-50/60 dark:bg-gray-900/30 opacity-75'
                          : 'border-gray-200 dark:border-gray-700 hover:border-blue-300 dark:hover:border-blue-700'
                      }`}
                    >
                      <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2 flex-wrap mb-1.5">
                            <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${PRIORITY_STYLES[pKey] || PRIORITY_STYLES.MEDIUM}`}>
                              {pKey}
                            </span>
                            <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${TYPE_STYLES[tKey] || TYPE_STYLES.LEARNING}`}>
                              {tKey}
                            </span>
                            {target.sourceModule && target.sourceModule !== 'SYSTEM' && (
                              <span className="text-[10px] font-semibold px-2 py-0.5 rounded-full bg-indigo-50 text-indigo-700 dark:bg-indigo-950/50 dark:text-indigo-300">
                                AI: {target.sourceModule.replace('_', ' ')}
                              </span>
                            )}
                            <span className="text-[11px] text-gray-500 dark:text-gray-400 flex items-center gap-1">
                              <Clock className="w-3 h-3" /> {target.estimatedDuration || 30}m
                            </span>
                            {isInProgress && (
                              <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-blue-600 text-white animate-pulse">
                                IN PROGRESS
                              </span>
                            )}
                            {isCompleted && (
                              <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-600 text-white">
                                COMPLETED (+20 XP)
                              </span>
                            )}
                            {isSkipped && (
                              <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-gray-400 text-white">
                                SKIPPED
                              </span>
                            )}
                          </div>

                          <h4
                            className={`text-sm font-bold ${
                              isCompleted
                                ? 'line-through text-gray-500 dark:text-gray-400'
                                : 'text-gray-900 dark:text-white'
                            }`}
                          >
                            {target.title}
                          </h4>

                          {target.description && target.description !== target.title && (
                            <p className="text-xs text-gray-600 dark:text-gray-400 mt-1">
                              {target.description}
                            </p>
                          )}

                          {target.completionEvidence && (
                            <div className="mt-2 p-2 rounded-lg bg-emerald-50 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-900 text-xs text-emerald-800 dark:text-emerald-300 flex items-start gap-1.5">
                              <FileCheck2 className="w-3.5 h-3.5 mt-0.5 shrink-0" />
                              <span><strong>Proof/Note:</strong> {target.completionEvidence}</span>
                            </div>
                          )}
                        </div>

                        {/* Lifecycle Action Controls */}
                        <div className="flex items-center gap-1.5 flex-wrap shrink-0">
                          {!isCompleted && !isSkipped && (
                            <>
                              {!isInProgress && (
                                <button
                                  type="button"
                                  disabled={isBusy}
                                  onClick={() => handleStartTarget(target.id)}
                                  className="px-2.5 py-1.5 rounded-lg bg-blue-50 hover:bg-blue-100 dark:bg-blue-950/50 dark:hover:bg-blue-900/60 text-blue-700 dark:text-blue-300 text-xs font-bold flex items-center gap-1"
                                >
                                  <Play className="w-3 h-3" /> Start
                                </button>
                              )}

                              <button
                                type="button"
                                disabled={isBusy}
                                onClick={() => openCompleteModal(target)}
                                className="px-2.5 py-1.5 rounded-lg bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold flex items-center gap-1 shadow-sm"
                              >
                                <CheckCircle2 className="w-3.5 h-3.5" /> Complete
                              </button>

                              <button
                                type="button"
                                onClick={() =>
                                  navigate('/focus-timer', {
                                    state: { topic: target.title, minutes: target.estimatedDuration || 25 },
                                  })
                                }
                                title="Launch Pomodoro Focus Timer for this target"
                                className="px-2.5 py-1.5 rounded-lg bg-indigo-50 hover:bg-indigo-100 dark:bg-indigo-950/40 text-indigo-700 dark:text-indigo-300 text-xs font-bold flex items-center gap-1"
                              >
                                <Timer className="w-3.5 h-3.5" /> Focus
                              </button>

                              <button
                                type="button"
                                disabled={isBusy}
                                onClick={() => handleSkipTarget(target.id)}
                                title="Skip for today"
                                className="p-1.5 text-gray-400 hover:text-amber-600 rounded-lg"
                              >
                                <SkipForward className="w-4 h-4" />
                              </button>
                            </>
                          )}

                          {(isCompleted || isSkipped) && (
                            <button
                              type="button"
                              disabled={isBusy}
                              onClick={() => handleResetStatus(target.id)}
                              className="px-2.5 py-1.5 rounded-lg bg-gray-100 hover:bg-gray-200 dark:bg-gray-700 dark:hover:bg-gray-600 text-gray-700 dark:text-gray-200 text-xs font-semibold flex items-center gap-1"
                            >
                              <RotateCcw className="w-3 h-3" /> Reopen
                            </button>
                          )}

                          <button
                            type="button"
                            onClick={() => handleStartEdit(target)}
                            title="Edit target"
                            className="p-1.5 text-gray-400 hover:text-blue-600 rounded-lg"
                          >
                            <Edit3 className="w-4 h-4" />
                          </button>

                          <button
                            type="button"
                            disabled={isBusy}
                            onClick={() => handleDelete(target.id)}
                            title="Delete target"
                            className="p-1.5 text-gray-400 hover:text-red-500 rounded-lg"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </div>
                    </div>
                  );
                })
              ) : (
                <div className="text-center py-16 text-sm text-gray-500">
                  <CheckCircle className="w-12 h-12 text-gray-300 dark:text-gray-600 mx-auto mb-3" />
                  <p className="font-semibold text-gray-700 dark:text-gray-300">
                    {targets.length === 0
                      ? `No targets scheduled for ${selectedDate}.`
                      : 'No targets match your active filters.'}
                  </p>
                  <p className="text-xs text-gray-400 mt-1">
                    Use a quick template on the left or click "AI Generate Today’s Plan" above!
                  </p>
                </div>
              )}
            </div>
          </div>

          {/* RECENT CONSISTENCY ACTIVITY LOG */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-3">
            <div className="flex items-center justify-between">
              <h3 className="text-sm font-bold flex items-center gap-2 text-gray-900 dark:text-white">
                <BookOpen className="w-4 h-4 text-blue-600" /> Recent Consistency & XP Log
              </h3>
              <span className="text-xs text-gray-400">{activities.length} total activities</span>
            </div>

            {activities.length > 0 ? (
              <div className="space-y-2 max-h-56 overflow-y-auto pr-1">
                {activities.slice(0, 10).map((act) => (
                  <div
                    key={act.id}
                    className="flex items-center justify-between gap-3 px-3 py-2 rounded-xl bg-gray-50 dark:bg-gray-900/40 border border-gray-100 dark:border-gray-700/60"
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      <span className="p-1.5 rounded-lg bg-emerald-100 dark:bg-emerald-900/40 text-emerald-700 dark:text-emerald-300 shrink-0">
                        {act.activityType === 'FOCUS_SESSION' ? (
                          <Timer className="w-3.5 h-3.5" />
                        ) : act.activityType === 'CODING' ? (
                          <Code2 className="w-3.5 h-3.5" />
                        ) : (
                          <Briefcase className="w-3.5 h-3.5" />
                        )}
                      </span>
                      <div className="min-w-0">
                        <p className="text-xs font-semibold text-gray-800 dark:text-gray-200 truncate">
                          {act.description}
                        </p>
                        <p className="text-[10px] text-gray-400">
                          {act.activityDate ? new Date(act.activityDate).toLocaleString() : ''}
                        </p>
                      </div>
                    </div>
                    <span className="text-xs font-bold text-amber-600 dark:text-amber-400 shrink-0">
                      +{act.xpEarned || 0} XP
                    </span>
                  </div>
                ))}
              </div>
            ) : (
              <p className="text-xs text-gray-500 py-4 text-center">
                Complete a daily target or Pomodoro focus sprint to log your first streak activity!
              </p>
            )}
          </div>
        </div>
      </div>

      {/* ==================== COMPLETION PROOF MODAL ==================== */}
      {completingTarget && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl max-w-md w-full p-6 shadow-xl space-y-4">
            <div className="flex items-start justify-between gap-3">
              <div>
                <span className="text-[10px] font-bold uppercase tracking-wider text-emerald-600 dark:text-emerald-400 bg-emerald-50 dark:bg-emerald-950/40 px-2 py-0.5 rounded-full">
                  Complete Target • +20 XP
                </span>
                <h3 className="text-base font-bold text-gray-900 dark:text-white mt-2">
                  {completingTarget.title}
                </h3>
              </div>
              <button
                type="button"
                onClick={() => setCompletingTarget(null)}
                className="p-1 text-gray-400 hover:text-gray-600 rounded-lg"
              >
                <X className="w-5 h-5" />
              </button>
            </div>

            <form onSubmit={handleConfirmComplete} className="space-y-4">
              <div>
                <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1.5">
                  Completion Proof / Key Takeaway <span className="text-gray-400 font-normal">(Optional)</span>
                </label>
                <textarea
                  rows={3}
                  value={completionEvidence}
                  onChange={(e) => setCompletionEvidence(e.target.value)}
                  placeholder="e.g. Solved Two Sum & Merge Intervals, pushed clean code to GitHub repo..."
                  className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 text-xs focus:ring-emerald-500 focus:border-emerald-500"
                />
              </div>

              <div className="flex items-center justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setCompletingTarget(null)}
                  className="px-4 py-2 rounded-xl border border-gray-200 dark:border-gray-700 text-xs font-semibold text-gray-600 dark:text-gray-300 hover:bg-gray-50 dark:hover:bg-gray-700"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  disabled={busyId === completingTarget.id}
                  className="px-4 py-2 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold flex items-center gap-1.5 disabled:opacity-50"
                >
                  <CheckCircle2 className="w-4 h-4" />
                  {busyId === completingTarget.id ? 'Completing...' : 'Mark Complete (+20 XP)'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
