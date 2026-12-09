import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  BookOpen, PlayCircle, CheckCircle, FileText,
  ExternalLink, TrendingUp, RotateCw, Clock,
  Calendar, Zap, Search, Flame, FileCode,
  Edit3, Save, Check, ChevronDown, ChevronUp, Timer,
  Rocket, Trophy, Play, Pause, Square, Sparkles, X,
  RefreshCw, BookMarked, Globe, GraduationCap
} from 'lucide-react';

/* ─── Curated Resource Data ─────────────────────────────────────────────── */

const SKILL_RESOURCES = {
  Java: [
    { title: 'Java Full Course in Hindi', channel: 'CodeWithHarry', url: 'https://youtu.be/ntLJmHOJ0ME', type: 'VIDEO', lang: 'Hindi', duration: '12h', rating: 4.9 },
    { title: 'Java Programming Complete', channel: 'Apna College', url: 'https://youtu.be/yRpLlJmRo2w', type: 'VIDEO', lang: 'Hindi', duration: '8h', rating: 4.8 },
    { title: 'Java Tutorial in Hindi', channel: 'Telusko', url: 'https://youtu.be/8cm1x4bC610', type: 'VIDEO', lang: 'Hindi', duration: '6h', rating: 4.7 },
    { title: 'Java Masterclass — College Wallah', channel: 'College Wallah', url: 'https://youtu.be/rr9cI4u1_88', type: 'VIDEO', lang: 'Hindi', duration: '5h', rating: 4.7 },
    { title: 'Java OOPs in Hindi', channel: 'Anuj Bhaiya', url: 'https://youtu.be/BSVKUk58K6U', type: 'VIDEO', lang: 'Hindi', duration: '4h', rating: 4.8 },
    { title: 'Java Official Documentation', channel: 'Oracle Docs', url: 'https://docs.oracle.com/javase/', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
  ],
  'Spring Boot': [
    { title: 'Spring Boot Full Course', channel: 'CodeWithHarry', url: 'https://youtu.be/35EQXmHKZYs', type: 'VIDEO', lang: 'Hindi', duration: '10h', rating: 4.9 },
    { title: 'Spring Boot & JPA Masterclass', channel: 'Java Guides', url: 'https://youtu.be/9SGDpanrc8U', type: 'VIDEO', lang: 'EN', duration: '5h', rating: 4.8 },
    { title: 'Spring Boot Tutorial Beginners', channel: 'Telusko', url: 'https://youtu.be/vtPkZShrvXQ', type: 'VIDEO', lang: 'Hindi', duration: '4h', rating: 4.7 },
    { title: 'Spring Boot Complete Playlist', channel: 'CodeWithHarry', url: 'https://youtu.be/35EQXmHKZYs', type: 'VIDEO', lang: 'Hindi', duration: '8h', rating: 4.9 },
    { title: 'Spring REST API & JPA Guide', channel: 'Java Guides Hindi', url: 'https://youtu.be/9SGDpanrc8U', type: 'VIDEO', lang: 'Hindi', duration: '3h', rating: 4.8 },
    { title: 'Spring Framework Official Docs', channel: 'spring.io', url: 'https://spring.io/projects/spring-boot', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
  ],
  React: [
    { title: 'React Full Course in Hindi', channel: 'CodeWithHarry', url: 'https://youtu.be/RGKi6LSPDLU', type: 'VIDEO', lang: 'Hindi', duration: '11h', rating: 4.9 },
    { title: 'React JS Tutorial — Apna College', channel: 'Apna College', url: 'https://youtu.be/RGKi6LSPDLU', type: 'VIDEO', lang: 'Hindi', duration: '9h', rating: 4.8 },
    { title: 'React Crash Course', channel: 'Traversy Media', url: 'https://youtu.be/w7ejDZ8SWv8', type: 'VIDEO', lang: 'EN', duration: '2h', rating: 4.7 },
    { title: 'React in 100 Seconds', channel: 'Fireship', url: 'https://youtu.be/Tn6-PIqc4UM', type: 'VIDEO', lang: 'EN', duration: '2m', rating: 4.9 },
    { title: 'React Official Docs', channel: 'react.dev', url: 'https://react.dev', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
    { title: 'React Hooks Deep Dive', channel: 'Codevolution', url: 'https://youtu.be/cF2lQ_gZeA8', type: 'VIDEO', lang: 'EN', duration: '3h', rating: 4.8 },
  ],
  JavaScript: [
    { title: 'JavaScript Full Course in Hindi', channel: 'CodeWithHarry', url: 'https://youtu.be/ER9SspLe4Hg', type: 'VIDEO', lang: 'Hindi', duration: '13h', rating: 4.9 },
    { title: 'JS Tutorial — Apna College', channel: 'Apna College', url: 'https://youtu.be/VlPiVmYuoqw', type: 'VIDEO', lang: 'Hindi', duration: '8h', rating: 4.8 },
    { title: 'JavaScript.info — Modern JS Guide', channel: 'javascript.info', url: 'https://javascript.info', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
    { title: 'JavaScript Crash Course', channel: 'Traversy Media', url: 'https://youtu.be/hdI2bqOjy3c', type: 'VIDEO', lang: 'EN', duration: '2h', rating: 4.7 },
    { title: 'JS ES6 — Modern JavaScript', channel: 'Fireship', url: 'https://youtu.be/nZ1DMMsyVyI', type: 'VIDEO', lang: 'EN', duration: '1h', rating: 4.9 },
    { title: 'MDN JavaScript Guide', channel: 'MDN Web Docs', url: 'https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
  ],
  SQL: [
    { title: 'SQL Full Course in Hindi', channel: 'CodeWithHarry', url: 'https://youtu.be/hlGoQC332VM', type: 'VIDEO', lang: 'Hindi', duration: '6h', rating: 4.8 },
    { title: 'SQL — Apna College Full Playlist', channel: 'Apna College', url: 'https://youtu.be/323H_mOOWQ4', type: 'VIDEO', lang: 'Hindi', duration: '5h', rating: 4.7 },
    { title: 'SQL Tutorial — Gate Smashers', channel: 'Gate Smashers', url: 'https://youtu.be/VFIuIjswMKM', type: 'VIDEO', lang: 'Hindi', duration: '4h', rating: 4.8 },
    { title: 'SQLBolt — Interactive SQL Tutorial', channel: 'sqlbolt.com', url: 'https://sqlbolt.com', type: 'ARTICLE', lang: 'EN', duration: '4h', rating: 4.9 },
    { title: 'MySQL Complete Course', channel: 'Navin Reddy', url: 'https://youtu.be/OqjJjpjDRLc', type: 'VIDEO', lang: 'Hindi', duration: '5h', rating: 4.7 },
    { title: 'PostgreSQL Tutorial', channel: 'Amigoscode', url: 'https://youtu.be/qw--VYLpxG4', type: 'VIDEO', lang: 'EN', duration: '4h', rating: 4.8 },
  ],
  Python: [
    { title: 'Python Full Course in Hindi', channel: 'CodeWithHarry', url: 'https://youtu.be/gfDE2a7MKjA', type: 'VIDEO', lang: 'Hindi', duration: '15h', rating: 4.9 },
    { title: 'Python Tutorial — Apna College', channel: 'Apna College', url: 'https://youtu.be/ERCMXc8x7mc', type: 'VIDEO', lang: 'Hindi', duration: '10h', rating: 4.8 },
    { title: 'Python Zero to Hero — College Wallah', channel: 'College Wallah', url: 'https://youtu.be/t2_Q2BRzeEE', type: 'VIDEO', lang: 'Hindi', duration: '8h', rating: 4.7 },
    { title: 'Python Official Docs', channel: 'python.org', url: 'https://docs.python.org/3/', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
    { title: 'Automate the Boring Stuff with Python', channel: 'automatetheboringstuff.com', url: 'https://automatetheboringstuff.com', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 4.9 },
    { title: 'Python in 100 Seconds', channel: 'Fireship', url: 'https://youtu.be/x7X9w_GIm1s', type: 'VIDEO', lang: 'EN', duration: '2m', rating: 4.9 },
  ],
  Docker: [
    { title: 'Docker Tutorial for Beginners', channel: 'TechWorld With Nana', url: 'https://youtu.be/3c-iBn73dDE', type: 'VIDEO', lang: 'EN', duration: '3h', rating: 4.8 },
    { title: 'Docker Complete Course in Hindi', channel: 'College Wallah', url: 'https://youtu.be/rr9cI4u1_88', type: 'VIDEO', lang: 'Hindi', duration: '4h', rating: 4.7 },
    { title: 'Docker in 100 Seconds', channel: 'Fireship', url: 'https://youtu.be/Gjnup-PuquQ', type: 'VIDEO', lang: 'EN', duration: '2m', rating: 4.9 },
    { title: 'Docker Official Get Started', channel: 'docs.docker.com', url: 'https://docs.docker.com/get-started/', type: 'ARTICLE', lang: 'EN', duration: '2h', rating: 5.0 },
    { title: 'Docker & Kubernetes Full Course', channel: 'Amigoscode', url: 'https://youtu.be/bhBSlnQcq2k', type: 'VIDEO', lang: 'EN', duration: '5h', rating: 4.8 },
    { title: 'Dockerizing a Spring Boot App', channel: 'Java Guides', url: 'https://youtu.be/OuvbH53tMQc', type: 'VIDEO', lang: 'EN', duration: '1h', rating: 4.7 },
  ],
  TypeScript: [
    { title: 'TypeScript Full Course in Hindi', channel: 'CodeWithHarry', url: 'https://youtu.be/30LWjhZzg50', type: 'VIDEO', lang: 'Hindi', duration: '5h', rating: 4.8 },
    { title: 'TypeScript Crash Course', channel: 'Traversy Media', url: 'https://youtu.be/BCg4U1FzODs', type: 'VIDEO', lang: 'EN', duration: '2h', rating: 4.7 },
    { title: 'TypeScript in 100 Seconds', channel: 'Fireship', url: 'https://youtu.be/zQnBQ4tB3ZA', type: 'VIDEO', lang: 'EN', duration: '2m', rating: 4.9 },
    { title: 'TypeScript Handbook (Official)', channel: 'typescriptlang.org', url: 'https://www.typescriptlang.org/docs/', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 5.0 },
    { title: 'TypeScript with React', channel: 'Codevolution', url: 'https://youtu.be/TiSGujM22OI', type: 'VIDEO', lang: 'EN', duration: '2h', rating: 4.8 },
    { title: 'Total TypeScript Free Tutorial', channel: 'Matt Pocock', url: 'https://www.totaltypescript.com', type: 'ARTICLE', lang: 'EN', duration: '∞', rating: 4.9 },
  ],
};

const PRACTICE_PLATFORMS = [
  { name: 'LeetCode', url: 'https://leetcode.com/problemset/', icon: '🧩', color: 'from-orange-500 to-amber-500', desc: 'DSA Practice' },
  { name: 'HackerRank', url: 'https://www.hackerrank.com/', icon: '💻', color: 'from-green-500 to-emerald-500', desc: 'Coding Challenges' },
  { name: 'GeeksforGeeks', url: 'https://www.geeksforgeeks.org/', icon: '📗', color: 'from-green-600 to-teal-600', desc: 'Concepts & Practice' },
  { name: 'Coursera', url: 'https://www.coursera.org/', icon: '🎓', color: 'from-blue-500 to-indigo-500', desc: 'Certifications' },
  { name: 'freeCodeCamp', url: 'https://www.freecodecamp.org/', icon: '🔥', color: 'from-red-500 to-orange-500', desc: 'Free Projects' },
  { name: 'GitHub Explore', url: 'https://github.com/explore', icon: '🐙', color: 'from-gray-700 to-gray-900', desc: 'Open Source' },
];

const YOUTUBE_CHANNELS = [
  { name: 'CodeWithHarry', url: 'https://youtube.com/@CodeWithHarry', lang: 'Hindi', icon: '🔴', speciality: 'Web, Python, Java, DSA', subs: '6M+' },
  { name: 'Apna College', url: 'https://youtube.com/@ApnaCollegeOfficial', lang: 'Hindi', icon: '🔵', speciality: 'DSA, Java, Web Dev', subs: '4M+' },
  { name: 'College Wallah', url: 'https://youtube.com/@CollegeWallah', lang: 'Hindi', icon: '🟣', speciality: 'Full Stack, Placements', subs: '2M+' },
  { name: 'Telusko', url: 'https://youtube.com/@Telusko', lang: 'Hindi', icon: '🟠', speciality: 'Java, Spring, Python', subs: '2M+' },
  { name: 'Traversy Media', url: 'https://youtube.com/@TraversyMedia', lang: 'EN', icon: '⚪', speciality: 'Web Dev, React, Node', subs: '2M+' },
  { name: 'Fireship', url: 'https://youtube.com/@Fireship', lang: 'EN', icon: '🔥', speciality: 'Quick Tech Concepts', subs: '3M+' },
  { name: 'TechWorld With Nana', url: 'https://youtube.com/@TechWorldWithNana', lang: 'EN', icon: '🌐', speciality: 'DevOps, Docker, K8s', subs: '900K' },
  { name: 'Gate Smashers', url: 'https://youtube.com/@GateSmashers', lang: 'Hindi', icon: '💪', speciality: 'CS Fundamentals, DBMS', subs: '1M+' },
];

/* ─── Helpers ───────────────────────────────────────────────────────────── */

const getResources = (skillName, backendResources) => {
  if (backendResources && backendResources.length > 0) return backendResources;
  if (SKILL_RESOURCES[skillName]) return SKILL_RESOURCES[skillName];
  return [
    { title: `${skillName} Full Course — CodeWithHarry`, url: `https://www.youtube.com/results?search_query=${encodeURIComponent(skillName + ' full course hindi codewithharry')}`, type: 'VIDEO', channel: 'CodeWithHarry', lang: 'Hindi', duration: '?h', rating: 4.8 },
    { title: `${skillName} Tutorial — Apna College`, url: `https://www.youtube.com/results?search_query=${encodeURIComponent(skillName + ' tutorial hindi apna college')}`, type: 'VIDEO', channel: 'Apna College', lang: 'Hindi', duration: '?h', rating: 4.7 },
    { title: `${skillName} Playlist — College Wallah`, url: `https://www.youtube.com/results?search_query=${encodeURIComponent(skillName + ' playlist hindi college wallah')}`, type: 'VIDEO', channel: 'College Wallah', lang: 'Hindi', duration: '?h', rating: 4.6 },
    { title: `${skillName} — Telusko Hindi`, url: `https://www.youtube.com/results?search_query=${encodeURIComponent(skillName + ' masterclass hindi telusko')}`, type: 'VIDEO', channel: 'Telusko Hindi', lang: 'Hindi', duration: '?h', rating: 4.6 },
    { title: `${skillName} — GeeksforGeeks`, url: `https://www.geeksforgeeks.org/search/?q=${encodeURIComponent(skillName)}`, type: 'ARTICLE', channel: 'GFG', lang: 'EN', duration: '∞', rating: 4.7 },
    { title: `${skillName} — Official Documentation`, url: `https://google.com/search?q=${encodeURIComponent(skillName + ' official documentation')}`, type: 'ARTICLE', channel: 'Official Docs', lang: 'EN', duration: '∞', rating: 5.0 },
  ];
};

const getStatusCfg = (s) => ({
  NOT_STARTED: { color: 'text-gray-500 dark:text-gray-400', bg: 'bg-gray-100 dark:bg-gray-700', label: 'Not Started' },
  IN_PROGRESS:  { color: 'text-blue-600 dark:text-blue-400',  bg: 'bg-blue-50 dark:bg-blue-950/40',  label: 'In Progress'  },
  COMPLETED:    { color: 'text-green-600 dark:text-green-400', bg: 'bg-green-50 dark:bg-green-950/40', label: 'Completed'   },
}[s] ?? { color: 'text-gray-500', bg: 'bg-gray-100', label: s });

const getPriCfg = (p) => ({
  HIGH:   { cls: 'bg-red-500 text-white',  label: '🔥 HIGH'   },
  MEDIUM: { cls: 'bg-blue-500 text-white', label: '📌 MEDIUM' },
  LOW:    { cls: 'bg-gray-400 text-white', label: '⬇️ LOW'    },
}[p] ?? { cls: 'bg-gray-400 text-white', label: p });

const diffStars = (d) => { const m = { BEGINNER: 1, INTERMEDIATE: 2, ADVANCED: 3, EXPERT: 4 }; const n = m[d] ?? 2; return '⭐'.repeat(n) + '☆'.repeat(4 - n); };
const pad2     = (n) => n.toString().padStart(2, '0');
const fmtTimer = (sec) => { const s = sec || 0; const h = Math.floor(s / 3600); const m = Math.floor((s % 3600) / 60); const ss = s % 60; return h > 0 ? `${pad2(h)}:${pad2(m)}:${pad2(ss)}` : `${pad2(m)}:${pad2(ss)}`; };

/* ─── Component ─────────────────────────────────────────────────────────── */

export default function LearningRoadmap() {
  const [roadmap,        setRoadmap]        = useState(null);
  const [loading,        setLoading]        = useState(true);
  const [generating,     setGenerating]     = useState(false);
  const [updatingId,     setUpdatingId]     = useState(null);
  const [error,          setError]          = useState('');
  const [success,        setSuccess]        = useState('');
  const [dailyHours,     setDailyHours]     = useState(2);
  const [searchQuery,    setSearchQuery]    = useState('');
  const [filterPriority, setFilterPriority] = useState('ALL');
  const [filterStatus,   setFilterStatus]   = useState('ALL');
  const [openNotes,      setOpenNotes]      = useState({});
  const [notesData,      setNotesData]      = useState({});
  const [saveSuccessId,  setSaveSuccessId]  = useState(null);
  const [activeTimerId,  setActiveTimerId]  = useState(null);
  const [timerActive,    setTimerActive]    = useState(false);
  const [timerSeconds,   setTimerSeconds]   = useState({});
  const [expandedCard,   setExpandedCard]   = useState(null);
  const [activeView,     setActiveView]     = useState('roadmap');

  useEffect(() => { fetchRoadmap(); }, []);

  useEffect(() => {
    if (!roadmap?.items) return;
    const notes = {}, timers = {};
    roadmap.items.forEach(item => {
      try {
        const n = localStorage.getItem(`sf_notes_${item.id}`); if (n) notes[item.id] = JSON.parse(n);
        const t = localStorage.getItem(`sf_timer_${item.id}`); if (t) timers[item.id] = parseInt(t, 10) || 0;
      } catch {}
    });
    setNotesData(notes); setTimerSeconds(timers);
  }, [roadmap]);

  useEffect(() => {
    if (!activeTimerId || !timerActive) return;
    const iv = setInterval(() => {
      setTimerSeconds(prev => {
        const s = (prev[activeTimerId] || 0) + 1;
        try { localStorage.setItem(`sf_timer_${activeTimerId}`, s.toString()); } catch {}
        return { ...prev, [activeTimerId]: s };
      });
    }, 1000);
    return () => clearInterval(iv);
  }, [activeTimerId, timerActive]);

  const fetchRoadmap = async () => {
    try { const r = await api.get('/api/roadmap'); setRoadmap(r.data); }
    catch { setRoadmap(null); }
    finally { setLoading(false); }
  };

  const handleGenerate = async () => {
    setGenerating(true); setError(''); setSuccess('');
    try { const r = await api.post('/api/roadmap/generate'); setRoadmap(r.data); setSuccess('Roadmap generated and synced to your skill gaps!'); }
    catch (e) { setError(e.response?.data?.message || 'Failed to generate roadmap. Set a career target and calculate gaps first.'); }
    finally { setGenerating(false); }
  };

  const handleStatusChange = async (itemId, newStatus) => {
    setUpdatingId(itemId);
    try {
      await api.patch(`/api/roadmap/items/${itemId}/status`, { status: newStatus });
      setRoadmap(prev => {
        const items = prev.items.map(i => i.id === itemId ? { ...i, status: newStatus } : i);
        const done  = items.filter(i => i.status === 'COMPLETED').length;
        return { ...prev, progressPercent: Math.round((done / items.length) * 100), items };
      });
      if (newStatus === 'COMPLETED') setSuccess('Topic completed! +50 XP earned!');
      fetchRoadmap();
    } catch { setError('Failed to update topic status.'); }
    finally { setUpdatingId(null); }
  };

  const toggleNotes      = id => setOpenNotes(p => ({ ...p, [id]: !p[id] }));
  const handleNoteChange = (id, field, val) => setNotesData(p => ({ ...p, [id]: { ...(p[id] || { text: '', code: '' }), [field]: val } }));
  const handleSaveNotes  = id => { localStorage.setItem(`sf_notes_${id}`, JSON.stringify(notesData[id] || {})); setSaveSuccessId(id); setTimeout(() => setSaveSuccessId(null), 2500); };

  const totalHours      = roadmap?.items?.reduce((s, i) => s + (i.estimatedDurationHours || 0), 0) || 0;
  const completedHours  = roadmap?.items?.filter(i => i.status === 'COMPLETED').reduce((s, i) => s + (i.estimatedDurationHours || 0), 0) || 0;
  const remainingHours  = Math.max(0, totalHours - completedHours);
  const daysNeeded      = Math.ceil(remainingHours / (dailyHours || 1));
  const targetDate      = new Date(); targetDate.setDate(targetDate.getDate() + daysNeeded);
  const formattedDate   = remainingHours === 0 ? 'All Done!' : targetDate.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
  const completedCount  = roadmap?.items?.filter(i => i.status === 'COMPLETED').length || 0;
  const inProgressCount = roadmap?.items?.filter(i => i.status === 'IN_PROGRESS').length || 0;
  const totalItems      = roadmap?.items?.length || 0;
  const xpEarned        = completedCount * 50;
  const progressPct     = roadmap?.progressPercent || 0;

  const filteredItems = roadmap?.items?.filter(item => {
    const q = searchQuery.toLowerCase();
    return (item.title.toLowerCase().includes(q) || (item.skillName || '').toLowerCase().includes(q))
      && (filterPriority === 'ALL' || item.priority === filterPriority)
      && (filterStatus   === 'ALL' || item.status   === filterStatus);
  }) || [];

  if (loading) return (
    <div className="flex flex-col items-center justify-center min-h-[60vh] gap-4">
      <div className="relative w-16 h-16">
        <div className="w-16 h-16 border-4 border-indigo-200 dark:border-indigo-900 rounded-full" />
        <div className="w-16 h-16 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin absolute inset-0" />
      </div>
      <p className="text-sm text-gray-500 font-medium animate-pulse">Loading your learning path…</p>
    </div>
  );

  return (
    <div className="space-y-6">

      {success && (
        <div className="flex items-center gap-2 bg-green-50 dark:bg-green-950/20 border border-green-200 dark:border-green-800 text-green-700 dark:text-green-300 p-4 rounded-2xl text-sm">
          <CheckCircle className="w-4 h-4 shrink-0" />{success}
          <button onClick={() => setSuccess('')} className="ml-auto text-green-400 hover:text-green-600"><X className="w-4 h-4" /></button>
        </div>
      )}
      {error && (
        <div className="flex items-center gap-2 bg-red-50 dark:bg-red-950/20 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 p-4 rounded-2xl text-sm">
          <X className="w-4 h-4 shrink-0" />{error}
          <button onClick={() => setError('')} className="ml-auto text-red-400 hover:text-red-600"><X className="w-4 h-4" /></button>
        </div>
      )}

      {roadmap ? (
        <div className="space-y-6">

          {/* HERO */}
          <div className="relative overflow-hidden bg-gradient-to-br from-slate-900 via-indigo-950 to-blue-900 rounded-3xl p-6 md:p-8 text-white shadow-2xl border border-white/10">
            <div className="pointer-events-none absolute top-0 right-0 w-72 h-72 bg-blue-500/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2" />
            <div className="pointer-events-none absolute bottom-0 left-0 w-56 h-56 bg-purple-500/10 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2" />
            <div className="relative flex flex-col md:flex-row items-start md:items-center gap-6 justify-between">
              <div className="flex-1 space-y-3">
                <div className="flex items-center gap-2">
                  <div className="p-2 bg-indigo-500/20 rounded-xl"><Rocket className="w-5 h-5 text-indigo-300" /></div>
                  <span className="text-indigo-300 text-[11px] font-extrabold uppercase tracking-widest">Personalized Learning Path</span>
                </div>
                <h1 className="text-2xl md:text-3xl font-extrabold leading-tight">
                  {roadmap.careerRoleTitle}<br />
                  <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-300 to-cyan-300">Learning Curriculum</span>
                </h1>
                <p className="text-blue-200/70 text-sm max-w-sm leading-relaxed">
                  AI-adapted roadmap with curated study materials, live study timers, and personal notes.
                </p>
                <div className="flex flex-wrap items-center gap-2">
                  <span className="flex items-center gap-1.5 bg-white/10 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold"><Trophy className="w-3.5 h-3.5 text-amber-300" />{xpEarned} XP Earned</span>
                  <span className="flex items-center gap-1.5 bg-white/10 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold"><CheckCircle className="w-3.5 h-3.5 text-green-300" />{completedCount}/{totalItems} Completed</span>
                  <span className="flex items-center gap-1.5 bg-white/10 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold"><Zap className="w-3.5 h-3.5 text-blue-300" />{inProgressCount} In Progress</span>
                </div>
              </div>
              <div className="flex flex-col items-center gap-2 shrink-0">
                <div className="relative w-28 h-28">
                  <svg className="w-full h-full -rotate-90" viewBox="0 0 120 120">
                    <circle cx="60" cy="60" r="50" fill="none" stroke="rgba(255,255,255,0.08)" strokeWidth="10" />
                    <circle cx="60" cy="60" r="50" fill="none" stroke="#6366f1" strokeWidth="10" strokeLinecap="round"
                      strokeDasharray={`${2 * Math.PI * 50}`}
                      strokeDashoffset={`${2 * Math.PI * 50 * (1 - progressPct / 100)}`}
                      className="transition-all duration-1000 ease-out" />
                  </svg>
                  <div className="absolute inset-0 flex flex-col items-center justify-center">
                    <span className="text-3xl font-extrabold text-indigo-300">{progressPct}%</span>
                    <span className="text-[10px] text-white/50 font-semibold">Progress</span>
                  </div>
                </div>
                <button onClick={handleGenerate} disabled={generating}
                  className="flex items-center gap-1.5 bg-white/10 hover:bg-white/15 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold transition-all disabled:opacity-60">
                  <RotateCw className={`w-3 h-3 ${generating ? 'animate-spin' : ''}`} />{generating ? 'Syncing…' : 'Re-Sync Gaps'}
                </button>
              </div>
              <div className="flex md:flex-col gap-3 w-full md:w-auto">
                {[{ val: `${totalHours}h`, label: 'Total', color: 'text-blue-300' }, { val: `${completedHours}h`, label: 'Done', color: 'text-green-300' }, { val: `${remainingHours}h`, label: 'Left', color: 'text-amber-300' }].map(({ val, label, color }) => (
                  <div key={label} className="flex-1 md:flex-none bg-white/10 border border-white/15 rounded-2xl px-4 py-3 text-center">
                    <div className={`text-xl font-extrabold ${color}`}>{val}</div>
                    <div className="text-[10px] text-white/50 font-bold uppercase tracking-wide">{label}</div>
                  </div>
                ))}
              </div>
            </div>
          </div>

          {/* SMART PACE */}
          <div className="bg-gradient-to-br from-blue-900 via-indigo-900 to-slate-900 text-white p-6 rounded-2xl shadow-lg border border-blue-800 space-y-5">
            <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b border-blue-800/80 pb-4">
              <div>
                <span className="inline-flex items-center gap-1.5 text-[10px] font-extrabold bg-blue-500/30 text-blue-300 uppercase tracking-widest px-2.5 py-1 rounded-full border border-blue-400/30">
                  <Zap className="w-3 h-3 text-yellow-400" /> Smart Pace Calculator
                </span>
                <h3 className="text-lg font-extrabold mt-1.5">Target Completion Date Planner</h3>
              </div>
              <div className="flex items-center gap-2 bg-blue-950/60 p-1.5 rounded-xl border border-blue-700/50">
                <span className="text-xs font-semibold text-blue-200 pl-2">Daily Goal:</span>
                {[1,2,3,4,5,6].map(hr => (
                  <button key={hr} onClick={() => setDailyHours(hr)}
                    className={`px-3 py-1 rounded-lg text-xs font-bold transition-all ${dailyHours === hr ? 'bg-indigo-600 text-white shadow-md scale-105' : 'text-blue-300 hover:bg-blue-800/50 hover:text-white'}`}>
                    {hr}h/day
                  </button>
                ))}
              </div>
            </div>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
              {[
                { icon: <Calendar className="w-6 h-6 text-blue-300" />, bg: 'bg-blue-600/30 border-blue-500/40', label: 'Finish Date', val: formattedDate, sub: remainingHours > 0 ? `${daysNeeded} days at ${dailyHours}h/day` : 'Completed!' },
                { icon: <Clock className="w-6 h-6 text-indigo-300" />, bg: 'bg-indigo-600/30 border-indigo-500/40', label: 'Hours Left', val: `${remainingHours} hrs`, sub: `${completedHours} of ${totalHours} hrs done` },
                { icon: <TrendingUp className="w-6 h-6 text-purple-300" />, bg: 'bg-purple-600/30 border-purple-500/40', label: 'Weekly Output', val: `${dailyHours * 7} hrs`, sub: 'Consistent daily habit' },
                { icon: <Flame className="w-6 h-6 text-emerald-400" />, bg: 'bg-emerald-600/30 border-emerald-500/40', label: 'Intensity', val: dailyHours >= 5 ? 'Intensive' : dailyHours >= 3 ? 'Optimal' : 'Steady', sub: 'Adapts to your speed' },
              ].map(({ icon, bg, label, val, sub }) => (
                <div key={label} className="bg-blue-950/50 border border-blue-800/60 p-4 rounded-xl flex items-center gap-3">
                  <div className={`p-2.5 border rounded-xl shrink-0 ${bg}`}>{icon}</div>
                  <div>
                    <span className="text-[10px] font-bold text-blue-300 uppercase tracking-wider block">{label}</span>
                    <span className="text-sm font-extrabold text-white block mt-0.5 leading-snug">{val}</span>
                    <span className="text-[10px] text-blue-300/80 block font-medium">{sub}</span>
                  </div>
                </div>
              ))}
            </div>
            <div className="space-y-1.5">
              <div className="flex justify-between text-xs text-blue-300 font-medium"><span>Overall Progress</span><span>{progressPct}%</span></div>
              <div className="w-full bg-blue-950/60 rounded-full h-3 overflow-hidden">
                <div className="h-full bg-gradient-to-r from-indigo-500 to-blue-400 rounded-full transition-all duration-1000" style={{ width: `${progressPct}%` }} />
              </div>
            </div>
          </div>

          {/* TABS */}
          <div className="flex items-center gap-1.5 bg-gray-100 dark:bg-gray-800 p-1.5 rounded-2xl border border-gray-200 dark:border-gray-700">
            {[
              { id: 'roadmap',   icon: <BookOpen className="w-4 h-4" />, label: 'Learning Roadmap'           },
              { id: 'platforms', icon: <Globe className="w-4 h-4" />,    label: 'Study Platforms & Channels' },
            ].map(tab => (
              <button key={tab.id} onClick={() => setActiveView(tab.id)}
                className={`flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all flex-1 justify-center ${
                  activeView === tab.id ? 'bg-white dark:bg-gray-700 text-indigo-600 dark:text-indigo-400 shadow-sm' : 'text-gray-500 dark:text-gray-400 hover:text-gray-800 dark:hover:text-gray-200'}`}>
                {tab.icon}{tab.label}
              </button>
            ))}
          </div>

          {/* ══ ROADMAP TAB ══ */}
          {activeView === 'roadmap' && (
            <div className="space-y-4">
              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex flex-col md:flex-row items-center gap-3">
                <div className="relative flex-1 w-full">
                  <Search className="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2" />
                  <input type="text" placeholder="Search topics (e.g., Java, Spring Boot, SQL)…" value={searchQuery}
                    onChange={e => setSearchQuery(e.target.value)}
                    className="w-full pl-9 pr-4 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none" />
                </div>
                <div className="flex items-center gap-3 w-full md:w-auto shrink-0">
                  <select value={filterPriority} onChange={e => setFilterPriority(e.target.value)}
                    className="px-3 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white font-medium flex-1 md:flex-none">
                    <option value="ALL">All Priorities</option>
                    <option value="HIGH">High Only</option>
                    <option value="MEDIUM">Medium</option>
                  </select>
                  <select value={filterStatus} onChange={e => setFilterStatus(e.target.value)}
                    className="px-3 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white font-medium flex-1 md:flex-none">
                    <option value="ALL">All Statuses</option>
                    <option value="NOT_STARTED">Not Started</option>
                    <option value="IN_PROGRESS">In Progress</option>
                    <option value="COMPLETED">Completed</option>
                  </select>
                  <span className="text-xs text-gray-500 font-semibold bg-gray-100 dark:bg-gray-700 px-2.5 py-1.5 rounded-lg border border-gray-200 dark:border-gray-600 shrink-0">{filteredItems.length} topics</span>
                </div>
              </div>

              <div className="space-y-4">
                {filteredItems.length > 0 ? filteredItems.map((item, idx) => {
                  const pri      = getPriCfg(item.priority);
                  const sts      = getStatusCfg(item.status);
                  const resources = getResources(item.skillName, item.resources);
                  const isExp    = expandedCard === item.id;
                  const timerSec = timerSeconds[item.id] || 0;
                  const isActive = activeTimerId === item.id && timerActive;
                  const hasNotes = !!(notesData[item.id]?.text || notesData[item.id]?.code);

                  return (
                    <div key={item.id}
                      className={`bg-white dark:bg-gray-800 border rounded-2xl shadow-md transition-all duration-200 hover:shadow-lg ${
                        item.status === 'COMPLETED' ? 'border-green-200 dark:border-green-800/50'
                        : item.status === 'IN_PROGRESS' ? 'border-blue-200 dark:border-blue-800/50'
                        : 'border-gray-200 dark:border-gray-700'}`}>

                      <div className="p-5 flex flex-col md:flex-row items-start md:items-center gap-4">
                        <div className={`shrink-0 w-10 h-10 rounded-xl flex items-center justify-center text-sm font-extrabold border ${
                          item.status === 'COMPLETED' ? 'bg-green-100 dark:bg-green-900/40 border-green-300 dark:border-green-700 text-green-600 dark:text-green-400'
                          : item.status === 'IN_PROGRESS' ? 'bg-blue-100 dark:bg-blue-900/40 border-blue-300 dark:border-blue-700 text-blue-600 dark:text-blue-400'
                          : 'bg-gray-100 dark:bg-gray-700 border-gray-300 dark:border-gray-600 text-gray-500'}`}>
                          {item.status === 'COMPLETED' ? <Check className="w-5 h-5" /> : idx + 1}
                        </div>

                        <div className="flex-1 min-w-0">
                          <div className="flex flex-wrap items-center gap-2 mb-1">
                            <span className={`text-[9px] font-extrabold px-2 py-0.5 rounded-full ${pri.cls}`}>{pri.label}</span>
                            <span className="text-[10px] text-gray-500 dark:text-gray-400">{diffStars(item.difficulty)} {item.difficulty}</span>
                            <span className="text-[10px] text-gray-500 dark:text-gray-400 flex items-center gap-0.5"><Clock className="w-3 h-3" />{item.estimatedDurationHours}h</span>
                            {timerSec > 0 && (
                              <span className="text-[10px] font-bold text-indigo-600 dark:text-indigo-400 flex items-center gap-1 bg-indigo-50 dark:bg-indigo-950/40 px-2 py-0.5 rounded-full border border-indigo-200 dark:border-indigo-800">
                                <Timer className="w-3 h-3" />{fmtTimer(timerSec)} studied
                              </span>
                            )}
                            {hasNotes && (
                              <span className="text-[10px] font-bold text-emerald-600 dark:text-emerald-400 flex items-center gap-1 bg-emerald-50 dark:bg-emerald-950/40 px-2 py-0.5 rounded-full border border-emerald-200 dark:border-emerald-800">
                                <Edit3 className="w-3 h-3" />Notes saved
                              </span>
                            )}
                          </div>
                          <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">{item.title}</h3>
                          <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5 line-clamp-2 leading-relaxed">{item.description}</p>
                        </div>

                        <div className="flex items-center gap-2 shrink-0">
                          <div className="flex items-center gap-1">
                            {!isActive ? (
                              <button onClick={() => { setActiveTimerId(item.id); setTimerActive(true); }} title="Start study timer"
                                className="p-2 rounded-xl bg-indigo-50 dark:bg-indigo-950/40 text-indigo-600 hover:bg-indigo-100 border border-indigo-200 dark:border-indigo-800 transition-colors">
                                <Play className="w-3.5 h-3.5 fill-indigo-600" />
                              </button>
                            ) : (
                              <>
                                <button onClick={() => setTimerActive(false)} title="Pause"
                                  className="p-2 rounded-xl bg-amber-50 dark:bg-amber-950/40 text-amber-600 hover:bg-amber-100 border border-amber-200 transition-colors">
                                  <Pause className="w-3.5 h-3.5 fill-amber-600" />
                                </button>
                                <button onClick={() => { setTimerActive(false); setActiveTimerId(null); }} title="Stop"
                                  className="p-2 rounded-xl bg-red-50 dark:bg-red-950/40 text-red-600 hover:bg-red-100 border border-red-200 transition-colors">
                                  <Square className="w-3.5 h-3.5 fill-red-600" />
                                </button>
                              </>
                            )}
                          </div>
                          <select value={item.status} onChange={e => handleStatusChange(item.id, e.target.value)}
                            disabled={updatingId === item.id}
                            className={`px-2 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs font-bold focus:ring-indigo-500 disabled:opacity-50 ${sts.bg} ${sts.color}`}>
                            <option value="NOT_STARTED">Not Started</option>
                            <option value="IN_PROGRESS">In Progress</option>
                            <option value="COMPLETED">Completed</option>
                          </select>
                          <button onClick={() => setExpandedCard(isExp ? null : item.id)}
                            className="p-2 rounded-xl bg-gray-100 dark:bg-gray-700 text-gray-500 hover:bg-gray-200 dark:hover:bg-gray-600 border border-gray-200 dark:border-gray-600 transition-colors">
                            {isExp ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
                          </button>
                        </div>
                      </div>

                      {isActive && (
                        <div className="mx-5 mb-3 px-4 py-2.5 bg-indigo-600 rounded-xl flex items-center gap-3">
                          <div className="w-2 h-2 rounded-full bg-white animate-pulse" />
                          <span className="text-xs font-bold text-indigo-100">Study session active:</span>
                          <span className="text-sm font-extrabold text-white font-mono">{fmtTimer(timerSec)}</span>
                          <span className="ml-auto text-[10px] text-indigo-300">Auto-saved locally</span>
                        </div>
                      )}

                      {isExp && (
                        <div className="border-t border-gray-100 dark:border-gray-700 p-5 space-y-5">
                          <div className="space-y-3">
                            <h4 className="text-xs font-extrabold text-gray-500 dark:text-gray-400 uppercase tracking-wider flex items-center gap-2">
                              <BookMarked className="w-3.5 h-3.5 text-indigo-500" />
                              Curated Study Resources
                              <span className="normal-case tracking-normal font-semibold text-indigo-500 ml-1">({resources.length} links)</span>
                            </h4>
                            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                              {resources.map((res, rIdx) => (
                                <a key={rIdx} href={res.url} target="_blank" rel="noopener noreferrer"
                                  className="flex items-center gap-3 p-3 border border-gray-200 dark:border-gray-700 rounded-xl text-xs hover:bg-indigo-50 dark:hover:bg-indigo-950/20 hover:border-indigo-300 dark:hover:border-indigo-700 transition-all group">
                                  <div className={`w-8 h-8 rounded-lg flex items-center justify-center shrink-0 ${res.type === 'VIDEO' ? 'bg-red-100 dark:bg-red-950/40' : 'bg-blue-100 dark:bg-blue-950/40'}`}>
                                    {res.type === 'VIDEO' ? <PlayCircle className="w-4 h-4 text-red-500" /> : <FileText className="w-4 h-4 text-blue-500" />}
                                  </div>
                                  <div className="flex-1 min-w-0">
                                    <div className="font-semibold text-gray-800 dark:text-gray-200 truncate group-hover:text-indigo-600 dark:group-hover:text-indigo-400">{res.title}</div>
                                    <div className="flex items-center gap-2 mt-0.5 flex-wrap">
                                      {res.channel && <span className="text-gray-400 truncate">{res.channel}</span>}
                                      {res.lang && <span className={`px-1.5 py-0.5 rounded text-[9px] font-bold ${res.lang === 'Hindi' ? 'bg-orange-100 dark:bg-orange-950/40 text-orange-600 dark:text-orange-400' : 'bg-blue-100 dark:bg-blue-950/40 text-blue-600 dark:text-blue-400'}`}>{res.lang}</span>}
                                      {res.duration && <span className="text-gray-400 text-[10px]">{res.duration}</span>}
                                      {res.rating && <span className="text-amber-500 text-[10px]">★ {res.rating}</span>}
                                    </div>
                                  </div>
                                  <ExternalLink className="w-3.5 h-3.5 text-gray-400 group-hover:text-indigo-500 shrink-0" />
                                </a>
                              ))}
                            </div>
                          </div>

                          <div className="space-y-3">
                            <button onClick={() => toggleNotes(item.id)}
                              className="flex items-center gap-2 text-xs font-bold text-indigo-600 dark:text-indigo-400 hover:text-indigo-800 bg-indigo-50 dark:bg-indigo-950/40 px-3 py-2 rounded-xl border border-indigo-200 dark:border-indigo-800/60 transition-colors w-full">
                              <Edit3 className="w-3.5 h-3.5" />My Study Notes & Code Journal
                              {hasNotes && <span className="w-2 h-2 rounded-full bg-emerald-500 ml-1" />}
                              {saveSuccessId === item.id && <span className="flex items-center gap-1 text-emerald-600 dark:text-emerald-400 ml-2 text-[10px]"><Check className="w-3 h-3" />Saved!</span>}
                              {openNotes[item.id] ? <ChevronUp className="w-3.5 h-3.5 ml-auto" /> : <ChevronDown className="w-3.5 h-3.5 ml-auto" />}
                            </button>
                            {openNotes[item.id] && (
                              <div className="bg-gray-50 dark:bg-gray-900/60 border border-gray-200 dark:border-gray-700 p-4 rounded-xl space-y-3">
                                <div>
                                  <label className="text-[10px] font-bold text-gray-500 uppercase tracking-wider flex items-center gap-1.5 mb-1.5">
                                    <FileText className="w-3.5 h-3.5 text-blue-500" />Concept Notes & Key Takeaways
                                  </label>
                                  <textarea rows={4} placeholder={`Write your notes, key concepts, doubts for ${item.title}…`}
                                    value={notesData[item.id]?.text || ''}
                                    onChange={e => handleNoteChange(item.id, 'text', e.target.value)}
                                    className="w-full p-3 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none leading-relaxed resize-y" />
                                </div>
                                <div>
                                  <label className="text-[10px] font-bold text-gray-500 uppercase tracking-wider flex items-center gap-1.5 mb-1.5">
                                    <FileCode className="w-3.5 h-3.5 text-emerald-500" />Code Snippets & Commands
                                  </label>
                                  <textarea rows={4} placeholder="// Paste key code examples, SQL queries, terminal commands…"
                                    value={notesData[item.id]?.code || ''}
                                    onChange={e => handleNoteChange(item.id, 'code', e.target.value)}
                                    className="w-full p-3 font-mono text-xs bg-gray-900 text-emerald-400 border border-gray-700 rounded-xl focus:ring-2 focus:ring-emerald-500 focus:outline-none resize-y" />
                                </div>
                                <div className="flex justify-end">
                                  <button onClick={() => handleSaveNotes(item.id)}
                                    className="flex items-center gap-1.5 px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold shadow-sm transition-all">
                                    <Save className="w-3.5 h-3.5" />Save Notes
                                  </button>
                                </div>
                              </div>
                            )}
                          </div>
                        </div>
                      )}
                    </div>
                  );
                }) : (
                  <div className="text-center py-16 space-y-3 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl">
                    <Search className="w-12 h-12 text-gray-300 dark:text-gray-600 mx-auto" />
                    <p className="text-gray-500 font-semibold">No topics match your filters.</p>
                    <button onClick={() => { setSearchQuery(''); setFilterPriority('ALL'); setFilterStatus('ALL'); }}
                      className="text-indigo-600 text-sm font-bold hover:underline">Clear all filters</button>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* ══ PLATFORMS TAB ══ */}
          {activeView === 'platforms' && (
            <div className="space-y-6">
              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-6 space-y-4">
                <div>
                  <h2 className="text-lg font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                    <GraduationCap className="w-5 h-5 text-indigo-500" />Top Practice & Learning Platforms
                  </h2>
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Handpicked platforms for coding practice, certifications, and project building</p>
                </div>
                <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
                  {PRACTICE_PLATFORMS.map(p => (
                    <a key={p.name} href={p.url} target="_blank" rel="noopener noreferrer"
                      className="flex items-center gap-3 p-4 rounded-2xl border border-gray-200 dark:border-gray-700 hover:shadow-md hover:border-indigo-300 dark:hover:border-indigo-700 transition-all group">
                      <div className={`w-12 h-12 rounded-xl bg-gradient-to-br ${p.color} flex items-center justify-center text-2xl shadow-sm shrink-0`}>{p.icon}</div>
                      <div>
                        <div className="text-sm font-extrabold text-gray-900 dark:text-white group-hover:text-indigo-600 dark:group-hover:text-indigo-400">{p.name}</div>
                        <div className="text-xs text-gray-500 dark:text-gray-400">{p.desc}</div>
                      </div>
                      <ExternalLink className="w-3.5 h-3.5 text-gray-300 group-hover:text-indigo-400 ml-auto shrink-0" />
                    </a>
                  ))}
                </div>
              </div>

              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-6 space-y-4">
                <div>
                  <h2 className="text-lg font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                    <PlayCircle className="w-5 h-5 text-red-500" />Best YouTube Channels — Hindi + English
                  </h2>
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Free, high-quality video courses from India's top educators</p>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  {YOUTUBE_CHANNELS.map(ch => (
                    <a key={ch.name} href={ch.url} target="_blank" rel="noopener noreferrer"
                      className="flex items-center gap-3 p-3.5 border border-gray-200 dark:border-gray-700 rounded-xl hover:bg-red-50 dark:hover:bg-red-950/20 hover:border-red-300 dark:hover:border-red-700 transition-all group">
                      <div className="w-10 h-10 rounded-xl bg-red-100 dark:bg-red-950/40 flex items-center justify-center text-xl shrink-0">{ch.icon}</div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-bold text-gray-900 dark:text-white group-hover:text-red-600 dark:group-hover:text-red-400 truncate">{ch.name}</span>
                          <span className={`text-[9px] font-bold px-1.5 py-0.5 rounded shrink-0 ${ch.lang === 'Hindi' ? 'bg-orange-100 dark:bg-orange-950/40 text-orange-600 dark:text-orange-400' : 'bg-blue-100 dark:bg-blue-950/40 text-blue-600 dark:text-blue-400'}`}>{ch.lang}</span>
                        </div>
                        <div className="text-xs text-gray-500 dark:text-gray-400 truncate">{ch.speciality}</div>
                        <div className="text-[10px] text-red-500 dark:text-red-400 font-semibold">{ch.subs} subscribers</div>
                      </div>
                      <ExternalLink className="w-3.5 h-3.5 text-gray-300 group-hover:text-red-400 shrink-0" />
                    </a>
                  ))}
                </div>
              </div>

              <div className="bg-gradient-to-br from-indigo-50 to-blue-50 dark:from-indigo-950/30 dark:to-blue-950/30 border border-indigo-200 dark:border-indigo-800 rounded-2xl p-6 space-y-4">
                <h3 className="text-md font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                  <Sparkles className="w-5 h-5 text-indigo-500" />Student Success Tips
                </h3>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {[
                    { tip: 'Follow the Pomodoro technique — 25 min focused study + 5 min break.', icon: '⏱️' },
                    { tip: "Code along with every video — don't just watch passively.", icon: '💻' },
                    { tip: 'Use the Notes Journal in each topic to write key takeaways daily.', icon: '📝' },
                    { tip: 'Tackle HIGH priority topics first — they unlock the most job roles.', icon: '🎯' },
                    { tip: 'Practice on LeetCode daily — even 1 problem/day compounds fast.', icon: '🧩' },
                    { tip: 'Build a mini-project for each skill — recruiters love live portfolios.', icon: '🚀' },
                  ].map((item, i) => (
                    <div key={i} className="flex items-start gap-3 p-3.5 bg-white dark:bg-gray-800/60 rounded-xl border border-indigo-100 dark:border-indigo-800/40">
                      <span className="text-xl shrink-0">{item.icon}</span>
                      <p className="text-xs text-gray-700 dark:text-gray-300 leading-relaxed font-medium">{item.tip}</p>
                    </div>
                  ))}
                </div>
              </div>
            </div>
          )}

        </div>
      ) : (
        <div className="relative overflow-hidden bg-gradient-to-br from-slate-900 via-indigo-950 to-blue-900 rounded-3xl p-12 text-white text-center shadow-2xl border border-white/10">
          <div className="pointer-events-none absolute top-0 right-0 w-72 h-72 bg-blue-500/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2" />
          <div className="relative space-y-5">
            <div className="w-20 h-20 bg-indigo-500/20 rounded-3xl flex items-center justify-center mx-auto border border-indigo-500/30">
              <BookOpen className="w-10 h-10 text-indigo-300" />
            </div>
            <div>
              <h3 className="text-2xl font-extrabold">No Roadmap Yet</h3>
              <p className="text-blue-200/70 text-sm mt-2 max-w-sm mx-auto leading-relaxed">
                Generate your AI-personalised learning path based on your target career and skill gaps.
              </p>
            </div>
            <div className="flex flex-wrap justify-center gap-3 text-xs text-blue-300">
              {['📚 6+ Study Links per Topic', '⏱️ Live Study Timers', '📝 Personal Notes Journal', '🏆 XP Gamification', '🎯 Priority Queue', '🌐 Hindi + English Resources'].map(f => (
                <span key={f} className="bg-white/10 border border-white/20 px-3 py-1.5 rounded-full">{f}</span>
              ))}
            </div>
            <button onClick={handleGenerate} disabled={generating}
              className="inline-flex items-center gap-2 px-8 py-3 bg-indigo-600 hover:bg-indigo-700 text-white rounded-2xl font-extrabold text-sm transition-all shadow-lg disabled:opacity-60">
              {generating
                ? <><RefreshCw className="w-4 h-4 animate-spin" />Compiling Learning Path…</>
                : <><Rocket className="w-4 h-4" />Generate My Learning Roadmap</>}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

