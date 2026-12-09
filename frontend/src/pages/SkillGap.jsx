import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  BrainCircuit, Zap, BarChart2, DollarSign, Briefcase, Sparkles,
  Target, Clock, Trophy, Rocket, Globe, BookOpen,
  ArrowRight, TrendingUp, CheckCircle, AlertCircle, X, Check,
  ChevronRight, Award, RefreshCw, Flame
} from 'lucide-react';

// â”€â”€ Static Data â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

const SKILL_RESOURCES = {
  'React':             { url: 'https://react.dev',                                          icon: 'âš›ï¸', time: '8-12 weeks',  category: 'Frontend'  },
  'TypeScript':        { url: 'https://www.typescriptlang.org/docs/',                        icon: 'ðŸ“˜', time: '4-6 weeks',   category: 'Frontend'  },
  'JavaScript':        { url: 'https://javascript.info',                                     icon: 'âœ¨', time: '8-12 weeks',  category: 'Frontend'  },
  'HTML':              { url: 'https://developer.mozilla.org/en-US/docs/Web/HTML',           icon: 'ðŸ—ï¸', time: '2-3 weeks',   category: 'Frontend'  },
  'CSS':               { url: 'https://developer.mozilla.org/en-US/docs/Web/CSS',            icon: 'ðŸŽ¨', time: '4-6 weeks',   category: 'Frontend'  },
  'Java':              { url: 'https://docs.oracle.com/javase/',                             icon: 'â˜•', time: '10-14 weeks', category: 'Backend'   },
  'Spring Boot':       { url: 'https://spring.io/projects/spring-boot',                     icon: 'ðŸŒ±', time: '6-8 weeks',   category: 'Backend'   },
  'SQL':               { url: 'https://sqlbolt.com',                                        icon: 'ðŸ—„ï¸', time: '4-6 weeks',   category: 'Database'  },
  'Docker':            { url: 'https://docs.docker.com/get-started/',                       icon: 'ðŸ³', time: '3-4 weeks',   category: 'DevOps'    },
  'Git':               { url: 'https://git-scm.com/doc',                                    icon: 'ðŸ”€', time: '1-2 weeks',   category: 'Tools'     },
  'Python':            { url: 'https://docs.python.org/3/tutorial/',                        icon: 'ðŸ', time: '8-10 weeks',  category: 'Backend'   },
  'Machine Learning':  { url: 'https://www.coursera.org/learn/machine-learning',            icon: 'ðŸ¤–', time: '12-16 weeks', category: 'AI/ML'     },
  'REST APIs':         { url: 'https://restfulapi.net',                                     icon: 'ðŸ”Œ', time: '2-3 weeks',   category: 'Backend'   },
  'Node.js':           { url: 'https://nodejs.org/en/docs',                                 icon: 'ðŸ’š', time: '4-6 weeks',   category: 'Backend'   },
};

const CAREER_CARDS = [
  { title: 'Frontend Developer',           icon: 'ðŸŽ¨', color: 'from-blue-500 to-cyan-500',    skills: 'React, TypeScript, CSS, HTML'     },
  { title: 'Java Backend Developer',       icon: 'â˜•', color: 'from-orange-500 to-amber-500', skills: 'Java, Spring Boot, SQL, REST'     },
  { title: 'Full-Stack Developer',         icon: 'âš¡', color: 'from-purple-500 to-pink-500',  skills: 'React, Node.js, SQL, APIs'        },
  { title: 'Data Scientist / AI Engineer', icon: 'ðŸ¤–', color: 'from-green-500 to-emerald-500',skills: 'Python, ML, Statistics, SQL'      },
  { title: 'DevOps Engineer',              icon: 'ðŸ”§', color: 'from-red-500 to-rose-500',     skills: 'Docker, CI/CD, Git, Cloud'        },
];

const SEVERITY_ORDER = { CRITICAL: 0, HIGH: 1, MEDIUM: 2, LOW: 3 };

// â”€â”€ Helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

const getProfValue = (p) => ({ STRONG: 100, DEVELOPING: 65, WEAK: 35 }[p] ?? 0);

const getProfColor = (p) => ({
  STRONG:     'text-green-600 dark:text-green-400',
  DEVELOPING: 'text-blue-600 dark:text-blue-400',
  WEAK:       'text-amber-600 dark:text-amber-400',
  MISSING:    'text-red-600 dark:text-red-400',
}[p] ?? 'text-red-600 dark:text-red-400');

const getBarColor = (p) => ({
  STRONG: 'bg-green-500', DEVELOPING: 'bg-blue-500', WEAK: 'bg-amber-400',
}[p] ?? 'bg-red-400');

const getSeverityConfig = (s) => ({
  CRITICAL: { cls: 'bg-red-100 dark:bg-red-950/50 text-red-600 dark:text-red-400 border border-red-200 dark:border-red-800',         label: 'ðŸ”¥ Critical', pulse: true  },
  HIGH:     { cls: 'bg-orange-100 dark:bg-orange-950/50 text-orange-600 dark:text-orange-400 border border-orange-200 dark:border-orange-800', label: 'âš ï¸ High',     pulse: false },
  MEDIUM:   { cls: 'bg-amber-100 dark:bg-amber-950/50 text-amber-600 dark:text-amber-400 border border-amber-200 dark:border-amber-800',       label: 'ðŸ“Œ Medium',   pulse: false },
}[s] ?? { cls: 'bg-green-100 dark:bg-green-950/50 text-green-600 dark:text-green-400 border border-green-200 dark:border-green-800', label: 'âœ… Low', pulse: false });

const getTimeEst = (cur, req) => {
  const ord = ['MISSING', 'WEAK', 'DEVELOPING', 'STRONG'];
  const diff = ord.indexOf(req) - ord.indexOf(cur);
  if (diff <= 0) return 'âœ… Achieved';
  if (diff === 1) return '2â€“4 weeks';
  if (diff === 2) return '6â€“10 weeks';
  return '10â€“16 weeks';
};

// â”€â”€ Component â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

export default function SkillGap() {
  const [gaps,           setGaps]           = useState([]);
  const [selectedRole,   setSelectedRole]   = useState('');
  const [intelligence,   setIntelligence]   = useState(null);
  const [loading,        setLoading]        = useState(true);
  const [updating,       setUpdating]       = useState(false);
  const [activeTab,      setActiveTab]      = useState('gaps');
  const [error,          setError]          = useState('');
  const [success,        setSuccess]        = useState('');
  const [showCareerModal,setShowCareerModal]= useState(false);

  // Diagnostic
  const [diagnosticSkill,   setDiagnosticSkill]   = useState(null);
  const [diagnosticQuiz,    setDiagnosticQuiz]    = useState([]);
  const [diagnosticAnswers, setDiagnosticAnswers] = useState({});
  const [currentQuestion,   setCurrentQuestion]   = useState(0);
  const [loadingQuiz,       setLoadingQuiz]       = useState(false);
  const [submittingQuiz,    setSubmittingQuiz]    = useState(false);
  const [quizResult,        setQuizResult]        = useState(null);

  useEffect(() => { fetchInitialData(); }, []);

  const fetchInitialData = async () => {
    try {
      const [gRes, profileRes] = await Promise.all([
        api.get('/api/skill-gaps'),
        api.get('/api/profile'),
      ]);
      setGaps(gRes.data);
      const career = profileRes.data?.targetCareer || 'Java Backend Developer';
      setSelectedRole(career);
      fetchMarketIntelligence(career);
    } catch {
      setError('Failed to fetch skill gap analytics.');
    } finally {
      setLoading(false);
    }
  };

  const fetchMarketIntelligence = async (careerTitle) => {
    try {
      const res = await api.get(`/api/skill-gaps/intelligence?targetCareer=${encodeURIComponent(careerTitle)}`);
      setIntelligence(res.data);
    } catch { /* silent */ }
  };

  const handleSelectCareer = async (roleTitle) => {
    setShowCareerModal(false);
    setUpdating(true);
    setError('');
    setSuccess('');
    setSelectedRole(roleTitle);
    try {
      const res = await api.post(`/api/careers/select-career?title=${encodeURIComponent(roleTitle)}`);
      setGaps(res.data);
      setSuccess(`ðŸŽ¯ Career target set to "${roleTitle}". Skill gaps recalculated!`);
      fetchMarketIntelligence(roleTitle);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update career target.');
    } finally {
      setUpdating(false);
    }
  };

  const handleStartDiagnostic = async (skillName) => {
    setDiagnosticSkill(skillName);
    setLoadingQuiz(true);
    setQuizResult(null);
    setDiagnosticAnswers({});
    setCurrentQuestion(0);
    try {
      const res = await api.post('/api/skill-gaps/diagnostic', { skillName });
      setDiagnosticQuiz(res.data);
    } catch {
      setError('Failed to generate quiz for ' + skillName);
      setDiagnosticSkill(null);
    } finally {
      setLoadingQuiz(false);
    }
  };

  const handleSelectAnswer  = (optIdx) => setDiagnosticAnswers(prev => ({ ...prev, [currentQuestion]: optIdx }));
  const handleNextQuestion  = () => { if (currentQuestion < diagnosticQuiz.length - 1) setCurrentQuestion(q => q + 1); };

  const handleSubmitQuiz = async () => {
    setSubmittingQuiz(true);
    let correct = 0;
    diagnosticQuiz.forEach((q, i) => { if (diagnosticAnswers[i] === q.correctOptionIndex) correct++; });
    const passed = correct >= 2;
    setQuizResult({ score: correct, total: diagnosticQuiz.length, passed });
    if (passed) {
      try {
        const res = await api.post('/api/skill-gaps/upgrade', { skillName: diagnosticSkill, newProficiency: 'DEVELOPING' });
        setGaps(res.data);
        setSuccess(`ðŸŽ‰ "${diagnosticSkill}" upgraded to DEVELOPING Â· +30 XP!`);
      } catch { setError('Failed to upgrade skill proficiency.'); }
    }
    setSubmittingQuiz(false);
  };

  // Derived stats
  const readinessScore = gaps.length > 0
    ? Math.round(gaps.reduce((s, g) => s + getProfValue(g.currentProficiency), 0) / gaps.length)
    : 0;
  const criticalCount = gaps.filter(g => g.gapSeverity === 'CRITICAL').length;
  const missingCount  = gaps.filter(g => g.currentProficiency === 'MISSING').length;
  const strongCount   = gaps.filter(g => g.currentProficiency === 'STRONG').length;
  const readinessMeta = readinessScore >= 70
    ? { color: 'text-green-400', ring: '#22c55e', bg: 'from-green-600/20 to-emerald-600/20', label: 'On Track! ðŸš€'        }
    : readinessScore >= 40
    ? { color: 'text-amber-400', ring: '#f59e0b', bg: 'from-amber-600/20 to-orange-600/20',  label: 'Making Progress âš¡' }
    : { color: 'text-red-400',   ring: '#ef4444', bg: 'from-red-600/20 to-rose-600/20',      label: 'Just Starting ðŸŒ±'   };

  const sortedGaps = [...gaps].sort((a, b) => (SEVERITY_ORDER[a.gapSeverity] ?? 3) - (SEVERITY_ORDER[b.gapSeverity] ?? 3));

  // â”€â”€ Loading â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
  if (loading) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[60vh] gap-5">
        <div className="relative w-16 h-16">
          <div className="w-16 h-16 border-4 border-blue-200 dark:border-blue-900 rounded-full" />
          <div className="w-16 h-16 border-4 border-blue-600 border-t-transparent rounded-full animate-spin absolute inset-0" />
        </div>
        <p className="text-sm text-gray-500 dark:text-gray-400 font-medium animate-pulse">Analysing your skill profileâ€¦</p>
      </div>
    );
  }

  // â”€â”€ Render â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
  return (
    <div className="space-y-6">

      {/* â•â•â•â•â•â•â•â•â•â• HERO BANNER â•â•â•â•â•â•â•â•â•â• */}
      <div className="relative overflow-hidden bg-gradient-to-br from-slate-900 via-blue-950 to-indigo-900 rounded-3xl p-6 md:p-8 text-white shadow-2xl border border-white/10">
        <div className="pointer-events-none absolute top-0 right-0 w-72 h-72 bg-blue-500/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/2" />
        <div className="pointer-events-none absolute bottom-0 left-0 w-56 h-56 bg-indigo-500/10 rounded-full blur-3xl translate-y-1/2 -translate-x-1/2" />

        <div className="relative flex flex-col md:flex-row items-start md:items-center gap-6 justify-between">
          {/* Left */}
          <div className="flex-1 space-y-3">
            <div className="flex items-center gap-2">
              <div className="p-2 bg-blue-500/20 rounded-xl"><BrainCircuit className="w-5 h-5 text-blue-300" /></div>
              <span className="text-blue-300 text-[11px] font-extrabold uppercase tracking-widest">Skill Gap Intelligence</span>
            </div>
            <h1 className="text-2xl md:text-3xl font-extrabold leading-tight">
              Your Career Readiness<br />
              <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-300 to-cyan-300">AI Dashboard</span>
            </h1>
            <p className="text-blue-200/70 text-sm max-w-sm leading-relaxed">
              Track every gap, take AI micro-diagnostics, and get a personalised roadmap to your dream job.
            </p>
            <button
              onClick={() => !updating && setShowCareerModal(true)}
              disabled={updating}
              className="inline-flex items-center gap-2 bg-white/10 hover:bg-white/15 border border-white/20 rounded-xl px-4 py-2 text-sm font-semibold transition-all disabled:opacity-60"
            >
              <Target className="w-4 h-4 text-cyan-300" />
              <span className="text-white/70">Target:</span>
              <span className="text-cyan-300">{selectedRole || 'Select a Career'}</span>
              {updating
                ? <RefreshCw className="w-3.5 h-3.5 text-white/50 animate-spin" />
                : <ChevronRight className="w-3.5 h-3.5 text-white/50" />}
            </button>
          </div>

          {/* Readiness Circle */}
          <div className="flex flex-col items-center gap-2 shrink-0">
            <div className={`p-1 rounded-full bg-gradient-to-br ${readinessMeta.bg}`}>
              <div className="relative w-28 h-28">
                <svg className="w-full h-full -rotate-90" viewBox="0 0 120 120">
                  <circle cx="60" cy="60" r="50" fill="none" stroke="rgba(255,255,255,0.08)" strokeWidth="10" />
                  <circle cx="60" cy="60" r="50" fill="none" stroke={readinessMeta.ring} strokeWidth="10" strokeLinecap="round"
                    strokeDasharray={`${2 * Math.PI * 50}`}
                    strokeDashoffset={`${2 * Math.PI * 50 * (1 - readinessScore / 100)}`}
                    className="transition-all duration-1000 ease-out" />
                </svg>
                <div className="absolute inset-0 flex flex-col items-center justify-center">
                  <span className={`text-3xl font-extrabold ${readinessMeta.color}`}>{readinessScore}%</span>
                  <span className="text-[10px] text-white/50 font-semibold">Readiness</span>
                </div>
              </div>
            </div>
            <span className={`text-xs font-bold px-3 py-1 rounded-full bg-white/10 border border-white/20 ${readinessMeta.color}`}>
              {readinessMeta.label}
            </span>
          </div>

          {/* Stats */}
          <div className="flex md:flex-col gap-3 w-full md:w-auto">
            {[
              { val: criticalCount, label: 'Critical', color: 'text-red-400'   },
              { val: missingCount,  label: 'Missing',  color: 'text-amber-400' },
              { val: strongCount,   label: 'Strong',   color: 'text-green-400' },
            ].map(({ val, label, color }) => (
              <div key={label} className="flex-1 md:flex-none bg-white/10 border border-white/15 rounded-2xl px-4 py-3 text-center backdrop-blur-sm">
                <div className={`text-2xl font-extrabold ${color}`}>{val}</div>
                <div className="text-[10px] text-white/50 font-bold uppercase tracking-wide">{label}</div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Alerts */}
      {success && (
        <div className="flex items-center gap-2 bg-green-50 dark:bg-green-950/20 border border-green-200 dark:border-green-800 text-green-700 dark:text-green-300 p-4 rounded-2xl text-sm">
          <CheckCircle className="w-4 h-4 shrink-0" />{success}
          <button onClick={() => setSuccess('')} className="ml-auto text-green-400 hover:text-green-600"><X className="w-4 h-4" /></button>
        </div>
      )}
      {error && (
        <div className="flex items-center gap-2 bg-red-50 dark:bg-red-950/20 border border-red-200 dark:border-red-800 text-red-700 dark:text-red-300 p-4 rounded-2xl text-sm">
          <AlertCircle className="w-4 h-4 shrink-0" />{error}
          <button onClick={() => setError('')} className="ml-auto text-red-400 hover:text-red-600"><X className="w-4 h-4" /></button>
        </div>
      )}

      {/* Tab Bar */}
      <div className="flex items-center gap-1.5 bg-gray-100 dark:bg-gray-800/80 p-1.5 rounded-2xl border border-gray-200 dark:border-gray-700">
        {[
          { id: 'gaps',   icon: <Zap className="w-4 h-4" />,       label: 'Skill Gaps & AI Quiz'  },
          { id: 'radar',  icon: <BarChart2 className="w-4 h-4" />,  label: 'Competency Matrix'     },
          { id: 'market', icon: <TrendingUp className="w-4 h-4" />, label: 'Market Intelligence'   },
        ].map(tab => (
          <button
            key={tab.id}
            onClick={() => setActiveTab(tab.id)}
            className={`flex items-center gap-2 px-4 py-2.5 rounded-xl text-xs font-bold transition-all flex-1 justify-center whitespace-nowrap ${
              activeTab === tab.id
                ? 'bg-white dark:bg-gray-700 text-blue-600 dark:text-blue-400 shadow-sm'
                : 'text-gray-500 dark:text-gray-400 hover:text-gray-800 dark:hover:text-gray-200'
            }`}
          >
            {tab.icon}{tab.label}
          </button>
        ))}
      </div>

      {/* â•â•â•â•â•â•â•â•â•â• TAB 1 â€” SKILL GAPS â•â•â•â•â•â•â•â•â•â• */}
      {activeTab === 'gaps' && (
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-lg font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                <Flame className="w-5 h-5 text-orange-500" />Priority Learning Queue
              </h2>
              <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">Critical gaps first â€” resolve these to maximise job eligibility</p>
            </div>
            <span className={`text-xs font-semibold text-gray-500 dark:text-gray-400 bg-gray-100 dark:bg-gray-800 px-3 py-1.5 rounded-lg border border-gray-200 dark:border-gray-700 flex items-center gap-1.5 ${updating ? 'animate-pulse' : ''}`}>
              <RefreshCw className={`w-3 h-3 ${updating ? 'animate-spin' : ''}`} />
              {updating ? 'Recalculatingâ€¦' : `${gaps.length} gaps detected`}
            </span>
          </div>

          <div className="space-y-3">
            {sortedGaps.length > 0 ? sortedGaps.map((gap) => {
              const sev     = getSeverityConfig(gap.gapSeverity);
              const curVal  = getProfValue(gap.currentProficiency);
              const reqVal  = getProfValue(gap.requiredProficiency);
              const info    = SKILL_RESOURCES[gap.skillName] ?? { icon: 'ðŸ“š', time: '4-8 weeks', url: `https://google.com/search?q=learn+${encodeURIComponent(gap.skillName)}`, category: 'Skill' };
              const mastered = gap.currentProficiency === 'STRONG';

              return (
                <div key={gap.id ?? gap.skillName}
                  className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-5 hover:shadow-lg hover:border-blue-300 dark:hover:border-blue-700 transition-all duration-200 group">
                  <div className="flex flex-col md:flex-row gap-4">
                    <div className="shrink-0 w-11 h-11 bg-gray-100 dark:bg-gray-700 rounded-xl flex items-center justify-center text-xl select-none">
                      {info.icon}
                    </div>
                    <div className="flex-1 space-y-2.5">
                      <div className="flex flex-wrap items-center gap-2">
                        <span className="text-sm font-extrabold text-gray-900 dark:text-white">{gap.skillName}</span>
                        <span className={`text-[10px] font-extrabold px-2.5 py-0.5 rounded-full ${sev.cls} ${sev.pulse ? 'animate-pulse' : ''}`}>{sev.label}</span>
                        <span className="text-[10px] font-semibold text-gray-400 dark:text-gray-500 px-2 py-0.5 bg-gray-100 dark:bg-gray-700 rounded-full">{info.category}</span>
                        {mastered && (
                          <span className="flex items-center gap-1 text-[10px] font-extrabold text-green-600 dark:text-green-400 px-2 py-0.5 bg-green-50 dark:bg-green-950/40 rounded-full border border-green-200 dark:border-green-800">
                            <Trophy className="w-3 h-3" />Mastered
                          </span>
                        )}
                      </div>
                      <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">{gap.reason}</p>
                      <div className="flex items-start gap-1.5 text-xs text-indigo-600 dark:text-indigo-400 font-semibold">
                        <Sparkles className="w-3.5 h-3.5 shrink-0 mt-0.5 text-indigo-500" /><span>{gap.recommendedAction}</span>
                      </div>
                      {/* Progress Bar */}
                      <div className="space-y-1">
                        <div className="flex justify-between text-[10px] text-gray-500 dark:text-gray-400">
                          <span>Current: <strong className={getProfColor(gap.currentProficiency)}>{gap.currentProficiency}</strong></span>
                          <span>Target: <strong className="text-green-600 dark:text-green-400">{gap.requiredProficiency}</strong></span>
                        </div>
                        <div className="w-full bg-gray-100 dark:bg-gray-700 h-2.5 rounded-full overflow-hidden relative">
                          <div className="absolute inset-y-0 left-0 bg-green-200 dark:bg-green-900/50 rounded-full" style={{ width: `${reqVal}%` }} />
                          <div className={`absolute inset-y-0 left-0 rounded-full transition-all duration-700 ${getBarColor(gap.currentProficiency)}`} style={{ width: `${Math.max(curVal, 0)}%` }} />
                        </div>
                      </div>
                      {/* Meta */}
                      <div className="flex flex-wrap items-center gap-4">
                        <span className="flex items-center gap-1 text-[11px] text-gray-500 dark:text-gray-400">
                          <Clock className="w-3 h-3" />Est: <strong className="text-gray-700 dark:text-gray-300">{getTimeEst(gap.currentProficiency, gap.requiredProficiency)}</strong>
                        </span>
                        <a href={info.url} target="_blank" rel="noopener noreferrer"
                          className="flex items-center gap-1 text-[11px] font-bold text-blue-600 dark:text-blue-400 hover:underline">
                          <BookOpen className="w-3 h-3" />Start Learning<ArrowRight className="w-3 h-3" />
                        </a>
                      </div>
                    </div>
                    <div className="flex md:flex-col items-center justify-center shrink-0">
                      <button
                        onClick={() => handleStartDiagnostic(gap.skillName)}
                        className="inline-flex items-center gap-2 px-4 py-2.5 bg-gradient-to-r from-indigo-600 to-blue-600 hover:from-indigo-700 hover:to-blue-700 text-white text-xs font-extrabold rounded-xl transition-all shadow-md hover:shadow-indigo-200 dark:hover:shadow-indigo-900/40 group-hover:scale-105 active:scale-100"
                      >
                        <Zap className="w-3.5 h-3.5 text-amber-300 fill-amber-300" />AI Diagnostic
                      </button>
                    </div>
                  </div>
                </div>
              );
            }) : (
              <div className="text-center py-20 space-y-4">
                <Award className="w-16 h-16 text-gray-300 dark:text-gray-600 mx-auto" />
                <p className="text-gray-500 dark:text-gray-400 font-semibold">No gaps detected yet. Select a career to analyse!</p>
                <button onClick={() => setShowCareerModal(true)}
                  className="inline-flex items-center gap-2 px-5 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-bold rounded-xl transition-colors">
                  <Target className="w-4 h-4" />Choose Career Target
                </button>
              </div>
            )}
          </div>
        </div>
      )}

      {/* â•â•â•â•â•â•â•â•â•â• TAB 2 â€” COMPETENCY MATRIX â•â•â•â•â•â•â•â•â•â• */}
      {activeTab === 'radar' && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-6 space-y-6">
          <div className="border-b dark:border-gray-700 pb-4 flex items-start justify-between gap-4">
            <div>
              <h2 className="text-lg font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                <BarChart2 className="w-5 h-5 text-blue-600" />Competency Matrix
              </h2>
              <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                Side-by-side benchmark â€” your level vs. what {selectedRole || 'your career'} demands
              </p>
            </div>
            <div className="flex items-center gap-4 text-xs text-gray-500 dark:text-gray-400 shrink-0">
              <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded bg-blue-500 inline-block" />You</span>
              <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded bg-green-200 dark:bg-green-800 border border-green-300 dark:border-green-700 inline-block" />Required</span>
            </div>
          </div>
          <div className="space-y-5">
            {sortedGaps.length > 0 ? sortedGaps.map((gap, idx) => {
              const curPct = getProfValue(gap.currentProficiency);
              const reqPct = getProfValue(gap.requiredProficiency);
              const info   = SKILL_RESOURCES[gap.skillName] ?? { icon: 'ðŸ“š' };
              const gapPct = Math.max(0, reqPct - curPct);
              return (
                <div key={idx} className="space-y-2">
                  <div className="flex justify-between items-center">
                    <div className="flex items-center gap-2">
                      <span className="text-lg">{info.icon}</span>
                      <span className="text-sm font-bold text-gray-900 dark:text-white">{gap.skillName}</span>
                    </div>
                    <div className="flex items-center gap-2 text-xs">
                      <span className={`font-bold ${getProfColor(gap.currentProficiency)}`}>{gap.currentProficiency}</span>
                      <ArrowRight className="w-3 h-3 text-gray-400" />
                      <span className="font-bold text-green-600 dark:text-green-400">{gap.requiredProficiency}</span>
                      {gapPct > 0 && <span className="text-red-500 dark:text-red-400 font-bold">(-{gapPct}%)</span>}
                    </div>
                  </div>
                  <div className="w-full bg-gray-100 dark:bg-gray-700 h-5 rounded-full overflow-hidden relative">
                    <div className="absolute inset-y-0 left-0 bg-green-100 dark:bg-green-900/40 rounded-full" style={{ width: `${reqPct}%` }} />
                    <div className={`absolute inset-y-0 left-0 rounded-full transition-all duration-700 flex items-center justify-end pr-2 ${getBarColor(gap.currentProficiency)}`}
                      style={{ width: `${Math.max(curPct, curPct === 0 ? 0 : 5)}%` }}>
                      {curPct > 12 && <span className="text-[9px] font-extrabold text-white">{curPct}%</span>}
                    </div>
                  </div>
                </div>
              );
            }) : (
              <p className="text-center py-16 text-sm text-gray-500 dark:text-gray-400">Select a career target in the first tab to populate the matrix.</p>
            )}
          </div>
        </div>
      )}

      {/* â•â•â•â•â•â•â•â•â•â• TAB 3 â€” MARKET INTELLIGENCE â•â•â•â•â•â•â•â•â•â• */}
      {activeTab === 'market' && (
        <div className="space-y-6">
          {intelligence ? (
            <>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {[
                  { icon: <DollarSign className="w-7 h-7" />, label: 'Average Salary Range',   value: intelligence.salaryRange,                              gradient: 'from-green-500 to-emerald-600', textColor: 'text-green-100'  },
                  { icon: <Briefcase  className="w-7 h-7" />, label: 'Active Job Openings',    value: `${intelligence.activeJobsCount?.toLocaleString()}+`,   gradient: 'from-blue-500 to-indigo-600',  textColor: 'text-blue-100'   },
                  { icon: <TrendingUp className="w-7 h-7" />, label: 'Industry Growth Index',  value: intelligence.demandTrend,                              gradient: 'from-amber-500 to-orange-600', textColor: 'text-amber-100'  },
                ].map(({ icon, label, value, gradient, textColor }) => (
                  <div key={label} className={`relative overflow-hidden bg-gradient-to-br ${gradient} rounded-2xl p-5 text-white shadow-md`}>
                    <div className="pointer-events-none absolute top-0 right-0 w-20 h-20 bg-white/10 rounded-full -translate-y-1/2 translate-x-1/2" />
                    <div className={`mb-2 ${textColor}`}>{icon}</div>
                    <div className="text-xl font-extrabold leading-snug">{value}</div>
                    <div className={`text-xs font-semibold mt-1 ${textColor}`}>{label}</div>
                  </div>
                ))}
              </div>

              {intelligence.skillUnlocks?.length > 0 && (
                <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-6 space-y-5">
                  <div>
                    <h3 className="text-md font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                      <Rocket className="w-5 h-5 text-indigo-500" />Skill Unlock Impact Index
                    </h3>
                    <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">Each skill learned unlocks a % of additional job roles you become eligible for</p>
                  </div>
                  <div className="space-y-3">
                    {intelligence.skillUnlocks.map((u, i) => (
                      <div key={i} className="flex items-center gap-4">
                        <div className="w-24 text-xs font-bold text-gray-700 dark:text-gray-300 shrink-0">{u.skill}</div>
                        <div className="flex-1 bg-gray-100 dark:bg-gray-700 rounded-full h-7 overflow-hidden">
                          <div className="h-full bg-gradient-to-r from-indigo-500 to-blue-500 rounded-full flex items-center justify-end pr-3 transition-all duration-1000"
                            style={{ width: u.unlockPercent }}>
                            <span className="text-[11px] font-extrabold text-white">{u.unlockPercent}</span>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                  <div className="p-4 bg-indigo-50 dark:bg-indigo-950/30 border border-indigo-200 dark:border-indigo-800 rounded-xl flex gap-3">
                    <Sparkles className="w-4 h-4 text-indigo-500 shrink-0 mt-0.5" />
                    <p className="text-xs text-indigo-700 dark:text-indigo-300 leading-relaxed">
                      <strong>Student Tip:</strong> Tackle your top 2â€“3 Critical gaps first.
                      Even partial progress on high-impact skills dramatically boosts your resume shortlisting rate.
                      Run the AI Diagnostic weekly to track improvement!
                    </p>
                  </div>
                </div>
              )}
            </>
          ) : (
            <div className="flex flex-col items-center justify-center py-20 gap-4 text-gray-500 dark:text-gray-400">
              <Globe className="w-12 h-12 text-gray-300 dark:text-gray-600" />
              <p className="text-sm font-semibold">Select a career target to load market data.</p>
              <button onClick={() => setShowCareerModal(true)}
                className="inline-flex items-center gap-2 px-5 py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-sm font-bold rounded-xl transition-colors">
                <Target className="w-4 h-4" />Choose Career
              </button>
            </div>
          )}
        </div>
      )}

      {/* â•â•â•â•â•â•â•â•â•â• CAREER SELECTOR MODAL â•â•â•â•â•â•â•â•â•â• */}
      {showCareerModal && (
        <div className="fixed inset-0 bg-black/60 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-3xl max-w-lg w-full shadow-2xl">
            <div className="p-6 border-b dark:border-gray-700 flex justify-between items-center">
              <div>
                <h3 className="text-lg font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                  <Target className="w-5 h-5 text-blue-600" />Choose Your Career Target
                </h3>
                <p className="text-xs text-gray-500 mt-1">We'll instantly recalculate all skill gaps & priorities</p>
              </div>
              <button onClick={() => setShowCareerModal(false)} className="p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-400 hover:text-gray-600">
                <X className="w-5 h-5" />
              </button>
            </div>
            <div className="p-6 space-y-2.5">
              {CAREER_CARDS.map(career => (
                <button key={career.title} onClick={() => handleSelectCareer(career.title)}
                  className={`w-full flex items-center gap-4 p-4 rounded-2xl border transition-all text-left hover:shadow-md ${
                    selectedRole === career.title
                      ? 'border-blue-500 bg-blue-50 dark:bg-blue-950/30'
                      : 'border-gray-200 dark:border-gray-700 hover:border-blue-300 dark:hover:border-blue-700'
                  }`}>
                  <div className={`w-11 h-11 rounded-xl bg-gradient-to-br ${career.color} flex items-center justify-center text-xl shrink-0 shadow-sm`}>
                    {career.icon}
                  </div>
                  <div className="flex-1">
                    <div className="text-sm font-extrabold text-gray-900 dark:text-white">{career.title}</div>
                    <div className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">{career.skills}</div>
                  </div>
                  {selectedRole === career.title && <CheckCircle className="w-5 h-5 text-blue-600 shrink-0" />}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* â•â•â•â•â•â•â•â•â•â• AI DIAGNOSTIC MODAL â•â•â•â•â•â•â•â•â•â• */}
      {diagnosticSkill && (
        <div className="fixed inset-0 bg-black/65 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-3xl max-w-2xl w-full shadow-2xl flex flex-col max-h-[90vh]">
            {/* Header */}
            <div className="p-5 border-b dark:border-gray-700 flex items-center justify-between shrink-0">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-indigo-100 dark:bg-indigo-950/50 rounded-xl"><Zap className="w-5 h-5 text-indigo-600" /></div>
                <div>
                  <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">AI Skill Diagnostic</h3>
                  <p className="text-xs text-gray-500 dark:text-gray-400">{diagnosticSkill} â€” Score 2/3 or better to upgrade proficiency</p>
                </div>
              </div>
              <button onClick={() => setDiagnosticSkill(null)} className="p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800 text-gray-400 hover:text-gray-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            {/* Body */}
            <div className="p-6 overflow-y-auto flex-1">
              {loadingQuiz && (
                <div className="py-16 text-center space-y-4">
                  <div className="relative w-14 h-14 mx-auto">
                    <div className="w-14 h-14 border-4 border-indigo-100 dark:border-indigo-900 rounded-full" />
                    <div className="w-14 h-14 border-4 border-indigo-600 border-t-transparent rounded-full animate-spin absolute inset-0" />
                  </div>
                  <div>
                    <p className="text-sm font-bold text-gray-800 dark:text-white">Generating AI Questionsâ€¦</p>
                    <p className="text-xs text-gray-500 mt-1">Creating 3 micro-diagnostics for {diagnosticSkill}</p>
                  </div>
                </div>
              )}

              {!loadingQuiz && quizResult && (
                <div className="py-8 text-center space-y-6">
                  <div className={`text-7xl ${quizResult.passed ? 'animate-bounce' : ''}`}>
                    {quizResult.passed ? 'ðŸ†' : 'ðŸ“š'}
                  </div>
                  <div className={`p-6 rounded-2xl border ${
                    quizResult.passed
                      ? 'bg-green-50 dark:bg-green-950/30 border-green-200 dark:border-green-800'
                      : 'bg-amber-50 dark:bg-amber-950/30 border-amber-200 dark:border-amber-800'
                  }`}>
                    <h4 className={`text-xl font-extrabold mb-2 ${quizResult.passed ? 'text-green-700 dark:text-green-300' : 'text-amber-700 dark:text-amber-300'}`}>
                      {quizResult.passed ? 'Diagnostic Passed! ðŸŽ‰' : 'Keep Practising!'}
                    </h4>
                    <p className="text-sm text-gray-600 dark:text-gray-400">
                      You scored <strong>{quizResult.score}/{quizResult.total}</strong> on {diagnosticSkill} concepts.
                    </p>
                    {quizResult.passed ? (
                      <div className="mt-3 flex items-center justify-center gap-2 text-sm font-extrabold text-green-600 dark:text-green-400">
                        <Trophy className="w-4 h-4" />Proficiency â†’ DEVELOPING Â· +30 XP earned!
                      </div>
                    ) : (
                      <p className="mt-2 text-xs text-amber-600 dark:text-amber-400">You need at least 2/3 to upgrade. Review the resources and try again!</p>
                    )}
                  </div>
                  <button onClick={() => setDiagnosticSkill(null)}
                    className="px-8 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-extrabold text-sm rounded-2xl transition-colors shadow-md">
                    View Updated Gaps
                  </button>
                </div>
              )}

              {!loadingQuiz && !quizResult && (
                <div className="space-y-6">
                  <div className="space-y-2">
                    <div className="flex items-center gap-1.5">
                      {diagnosticQuiz.map((_, i) => (
                        <div key={i} className={`flex-1 h-1.5 rounded-full transition-all duration-300 ${
                          i < currentQuestion ? 'bg-indigo-600' : i === currentQuestion ? 'bg-indigo-400' : 'bg-gray-200 dark:bg-gray-700'
                        }`} />
                      ))}
                    </div>
                    <div className="flex justify-between text-[11px] text-gray-500 dark:text-gray-400 font-medium">
                      <span>Question {currentQuestion + 1} of {diagnosticQuiz.length}</span>
                      <span>{Object.keys(diagnosticAnswers).length} answered</span>
                    </div>
                  </div>

                  {diagnosticQuiz[currentQuestion] && (
                    <div className="space-y-4">
                      <div className="p-4 bg-indigo-50 dark:bg-indigo-950/30 border border-indigo-100 dark:border-indigo-900 rounded-2xl">
                        <p className="text-sm font-bold text-gray-900 dark:text-white leading-relaxed">
                          Q{currentQuestion + 1}: {diagnosticQuiz[currentQuestion].questionText}
                        </p>
                      </div>
                      <div className="space-y-2.5">
                        {diagnosticQuiz[currentQuestion].options?.map((opt, optIdx) => {
                          const selected = diagnosticAnswers[currentQuestion] === optIdx;
                          return (
                            <button key={optIdx} onClick={() => handleSelectAnswer(optIdx)}
                              className={`w-full text-left p-4 rounded-xl border text-sm transition-all ${
                                selected
                                  ? 'bg-indigo-600 border-indigo-600 text-white font-bold shadow-md'
                                  : 'bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-700 text-gray-800 dark:text-gray-200 hover:border-indigo-300 dark:hover:border-indigo-700 hover:bg-indigo-50 dark:hover:bg-indigo-950/20'
                              }`}>
                              <span className={`font-extrabold mr-2 ${selected ? 'text-indigo-200' : 'text-indigo-500 dark:text-indigo-400'}`}>
                                {String.fromCharCode(65 + optIdx)}.
                              </span>
                              {opt}
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>

            {/* Footer */}
            {!loadingQuiz && !quizResult && (
              <div className="p-5 border-t dark:border-gray-700 flex justify-between items-center shrink-0">
                <span className="text-xs text-gray-500 dark:text-gray-400">
                  {Object.keys(diagnosticAnswers).length}/{diagnosticQuiz.length} answered
                </span>
                {currentQuestion < diagnosticQuiz.length - 1 ? (
                  <button onClick={handleNextQuestion} disabled={diagnosticAnswers[currentQuestion] === undefined}
                    className="flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 disabled:bg-gray-300 dark:disabled:bg-gray-700 disabled:cursor-not-allowed text-white font-extrabold text-sm rounded-xl transition-all">
                    Next Question<ChevronRight className="w-4 h-4" />
                  </button>
                ) : (
                  <button onClick={handleSubmitQuiz} disabled={submittingQuiz || Object.keys(diagnosticAnswers).length < diagnosticQuiz.length}
                    className="flex items-center gap-2 px-5 py-2.5 bg-green-600 hover:bg-green-700 disabled:bg-gray-300 dark:disabled:bg-gray-700 disabled:cursor-not-allowed text-white font-extrabold text-sm rounded-xl transition-all shadow-md">
                    {submittingQuiz
                      ? <><RefreshCw className="w-4 h-4 animate-spin" />Evaluatingâ€¦</>
                      : <><Check className="w-4 h-4" />Submit &amp; Get Results</>}
                  </button>
                )}
              </div>
            )}
          </div>
        </div>
      )}

    </div>
  );
}
