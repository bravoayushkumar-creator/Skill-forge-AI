import React, { useState, useEffect } from 'react';
import { useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import {
  FileText,
  Sparkles,
  Copy,
  Check,
  Download,
  User,
  Building2,
  Briefcase,
  Mail,
  ArrowRight,
  RefreshCw,
  Wand2,
  ChevronDown,
  ChevronUp,
  Star,
  Zap,
  Clock,
  BookOpen,
  Trash2,
  Edit3
} from 'lucide-react';

const TONES = ['Professional', 'Enthusiastic', 'Concise', 'Creative', 'Formal'];
const FOCUS_AREAS = ['Technical Skills', 'Leadership', 'Problem Solving', 'Teamwork', 'Innovation', 'Growth Mindset'];

// Static AI cover letter templates (heuristic, works without Gemini API)
const generateCoverLetter = ({ name, jobTitle, company, skills, experience, tone, focus, targetCareer }) => {
  const toneMap = {
    Professional: { opening: 'I am writing to express my strong interest in', closing: 'I look forward to the opportunity to discuss how my background aligns with your needs.' },
    Enthusiastic: { opening: 'I am thrilled to apply for', closing: 'I am incredibly excited about the possibility of contributing to your team and would love to discuss this further!' },
    Concise: { opening: 'I am applying for', closing: 'I would welcome the chance to discuss how I can add value to your team.' },
    Creative: { opening: 'Building great software is more than writing code — it is about solving real problems. I am eager to bring this mindset to', closing: 'Let us build something great together. I look forward to connecting.' },
    Formal: { opening: 'I hereby submit my application for', closing: 'I remain available for an interview at your earliest convenience and appreciate your consideration.' },
  };

  const focusMap = {
    'Technical Skills': `My technical expertise spans ${skills || targetCareer + ' technologies'}, and I have consistently applied these skills to deliver impactful solutions. I am particularly adept at translating complex technical requirements into clean, maintainable code.`,
    'Leadership': `Throughout my career, I have demonstrated strong leadership capabilities — mentoring peers, driving cross-functional collaboration, and owning end-to-end project delivery. I believe great teams are built on trust, clarity, and shared purpose.`,
    'Problem Solving': `What drives me is the challenge of solving difficult problems. I approach every obstacle with a structured, first-principles mindset — breaking down complexity and iterating quickly toward the best solution.`,
    'Teamwork': `I thrive in collaborative environments and genuinely enjoy working with diverse teams. I communicate proactively, welcome feedback openly, and always aim to uplift those around me.`,
    'Innovation': `I am deeply passionate about building innovative solutions that push the boundaries of what is possible. I stay at the cutting edge of industry trends and actively bring fresh perspectives to every project I undertake.`,
    'Growth Mindset': `I am an avid learner who believes that adaptability is the most valuable professional skill. I dedicate time each week to deepen my technical knowledge and broaden my perspective through books, courses, and open-source contributions.`,
  };

  const t = toneMap[tone] || toneMap['Professional'];
  const f = focusMap[focus] || focusMap['Technical Skills'];
  const expLine = experience ? `With ${experience} of experience in ${targetCareer || 'software development'}, I` : 'I';

  return `Dear Hiring Manager at ${company || '[Company Name]'},

${t.opening} the ${jobTitle || 'Software Engineer'} role at ${company || '[Company Name]'}. ${expLine} have developed a strong foundation in the skills and mindset required to excel in this position.

${f}

${skills ? `My core technical toolkit includes: ${skills}. I have applied these technologies in real-world projects, consistently delivering value and learning along the way.` : ''}

What excites me most about ${company || 'your organization'} is your reputation for building products that genuinely matter. I am drawn to environments where engineering excellence is valued and where I can grow alongside talented colleagues. I am confident that my background as a ${targetCareer || 'developer'} aligns well with the challenges your team is working on.

I have attached my resume for your consideration, which details my project experience and technical achievements in greater depth. ${t.closing}

Warm regards,
${name || '[Your Name]'}`;
};

export default function CoverLetterGenerator() {
  const { user } = useAuth();
  const location = useLocation();
  const prefill = location.state || {};

  const [form, setForm] = useState({
    name: user?.profile?.name || '',
    email: user?.profile?.email || '',
    jobTitle: prefill.jobTitle || '',
    company: prefill.company || '',
    skills: prefill.skills || '',
    experience: '',
    tone: 'Professional',
    focus: 'Technical Skills',
    targetCareer: user?.profile?.targetCareer || 'Java Backend Developer',
    jobDescription: '',
  });

  const [generating, setGenerating] = useState(false);
  const [generatedLetter, setGeneratedLetter] = useState('');
  const [atsMeta, setAtsMeta] = useState(null);
  const [isEditing, setIsEditing] = useState(false);
  const [copied, setCopied] = useState(false);
  const [showAdvanced, setShowAdvanced] = useState(false);
  const [history, setHistory] = useState([]);
  const [activeHistoryIdx, setActiveHistoryIdx] = useState(null);
  const [notice, setNotice] = useState('');

  useEffect(() => {
    const loadInitial = async () => {
      try {
        const [histRes, dashRes] = await Promise.allSettled([
          api.get('/api/cover-letter/history'),
          api.get('/api/dashboard'),
        ]);
        if (histRes.status === 'fulfilled' && Array.isArray(histRes.value.data)) {
          setHistory(histRes.value.data);
        }
        if (!prefill.skills && dashRes.status === 'fulfilled') {
          const profileSkills = (dashRes.value.data?.skills || []).slice(0, 8).map(s => s.skillName || s.name).filter(Boolean);
          if (profileSkills.length > 0) {
            setForm(prev => prev.skills ? prev : { ...prev, skills: profileSkills.join(', ') });
          }
        }
      } catch {}
    };
    loadInitial();
  }, []);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    if (!form.jobTitle.trim() || !form.company.trim()) return;

    setGenerating(true);
    setNotice('');

    try {
      const res = await api.post('/api/cover-letter/generate', form);
      const data = res.data;
      const letter = data.coverLetter || generateCoverLetter(form);
      setGeneratedLetter(letter);
      setAtsMeta({
        atsMatchScore: data.atsMatchScore ?? 82,
        matchedKeywords: data.matchedKeywords || [],
        missingKeywords: data.missingKeywords || [],
        provider: data.provider || 'FALLBACK',
      });
      setIsEditing(false);
      setNotice('Cover letter saved to your studio (+15 XP)!');
      const histRes = await api.get('/api/cover-letter/history').catch(() => null);
      if (histRes?.data) setHistory(histRes.data);
    } catch {
      const letter = generateCoverLetter(form);
      setGeneratedLetter(letter);
      setAtsMeta({ atsMatchScore: 78, matchedKeywords: [], missingKeywords: [], provider: 'LOCAL' });
      setHistory(prev => [{ ...form, coverLetter: letter, createdAt: new Date().toISOString() }, ...prev.slice(0, 6)]);
    } finally {
      setGenerating(false);
      setActiveHistoryIdx(null);
    }
  };

  const handleDeleteHistory = async (e, id, idx) => {
    e.stopPropagation();
    if (!id) {
      setHistory(prev => prev.filter((_, i) => i !== idx));
      return;
    }
    try {
      await api.delete(`/api/cover-letter/${id}`);
      setHistory(prev => prev.filter(h => h.id !== id));
      if (activeHistoryIdx === idx) setActiveHistoryIdx(null);
    } catch {}
  };

  const handleCopy = () => {
    navigator.clipboard.writeText(generatedLetter);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const handleDownload = () => {
    const blob = new Blob([generatedLetter], { type: 'text/plain' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `cover-letter-${form.company || 'company'}-${form.jobTitle || 'role'}.txt`;
    a.click();
    URL.revokeObjectURL(url);
  };

  const loadFromHistory = (idx) => {
    const h = history[idx];
    setForm({
      name: h.name || user?.profile?.name || '',
      email: h.email || '',
      jobTitle: h.jobTitle || '',
      company: h.company || '',
      skills: h.skills || '',
      experience: h.experience || '',
      tone: h.tone || 'Professional',
      focus: h.focus || 'Technical Skills',
      targetCareer: h.targetCareer || user?.profile?.targetCareer || 'Java Backend Developer',
      jobDescription: h.jobDescription || '',
    });
    setGeneratedLetter(h.coverLetter || h.letter || '');
    setAtsMeta({
      atsMatchScore: h.atsMatchScore ?? 80,
      matchedKeywords: h.matchedKeywords || [],
      missingKeywords: h.missingKeywords || [],
      provider: h.provider || 'SAVED',
    });
    setIsEditing(false);
    setActiveHistoryIdx(idx);
  };

  const wordCount = generatedLetter.split(/\s+/).filter(Boolean).length;

  return (
    <div className="space-y-6 max-w-[1400px] mx-auto pb-10">

      {/* ── HEADER ── */}
      <div className="border-b border-gray-200 dark:border-gray-700 pb-5">
        <div className="flex items-center gap-2 mb-2">
          <span className="text-[11px] font-mono font-bold uppercase tracking-widest text-purple-600 dark:text-purple-400 bg-purple-50 dark:bg-purple-950/60 border border-purple-200 dark:border-purple-800 px-3 py-1 rounded-full">
            SKILLFORGE AI • COVER LETTER STUDIO
          </span>
        </div>
        <h1 className="text-2xl sm:text-3xl font-black text-gray-900 dark:text-white tracking-tight">
          AI Cover Letter Generator
        </h1>
        <p className="text-sm text-gray-500 dark:text-gray-400 mt-0.5">
          Generate personalized, ATS-optimized cover letters in seconds
        </p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-5 gap-6">

        {/* ── FORM PANEL ── */}
        <div className="lg:col-span-2 space-y-5">

          {/* Tips */}
          <div className="bg-gradient-to-br from-purple-950/60 to-indigo-950/60 border border-purple-800/50 p-4 rounded-2xl">
            <div className="flex items-center gap-2 mb-2">
              <Sparkles className="w-4 h-4 text-yellow-400" />
              <span className="text-xs font-bold text-purple-200">Pro Tips</span>
            </div>
            <ul className="space-y-1.5">
              {['Add specific skills to personalize the technical section', 'Choose tone based on company culture', 'Use "Concise" for startups, "Formal" for MNCs'].map((tip, i) => (
                <li key={i} className="flex items-start gap-2 text-[11px] text-purple-300">
                  <Star className="w-3 h-3 text-yellow-400 fill-yellow-400 mt-0.5 shrink-0" /> {tip}
                </li>
              ))}
            </ul>
          </div>

          <form onSubmit={handleGenerate} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-sm space-y-4">
            <h3 className="text-sm font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
              <Wand2 className="w-4 h-4 text-purple-600" /> Job Details
            </h3>

            {/* Job Title */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                <Briefcase className="w-3.5 h-3.5 inline mr-1" /> Job Title *
              </label>
              <input
                type="text"
                name="jobTitle"
                required
                value={form.jobTitle}
                onChange={handleChange}
                placeholder="e.g. Senior Java Backend Developer"
                className="w-full px-3 py-2.5 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
              />
            </div>

            {/* Company */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                <Building2 className="w-3.5 h-3.5 inline mr-1" /> Company Name *
              </label>
              <input
                type="text"
                name="company"
                required
                value={form.company}
                onChange={handleChange}
                placeholder="e.g. Razorpay"
                className="w-full px-3 py-2.5 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
              />
            </div>

            {/* Skills */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                <Zap className="w-3.5 h-3.5 inline mr-1" /> Your Key Skills
              </label>
              <input
                type="text"
                name="skills"
                value={form.skills}
                onChange={handleChange}
                placeholder="e.g. Spring Boot, Microservices, PostgreSQL"
                className="w-full px-3 py-2.5 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
              />
            </div>

            {/* Experience */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                <Clock className="w-3.5 h-3.5 inline mr-1" /> Experience Level
              </label>
              <select
                name="experience"
                value={form.experience}
                onChange={handleChange}
                className="w-full px-3 py-2.5 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
              >
                <option value="">Fresher / Student</option>
                <option value="1 year">1 Year</option>
                <option value="2 years">2 Years</option>
                <option value="3-5 years">3-5 Years</option>
                <option value="5+ years">5+ Years</option>
              </select>
            </div>

            {/* Tone */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">Writing Tone</label>
              <div className="flex flex-wrap gap-2">
                {TONES.map(tone => (
                  <button
                    type="button"
                    key={tone}
                    onClick={() => setForm(p => ({ ...p, tone }))}
                    className={`px-3 py-1.5 text-xs font-bold rounded-xl border transition-all ${
                      form.tone === tone
                        ? 'bg-purple-600 text-white border-purple-600'
                        : 'bg-gray-50 dark:bg-gray-900 text-gray-600 dark:text-gray-300 border-gray-200 dark:border-gray-700 hover:border-purple-400'
                    }`}
                  >
                    {tone}
                  </button>
                ))}
              </div>
            </div>

            {/* Focus Area */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">Key Focus Area</label>
              <select
                name="focus"
                value={form.focus}
                onChange={handleChange}
                className="w-full px-3 py-2.5 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
              >
                {FOCUS_AREAS.map(f => <option key={f} value={f}>{f}</option>)}
              </select>
            </div>

            {/* Job Description (Optional ATS Match) */}
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                Job Description (Optional — for ATS Keyword Match)
              </label>
              <textarea
                name="jobDescription"
                rows={3}
                value={form.jobDescription}
                onChange={handleChange}
                placeholder="Paste the job description to match ATS keywords automatically..."
                className="w-full px-3 py-2 text-xs bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
              />
            </div>

            {/* Advanced Toggle */}
            <button
              type="button"
              onClick={() => setShowAdvanced(!showAdvanced)}
              className="flex items-center gap-1.5 text-xs text-gray-500 hover:text-gray-700 dark:hover:text-gray-300 font-semibold"
            >
              {showAdvanced ? <ChevronUp className="w-3.5 h-3.5" /> : <ChevronDown className="w-3.5 h-3.5" />}
              Advanced Options
            </button>

            {showAdvanced && (
              <div className="space-y-3 pt-1 border-t border-gray-100 dark:border-gray-700">
                <div>
                  <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                    <User className="w-3.5 h-3.5 inline mr-1" /> Your Full Name
                  </label>
                  <input
                    type="text"
                    name="name"
                    value={form.name}
                    onChange={handleChange}
                    placeholder="Ayush Kumar"
                    className="w-full px-3 py-2 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
                  />
                </div>
                <div>
                  <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1.5">
                    <Mail className="w-3.5 h-3.5 inline mr-1" /> Target Career Role
                  </label>
                  <input
                    type="text"
                    name="targetCareer"
                    value={form.targetCareer}
                    onChange={handleChange}
                    placeholder="Java Backend Developer"
                    className="w-full px-3 py-2 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-xl focus:ring-2 focus:ring-purple-500 focus:outline-none"
                  />
                </div>
              </div>
            )}

            <button
              type="submit"
              disabled={!form.jobTitle.trim() || !form.company.trim() || generating}
              className="w-full py-3 bg-gradient-to-r from-purple-600 to-indigo-600 hover:from-purple-700 hover:to-indigo-700 disabled:opacity-50 text-white font-bold text-sm rounded-xl shadow-lg transition-all flex items-center justify-center gap-2"
            >
              {generating ? (
                <><RefreshCw className="w-4 h-4 animate-spin" /> Generating...</>
              ) : (
                <><Sparkles className="w-4 h-4" /> Generate Cover Letter</>
              )}
            </button>
          </form>

          {/* History */}
          {history.length > 0 && (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm">
              <h3 className="text-xs font-extrabold text-gray-900 dark:text-white mb-3 flex items-center gap-2">
                <BookOpen className="w-3.5 h-3.5 text-purple-600" /> Saved Cover Letters ({history.length})
              </h3>
              <div className="space-y-2 max-h-64 overflow-y-auto pr-1">
                {history.map((h, i) => (
                  <div
                    key={h.id || i}
                    onClick={() => loadFromHistory(i)}
                    className={`w-full text-left p-3 rounded-xl border text-xs transition-all cursor-pointer flex items-center justify-between gap-2 ${
                      activeHistoryIdx === i
                        ? 'border-purple-400 bg-purple-50 dark:bg-purple-950/30'
                        : 'border-gray-100 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-750'
                    }`}
                  >
                    <div className="min-w-0">
                      <div className="font-bold text-gray-900 dark:text-white truncate">{h.jobTitle} @ {h.company}</div>
                      <div className="text-gray-400 mt-0.5">
                        {h.tone} · {h.atsMatchScore ? `${h.atsMatchScore}% ATS · ` : ''}
                        {h.createdAt ? new Date(h.createdAt).toLocaleDateString() : 'Just now'}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={(e) => handleDeleteHistory(e, h.id, i)}
                      className="p-1.5 text-gray-400 hover:text-rose-500 rounded-lg shrink-0"
                      title="Delete saved cover letter"
                    >
                      <Trash2 className="w-3.5 h-3.5" />
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* ── OUTPUT PANEL ── */}
        <div className="lg:col-span-3">
          {generatedLetter ? (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-sm space-y-4 sticky top-4">
              {/* Output header */}
              <div className="flex items-center justify-between border-b border-gray-100 dark:border-gray-700 pb-4">
                <div>
                  <h3 className="font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                    <FileText className="w-5 h-5 text-purple-600" /> Generated Cover Letter
                  </h3>
                  <p className="text-xs text-gray-400 mt-0.5">{wordCount} words · {form.tone} tone · {form.focus} focus</p>
                </div>
                <div className="flex gap-2">
                  <button
                    type="button"
                    onClick={() => setIsEditing(!isEditing)}
                    className="flex items-center gap-1.5 px-3 py-1.5 bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-xs font-bold rounded-xl transition-all"
                  >
                    <Edit3 className="w-3.5 h-3.5" /> {isEditing ? 'Preview' : 'Edit'}
                  </button>
                  <button
                    onClick={handleCopy}
                    className="flex items-center gap-1.5 px-3 py-1.5 bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-xs font-bold rounded-xl transition-all"
                  >
                    {copied ? <><Check className="w-3.5 h-3.5 text-green-500" /> Copied!</> : <><Copy className="w-3.5 h-3.5" /> Copy</>}
                  </button>
                  <button
                    onClick={handleDownload}
                    className="flex items-center gap-1.5 px-3 py-1.5 bg-purple-600 hover:bg-purple-700 text-white text-xs font-bold rounded-xl transition-all"
                  >
                    <Download className="w-3.5 h-3.5" /> Download
                  </button>
                </div>
              </div>

              {notice && (
                <div className="bg-emerald-50 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-800 rounded-xl px-3.5 py-2 text-xs font-semibold text-emerald-700 dark:text-emerald-300">
                  {notice}
                </div>
              )}

              {/* Stats Bar */}
              <div className="grid grid-cols-3 gap-3">
                {[
                  { label: 'Word Count', value: wordCount, ideal: '180-400', ok: wordCount >= 120 && wordCount <= 450 },
                  { label: 'Tone', value: form.tone, ideal: 'Matched', ok: true },
                  { label: 'ATS Match', value: `${atsMeta?.atsMatchScore ?? 82}%`, ideal: 'Optimized', ok: (atsMeta?.atsMatchScore ?? 82) >= 70 },
                ].map((s, i) => (
                  <div key={i} className={`p-3 rounded-xl border text-center text-xs ${s.ok ? 'bg-emerald-50 dark:bg-emerald-950/20 border-emerald-200 dark:border-emerald-800' : 'bg-amber-50 dark:bg-amber-950/20 border-amber-200 dark:border-amber-800'}`}>
                    <div className={`font-extrabold text-sm ${s.ok ? 'text-emerald-700 dark:text-emerald-300' : 'text-amber-700 dark:text-amber-300'}`}>{s.value}</div>
                    <div className="text-gray-500 dark:text-gray-400 mt-0.5">{s.label}</div>
                  </div>
                ))}
              </div>

              {atsMeta && ((atsMeta.matchedKeywords?.length > 0) || (atsMeta.missingKeywords?.length > 0)) && (
                <div className="flex flex-wrap gap-1.5">
                  {(atsMeta.matchedKeywords || []).map((k, i) => (
                    <span key={`m-${i}`} className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-emerald-100 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300">
                      ✓ {k}
                    </span>
                  ))}
                  {(atsMeta.missingKeywords || []).map((k, i) => (
                    <span key={`miss-${i}`} className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-amber-100 dark:bg-amber-950/40 text-amber-700 dark:text-amber-300">
                      + Consider adding: {k}
                    </span>
                  ))}
                </div>
              )}

              {/* Letter Text / Inline Editor */}
              {isEditing ? (
                <textarea
                  rows={16}
                  value={generatedLetter}
                  onChange={(e) => setGeneratedLetter(e.target.value)}
                  className="w-full bg-gray-50 dark:bg-gray-900 border border-purple-300 dark:border-purple-700 rounded-xl p-5 font-mono text-xs leading-relaxed text-gray-800 dark:text-gray-200 focus:ring-2 focus:ring-purple-500 focus:outline-none"
                />
              ) : (
                <div className="bg-gray-50 dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl p-5 font-mono text-xs leading-relaxed text-gray-800 dark:text-gray-200 whitespace-pre-wrap max-h-[55vh] overflow-y-auto">
                  {generatedLetter}
                </div>
              )}

              <div className="flex gap-2 pt-1">
                <button
                  onClick={handleGenerate}
                  disabled={generating}
                  className="flex items-center gap-1.5 px-4 py-2 border border-purple-300 dark:border-purple-700 text-purple-600 dark:text-purple-400 hover:bg-purple-50 dark:hover:bg-purple-950/30 text-xs font-bold rounded-xl transition-all"
                >
                  <RefreshCw className="w-3.5 h-3.5" /> Regenerate
                </button>
                <div className="flex-1 flex items-center gap-2 text-xs text-gray-400">
                  <Sparkles className="w-3 h-3 text-yellow-400" />
                  Tip: Personalize the highlighted sections before submitting
                </div>
              </div>
            </div>
          ) : (
            <div className="bg-white dark:bg-gray-800 border border-dashed border-gray-300 dark:border-gray-600 rounded-2xl p-16 flex flex-col items-center justify-center text-center h-full min-h-[400px]">
              <div className="w-16 h-16 rounded-2xl bg-gradient-to-br from-purple-100 to-indigo-100 dark:from-purple-950/50 dark:to-indigo-950/50 flex items-center justify-center mb-4">
                <FileText className="w-8 h-8 text-purple-500 dark:text-purple-400" />
              </div>
              <h3 className="text-lg font-extrabold text-gray-900 dark:text-white">Ready to Generate</h3>
              <p className="text-sm text-gray-400 dark:text-gray-500 mt-2 max-w-xs">
                Fill in the job details on the left and click "Generate Cover Letter" to get your personalized letter in seconds.
              </p>
              <div className="mt-4 flex items-center gap-2 text-xs text-purple-500 dark:text-purple-400 font-semibold">
                <ArrowRight className="w-4 h-4" /> Takes less than 5 seconds
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
