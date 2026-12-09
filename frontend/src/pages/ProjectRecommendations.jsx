import React, { useState, useEffect, useRef, useMemo } from 'react';
import api from '../services/api';
import {
  FolderKanban, CheckCircle, Clock, RotateCw, Sparkles, X,
  ExternalLink, BookOpen, Target, Trophy, Zap, Star, Play, Pause,
  GitBranch, Globe, Plus, Trash2, Check, Search, BarChart2, Award,
  Rocket, AlertCircle, Layers, Shield, ArrowRight, RefreshCw,
  FileText, Cpu, MessageSquare, Send, Loader, ChevronRight, Flag,
  Copy, Code2, Database, Server, HelpCircle, ChevronDown, ChevronUp,
  LayoutGrid, List, Timer, Compass
} from 'lucide-react';

/* ─── Constants ─────────────────────────────────────────────────────────── */

const LIFECYCLE = ['PLANNED', 'IN_PROGRESS', 'TESTING', 'DEPLOYED', 'COMPLETED'];

const LIFECYCLE_CFG = {
  PLANNED:     { color: 'text-slate-600 dark:text-slate-300',   bg: 'bg-slate-100 dark:bg-slate-700',       label: 'Planned'     },
  IN_PROGRESS: { color: 'text-blue-600 dark:text-blue-400',     bg: 'bg-blue-50 dark:bg-blue-950/40',       label: 'In Progress' },
  TESTING:     { color: 'text-amber-600 dark:text-amber-400',   bg: 'bg-amber-50 dark:bg-amber-950/40',     label: 'Testing'     },
  DEPLOYED:    { color: 'text-purple-600 dark:text-purple-400', bg: 'bg-purple-50 dark:bg-purple-950/40',   label: 'Deployed'    },
  COMPLETED:   { color: 'text-emerald-600 dark:text-emerald-400', bg: 'bg-emerald-50 dark:bg-emerald-950/40', label: 'Completed' },
};

const DIFF_CFG = {
  BEGINNER:     { cls: 'bg-emerald-100 dark:bg-emerald-950/30 text-emerald-700 dark:text-emerald-400 border border-emerald-200 dark:border-emerald-800', label: 'BEGINNER' },
  INTERMEDIATE: { cls: 'bg-blue-100 dark:bg-blue-950/30 text-blue-700 dark:text-blue-400 border border-blue-200 dark:border-blue-800',             label: 'INTERMEDIATE' },
  ADVANCED:     { cls: 'bg-rose-100 dark:bg-rose-950/30 text-rose-700 dark:text-rose-400 border border-rose-200 dark:border-rose-800',             label: 'ADVANCED' },
};

const PORTFOLIO_CRITERIA = [
  { key: 'hasRepo',      label: 'GitHub Repo linked',          xp: 10, tip: 'Add your GitHub repository link in Tasks & Tracker.', tab: 'workspace' },
  { key: 'hasDeployUrl', label: 'Live demo URL linked',        xp: 15, tip: 'Deploy your app (Vercel/Render) and paste the URL.', tab: 'workspace' },
  { key: 'tasksAll',     label: 'All build tasks completed',   xp: 25, tip: 'Check off every milestone task in Tasks & Tracker.',  tab: 'workspace' },
  { key: 'hasNotes',     label: 'Architecture notes written',  xp: 10, tip: 'Write 30+ characters of engineering notes.',          tab: 'workspace' },
  { key: 'deployed',     label: 'Moved to Deployed stage',     xp: 20, tip: 'Advance the project lifecycle to Deployed.',          tab: 'workspace' },
  { key: 'completed',    label: 'Marked Project Complete',     xp: 20, tip: 'Click Complete to earn +200 XP & update skills.',      tab: 'workspace' },
];

/* ─── Helpers ───────────────────────────────────────────────────────────── */

const lsGet = (key, fallback) => {
  try {
    const v = localStorage.getItem(key);
    return v ? JSON.parse(v) : fallback;
  } catch {
    return fallback;
  }
};

const lsSet = (key, val) => {
  try {
    localStorage.setItem(key, JSON.stringify(val));
  } catch {}
};

const getTechList = (technologies) =>
  (technologies || '').split(',').map(t => t.trim()).filter(Boolean);

const buildDefaultTasks = (project) => {
  const techs = getTechList(project.technologies);
  const stackLabel = techs.slice(0, 2).join(' + ') || 'core stack';
  return [
    { id: 1, text: `Initialize Git repo, folder structure & .env for "${project.title}"`, done: false },
    { id: 2, text: `Design core database tables / data models (${techs.find(t => /sql|mongo|redis|jpa/i.test(t)) || 'schema'})`, done: false },
    { id: 3, text: `Build core backend APIs & input validation (${stackLabel})`, done: false },
    { id: 4, text: 'Build responsive frontend screens & connect API endpoints', done: false },
    { id: 5, text: 'Add error handling, loading states & edge-case checks', done: false },
    { id: 6, text: 'Write unit/API tests and verify locally', done: false },
    { id: 7, text: 'Deploy live demo, push final README & screenshots to GitHub', done: false },
  ];
};

const normalizeMeta = (project, rawMeta) => {
  const safeMeta = rawMeta || {};
  const tasks = Array.isArray(safeMeta.tasks) && safeMeta.tasks.length > 0
    ? safeMeta.tasks
    : buildDefaultTasks(project);

  // Keep local lifecycle synchronized with backend `project.completed`
  let lifecycle = safeMeta.lifecycle || 'PLANNED';
  if (project.completed) {
    lifecycle = 'COMPLETED';
  } else if (lifecycle === 'COMPLETED') {
    lifecycle = 'DEPLOYED';
  }

  return {
    lifecycle,
    tasks,
    notes: safeMeta.notes || '',
    repoUrl: safeMeta.repoUrl || '',
    deployUrl: safeMeta.deployUrl || '',
    targetDate: safeMeta.targetDate || '',
    hoursLogged: Number(safeMeta.hoursLogged || 0),
  };
};

const calcPortfolioScore = (proj, meta) => {
  let score = 0;
  if (meta?.repoUrl?.trim())                                          score += 10;
  if (meta?.deployUrl?.trim())                                        score += 15;
  if (meta?.tasks?.length > 0 && meta.tasks.every(t => t.done))       score += 25;
  if ((meta?.notes?.trim()?.length || 0) > 30)                        score += 10;
  if (proj.completed || meta?.lifecycle === 'DEPLOYED' || meta?.lifecycle === 'COMPLETED') score += 20;
  if (proj.completed)                                                 score += 20;
  return Math.min(score, 100);
};

const getScoreBreakdown = (proj, meta) => [
  { label: 'Repo',  ok: !!meta?.repoUrl?.trim(), pts: 10 },
  { label: 'Live',  ok: !!meta?.deployUrl?.trim(), pts: 15 },
  { label: 'Tasks', ok: meta?.tasks?.length > 0 && meta.tasks.every(t => t.done), pts: 25 },
  { label: 'Notes', ok: (meta?.notes?.trim()?.length || 0) > 30, pts: 10 },
  { label: 'Ship',  ok: proj.completed || meta?.lifecycle === 'DEPLOYED', pts: 20 },
  { label: 'Done',  ok: !!proj.completed, pts: 20 },
];

const buildProjectBlueprint = (project) => {
  const title = project.title || 'Portfolio Project';
  const desc = (project.description || '').toLowerCase();
  const techs = getTechList(project.technologies);
  const techLower = techs.join(' ').toLowerCase();
  const isPython = techLower.includes('python') || techLower.includes('fastapi') || techLower.includes('streamlit');
  const isFrontendOnly = !techLower.includes('spring') && !techLower.includes('node') && !techLower.includes('fastapi') && !techLower.includes('postgres') && techLower.includes('react');
  const slug = title.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '') || 'app';

  const features = [];
  if (desc.includes('jwt') || desc.includes('auth') || desc.includes('role')) {
    features.push('User Registration, Login & JWT Role-Based Route Protection');
  } else if (!isFrontendOnly) {
    features.push('Clean REST API layer with input validation and consistent JSON errors');
  }
  if (desc.includes('dashboard') || desc.includes('analytics') || desc.includes('chart') || desc.includes('monitor')) {
    features.push('Interactive Metrics Dashboard with real-time filters & visual charts');
  }
  if (desc.includes('docker') || desc.includes('microservice') || desc.includes('gateway') || techLower.includes('docker')) {
    features.push('Containerized local setup using Dockerfile & docker-compose.yml');
  }
  if (desc.includes('rag') || desc.includes('ml') || desc.includes('churn') || desc.includes('fraud') || desc.includes('eda')) {
    features.push('Model / Data Pipeline with evaluation metrics, validation & explainability');
  }
  if (desc.includes('search') || desc.includes('kanban') || desc.includes('markdown') || desc.includes('shortener')) {
    features.push('Fast search, filtering, and instant state persistence across sessions');
  }
  features.push(
    `Core CRUD workflow tailored to "${title}" with clear empty, loading & error states`,
    'Automated test suite (unit + integration) and documented setup instructions'
  );

  const apis = isFrontendOnly
    ? [
        { method: 'GET', path: '/api/items?q=&filter=', purpose: 'Fetch & filter primary records from API / GitHub' },
        { method: 'POST', path: '/api/items', purpose: 'Create a new workspace item with validation' },
        { method: 'PUT', path: '/api/items/:id', purpose: 'Update status, order, or item details' },
        { method: 'DELETE', path: '/api/items/:id', purpose: 'Remove an item cleanly with optimistic UI' },
      ]
    : isPython
    ? [
        { method: 'GET', path: '/health', purpose: 'Service & model readiness healthcheck' },
        { method: 'POST', path: '/api/predict', purpose: 'Run inference / pipeline scoring on validated payload' },
        { method: 'POST', path: '/api/upload', purpose: 'Upload dataset or document for processing' },
        { method: 'GET', path: '/api/metrics', purpose: 'Retrieve model accuracy, latency & recent runs' },
      ]
    : [
        { method: 'POST', path: '/api/auth/login', purpose: 'Authenticate user and issue JWT token' },
        { method: 'GET', path: `/api/${slug.split('-')[0] || 'items'}`, purpose: 'List paginated records with search & filters' },
        { method: 'POST', path: `/api/${slug.split('-')[0] || 'items'}`, purpose: 'Create new record with DTO validation' },
        { method: 'PUT', path: `/api/${slug.split('-')[0] || 'items'}/{id}`, purpose: 'Update record status or fields' },
        { method: 'GET', path: '/api/analytics/summary', purpose: 'Aggregate KPIs and chart series' },
      ];

  const schema = isFrontendOnly
    ? [
        { table: 'workspace_items', cols: 'id, title, status, priority, tags[], updatedAt' },
        { table: 'user_preferences', cols: 'theme, layoutMode, savedFilters, bookmarks[]' },
        { table: 'activity_history', cols: 'id, actionType, itemId, timestamp' },
      ]
    : [
        { table: 'users', cols: 'id (PK), name, email (UNIQUE), password_hash, role, created_at' },
        { table: `${slug.split('-')[0] || 'project'}_records`, cols: 'id (PK), user_id (FK), title, status, payload_json, created_at' },
        { table: 'analytics_events', cols: 'id (PK), record_id (FK), event_type, metric_value, recorded_at' },
      ];

  const folderTree = isPython
    ? `${slug}/\n├── app/\n│   ├── main.py          # FastAPI / Streamlit entry\n│   ├── routes/          # API endpoints\n│   ├── services/        # ML / business logic\n│   └── schemas.py       # Pydantic validation\n├── tests/\n├── requirements.txt\n├── Dockerfile\n└── README.md`
    : isFrontendOnly
    ? `${slug}/\n├── src/\n│   ├── components/      # Reusable UI building blocks\n│   ├── pages/           # Route screens\n│   ├── hooks/           # Custom state & debounce hooks\n│   ├── services/        # Axios / API client\n│   └── utils/           # Formatters & helpers\n├── tests/\n├── package.json\n└── README.md`
    : `${slug}/\n├── backend/\n│   ├── controller/      # REST endpoints\n│   ├── service/         # Core business logic\n│   ├── repository/      # JPA / DB queries\n│   ├── entity/ & dto/   # Models & request contracts\n│   └── security/        # JWT & CORS config\n├── frontend/\n│   └── src/ (pages, components, services)\n├── docker-compose.yml\n└── README.md`;

  const readmeTemplate = `# ${title}

> ${project.description}

## Tech Stack
${techs.map(t => `- **${t}**`).join('\n')}

## Key Features
${features.map(f => `- ${f}`).join('\n')}

## Quick Start
\`\`\`bash
git clone https://github.com/<your-username>/${slug}.git
cd ${slug}
# Configure environment variables (.env) and start services
\`\`\`

## API Overview
${apis.map(a => `- \`${a.method} ${a.path}\` — ${a.purpose}`).join('\n')}

## What I Learned
- ${project.skillsStrengthened || 'End-to-end architecture, testing, and deployment'}
`;

  const resumeBullets = [
    `Engineered **${title}** using ${techs.slice(0, 4).join(', ') || 'modern full-stack tools'}, delivering modular APIs, input validation, and responsive user workflows.`,
    `Implemented relational data modeling and ${apis.length}+ REST endpoints with clean error handling, cutting manual workflow steps and improving reliability.`,
    `Strengthened production readiness in ${project.skillsStrengthened || 'software architecture'} through automated tests, environment-based config, and cloud deployment.`,
  ];

  const interviewQuestions = [
    {
      q: `Walk me through the end-to-end architecture of ${title}.`,
      hint: `Explain the data flow: UI request → validation/auth → service business logic → database/cache → response. Mention why you chose ${techs.slice(0, 2).join(' and ') || 'this stack'}.`,
    },
    {
      q: 'What was the hardest technical challenge you faced while building it?',
      hint: 'Pick one concrete issue (e.g., state sync, N+1 DB queries, auth token refresh, or Docker networking), explain how you diagnosed it, and state the measurable fix.',
    },
    {
      q: `How did you handle validation, errors, and edge cases in ${techs[0] || 'this project'}?`,
      hint: 'Cover both client-side feedback (loading/error states) and server-side DTO validation + global exception handling.',
    },
    {
      q: 'How would you scale this project for 10x more users?',
      hint: 'Discuss database indexing, Redis caching for hot reads, pagination, stateless JWT auth, and containerizing services behind a load balancer.',
    },
  ];

  return { features, apis, schema, folderTree, readmeTemplate, resumeBullets, interviewQuestions };
};

/* ─── Sub-components ────────────────────────────────────────────────────── */

function PortfolioScoreRing({ score }) {
  const r = 26;
  const circ = 2 * Math.PI * r;
  const color = score >= 80 ? '#22c55e' : score >= 50 ? '#f59e0b' : '#6366f1';
  return (
    <div className="relative w-16 h-16 shrink-0">
      <svg className="w-full h-full -rotate-90" viewBox="0 0 64 64">
        <circle cx="32" cy="32" r={r} fill="none" stroke="rgba(255,255,255,0.15)" strokeWidth="6" />
        <circle
          cx="32" cy="32" r={r} fill="none" stroke={color} strokeWidth="6" strokeLinecap="round"
          strokeDasharray={circ} strokeDashoffset={circ * (1 - score / 100)}
          className="transition-all duration-700"
        />
      </svg>
      <div className="absolute inset-0 flex flex-col items-center justify-center">
        <span className="text-sm font-extrabold text-white">{score}</span>
        <span className="text-[8px] text-white/60 font-bold">/ 100</span>
      </div>
    </div>
  );
}

function TaskChecklist({ tasks, onChange, onReset }) {
  const [newTask, setNewTask] = useState('');
  const addTask = () => {
    if (!newTask.trim()) return;
    onChange([...tasks, { id: Date.now(), text: newTask.trim(), done: false }]);
    setNewTask('');
  };
  const toggle = (id) => onChange(tasks.map(t => t.id === id ? { ...t, done: !t.done } : t));
  const remove = (id) => onChange(tasks.filter(t => t.id !== id));
  const done = tasks.filter(t => t.done).length;

  return (
    <div className="space-y-3 bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 rounded-2xl p-4">
      <div className="flex items-center justify-between">
        <span className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider">
          Step-by-Step Build Checklist ({done}/{tasks.length})
        </span>
        <div className="flex items-center gap-3">
          {tasks.length > 0 && (
            <div className="w-24 bg-gray-200 dark:bg-gray-700 rounded-full h-2 overflow-hidden">
              <div className="h-full bg-indigo-500 rounded-full transition-all duration-500" style={{ width: `${(done / tasks.length) * 100}%` }} />
            </div>
          )}
          <button onClick={onReset} title="Reset default tasks" className="text-[11px] font-semibold text-indigo-600 dark:text-indigo-400 hover:underline">
            Reset
          </button>
        </div>
      </div>

      <div className="space-y-2 max-h-56 overflow-y-auto pr-1">
        {tasks.map((t, idx) => (
          <div key={t.id} className="flex items-center gap-2.5 group bg-white dark:bg-gray-800 px-3 py-2 rounded-xl border border-gray-200/80 dark:border-gray-700">
            <button
              onClick={() => toggle(t.id)}
              className={`w-5 h-5 rounded-md border flex items-center justify-center shrink-0 transition-all ${
                t.done ? 'bg-emerald-500 border-emerald-500' : 'border-gray-300 dark:border-gray-600 hover:border-indigo-500'
              }`}
            >
              {t.done && <Check className="w-3.5 h-3.5 text-white" />}
            </button>
            <span className="text-[11px] font-bold text-gray-400 w-4 shrink-0">{idx + 1}.</span>
            <span className={`text-xs flex-1 ${t.done ? 'line-through text-gray-400' : 'text-gray-800 dark:text-gray-200 font-medium'}`}>
              {t.text}
            </span>
            <button onClick={() => remove(t.id)} className="opacity-0 group-hover:opacity-100 text-red-400 hover:text-red-600 transition-opacity p-1">
              <Trash2 className="w-3.5 h-3.5" />
            </button>
          </div>
        ))}
      </div>

      <div className="flex gap-2 pt-1">
        <input
          value={newTask}
          onChange={e => setNewTask(e.target.value)}
          onKeyDown={e => e.key === 'Enter' && addTask()}
          placeholder="Add your own task (e.g., Add pagination to /api/orders)…"
          className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs bg-white dark:bg-gray-700 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
        />
        <button onClick={addTask} className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold transition-colors flex items-center gap-1">
          <Plus className="w-3.5 h-3.5" />Add
        </button>
      </div>
    </div>
  );
}

function BuildTimeTracker({ hoursLogged, estimatedHours, onAddHours }) {
  const [running, setRunning] = useState(false);
  const [seconds, setSeconds] = useState(0);

  useEffect(() => {
    if (!running) return;
    const id = setInterval(() => setSeconds(s => s + 1), 1000);
    return () => clearInterval(id);
  }, [running]);

  const formatTimer = (sec) => {
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  };

  const saveSession = () => {
    const mins = Math.max(1, Math.round(seconds / 60));
    const hrs = Number((mins / 60).toFixed(2));
    onAddHours(hrs);
    setRunning(false);
    setSeconds(0);
  };

  const pct = estimatedHours > 0 ? Math.min(100, Math.round((hoursLogged / estimatedHours) * 100)) : 0;

  return (
    <div className="bg-indigo-50/70 dark:bg-indigo-950/30 border border-indigo-200 dark:border-indigo-800 rounded-2xl p-4 space-y-3">
      <div className="flex items-center justify-between gap-2 flex-wrap">
        <div className="flex items-center gap-2">
          <Timer className="w-4 h-4 text-indigo-600 dark:text-indigo-400" />
          <span className="text-xs font-extrabold text-gray-800 dark:text-gray-200">Build Time Tracker</span>
        </div>
        <span className="text-xs font-bold text-indigo-700 dark:text-indigo-300">
          {hoursLogged.toFixed(1)}h logged / {estimatedHours || 20}h est. ({pct}%)
        </span>
      </div>
      <div className="w-full bg-indigo-100 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
        <div className="h-full bg-indigo-600 rounded-full transition-all" style={{ width: `${pct}%` }} />
      </div>
      <div className="flex items-center justify-between gap-2 flex-wrap">
        <div className="flex items-center gap-2">
          <span className="font-mono text-sm font-extrabold text-gray-900 dark:text-white bg-white dark:bg-gray-800 px-2.5 py-1 rounded-lg border border-indigo-200 dark:border-indigo-800">
            {formatTimer(seconds)}
          </span>
          <button
            onClick={() => setRunning(r => !r)}
            className={`px-3 py-1.5 rounded-lg text-xs font-bold text-white flex items-center gap-1 transition-colors ${
              running ? 'bg-amber-600 hover:bg-amber-700' : 'bg-indigo-600 hover:bg-indigo-700'
            }`}
          >
            {running ? <><Pause className="w-3 h-3" />Pause</> : <><Play className="w-3 h-3" />Start Timer</>}
          </button>
          {seconds > 0 && (
            <button onClick={saveSession} className="px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-bold">
              Log Session
            </button>
          )}
        </div>
        <div className="flex items-center gap-1.5">
          {[0.5, 1, 2].map(h => (
            <button
              key={h}
              onClick={() => onAddHours(h)}
              className="px-2.5 py-1 bg-white dark:bg-gray-800 hover:bg-indigo-100 dark:hover:bg-indigo-900/40 border border-indigo-200 dark:border-indigo-700 rounded-lg text-[11px] font-bold text-indigo-700 dark:text-indigo-300"
            >
              +{h}h
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}

function AIMentor({ project }) {
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      text: `Hi! I'm your **AI Project Mentor** for **${project.title}**.\nClick any quick prompt below or ask your own question about folder setup, database schema, APIs, deployment, or resume bullets!`,
    },
  ]);
  const [input, setInput] = useState('');
  const [thinking, setThinking] = useState(false);
  const endRef = useRef(null);

  useEffect(() => {
    endRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const QUICK_PROMPTS = [
    'How do I start Step 1 and structure folders?',
    'What database schema should I design?',
    'How do I deploy this project for free?',
    'Write ATS resume bullets for this project',
    'What common mistakes should I avoid?',
  ];

  const askQuestion = async (questionText) => {
    const q = (questionText ?? input).trim();
    if (!q || thinking) return;
    if (!questionText) setInput('');

    setMessages(m => [...m, { role: 'user', text: q }]);
    setThinking(true);
    try {
      const res = await api.post(`/api/projects/${project.id}/mentor`, { question: q });
      const answer = res.data?.answer || 'Break the project into small milestones and test each API endpoint as you build.';
      setMessages(m => [...m, { role: 'assistant', text: answer }]);
    } catch {
      const blueprint = buildProjectBlueprint(project);
      setMessages(m => [
        ...m,
        {
          role: 'assistant',
          text: `Here is practical guidance for **${project.title}**:\n\n• Start with the folder layout:\n${blueprint.folderTree}\n\n• First feature to ship: ${blueprint.features[0]}`,
        },
      ]);
    } finally {
      setThinking(false);
    }
  };

  const renderText = (text) =>
    text.split('\n').map((line, i) => (
      <span key={i} className="block leading-relaxed">
        {line.split(/\*\*(.*?)\*\*/g).map((part, j) =>
          j % 2 === 1 ? <strong key={j}>{part}</strong> : part
        )}
      </span>
    ));

  return (
    <div className="space-y-4">
      <div className="flex flex-col h-80 border border-gray-200 dark:border-gray-700 rounded-2xl overflow-hidden shadow-sm">
        <div className="bg-gradient-to-r from-indigo-600 to-violet-600 px-4 py-2.5 flex items-center gap-2">
          <MessageSquare className="w-4 h-4 text-white" />
          <span className="text-xs font-bold text-white">AI Project Mentor</span>
          <span className="ml-auto text-[10px] text-indigo-100 bg-white/15 px-2 py-0.5 rounded-full">Context-Aware</span>
        </div>

        <div className="flex-1 overflow-y-auto p-3.5 space-y-3 bg-gray-50 dark:bg-gray-900/60">
          {messages.map((m, i) => (
            <div key={i} className={`flex ${m.role === 'user' ? 'justify-end' : 'justify-start'}`}>
              <div
                className={`max-w-[85%] px-3.5 py-2.5 rounded-2xl text-xs leading-relaxed whitespace-pre-wrap ${
                  m.role === 'user'
                    ? 'bg-indigo-600 text-white'
                    : 'bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-gray-800 dark:text-gray-200'
                }`}
              >
                {renderText(m.text)}
              </div>
            </div>
          ))}
          {thinking && (
            <div className="flex justify-start">
              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 px-3 py-2 rounded-xl flex items-center gap-2">
                <Loader className="w-3.5 h-3.5 text-indigo-500 animate-spin" />
                <span className="text-xs text-gray-500">Thinking…</span>
              </div>
            </div>
          )}
          <div ref={endRef} />
        </div>

        <div className="p-2.5 border-t border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 flex gap-2">
          <input
            value={input}
            onChange={e => setInput(e.target.value)}
            onKeyDown={e => e.key === 'Enter' && askQuestion()}
            placeholder="Ask anything about building this project…"
            className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
          />
          <button
            onClick={() => askQuestion()}
            disabled={thinking || !input.trim()}
            className="px-3.5 py-2 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white rounded-xl transition-colors flex items-center gap-1 text-xs font-bold"
          >
            <Send className="w-3.5 h-3.5" />Send
          </button>
        </div>
      </div>

      <div className="space-y-2">
        <h3 className="text-xs font-extrabold text-gray-500 dark:text-gray-400 uppercase tracking-wider">
          One-Click Quick Questions
        </h3>
        <div className="flex flex-wrap gap-2">
          {QUICK_PROMPTS.map((q, i) => (
            <button
              key={i}
              onClick={() => askQuestion(q)}
              disabled={thinking}
              className="text-left px-3 py-2 bg-indigo-50 dark:bg-indigo-950/40 hover:bg-indigo-100 dark:hover:bg-indigo-900/50 border border-indigo-200 dark:border-indigo-800 rounded-xl text-xs font-semibold text-indigo-700 dark:text-indigo-300 transition-colors disabled:opacity-50"
            >
              {q}
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}

function ProjectDrawer({ project, meta, skillGapNames, onUpdateMeta, onClose, onComplete, completingId }) {
  const [activeTab, setActiveTab] = useState('blueprint');
  const [copiedId, setCopiedId] = useState('');
  const [openHintIdx, setOpenHintIdx] = useState(null);

  const blueprint = useMemo(() => buildProjectBlueprint(project), [project]);
  const score = calcPortfolioScore(project, meta);
  const techs = getTechList(project.technologies);
  const lc = LIFECYCLE_CFG[meta.lifecycle] || LIFECYCLE_CFG.PLANNED;
  const diff = DIFF_CFG[project.difficulty] || DIFF_CFG.INTERMEDIATE;
  const matchedGaps = techs.filter(t => skillGapNames.some(g => g.toLowerCase() === t.toLowerCase() || t.toLowerCase().includes(g.toLowerCase())));

  const copyText = async (id, text) => {
    try {
      await navigator.clipboard.writeText(text);
      setCopiedId(id);
      setTimeout(() => setCopiedId(''), 1800);
    } catch {}
  };

  const handleLifecycleSelect = (stage) => {
    if (stage === 'COMPLETED') {
      if (!project.completed) onComplete(project.id);
      onUpdateMeta(project.id, { lifecycle: 'COMPLETED' });
      return;
    }
    onUpdateMeta(project.id, { lifecycle: stage });
  };

  const advanceLifecycle = () => {
    const idx = LIFECYCLE.indexOf(meta.lifecycle);
    if (idx < LIFECYCLE.length - 1) {
      handleLifecycleSelect(LIFECYCLE[idx + 1]);
    }
  };

  const TABS = [
    { id: 'blueprint', label: 'Build Blueprint',   icon: <Code2 className="w-3.5 h-3.5" /> },
    { id: 'workspace', label: 'Tasks & Tracker',   icon: <Target className="w-3.5 h-3.5" /> },
    { id: 'portfolio', label: 'Portfolio & Resume', icon: <Award className="w-3.5 h-3.5" /> },
    { id: 'mentor',    label: 'AI Mentor',         icon: <MessageSquare className="w-3.5 h-3.5" /> },
  ];

  return (
    <div className="fixed inset-0 z-50 flex justify-end bg-slate-900/40 backdrop-blur-[1px]" onClick={onClose}>
      <div
        className="w-full max-w-3xl h-full bg-white dark:bg-gray-900 shadow-2xl flex flex-col border-l border-gray-200 dark:border-gray-700 overflow-hidden"
        onClick={e => e.stopPropagation()}
      >
        {/* Drawer Header */}
        <div className="bg-gradient-to-r from-indigo-950 via-slate-900 to-violet-950 p-5 flex items-start gap-4 shrink-0">
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-2 flex-wrap mb-1.5">
              <span className={`text-[10px] font-extrabold px-2.5 py-0.5 rounded-full ${diff.cls}`}>{diff.label}</span>
              <span className={`text-[10px] font-extrabold px-2.5 py-0.5 rounded-full ${lc.bg} ${lc.color}`}>{lc.label}</span>
              {matchedGaps.length > 0 && (
                <span className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-amber-400/20 text-amber-200 border border-amber-400/30">
                  Closes {matchedGaps.length} Skill Gap{matchedGaps.length > 1 ? 's' : ''}
                </span>
              )}
            </div>
            <h2 className="text-lg font-extrabold text-white leading-tight">{project.title}</h2>
            <p className="text-indigo-200/80 text-xs mt-1.5 flex items-center gap-4 flex-wrap">
              <span className="flex items-center gap-1"><Clock className="w-3.5 h-3.5" />{project.estimatedDurationHours || 20}h estimate</span>
              <span className="flex items-center gap-1 text-amber-300 font-semibold"><Zap className="w-3.5 h-3.5" />+200 XP on completion</span>
              <span className="flex items-center gap-1"><CheckCircle className="w-3.5 h-3.5 text-emerald-300" />{meta.tasks.filter(t => t.done).length}/{meta.tasks.length} tasks done</span>
            </p>
          </div>
          <div className="flex items-center gap-3">
            <PortfolioScoreRing score={score} />
            <button onClick={onClose} className="p-2 text-white/70 hover:text-white hover:bg-white/10 rounded-xl transition-colors">
              <X className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Tabs */}
        <div className="flex border-b border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-800/60 shrink-0 overflow-x-auto">
          {TABS.map(tab => (
            <button
              key={tab.id}
              onClick={() => setActiveTab(tab.id)}
              className={`flex items-center gap-1.5 px-4 py-3 text-xs font-bold whitespace-nowrap transition-colors border-b-2 ${
                activeTab === tab.id
                  ? 'text-indigo-600 dark:text-indigo-400 border-indigo-600 dark:border-indigo-400 bg-white dark:bg-gray-900'
                  : 'text-gray-500 border-transparent hover:text-gray-800 dark:hover:text-gray-200'
              }`}
            >
              {tab.icon}{tab.label}
            </button>
          ))}
        </div>

        {/* Tab Body */}
        <div className="flex-1 overflow-y-auto p-5 space-y-5">

          {/* TAB 1: BUILD BLUEPRINT */}
          {activeTab === 'blueprint' && (
            <>
              <div className="bg-slate-50 dark:bg-gray-800/60 border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <h3 className="text-sm font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                    <BookOpen className="w-4 h-4 text-indigo-500" />What You Will Build
                  </h3>
                  {meta.lifecycle === 'PLANNED' && (
                    <button
                      onClick={() => { onUpdateMeta(project.id, { lifecycle: 'IN_PROGRESS' }); setActiveTab('workspace'); }}
                      className="px-3 py-1.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold flex items-center gap-1"
                    >
                      <Play className="w-3 h-3" />Start Building
                    </button>
                  )}
                </div>
                <p className="text-xs text-gray-700 dark:text-gray-300 leading-relaxed">{project.description}</p>
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3 pt-1">
                  <div className="bg-indigo-50 dark:bg-indigo-950/40 border border-indigo-200/70 dark:border-indigo-800 rounded-xl p-3">
                    <div className="text-[10px] font-extrabold text-indigo-600 dark:text-indigo-400 uppercase tracking-wider mb-1">Why Recommended For You</div>
                    <p className="text-xs text-gray-700 dark:text-gray-300 leading-relaxed">{project.whyRecommended}</p>
                  </div>
                  <div className="bg-amber-50 dark:bg-amber-950/40 border border-amber-200/70 dark:border-amber-800 rounded-xl p-3">
                    <div className="text-[10px] font-extrabold text-amber-700 dark:text-amber-400 uppercase tracking-wider mb-1">Recruiter & Portfolio Impact</div>
                    <p className="text-xs text-gray-700 dark:text-gray-300 leading-relaxed">{project.expectedPortfolioValue}</p>
                  </div>
                </div>
              </div>

              {/* Tech Stack + Gap Match */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-2">
                  <h3 className="text-xs font-extrabold text-gray-500 dark:text-gray-400 uppercase tracking-wider flex items-center gap-1.5">
                    <Cpu className="w-3.5 h-3.5 text-indigo-500" />Tech Stack Used
                  </h3>
                  <div className="flex flex-wrap gap-1.5">
                    {techs.map(t => {
                      const closesGap = skillGapNames.some(g => g.toLowerCase() === t.toLowerCase() || t.toLowerCase().includes(g.toLowerCase()));
                      return (
                        <span
                          key={t}
                          className={`text-xs font-semibold px-2.5 py-1 rounded-lg border ${
                            closesGap
                              ? 'bg-amber-50 dark:bg-amber-950/40 text-amber-800 dark:text-amber-300 border-amber-300 dark:border-amber-700'
                              : 'bg-indigo-50 dark:bg-indigo-950/40 text-indigo-700 dark:text-indigo-300 border-indigo-200 dark:border-indigo-800'
                          }`}
                        >
                          {closesGap ? `🎯 ${t} (Gap)` : t}
                        </span>
                      );
                    })}
                  </div>
                </div>
                <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-2">
                  <h3 className="text-xs font-extrabold text-gray-500 dark:text-gray-400 uppercase tracking-wider flex items-center gap-1.5">
                    <Shield className="w-3.5 h-3.5 text-emerald-500" />Skills You Will Master
                  </h3>
                  <div className="flex flex-wrap gap-1.5">
                    {(project.skillsStrengthened || '').split(',').filter(Boolean).map((s, i) => (
                      <span key={i} className="bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 text-xs font-semibold px-2.5 py-1 rounded-lg border border-emerald-200 dark:border-emerald-800">
                        {s.trim()}
                      </span>
                    ))}
                  </div>
                </div>
              </div>

              {/* Core Features */}
              <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-2.5">
                <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-1.5">
                  <Flag className="w-3.5 h-3.5 text-indigo-500" />Core Features to Implement
                </h3>
                <ul className="space-y-2">
                  {blueprint.features.map((f, i) => (
                    <li key={i} className="flex items-start gap-2.5 text-xs text-gray-700 dark:text-gray-300">
                      <span className="w-5 h-5 rounded-full bg-indigo-100 dark:bg-indigo-950/60 text-indigo-600 dark:text-indigo-400 flex items-center justify-center text-[10px] font-extrabold shrink-0">
                        {i + 1}
                      </span>
                      <span className="pt-0.5">{f}</span>
                    </li>
                  ))}
                </ul>
              </div>

              {/* APIs & Database Schema */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-2.5">
                  <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-1.5">
                    <Server className="w-3.5 h-3.5 text-blue-500" />Suggested API Endpoints
                  </h3>
                  <div className="space-y-2">
                    {blueprint.apis.map((a, i) => (
                      <div key={i} className="bg-gray-50 dark:bg-gray-800/70 rounded-xl p-2.5 text-[11px] border border-gray-200/70 dark:border-gray-700">
                        <div className="font-mono font-bold text-indigo-600 dark:text-indigo-400">
                          <span className="px-1.5 py-0.5 rounded bg-indigo-100 dark:bg-indigo-900/50 mr-1.5">{a.method}</span>
                          {a.path}
                        </div>
                        <div className="text-gray-500 dark:text-gray-400 mt-1">{a.purpose}</div>
                      </div>
                    ))}
                  </div>
                </div>

                <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-2.5">
                  <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-1.5">
                    <Database className="w-3.5 h-3.5 text-purple-500" />Suggested Data Models
                  </h3>
                  <div className="space-y-2">
                    {blueprint.schema.map((s, i) => (
                      <div key={i} className="bg-gray-50 dark:bg-gray-800/70 rounded-xl p-2.5 text-[11px] border border-gray-200/70 dark:border-gray-700">
                        <div className="font-mono font-extrabold text-purple-600 dark:text-purple-400">{s.table}</div>
                        <div className="text-gray-600 dark:text-gray-300 mt-1 font-mono text-[10px]">{s.cols}</div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>

              {/* Starter Folder Layout & README Copy */}
              <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-3">
                <div className="flex items-center justify-between gap-2 flex-wrap">
                  <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-1.5">
                    <Layers className="w-3.5 h-3.5 text-emerald-500" />Starter Folder Structure
                  </h3>
                  <button
                    onClick={() => copyText('readme', blueprint.readmeTemplate)}
                    className="flex items-center gap-1.5 px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-xs font-bold transition-colors"
                  >
                    {copiedId === 'readme' ? <><Check className="w-3.5 h-3.5" />README Copied!</> : <><Copy className="w-3.5 h-3.5" />Copy Starter README.md</>}
                  </button>
                </div>
                <pre className="bg-slate-900 text-slate-100 rounded-xl p-3.5 text-[11px] font-mono overflow-x-auto leading-relaxed">
                  {blueprint.folderTree}
                </pre>
              </div>
            </>
          )}

          {/* TAB 2: TASKS & TRACKER */}
          {activeTab === 'workspace' && (
            <>
              {/* Lifecycle Stepper */}
              <div className="bg-gray-50 dark:bg-gray-800/50 border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-3">
                <div className="flex items-center justify-between">
                  <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider">Project Lifecycle Stage</h3>
                  <span className="text-[11px] text-gray-500">Click any stage to update progress</span>
                </div>
                <div className="grid grid-cols-5 gap-1.5">
                  {LIFECYCLE.map((stage, i) => {
                    const idx = LIFECYCLE.indexOf(meta.lifecycle);
                    const active = i === idx;
                    const done = i < idx || project.completed;
                    return (
                      <button
                        key={stage}
                        onClick={() => handleLifecycleSelect(stage)}
                        className={`px-2 py-2 rounded-xl text-[10px] font-extrabold uppercase transition-all text-center border ${
                          active
                            ? 'bg-indigo-600 text-white border-indigo-600 shadow-sm'
                            : done
                            ? 'bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-400 border-emerald-200 dark:border-emerald-800'
                            : 'bg-white dark:bg-gray-800 text-gray-500 border-gray-200 dark:border-gray-700 hover:border-indigo-300'
                        }`}
                      >
                        {stage.replace('_', ' ')}
                      </button>
                    );
                  })}
                </div>
                {LIFECYCLE.indexOf(meta.lifecycle) < LIFECYCLE.length - 1 && (
                  <button
                    onClick={advanceLifecycle}
                    disabled={completingId === project.id}
                    className="flex items-center gap-2 px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold transition-colors w-full justify-center disabled:opacity-60"
                  >
                    <ArrowRight className="w-3.5 h-3.5" />
                    Advance to {LIFECYCLE[LIFECYCLE.indexOf(meta.lifecycle) + 1].replace('_', ' ')}
                  </button>
                )}
              </div>

              <BuildTimeTracker
                hoursLogged={meta.hoursLogged || 0}
                estimatedHours={project.estimatedDurationHours || 20}
                onAddHours={(hrs) => onUpdateMeta(project.id, { hoursLogged: Number(((meta.hoursLogged || 0) + hrs).toFixed(2)) })}
              />

              <TaskChecklist
                tasks={meta.tasks}
                onChange={(tasks) => onUpdateMeta(project.id, { tasks })}
                onReset={() => onUpdateMeta(project.id, { tasks: buildDefaultTasks(project) })}
              />

              {/* Repo & Live Links */}
              <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-3">
                <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-2">
                  <GitBranch className="w-3.5 h-3.5 text-indigo-500" />Repository & Live Deployment (+25 Score)
                </h3>
                <div className="space-y-2.5">
                  <div className="flex items-center gap-2">
                    <span className="text-xs font-semibold text-gray-500 w-24 shrink-0 flex items-center gap-1"><GitBranch className="w-3.5 h-3.5" />GitHub URL</span>
                    <input
                      value={meta.repoUrl || ''}
                      onChange={e => onUpdateMeta(project.id, { repoUrl: e.target.value })}
                      placeholder="https://github.com/username/project-repo"
                      className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                    />
                    {meta.repoUrl && (
                      <a href={meta.repoUrl} target="_blank" rel="noopener noreferrer" className="p-2 text-indigo-600 hover:bg-indigo-50 rounded-lg">
                        <ExternalLink className="w-4 h-4" />
                      </a>
                    )}
                  </div>
                  <div className="flex items-center gap-2">
                    <span className="text-xs font-semibold text-gray-500 w-24 shrink-0 flex items-center gap-1"><Globe className="w-3.5 h-3.5" />Live Demo</span>
                    <input
                      value={meta.deployUrl || ''}
                      onChange={e => onUpdateMeta(project.id, { deployUrl: e.target.value })}
                      placeholder="https://your-project.vercel.app"
                      className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                    />
                    {meta.deployUrl && (
                      <a href={meta.deployUrl} target="_blank" rel="noopener noreferrer" className="p-2 text-purple-600 hover:bg-purple-50 rounded-lg">
                        <ExternalLink className="w-4 h-4" />
                      </a>
                    )}
                  </div>
                </div>
              </div>

              {/* Notes & Target Date */}
              <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-3">
                <label className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-2">
                  <FileText className="w-3.5 h-3.5 text-emerald-500" />Engineering Notes & Decisions (+10 Score when 30+ chars)
                </label>
                <textarea
                  rows={3}
                  value={meta.notes || ''}
                  onChange={e => onUpdateMeta(project.id, { notes: e.target.value })}
                  placeholder="Write what architecture decisions you made, bugs solved, or performance improvements…"
                  className="w-full px-3 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none leading-relaxed"
                />
                <div className="flex items-center gap-3">
                  <label className="text-xs font-semibold text-gray-500 shrink-0">Target Completion Date:</label>
                  <input
                    type="date"
                    value={meta.targetDate || ''}
                    onChange={e => onUpdateMeta(project.id, { targetDate: e.target.value })}
                    className="px-3 py-1.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
                  />
                </div>
              </div>
            </>
          )}

          {/* TAB 3: PORTFOLIO & RESUME */}
          {activeTab === 'portfolio' && (
            <>
              <div className="flex items-center gap-4 p-4 bg-gradient-to-r from-indigo-900 to-violet-900 rounded-2xl text-white">
                <PortfolioScoreRing score={score} />
                <div>
                  <div className="text-base font-extrabold">Portfolio Readiness Score: {score}/100</div>
                  <div className="text-xs text-indigo-200 mt-0.5">
                    {score >= 80
                      ? 'Recruiter-ready! Add the resume bullets below directly to your CV.'
                      : score >= 50
                      ? 'Strong progress! Complete the remaining items below to hit 100.'
                      : 'Follow the checklist below to turn this idea into a recruiter-ready showcase.'}
                  </div>
                </div>
              </div>

              <div className="space-y-2">
                <h3 className="text-xs font-extrabold text-gray-500 dark:text-gray-400 uppercase tracking-wider">How Your Score Is Calculated</h3>
                {PORTFOLIO_CRITERIA.map(c => {
                  const earned = (() => {
                    if (c.key === 'hasRepo')      return !!meta?.repoUrl?.trim();
                    if (c.key === 'hasDeployUrl') return !!meta?.deployUrl?.trim();
                    if (c.key === 'tasksAll')     return meta?.tasks?.length > 0 && meta.tasks.every(t => t.done);
                    if (c.key === 'hasNotes')     return (meta?.notes?.trim()?.length || 0) > 30;
                    if (c.key === 'deployed')     return project.completed || meta?.lifecycle === 'DEPLOYED' || meta?.lifecycle === 'COMPLETED';
                    if (c.key === 'completed')    return !!project.completed;
                    return false;
                  })();
                  return (
                    <div
                      key={c.key}
                      className={`flex items-center gap-3 p-3 rounded-xl border ${
                        earned
                          ? 'bg-emerald-50 dark:bg-emerald-950/20 border-emerald-200 dark:border-emerald-800'
                          : 'bg-gray-50 dark:bg-gray-800/60 border-gray-200 dark:border-gray-700'
                      }`}
                    >
                      <div className={`w-6 h-6 rounded-full flex items-center justify-center shrink-0 ${earned ? 'bg-emerald-500' : 'bg-gray-200 dark:bg-gray-700'}`}>
                        {earned ? <Check className="w-3.5 h-3.5 text-white" /> : <span className="text-[10px] text-gray-500 font-bold">+</span>}
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="text-xs font-bold text-gray-800 dark:text-gray-200">{c.label}</div>
                        {!earned && <div className="text-[11px] text-gray-500 dark:text-gray-400">{c.tip}</div>}
                      </div>
                      {!earned && (
                        <button
                          onClick={() => setActiveTab(c.tab)}
                          className="text-[11px] font-bold text-indigo-600 dark:text-indigo-400 hover:underline shrink-0"
                        >
                          Fix →
                        </button>
                      )}
                      <span className={`text-[10px] font-extrabold px-2 py-0.5 rounded-full ${earned ? 'bg-emerald-100 text-emerald-700' : 'bg-gray-100 dark:bg-gray-700 text-gray-500'}`}>
                        +{c.xp} pts
                      </span>
                    </div>
                  );
                })}
              </div>

              {/* ATS Resume Bullets */}
              <div className="border border-gray-200 dark:border-gray-700 rounded-2xl p-4 space-y-3">
                <div className="flex items-center justify-between gap-2">
                  <h3 className="text-xs font-extrabold text-gray-700 dark:text-gray-200 uppercase tracking-wider flex items-center gap-1.5">
                    <FileText className="w-3.5 h-3.5 text-indigo-500" />Ready-to-Use Resume Bullet Points
                  </h3>
                  <button
                    onClick={() => copyText('bullets', blueprint.resumeBullets.map(b => `• ${b.replace(/\*\*/g, '')}`).join('\n'))}
                    className="flex items-center gap-1 px-2.5 py-1 bg-indigo-50 dark:bg-indigo-950/40 text-indigo-600 dark:text-indigo-400 rounded-lg text-[11px] font-bold border border-indigo-200 dark:border-indigo-800"
                  >
                    {copiedId === 'bullets' ? <><Check className="w-3 h-3" />Copied</> : <><Copy className="w-3 h-3" />Copy All</>}
                  </button>
                </div>
                <div className="space-y-2">
                  {blueprint.resumeBullets.map((b, i) => (
                    <div key={i} className="p-3 bg-gray-50 dark:bg-gray-800/70 rounded-xl text-xs text-gray-700 dark:text-gray-300 border border-gray-200/70 dark:border-gray-700 leading-relaxed">
                      • {b.replace(/\*\*/g, '')}
                    </div>
                  ))}
                </div>
              </div>

              {/* Interview Prep */}
              <div className="space-y-2">
                <h3 className="text-xs font-extrabold text-gray-500 dark:text-gray-400 uppercase tracking-wider">
                  Interview Questions & Answer Hints
                </h3>
                <div className="space-y-2">
                  {blueprint.interviewQuestions.map((item, i) => (
                    <div key={i} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-xl overflow-hidden">
                      <button
                        onClick={() => setOpenHintIdx(openHintIdx === i ? null : i)}
                        className="w-full flex items-center justify-between gap-2 p-3 text-left text-xs font-bold text-gray-800 dark:text-gray-200 hover:bg-gray-50 dark:hover:bg-gray-700/50"
                      >
                        <span><span className="text-indigo-500 mr-1.5">Q{i + 1}.</span>{item.q}</span>
                        {openHintIdx === i ? <ChevronUp className="w-4 h-4 shrink-0 text-gray-400" /> : <ChevronDown className="w-4 h-4 shrink-0 text-gray-400" />}
                      </button>
                      {openHintIdx === i && (
                        <div className="px-3 pb-3 pt-1 text-xs text-indigo-700 dark:text-indigo-300 bg-indigo-50/60 dark:bg-indigo-950/30 border-t border-indigo-100 dark:border-indigo-900">
                          <strong>Answer Strategy:</strong> {item.hint}
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </>
          )}

          {/* TAB 4: AI MENTOR */}
          {activeTab === 'mentor' && <AIMentor project={project} />}
        </div>
      </div>
    </div>
  );
}

function CustomProjectModal({ onClose, onCreated }) {
  const [form, setForm] = useState({
    title: '',
    description: '',
    difficulty: 'INTERMEDIATE',
    estimatedDurationHours: 20,
    technologies: '',
    skillsStrengthened: '',
    whyRecommended: '',
  });
  const [saving, setSaving] = useState(false);
  const [err, setErr] = useState('');

  const submit = async (e) => {
    e.preventDefault();
    if (!form.title.trim() || !form.description.trim()) {
      setErr('Please enter both a project title and description.');
      return;
    }
    setSaving(true);
    setErr('');
    try {
      const res = await api.post('/api/projects', {
        ...form,
        estimatedDurationHours: Number(form.estimatedDurationHours) || 20,
      });
      onCreated(res.data);
      onClose();
    } catch (error) {
      setErr(error.response?.data?.message || 'Failed to add custom project.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 p-4" onClick={onClose}>
      <div className="w-full max-w-lg bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-3xl shadow-2xl overflow-hidden" onClick={e => e.stopPropagation()}>
        <div className="bg-gradient-to-r from-indigo-900 to-violet-900 px-6 py-4 flex items-center justify-between text-white">
          <div className="flex items-center gap-2">
            <Plus className="w-5 h-5 text-violet-300" />
            <h2 className="text-base font-extrabold">Add Your Own Portfolio Project</h2>
          </div>
          <button onClick={onClose} className="p-1.5 rounded-lg hover:bg-white/10"><X className="w-4 h-4" /></button>
        </div>

        <form onSubmit={submit} className="p-6 space-y-4">
          {err && (
            <div className="text-xs text-red-600 bg-red-50 border border-red-200 px-3 py-2 rounded-xl">{err}</div>
          )}

          <div>
            <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Project Title *</label>
            <input
              value={form.title}
              onChange={e => setForm({ ...form, title: e.target.value })}
              placeholder="e.g., Smart Campus Attendance & Analytics App"
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">What will it do? *</label>
            <textarea
              rows={3}
              value={form.description}
              onChange={e => setForm({ ...form, description: e.target.value })}
              placeholder="Describe the core problem, features, and users…"
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
            />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Difficulty</label>
              <select
                value={form.difficulty}
                onChange={e => setForm({ ...form, difficulty: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white"
              >
                <option value="BEGINNER">Beginner</option>
                <option value="INTERMEDIATE">Intermediate</option>
                <option value="ADVANCED">Advanced</option>
              </select>
            </div>
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Estimated Hours</label>
              <input
                type="number"
                min="1"
                max="300"
                value={form.estimatedDurationHours}
                onChange={e => setForm({ ...form, estimatedDurationHours: e.target.value })}
                className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Tech Stack (comma separated)</label>
            <input
              value={form.technologies}
              onChange={e => setForm({ ...form, technologies: e.target.value })}
              placeholder="React, Spring Boot, PostgreSQL, Docker"
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white"
            />
          </div>

          <div>
            <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Why are you building this? (Optional)</label>
            <input
              value={form.whyRecommended}
              onChange={e => setForm({ ...form, whyRecommended: e.target.value })}
              placeholder="e.g., College capstone / preparing for backend internships"
              className="w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-800 dark:text-white"
            />
          </div>

          <div className="flex justify-end gap-2 pt-2">
            <button type="button" onClick={onClose} className="px-4 py-2 text-xs font-bold text-gray-600 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-800 rounded-xl">
              Cancel
            </button>
            <button
              type="submit"
              disabled={saving}
              className="px-5 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold flex items-center gap-1.5 disabled:opacity-60"
            >
              {saving ? <Loader className="w-3.5 h-3.5 animate-spin" /> : <Plus className="w-3.5 h-3.5" />}
              Save Project
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

/* ─── Main Component ─────────────────────────────────────────────────────── */

export default function ProjectRecommendations() {
  const [projects, setProjects]         = useState([]);
  const [metaMap, setMetaMap]           = useState({});
  const [skillGaps, setSkillGaps]       = useState([]);
  const [targetCareer, setTargetCareer] = useState('');
  const [loading, setLoading]           = useState(true);
  const [generating, setGenerating]     = useState(false);
  const [completingId, setCompletingId] = useState(null);
  const [deletingId, setDeletingId]     = useState(null);
  const [error, setError]               = useState('');
  const [success, setSuccess]           = useState('');

  const [searchQuery, setSearchQuery]   = useState('');
  const [filterDiff, setFilterDiff]     = useState('ALL');
  const [filterStatus, setFilterStatus] = useState('ALL');
  const [filterGap, setFilterGap]       = useState('ALL');
  const [sortBy, setSortBy]             = useState('default');
  const [viewMode, setViewMode]         = useState('grid');
  const [showGuide, setShowGuide]       = useState(() => lsGet('sf_proj_show_guide', true));
  const [showAddModal, setShowAddModal] = useState(false);

  const [openDrawerId, setOpenDrawerId] = useState(null);
  const [bookmarks, setBookmarks]       = useState(() => lsGet('sf_proj_bookmarks', []));

  const hydrateMeta = (projectList) => {
    const next = {};
    projectList.forEach(p => {
      const normalized = normalizeMeta(p, lsGet(`sf_proj_${p.id}`, null));
      lsSet(`sf_proj_${p.id}`, normalized);
      next[p.id] = normalized;
    });
    setMetaMap(next);
  };

  useEffect(() => {
    const loadAll = async () => {
      try {
        const [projRes, gapsRes, profRes] = await Promise.allSettled([
          api.get('/api/projects'),
          api.get('/api/skill-gaps'),
          api.get('/api/profile'),
        ]);

        if (projRes.status === 'fulfilled') {
          const list = projRes.value.data || [];
          setProjects(list);
          hydrateMeta(list);
        } else {
          setError('Failed to fetch recommended projects.');
        }

        if (gapsRes.status === 'fulfilled') {
          setSkillGaps(gapsRes.value.data || []);
        }
        if (profRes.status === 'fulfilled') {
          setTargetCareer(profRes.value.data?.targetCareer || '');
        }
      } finally {
        setLoading(false);
      }
    };
    loadAll();
  }, []);

  const updateProjectMeta = (projectId, patch) => {
    setMetaMap(prev => {
      const proj = projects.find(p => p.id === projectId) || { id: projectId };
      const current = prev[projectId] || normalizeMeta(proj, null);
      const merged = normalizeMeta(proj, { ...current, ...patch });
      lsSet(`sf_proj_${projectId}`, merged);
      return { ...prev, [projectId]: merged };
    });
  };

  const handleRecommend = async () => {
    setGenerating(true);
    setError('');
    setSuccess('');
    try {
      const r = await api.post('/api/projects/recommend');
      const list = r.data || [];
      setProjects(list);
      hydrateMeta(list);
      setSuccess(`Generated ${list.length} personalized projects aligned with your skill gaps!`);
    } catch (e) {
      setError(e.response?.data?.message || 'Failed to generate recommendations. Please check your profile or skill gaps first.');
    } finally {
      setGenerating(false);
    }
  };

  const handleComplete = async (id) => {
    setCompletingId(id);
    setError('');
    setSuccess('');
    try {
      await api.post(`/api/projects/${id}/complete`);
      setProjects(prev => prev.map(p => p.id === id ? { ...p, completed: true } : p));
      updateProjectMeta(id, { lifecycle: 'COMPLETED' });
      setSuccess('Project marked complete! +200 XP awarded, technical skills upgraded, and Career Readiness updated.');
    } catch {
      setError('Failed to complete project.');
    } finally {
      setCompletingId(null);
    }
  };

  const handleDelete = async (id) => {
    try {
      await api.delete(`/api/projects/${id}`);
      setProjects(prev => prev.filter(p => p.id !== id));
      if (openDrawerId === id) setOpenDrawerId(null);
      setDeletingId(null);
      setSuccess('Project removed from your workspace.');
    } catch {
      setError('Failed to delete project.');
    }
  };

  const handleStartBuilding = (proj) => {
    const meta = metaMap[proj.id] || normalizeMeta(proj, null);
    if (!proj.completed && meta.lifecycle === 'PLANNED') {
      updateProjectMeta(proj.id, { lifecycle: 'IN_PROGRESS' });
    }
    setOpenDrawerId(proj.id);
  };

  const toggleBookmark = (id) => {
    setBookmarks(prev => {
      const next = prev.includes(id) ? prev.filter(b => b !== id) : [...prev, id];
      lsSet('sf_proj_bookmarks', next);
      return next;
    });
  };

  const toggleGuide = () => {
    setShowGuide(prev => {
      const next = !prev;
      lsSet('sf_proj_show_guide', next);
      return next;
    });
  };

  const skillGapNames = useMemo(
    () => skillGaps.filter(g => g.gapSeverity !== 'NONE').map(g => g.skillName).filter(Boolean),
    [skillGaps]
  );

  // Recommended starter project ID (best uncompleted project for student to pick first)
  const starterProjectId = useMemo(() => {
    const uncompleted = projects.filter(p => !p.completed);
    if (!uncompleted.length) return null;
    const rank = { BEGINNER: 1, INTERMEDIATE: 2, ADVANCED: 3 };
    const sorted = [...uncompleted].sort((a, b) => (rank[a.difficulty] || 2) - (rank[b.difficulty] || 2));
    return sorted[0]?.id;
  }, [projects]);

  // Stats
  const completedCount  = projects.filter(p => p.completed).length;
  const inProgressCount = projects.filter(p => !p.completed && (metaMap[p.id]?.lifecycle === 'IN_PROGRESS' || metaMap[p.id]?.lifecycle === 'TESTING' || metaMap[p.id]?.lifecycle === 'DEPLOYED')).length;
  const totalXP         = completedCount * 200;
  const avgScore        = projects.length
    ? Math.round(projects.reduce((s, p) => s + calcPortfolioScore(p, metaMap[p.id]), 0) / projects.length)
    : 0;

  // Filter + Sort
  let filtered = projects.filter(p => {
    const q = searchQuery.toLowerCase();
    const matchQ = !q
      || p.title.toLowerCase().includes(q)
      || (p.description || '').toLowerCase().includes(q)
      || (p.technologies || '').toLowerCase().includes(q);
    const matchD = filterDiff === 'ALL' || p.difficulty === filterDiff;
    const meta = metaMap[p.id] || normalizeMeta(p, null);
    const matchS = filterStatus === 'ALL'
      || (filterStatus === 'COMPLETED' && p.completed)
      || (filterStatus === 'IN_PROGRESS' && !p.completed && meta.lifecycle !== 'PLANNED')
      || (filterStatus === 'PLANNED' && !p.completed && meta.lifecycle === 'PLANNED')
      || (filterStatus === 'BOOKMARKED' && bookmarks.includes(p.id));
    const matchG = filterGap === 'ALL'
      || (p.technologies || '').toLowerCase().includes(filterGap.toLowerCase())
      || (p.skillsStrengthened || '').toLowerCase().includes(filterGap.toLowerCase());
    return matchQ && matchD && matchS && matchG;
  });

  if (sortBy === 'hours_asc') filtered = [...filtered].sort((a, b) => (a.estimatedDurationHours || 0) - (b.estimatedDurationHours || 0));
  if (sortBy === 'hours_desc') filtered = [...filtered].sort((a, b) => (b.estimatedDurationHours || 0) - (a.estimatedDurationHours || 0));
  if (sortBy === 'score') filtered = [...filtered].sort((a, b) => calcPortfolioScore(b, metaMap[b.id]) - calcPortfolioScore(a, metaMap[a.id]));

  const activeDrawerProject = projects.find(p => p.id === openDrawerId) || null;

  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-4">
        <div className="relative w-16 h-16">
          <div className="w-16 h-16 border-4 border-indigo-200 dark:border-indigo-900 rounded-full" />
          <div className="w-16 h-16 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin absolute inset-0" />
        </div>
        <p className="text-sm text-gray-500 animate-pulse font-medium">Loading your personalized project workspace…</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      {activeDrawerProject && (
        <ProjectDrawer
          project={activeDrawerProject}
          meta={metaMap[activeDrawerProject.id] || normalizeMeta(activeDrawerProject, null)}
          skillGapNames={skillGapNames}
          onUpdateMeta={updateProjectMeta}
          onClose={() => setOpenDrawerId(null)}
          onComplete={handleComplete}
          completingId={completingId}
        />
      )}

      {showAddModal && (
        <CustomProjectModal
          onClose={() => setShowAddModal(false)}
          onCreated={(created) => {
            const updated = [created, ...projects];
            setProjects(updated);
            const normalized = normalizeMeta(created, null);
            lsSet(`sf_proj_${created.id}`, normalized);
            setMetaMap(prev => ({ ...prev, [created.id]: normalized }));
            setSuccess(`Added "${created.title}"! Open its Blueprint to start tracking tasks.`);
          }}
        />
      )}

      {/* Alerts */}
      {success && (
        <div className="flex items-center gap-2 bg-emerald-50 dark:bg-emerald-950/20 border border-emerald-200 dark:border-emerald-800 text-emerald-700 dark:text-emerald-300 p-4 rounded-2xl text-sm">
          <CheckCircle className="w-4 h-4 shrink-0" />{success}
          <button onClick={() => setSuccess('')} className="ml-auto text-emerald-400 hover:text-emerald-600"><X className="w-4 h-4" /></button>
        </div>
      )}
      {error && (
        <div className="flex items-center gap-2 bg-red-50 dark:bg-red-950/20 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 p-4 rounded-2xl text-sm">
          <AlertCircle className="w-4 h-4 shrink-0" />{error}
          <button onClick={() => setError('')} className="ml-auto text-red-400 hover:text-red-600"><X className="w-4 h-4" /></button>
        </div>
      )}

      {projects.length > 0 ? (
        <div className="space-y-5">

          {/* HERO HEADER */}
          <div className="relative overflow-hidden bg-gradient-to-br from-slate-900 via-violet-950 to-indigo-900 rounded-3xl p-6 md:p-8 text-white shadow-2xl border border-white/10">
            <div className="pointer-events-none absolute top-0 right-0 w-72 h-72 bg-violet-500/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2" />
            <div className="relative flex flex-col lg:flex-row items-start lg:items-center gap-6 justify-between">
              <div className="flex-1 space-y-3">
                <div className="flex items-center gap-2 flex-wrap">
                  <div className="p-2 bg-violet-500/20 rounded-xl"><Rocket className="w-5 h-5 text-violet-300" /></div>
                  <span className="text-violet-300 text-[11px] font-extrabold uppercase tracking-widest">AI Portfolio Builder</span>
                  {targetCareer && (
                    <span className="bg-cyan-400/15 border border-cyan-300/30 text-cyan-200 text-[11px] font-bold px-2.5 py-0.5 rounded-full">
                      Target Role: {targetCareer}
                    </span>
                  )}
                </div>
                <h1 className="text-2xl md:text-3xl font-extrabold leading-tight">
                  Project Recommendations <span className="text-transparent bg-clip-text bg-gradient-to-r from-violet-300 to-cyan-300">& Build Studio</span>
                </h1>
                <p className="text-violet-200/80 text-sm max-w-xl leading-relaxed">
                  Each project below closes your real skill gaps. Click <strong>Open Blueprint</strong> to view features, APIs, DB schema, step-by-step tasks, and your AI Mentor.
                </p>
                <div className="flex flex-wrap gap-2">
                  <span className="flex items-center gap-1.5 bg-white/10 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold">
                    <Trophy className="w-3.5 h-3.5 text-amber-300" />{totalXP} XP Earned
                  </span>
                  <span className="flex items-center gap-1.5 bg-white/10 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold">
                    <CheckCircle className="w-3.5 h-3.5 text-emerald-300" />{completedCount}/{projects.length} Completed
                  </span>
                  <span className="flex items-center gap-1.5 bg-white/10 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold">
                    <Zap className="w-3.5 h-3.5 text-blue-300" />{inProgressCount} Active
                  </span>
                  <button
                    onClick={toggleGuide}
                    className="flex items-center gap-1.5 bg-white/10 hover:bg-white/20 border border-white/20 rounded-xl px-3 py-1.5 text-xs font-semibold transition-colors"
                  >
                    <HelpCircle className="w-3.5 h-3.5 text-cyan-300" />
                    {showGuide ? 'Hide Guide' : 'How This Works'}
                  </button>
                </div>
              </div>

              <div className="flex flex-wrap items-center gap-3 w-full lg:w-auto">
                {[
                  { val: projects.length, label: 'Projects', color: 'text-violet-300' },
                  { val: completedCount,  label: 'Done',     color: 'text-emerald-300' },
                  { val: `${avgScore}%`,  label: 'Avg Score', color: 'text-amber-300' },
                ].map(({ val, label, color }) => (
                  <div key={label} className="flex-1 sm:flex-none bg-white/10 border border-white/15 rounded-2xl px-4 py-3 text-center min-w-[78px]">
                    <div className={`text-2xl font-extrabold ${color}`}>{val}</div>
                    <div className="text-[10px] text-white/60 font-bold uppercase tracking-wide">{label}</div>
                  </div>
                ))}
                <div className="flex flex-col gap-2">
                  <button
                    onClick={() => setShowAddModal(true)}
                    className="flex items-center justify-center gap-1.5 bg-indigo-500 hover:bg-indigo-600 rounded-xl px-3.5 py-2 text-xs font-bold transition-all shadow"
                  >
                    <Plus className="w-3.5 h-3.5" />Add Project
                  </button>
                  <button
                    onClick={handleRecommend}
                    disabled={generating}
                    className="flex items-center justify-center gap-1.5 bg-white/10 hover:bg-white/20 border border-white/20 rounded-xl px-3.5 py-2 text-xs font-semibold transition-all disabled:opacity-60"
                  >
                    <RotateCw className={`w-3.5 h-3.5 ${generating ? 'animate-spin' : ''}`} />
                    {generating ? 'Refreshing…' : 'Refresh AI'}
                  </button>
                </div>
              </div>
            </div>
          </div>

          {/* 4-STEP BEGINNER GUIDE */}
          {showGuide && (
            <div className="bg-white dark:bg-gray-800 border border-indigo-200 dark:border-indigo-800/60 rounded-2xl p-4 shadow-sm">
              <div className="flex items-center justify-between mb-3">
                <div className="flex items-center gap-2 text-xs font-extrabold text-indigo-700 dark:text-indigo-300 uppercase tracking-wider">
                  <Compass className="w-4 h-4" />How to Use This Page (4 Simple Steps)
                </div>
                <button onClick={toggleGuide} className="text-xs text-gray-400 hover:text-gray-600">Dismiss</button>
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
                {[
                  { step: '1', title: 'Pick a Project', desc: 'Start with the "Recommended First" card or filter by Beginner/Skill Gap.' },
                  { step: '2', title: 'Open Build Blueprint', desc: 'See exact Features, DB Tables, API Routes & Starter Folder Tree.' },
                  { step: '3', title: 'Track Tasks & Links', desc: 'Check off tasks, log time, paste GitHub/Live URLs to boost Portfolio Score.' },
                  { step: '4', title: 'Complete for +200 XP', desc: 'Mark Complete to upgrade your Skills, Readiness Score & copy Resume bullets.' },
                ].map(item => (
                  <div key={item.step} className="bg-indigo-50/70 dark:bg-indigo-950/30 border border-indigo-100 dark:border-indigo-900 rounded-xl p-3 flex gap-2.5">
                    <span className="w-6 h-6 rounded-full bg-indigo-600 text-white text-xs font-extrabold flex items-center justify-center shrink-0">
                      {item.step}
                    </span>
                    <div>
                      <div className="text-xs font-extrabold text-gray-900 dark:text-white">{item.title}</div>
                      <div className="text-[11px] text-gray-600 dark:text-gray-400 mt-0.5 leading-snug">{item.desc}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* SKILL GAP FILTER PILLS */}
          {skillGapNames.length > 0 && (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl px-4 py-3 flex items-center gap-2 flex-wrap">
              <span className="text-xs font-extrabold text-gray-600 dark:text-gray-300 flex items-center gap-1.5 mr-1">
                <Target className="w-3.5 h-3.5 text-amber-500" />Filter by Your Skill Gaps:
              </span>
              <button
                onClick={() => setFilterGap('ALL')}
                className={`px-2.5 py-1 rounded-full text-xs font-bold transition-colors ${
                  filterGap === 'ALL'
                    ? 'bg-indigo-600 text-white'
                    : 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 hover:bg-gray-200'
                }`}
              >
                All Gaps
              </button>
              {skillGapNames.slice(0, 8).map(gap => (
                <button
                  key={gap}
                  onClick={() => setFilterGap(filterGap === gap ? 'ALL' : gap)}
                  className={`px-2.5 py-1 rounded-full text-xs font-semibold border transition-colors ${
                    filterGap === gap
                      ? 'bg-amber-500 text-white border-amber-500'
                      : 'bg-amber-50 dark:bg-amber-950/30 text-amber-800 dark:text-amber-300 border-amber-200 dark:border-amber-800 hover:bg-amber-100'
                  }`}
                >
                  {gap}
                </button>
              ))}
            </div>
          )}

          {/* SEARCH & FILTER BAR */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex flex-col lg:flex-row items-center gap-3">
            <div className="relative flex-1 w-full">
              <Search className="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2" />
              <input
                type="text"
                placeholder="Search by project title, feature, or tech (e.g., Docker, React, JWT)…"
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                className="w-full pl-9 pr-4 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none"
              />
            </div>

            <div className="flex items-center gap-2 w-full lg:w-auto flex-wrap">
              <select
                value={filterDiff}
                onChange={e => setFilterDiff(e.target.value)}
                className="px-3 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white font-medium flex-1 lg:flex-none"
              >
                <option value="ALL">All Levels</option>
                <option value="BEGINNER">Beginner</option>
                <option value="INTERMEDIATE">Intermediate</option>
                <option value="ADVANCED">Advanced</option>
              </select>
              <select
                value={filterStatus}
                onChange={e => setFilterStatus(e.target.value)}
                className="px-3 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white font-medium flex-1 lg:flex-none"
              >
                <option value="ALL">All Statuses</option>
                <option value="PLANNED">Planned</option>
                <option value="IN_PROGRESS">Active / In Progress</option>
                <option value="COMPLETED">Completed</option>
                <option value="BOOKMARKED">Bookmarked</option>
              </select>
              <select
                value={sortBy}
                onChange={e => setSortBy(e.target.value)}
                className="px-3 py-2.5 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white font-medium flex-1 lg:flex-none"
              >
                <option value="default">Sort: Recommended</option>
                <option value="hours_asc">Hours: Shortest First</option>
                <option value="hours_desc">Hours: Longest First</option>
                <option value="score">Highest Portfolio Score</option>
              </select>

              <div className="flex border border-gray-300 dark:border-gray-600 rounded-xl overflow-hidden">
                <button
                  onClick={() => setViewMode('grid')}
                  className={`p-2 ${viewMode === 'grid' ? 'bg-indigo-600 text-white' : 'text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-700'}`}
                  title="Grid view"
                >
                  <LayoutGrid className="w-4 h-4" />
                </button>
                <button
                  onClick={() => setViewMode('list')}
                  className={`p-2 ${viewMode === 'list' ? 'bg-indigo-600 text-white' : 'text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-700'}`}
                  title="List view"
                >
                  <List className="w-4 h-4" />
                </button>
              </div>
              <span className="text-xs font-bold text-gray-600 dark:text-gray-300 bg-gray-100 dark:bg-gray-700 px-2.5 py-2 rounded-xl shrink-0">
                {filtered.length} shown
              </span>
            </div>
          </div>

          {/* PROJECT CARDS */}
          <div className={viewMode === 'grid' ? 'grid grid-cols-1 md:grid-cols-2 gap-5' : 'space-y-4'}>
            {filtered.length > 0 ? filtered.map(proj => {
              const meta = metaMap[proj.id] || normalizeMeta(proj, null);
              const score = calcPortfolioScore(proj, meta);
              const breakdown = getScoreBreakdown(proj, meta);
              const diff = DIFF_CFG[proj.difficulty] || DIFF_CFG.INTERMEDIATE;
              const lc = LIFECYCLE_CFG[proj.completed ? 'COMPLETED' : meta.lifecycle] || LIFECYCLE_CFG.PLANNED;
              const techs = getTechList(proj.technologies);
              const done = meta.tasks.filter(t => t.done).length;
              const total = meta.tasks.length;
              const isBookmarked = bookmarks.includes(proj.id);
              const isStarter = proj.id === starterProjectId;
              const matchedGaps = techs.filter(t =>
                skillGapNames.some(g => g.toLowerCase() === t.toLowerCase() || t.toLowerCase().includes(g.toLowerCase()))
              );

              return (
                <div
                  key={proj.id}
                  className={`bg-white dark:bg-gray-800 border rounded-2xl shadow-sm hover:shadow-lg transition-all duration-200 flex flex-col ${
                    proj.completed
                      ? 'border-emerald-300 dark:border-emerald-800/60'
                      : isStarter
                      ? 'border-indigo-300 dark:border-indigo-700 ring-1 ring-indigo-200/70 dark:ring-indigo-900'
                      : 'border-gray-200 dark:border-gray-700'
                  }`}
                >
                  <div className="p-5 flex-1 space-y-3.5">
                    {/* Badges Row */}
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex flex-wrap gap-1.5">
                        <span className={`text-[10px] font-extrabold px-2.5 py-0.5 rounded-full ${diff.cls}`}>{diff.label}</span>
                        <span className={`text-[10px] font-extrabold px-2.5 py-0.5 rounded-full ${lc.bg} ${lc.color}`}>{lc.label}</span>
                        {isStarter && (
                          <span className="text-[10px] font-extrabold px-2.5 py-0.5 rounded-full bg-indigo-600 text-white">
                            Start Here
                          </span>
                        )}
                      </div>
                      <div className="flex items-center gap-1 shrink-0">
                        <button
                          onClick={() => toggleBookmark(proj.id)}
                          title="Bookmark project"
                          className={`p-1.5 rounded-lg transition-colors ${isBookmarked ? 'text-amber-500' : 'text-gray-300 dark:text-gray-600 hover:text-amber-400'}`}
                        >
                          <Star className={`w-4 h-4 ${isBookmarked ? 'fill-amber-500' : ''}`} />
                        </button>
                        {deletingId === proj.id ? (
                          <div className="flex items-center gap-1 bg-red-50 dark:bg-red-950/40 px-2 py-1 rounded-lg border border-red-200">
                            <button onClick={() => handleDelete(proj.id)} className="text-[10px] font-bold text-red-600 hover:underline">Delete</button>
                            <button onClick={() => setDeletingId(null)} className="text-[10px] text-gray-500">No</button>
                          </div>
                        ) : (
                          <button
                            onClick={() => setDeletingId(proj.id)}
                            title="Remove project"
                            className="p-1.5 rounded-lg text-gray-300 dark:text-gray-600 hover:text-red-500 transition-colors"
                          >
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        )}
                      </div>
                    </div>

                    {/* Title & Description */}
                    <div>
                      <h3 className="text-base font-extrabold text-gray-900 dark:text-white leading-snug">{proj.title}</h3>
                      <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed mt-1">{proj.description}</p>
                    </div>

                    {/* Why & Skill Gap Match */}
                    <div className="bg-indigo-50/80 dark:bg-indigo-950/30 border border-indigo-100 dark:border-indigo-800/50 rounded-xl px-3 py-2.5 space-y-1">
                      <div className="text-xs text-indigo-800 dark:text-indigo-300">
                        <span className="font-extrabold">Why this helps you: </span>{proj.whyRecommended}
                      </div>
                      {matchedGaps.length > 0 && (
                        <div className="text-[11px] font-bold text-amber-700 dark:text-amber-300 flex items-center gap-1">
                          <Target className="w-3 h-3 shrink-0" />
                          Closes Skill Gaps: {matchedGaps.join(', ')}
                        </div>
                      )}
                    </div>

                    {/* Tech Stack */}
                    <div className="flex flex-wrap gap-1.5">
                      {techs.slice(0, 5).map(t => (
                        <span key={t} className="bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 text-[11px] font-semibold px-2.5 py-0.5 rounded-md">
                          {t}
                        </span>
                      ))}
                      {techs.length > 5 && <span className="text-[11px] text-gray-400 px-1 py-0.5">+{techs.length - 5} more</span>}
                    </div>

                    {/* Task Progress */}
                    <div className="space-y-1.5">
                      <div className="flex justify-between text-[11px] font-semibold text-gray-600 dark:text-gray-400">
                        <span>Build Milestones</span>
                        <span>{done}/{total} tasks {meta.hoursLogged > 0 ? `· ${meta.hoursLogged.toFixed(1)}h logged` : ''}</span>
                      </div>
                      <div className="w-full bg-gray-100 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                        <div className="h-full bg-indigo-600 rounded-full transition-all" style={{ width: `${total ? (done / total) * 100 : 0}%` }} />
                      </div>
                    </div>

                    {/* Portfolio Score & Breakdown Pills */}
                    <div className="flex items-center justify-between gap-2 flex-wrap pt-0.5">
                      <div className="flex items-center gap-1.5 text-xs text-gray-600 dark:text-gray-300">
                        <BarChart2 className="w-3.5 h-3.5 text-indigo-500" />
                        <span>Portfolio Score: <span className={`font-extrabold ${score >= 80 ? 'text-emerald-600' : score >= 50 ? 'text-amber-600' : 'text-indigo-600'}`}>{score}/100</span></span>
                      </div>
                      <div className="flex items-center gap-1 flex-wrap">
                        {breakdown.map(b => (
                          <span
                            key={b.label}
                            title={`${b.label}: +${b.pts} pts`}
                            className={`text-[9px] font-bold px-1.5 py-0.5 rounded ${
                              b.ok
                                ? 'bg-emerald-100 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300'
                                : 'bg-gray-100 dark:bg-gray-700 text-gray-400'
                            }`}
                          >
                            {b.label}
                          </span>
                        ))}
                      </div>
                    </div>

                    {(meta.repoUrl || meta.deployUrl) && (
                      <div className="flex items-center gap-3 text-xs">
                        {meta.repoUrl && (
                          <a href={meta.repoUrl} target="_blank" rel="noopener noreferrer" className="flex items-center gap-1 text-indigo-600 hover:underline font-semibold">
                            <GitBranch className="w-3.5 h-3.5" />GitHub Repo
                          </a>
                        )}
                        {meta.deployUrl && (
                          <a href={meta.deployUrl} target="_blank" rel="noopener noreferrer" className="flex items-center gap-1 text-purple-600 hover:underline font-semibold">
                            <Globe className="w-3.5 h-3.5" />Live Demo
                          </a>
                        )}
                      </div>
                    )}
                  </div>

                  {/* Card Footer */}
                  <div className="border-t border-gray-100 dark:border-gray-700 px-5 py-3.5 flex justify-between items-center gap-2 bg-gray-50/50 dark:bg-gray-800/40 rounded-b-2xl">
                    <span className="flex items-center gap-2 text-xs text-gray-600 dark:text-gray-400 font-medium">
                      <span className="flex items-center gap-1"><Clock className="w-3.5 h-3.5" />{proj.estimatedDurationHours || 20}h</span>
                      <span className="flex items-center gap-1 text-amber-600 dark:text-amber-400 font-bold"><Zap className="w-3.5 h-3.5" />+200 XP</span>
                    </span>
                    <div className="flex items-center gap-2">
                      <button
                        onClick={() => handleStartBuilding(proj)}
                        className="flex items-center gap-1.5 px-3.5 py-1.5 border border-indigo-300 dark:border-indigo-700 text-indigo-700 dark:text-indigo-300 hover:bg-indigo-50 dark:hover:bg-indigo-950/40 rounded-xl text-xs font-bold transition-colors"
                      >
                        <BookOpen className="w-3.5 h-3.5" />
                        {meta.lifecycle === 'PLANNED' && !proj.completed ? 'Open Blueprint' : 'Workspace'}
                      </button>
                      {proj.completed ? (
                        <span className="flex items-center gap-1 text-xs font-extrabold text-emerald-600 dark:text-emerald-400 px-2">
                          <CheckCircle className="w-4 h-4" />Done
                        </span>
                      ) : (
                        <button
                          onClick={() => handleComplete(proj.id)}
                          disabled={completingId === proj.id}
                          className="px-3.5 py-1.5 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white rounded-xl text-xs font-bold transition-colors"
                        >
                          {completingId === proj.id ? <Loader className="w-3.5 h-3.5 animate-spin" /> : 'Mark Complete'}
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              );
            }) : (
              <div className="md:col-span-2 text-center py-16 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl space-y-3">
                <Search className="w-12 h-12 text-gray-300 dark:text-gray-600 mx-auto" />
                <p className="text-gray-500 font-semibold">No projects match your current filters.</p>
                <button
                  onClick={() => { setSearchQuery(''); setFilterDiff('ALL'); setFilterStatus('ALL'); setFilterGap('ALL'); }}
                  className="text-indigo-600 text-sm font-bold hover:underline"
                >
                  Clear all filters
                </button>
              </div>
            )}
          </div>
        </div>
      ) : (
        /* EMPTY STATE */
        <div className="relative overflow-hidden bg-gradient-to-br from-slate-900 via-violet-950 to-indigo-900 rounded-3xl p-12 text-white text-center shadow-2xl border border-white/10">
          <div className="relative space-y-5">
            <div className="w-20 h-20 bg-violet-500/20 rounded-3xl flex items-center justify-center mx-auto border border-violet-500/30">
              <FolderKanban className="w-10 h-10 text-violet-300" />
            </div>
            <div>
              <h3 className="text-2xl font-extrabold">No Portfolio Projects Yet</h3>
              <p className="text-violet-200/80 text-sm mt-2 max-w-md mx-auto leading-relaxed">
                Generate 5 AI-curated projects tailored to your skill gaps — complete with Build Blueprints, DB Schemas, API Routes, Task Checklists, and an AI Mentor.
              </p>
            </div>
            <div className="flex flex-wrap justify-center gap-3">
              <button
                onClick={handleRecommend}
                disabled={generating}
                className="inline-flex items-center gap-2 px-7 py-3 bg-violet-600 hover:bg-violet-700 text-white rounded-2xl font-extrabold text-sm transition-all shadow-lg disabled:opacity-60"
              >
                {generating ? <><RefreshCw className="w-4 h-4 animate-spin" />Generating…</> : <><Sparkles className="w-4 h-4" />Generate Project Recommendations</>}
              </button>
              <button
                onClick={() => setShowAddModal(true)}
                className="inline-flex items-center gap-2 px-6 py-3 bg-white/10 hover:bg-white/20 border border-white/20 text-white rounded-2xl font-bold text-sm transition-all"
              >
                <Plus className="w-4 h-4" />Add Custom Project
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
