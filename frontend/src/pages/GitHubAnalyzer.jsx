import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  GitBranch,
  Star,
  Compass,
  CheckCircle,
  AlertTriangle,
  Database,
  ArrowRight,
  FileText,
  Sparkles,
  Code,
  Copy,
  Check,
  BarChart2,
  Award,
  ShieldCheck,
  Cpu,
  Layers,
  Zap,
  Mail,
  UserCheck,
  TrendingUp,
  Clock,
  Flame,
  Search
} from 'lucide-react';

const Github = (props) => (
  <svg
    viewBox="0 0 24 24"
    width="1em"
    height="1em"
    stroke="currentColor"
    strokeWidth="2"
    fill="none"
    strokeLinecap="round"
    strokeLinejoin="round"
    className={props.className}
  >
    <path d="M15 22v-4a4.8 4.8 0 0 0-1-3.5c3 0 6-2 6-5.5.08-1.25-.27-2.48-1-3.5.28-1.15.28-2.35 0-3.5 0 0-1 0-3 1.5-2.64-.5-5.36-.5-8 0C6 2 5 2 5 2c-.3 1.15-.3 2.35 0 3.5A5.403 5.403 0 0 0 4 9c0 3.5 3 5.5 6 5.5-.39.49-.68 1.05-.85 1.65-.17.6-.22 1.23-.15 1.85v4" />
    <path d="M9 18c-4.51 2-5-2-7-2" />
  </svg>
);

export default function GitHubAnalyzer() {
  const [username, setUsername] = useState('');
  const [profile, setProfile] = useState(null);
  const [repos, setRepos] = useState([]);
  const [skills, setSkills] = useState([]);
  const [recruiterAudit, setRecruiterAudit] = useState(null);
  const [persona, setPersona] = useState(null);
  const [activityData, setActivityData] = useState(null);
  
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);
  const [activeTab, setActiveTab] = useState('repos'); // 'repos' | 'heatmap' | 'persona' | 'audit'
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // AI README Generator State
  const [generatingReadmeId, setGeneratingReadmeId] = useState(null);
  const [selectedAiReadme, setSelectedAiReadme] = useState(null);
  const [copiedReadme, setCopiedReadme] = useState(false);

  // AI Code Audit State
  const [auditingRepoId, setAuditingRepoId] = useState(null);
  const [selectedRepoAudit, setSelectedRepoAudit] = useState(null);

  // AI Recruiter Pitch Generator State
  const [pitchRole, setPitchRole] = useState('Full-Stack Engineer');
  const [pitchTone, setPitchTone] = useState('STANDARD');
  const [generatingPitch, setGeneratingPitch] = useState(false);
  const [pitch, setPitch] = useState(null);
  const [copiedPitch, setCopiedPitch] = useState(false);
  const [copiedBio, setCopiedBio] = useState(false);

  useEffect(() => {
    fetchGitHubData();
  }, []);

  const fetchGitHubData = async () => {
    try {
      const pRes = await api.get('/api/github/profile');
      setProfile(pRes.data);
      if (pRes.data) {
        setUsername(pRes.data.username || '');
        const rRes = await api.get('/api/github/repositories');
        setRepos(rRes.data);
        
        try {
          const sRes = await api.get('/api/github/skills');
          setSkills(sRes.data);
        } catch (e) {}

        try {
          const aRes = await api.get('/api/github/recruiter-audit');
          setRecruiterAudit(aRes.data);
        } catch (e) {}

        try {
          const personaRes = await api.get('/api/github/persona');
          setPersona(personaRes.data);
        } catch (e) {}

        try {
          const actRes = await api.get('/api/github/activity-analytics');
          setActivityData(actRes.data);
        } catch (e) {}
      }
    } catch (e) {
      // Profile not connected yet
    } finally {
      setLoading(false);
    }
  };

  const handleConnect = async (e) => {
    e.preventDefault();
    let cleanUsername = username.trim();
    if (!cleanUsername) return;

    if (cleanUsername.includes('github.com/')) {
      cleanUsername = cleanUsername.replace(/^https?:\/\/(www\.)?github\.com\//i, '').replace(/^github\.com\//i, '').split('/')[0].split('?')[0];
    }
    if (cleanUsername.startsWith('@')) {
      cleanUsername = cleanUsername.substring(1);
    }
    setUsername(cleanUsername);

    setSyncing(true);
    setError('');
    setSuccess('');

    try {
      const res = await api.post('/api/github/connect', { username: cleanUsername });
      setProfile(res.data);
      setSuccess('GitHub profile connected! AI Persona generated, multi-language heatmap parsed, and recruiter audit ready! +50 XP!');
      
      await fetchGitHubData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to sync with public GitHub API. Verify username.');
    } finally {
      setSyncing(false);
    }
  };

  const handleGenerateReadme = async (repo) => {
    setGeneratingReadmeId(repo.id);
    setError('');
    try {
      const res = await api.post(`/api/github/repositories/${repo.id}/generate-readme`);
      setSelectedAiReadme({
        repoName: repo.repoName,
        content: res.data.aiReadme
      });
      fetchGitHubData();
    } catch (err) {
      setError('Failed to generate AI README. ' + (err.response?.data?.message || ''));
    } finally {
      setGeneratingReadmeId(null);
    }
  };

  const handleRunCodeAudit = async (repo) => {
    setAuditingRepoId(repo.id);
    setError('');
    try {
      const res = await api.post(`/api/github/repositories/${repo.id}/audit`);
      setSelectedRepoAudit(res.data);
    } catch (err) {
      setError('Failed to run AI Code Audit. ' + (err.response?.data?.message || ''));
    } finally {
      setAuditingRepoId(null);
    }
  };

  const handleGeneratePitch = async (e) => {
    if (e) e.preventDefault();
    setGeneratingPitch(true);
    setError('');
    try {
      const res = await api.post('/api/github/recruiter-pitch', {
        targetRole: pitchRole,
        tone: pitchTone
      });
      setPitch(res.data);
    } catch (err) {
      setError('Failed to generate recruiter email pitch.');
    } finally {
      setGeneratingPitch(false);
    }
  };

  const copyReadmeContent = (content) => {
    navigator.clipboard.writeText(content);
    setCopiedReadme(true);
    setTimeout(() => setCopiedReadme(false), 2000);
  };

  const copyPitchBody = (content) => {
    navigator.clipboard.writeText(content);
    setCopiedPitch(true);
    setTimeout(() => setCopiedPitch(false), 2000);
  };

  const copyBioHeadline = (headline) => {
    navigator.clipboard.writeText(headline);
    setCopiedBio(true);
    setTimeout(() => setCopiedBio(false), 2000);
  };

  const parseLanguagesDist = (distStr) => {
    if (!distStr) return { Java: 40, JavaScript: 35, SQL: 15, HTML: 10 };
    try {
      return JSON.parse(distStr);
    } catch (e) {
      return { Java: 40, JavaScript: 35, SQL: 15, HTML: 10 };
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  const langDist = profile ? parseLanguagesDist(profile.languagesDistribution) : null;

  return (
    <div className="space-y-6">

      {/* Top Banner Navigation & 4 Tabs */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md flex flex-col md:flex-row justify-between items-center gap-4">
        <div>
          <h1 className="text-xl font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
            <Github className="w-6 h-6 text-blue-600" /> GitHub & Coding Profile Analyzer
          </h1>
          <p className="text-xs text-gray-600 dark:text-gray-400 mt-1">
            AI Code Quality Inspection, Developer Persona, Code Audits, Recruiter Email Pitch, and Contribution Analytics.
          </p>
        </div>

        {/* 4 Tab Switcher */}
        <div className="flex flex-wrap bg-gray-100 dark:bg-gray-900 p-1.5 rounded-xl border border-gray-200 dark:border-gray-700 gap-1">
          <button
            onClick={() => setActiveTab('repos')}
            className={`px-3.5 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'repos'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <Database className="w-3.5 h-3.5" /> Repos & AI Audit
          </button>

          <button
            onClick={() => setActiveTab('heatmap')}
            className={`px-3.5 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'heatmap'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <BarChart2 className="w-3.5 h-3.5" /> Tech Stack Heatmap
          </button>

          <button
            onClick={() => setActiveTab('persona')}
            className={`px-3.5 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'persona'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <Award className="w-3.5 h-3.5 text-amber-300" /> AI Persona & Pitch
          </button>

          <button
            onClick={() => setActiveTab('audit')}
            className={`px-3.5 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'audit'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <ShieldCheck className="w-3.5 h-3.5" /> Recruiter & Activity
          </button>
        </div>
      </div>

      {success && (
        <div className="bg-green-50 dark:bg-green-950/20 border-l-4 border-green-500 p-4 rounded-md text-sm text-green-700 dark:text-green-300">
          {success}
        </div>
      )}

      {error && (
        <div className="bg-red-50 dark:bg-red-950/20 border-l-4 border-red-500 p-4 rounded-md text-sm text-red-700 dark:text-red-300">
          {error}
        </div>
      )}

      {/* ==================== TAB 1: REPOSITORIES & AI CODE AUDIT ==================== */}
      {activeTab === 'repos' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          
          {/* Connection & Profile Stats */}
          <div className="lg:col-span-1 space-y-6">
            
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
              <h3 className="text-md font-bold flex items-center gap-2">
                <Github className="w-5 h-5 text-blue-600" /> Connect Public GitHub
              </h3>
              
              <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">
                Sync public repositories, programming languages, and star activity. SkillForge AI translates repository evidence into skill gains.
              </p>

              <form onSubmit={handleConnect} className="space-y-4">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                    GitHub Username or Profile Link
                  </label>
                  <div className="relative">
                    <span className="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-400">@</span>
                    <input
                      type="text"
                      required
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                      placeholder="https://github.com/octocat"
                      className="block w-full pl-8 pr-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-xs"
                    />
                  </div>
                </div>

                <button
                  type="submit"
                  disabled={syncing || !username.trim()}
                  className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white rounded-lg text-xs font-semibold transition-colors flex items-center justify-center gap-2"
                >
                  {syncing ? 'Syncing GitHub Data & Code Quality...' : 'Connect & Sync'}
                </button>
              </form>

              {profile && (
                <div className="border-t pt-4 mt-4 space-y-2.5">
                  <div className="flex justify-between items-center text-xs">
                    <span className="text-gray-500">Linked Account</span>
                    <span className="font-bold text-gray-800 dark:text-white">@{profile.username}</span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-gray-500">Public Repositories</span>
                    <span className="font-bold text-gray-800 dark:text-white">{profile.publicReposCount}</span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-gray-500">Total Stars</span>
                    <span className="font-bold text-gray-800 dark:text-white flex items-center gap-1">
                      <Star className="w-3.5 h-3.5 text-amber-500 fill-amber-500" /> {profile.totalStars}
                    </span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-gray-500">Code Quality Rating</span>
                    <span className="bg-green-100 text-green-700 dark:bg-green-950/40 dark:text-green-300 font-bold px-2 py-0.5 rounded text-[11px]">
                      {profile.codeQualityScore || 80}/100
                    </span>
                  </div>

                  <div className="flex justify-between items-center text-xs">
                    <span className="text-gray-500">Recruiter Readiness</span>
                    <span className="bg-blue-100 text-blue-700 dark:bg-blue-950/40 dark:text-blue-300 font-bold px-2 py-0.5 rounded text-[11px]">
                      {profile.recruiterReadinessScore || 75}%
                    </span>
                  </div>
                </div>
              )}
            </div>

          </div>

          {/* Repositories Grid */}
          <div className="lg:col-span-2 space-y-6">
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
              <div className="flex justify-between items-center border-b pb-3">
                <h3 className="text-md font-bold flex items-center gap-2">
                  <Database className="w-5 h-5 text-blue-600" /> Synced Repositories ({repos.length})
                </h3>
                <span className="text-xs text-gray-500">
                  {repos.length > 0 ? 'Sorted by recent activity' : 'Connect username to sync'}
                </span>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 max-h-[520px] overflow-y-auto pr-1">
                {repos.length > 0 ? (
                  repos.map((repo) => (
                    <div key={repo.id || repo.repoName} className="p-4 border border-gray-200 dark:border-gray-700 rounded-2xl bg-gray-50/50 dark:bg-gray-900/40 flex flex-col justify-between hover:border-blue-300 transition-colors">
                      <div className="space-y-2">
                        <div className="flex justify-between items-start gap-1">
                          <h4 className="text-xs font-bold text-gray-900 dark:text-white truncate max-w-[170px]">
                            {repo.repoName}
                          </h4>
                          <span className="bg-blue-50 dark:bg-blue-950/30 text-blue-700 dark:text-blue-300 text-[9px] font-bold px-2 py-0.5 rounded-md">
                            {repo.languagesList || 'General'}
                          </span>
                        </div>

                        <p className="text-[11px] text-gray-600 dark:text-gray-400 line-clamp-2 leading-relaxed">
                          {repo.description || 'No public repository description available.'}
                        </p>

                        <div className="flex items-center gap-2 text-[10px]">
                          <span className={`px-2 py-0.5 rounded font-bold ${
                            repo.codeQualityScore >= 80 ? 'bg-green-100 text-green-700 dark:bg-green-950/40 dark:text-green-300' :
                            'bg-amber-100 text-amber-700 dark:bg-amber-950/40 dark:text-amber-300'
                          }`}>
                            Quality: {repo.codeQualityScore || 75}/100
                          </span>

                          <span className={`px-2 py-0.5 rounded font-medium ${
                            repo.readmePresent ? 'bg-blue-50 text-blue-700 dark:bg-blue-950/30 dark:text-blue-300' : 'bg-gray-100 text-gray-600 dark:bg-gray-800 dark:text-gray-400'
                          }`}>
                            {repo.readmePresent ? 'README Available' : 'No README'}
                          </span>
                        </div>
                      </div>

                      <div className="flex flex-col gap-2 mt-4 border-t pt-2.5 border-gray-200 dark:border-gray-700">
                        <div className="flex justify-between items-center text-xs text-gray-500">
                          <div className="flex items-center gap-2">
                            <span className="flex items-center gap-0.5"><Star className="w-3 h-3 text-amber-500" /> {repo.starsCount}</span>
                            <span className="flex items-center gap-0.5"><GitBranch className="w-3 h-3 text-blue-500" /> {repo.forksCount}</span>
                          </div>

                          <a
                            href={repo.htmlUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="text-[10px] text-gray-600 hover:text-blue-600 dark:text-gray-400 font-semibold flex items-center gap-0.5"
                          >
                            GitHub <ArrowRight className="w-3 h-3" />
                          </a>
                        </div>

                        {/* Action Buttons: AI README + AI Code Audit */}
                        <div className="grid grid-cols-2 gap-2 pt-1">
                          <button
                            onClick={() => handleGenerateReadme(repo)}
                            disabled={generatingReadmeId === repo.id}
                            className="w-full py-1.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white text-[10px] font-bold rounded-lg transition-colors flex items-center justify-center gap-1"
                          >
                            <Sparkles className="w-3 h-3" />
                            {generatingReadmeId === repo.id ? 'Generating...' : 'AI README'}
                          </button>

                          <button
                            onClick={() => handleRunCodeAudit(repo)}
                            disabled={auditingRepoId === repo.id}
                            className="w-full py-1.5 bg-indigo-600 hover:bg-indigo-700 disabled:bg-indigo-400 text-white text-[10px] font-bold rounded-lg transition-colors flex items-center justify-center gap-1"
                          >
                            <Search className="w-3 h-3" />
                            {auditingRepoId === repo.id ? 'Auditing...' : 'AI Code Audit'}
                          </button>
                        </div>
                      </div>
                    </div>
                  ))
                ) : (
                  <div className="md:col-span-2 text-center py-20 text-sm text-gray-500">
                    <Github className="w-12 h-12 text-gray-300 dark:text-gray-600 mx-auto mb-3" />
                    No repositories synced. Connect your GitHub username to start.
                  </div>
                )}
              </div>

            </div>
          </div>

        </div>
      )}

      {/* AI README Output Modal */}
      {selectedAiReadme && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl max-w-2xl w-full p-6 space-y-4 shadow-2xl max-h-[85vh] flex flex-col">
            <div className="flex justify-between items-center border-b pb-3">
              <h3 className="text-md font-bold text-gray-900 dark:text-white flex items-center gap-2">
                <Sparkles className="w-5 h-5 text-blue-600" /> AI Generated README for {selectedAiReadme.repoName}
              </h3>
              <button
                onClick={() => setSelectedAiReadme(null)}
                className="text-gray-400 hover:text-gray-600 dark:hover:text-white font-bold text-sm"
              >
                ✕
              </button>
            </div>

            <div className="flex-1 overflow-y-auto bg-gray-900 text-gray-200 p-4 rounded-xl text-xs font-mono whitespace-pre-wrap leading-relaxed">
              {selectedAiReadme.content}
            </div>

            <div className="flex justify-between items-center pt-2">
              <span className="text-xs text-gray-500">Copy markdown into your repository's README.md file</span>
              <button
                onClick={() => copyReadmeContent(selectedAiReadme.content)}
                className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold rounded-xl flex items-center gap-1.5 transition-colors"
              >
                {copiedReadme ? <Check className="w-4 h-4 text-green-300" /> : <Copy className="w-4 h-4" />}
                {copiedReadme ? 'Copied Markdown!' : 'Copy Markdown'}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* AI Code Audit Modal */}
      {selectedRepoAudit && (
        <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl max-w-xl w-full p-6 space-y-5 shadow-2xl max-h-[85vh] flex flex-col">
            <div className="flex justify-between items-center border-b pb-3">
              <h3 className="text-md font-bold text-gray-900 dark:text-white flex items-center gap-2">
                <Search className="w-5 h-5 text-indigo-600" /> AI Code Audit: {selectedRepoAudit.repoName}
              </h3>
              <button
                onClick={() => setSelectedRepoAudit(null)}
                className="text-gray-400 hover:text-gray-600 dark:hover:text-white font-bold text-sm"
              >
                ✕
              </button>
            </div>

            <div className="flex-1 overflow-y-auto space-y-4 text-xs">
              <div className="flex justify-between items-center bg-indigo-50 dark:bg-indigo-950/30 p-3 rounded-xl border border-indigo-200 dark:border-indigo-900">
                <div>
                  <span className="text-gray-500 block">Primary Stack</span>
                  <span className="font-bold text-indigo-900 dark:text-indigo-200">{selectedRepoAudit.language}</span>
                </div>
                <div>
                  <span className="text-gray-500 block">Health Rating</span>
                  <span className="font-extrabold text-green-600 text-sm">{selectedRepoAudit.qualityScore}/100 ({selectedRepoAudit.auditStatus})</span>
                </div>
              </div>

              <div className="space-y-2">
                <h4 className="font-bold text-gray-900 dark:text-white flex items-center gap-1.5">
                  <ShieldCheck className="w-4 h-4 text-green-500" /> Security & Architectural Checklist
                </h4>
                <div className="bg-gray-50 dark:bg-gray-900 p-3 rounded-xl border space-y-1.5">
                  {selectedRepoAudit.auditChecklist && selectedRepoAudit.auditChecklist.map((c, i) => (
                    <div key={i} className="flex items-start gap-2 text-gray-700 dark:text-gray-300">
                      <CheckCircle className="w-3.5 h-3.5 text-green-500 shrink-0 mt-0.5" />
                      <span>{c}</span>
                    </div>
                  ))}
                </div>
              </div>

              <div className="space-y-2">
                <h4 className="font-bold text-gray-900 dark:text-white flex items-center gap-1.5">
                  <Sparkles className="w-4 h-4 text-indigo-500" /> Refactoring & Quality Recommendations
                </h4>
                <div className="bg-gray-50 dark:bg-gray-900 p-3 rounded-xl border space-y-1.5">
                  {selectedRepoAudit.recommendations && selectedRepoAudit.recommendations.map((r, i) => (
                    <div key={i} className="flex items-start gap-2 text-gray-700 dark:text-gray-300">
                      <span className="text-indigo-600 font-bold">•</span>
                      <span>{r}</span>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <button
              onClick={() => setSelectedRepoAudit(null)}
              className="w-full py-2 bg-indigo-600 hover:bg-indigo-700 text-white font-bold rounded-xl text-xs transition-colors"
            >
              Close Audit Report
            </button>
          </div>
        </div>
      )}

      {/* ==================== TAB 2: TECH STACK HEATMAP ==================== */}
      {activeTab === 'heatmap' && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
          <div className="space-y-1 border-b pb-4">
            <h2 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <BarChart2 className="w-5 h-5 text-blue-600" /> Programming Language & Tech Stack Distribution
            </h2>
            <p className="text-xs text-gray-500">
              Visual breakdown of language distribution extracted from your public GitHub code repositories.
            </p>
          </div>

          {langDist ? (
            <div className="space-y-6">
              
              {/* Language Distribution Progress Bars */}
              <div className="space-y-4">
                {Object.entries(langDist).map(([lang, pct], idx) => (
                  <div key={idx} className="space-y-1.5">
                    <div className="flex justify-between text-xs font-bold">
                      <span className="text-gray-800 dark:text-white flex items-center gap-2">
                        <Code className="w-4 h-4 text-blue-600" /> {lang}
                      </span>
                      <span className="text-blue-600">{pct}% Coverage</span>
                    </div>
                    <div className="w-full bg-gray-100 dark:bg-gray-700 h-3 rounded-full overflow-hidden">
                      <div
                        className="bg-gradient-to-r from-blue-600 to-indigo-600 h-full transition-all duration-700"
                        style={{ width: `${pct}%` }}
                      ></div>
                    </div>
                  </div>
                ))}
              </div>

              {/* Verified Skill Evidence List */}
              <div className="space-y-3 border-t pt-4">
                <h3 className="text-sm font-bold text-gray-900 dark:text-white flex items-center gap-2">
                  <ShieldCheck className="w-4 h-4 text-green-500" /> Auto-Synced Skill Evidence Gains
                </h3>

                <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                  {skills.length > 0 ? (
                    skills.map((s, idx) => (
                      <div key={idx} className="bg-green-50/50 dark:bg-green-950/20 border border-green-200 dark:border-green-900 p-3.5 rounded-xl space-y-1">
                        <div className="flex justify-between items-center">
                          <span className="text-xs font-bold text-green-900 dark:text-green-300">{s.skillName}</span>
                          <span className="text-[10px] font-extrabold bg-green-200 dark:bg-green-900 text-green-800 dark:text-green-200 px-2 py-0.5 rounded">
                            {s.proficiency}
                          </span>
                        </div>
                        <p className="text-[10px] text-green-700 dark:text-green-400">
                          Confidence: {s.confidenceScore}% • Verified via GitHub
                        </p>
                      </div>
                    ))
                  ) : (
                    <div className="md:col-span-3 text-xs text-gray-500 italic text-center py-4">
                      Connect your GitHub account to sync verified skill proficiency gains.
                    </div>
                  )}
                </div>
              </div>

            </div>
          ) : (
            <div className="text-center py-12 text-sm text-gray-500">
              No GitHub profile connected yet. Connect your username in the first tab to render your tech stack heatmap.
            </div>
          )}
        </div>
      )}

      {/* ==================== TAB 3: AI PERSONA & RECRUITER PITCH ==================== */}
      {activeTab === 'persona' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          
          {/* AI Developer Persona Card */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-5">
            <div className="flex justify-between items-center border-b pb-3">
              <h3 className="text-md font-bold text-gray-900 dark:text-white flex items-center gap-2">
                <Award className="w-5 h-5 text-amber-500" /> AI Developer Persona
              </h3>
              {persona && (
                <span className="bg-amber-100 text-amber-800 dark:bg-amber-950/40 dark:text-amber-300 text-[10px] font-extrabold px-2.5 py-0.5 rounded-full">
                  {persona.tier || 'PORTFOLIO_VERIFIED'}
                </span>
              )}
            </div>

            {persona ? (
              <div className="space-y-4">
                <div className="bg-gradient-to-r from-amber-50 to-orange-50 dark:from-amber-950/20 dark:to-orange-950/20 p-4 rounded-xl border border-amber-200 dark:border-amber-900 space-y-2">
                  <div className="flex items-center gap-2">
                    <Zap className="w-5 h-5 text-amber-600" />
                    <h4 className="text-sm font-extrabold text-amber-950 dark:text-amber-200">
                      {persona.personaTitle}
                    </h4>
                  </div>
                  <p className="text-xs text-amber-900 dark:text-amber-300 font-mono bg-white/70 dark:bg-gray-900/60 p-2.5 rounded-lg border border-amber-200/60 dark:border-amber-900/60">
                    "{persona.bioHeadline}"
                  </p>
                  <div className="flex justify-end pt-1">
                    <button
                      onClick={() => copyBioHeadline(persona.bioHeadline)}
                      className="text-[10px] font-bold text-amber-700 hover:text-amber-900 dark:text-amber-300 flex items-center gap-1"
                    >
                      {copiedBio ? <Check className="w-3 h-3 text-green-600" /> : <Copy className="w-3 h-3" />}
                      {copiedBio ? 'Copied Bio!' : 'Copy Bio Headline'}
                    </button>
                  </div>
                </div>

                <div className="space-y-2">
                  <h4 className="text-xs font-bold text-gray-900 dark:text-white">
                    Signature Portfolio Strengths
                  </h4>
                  <div className="space-y-2">
                    {persona.signatureStrengths && persona.signatureStrengths.map((s, i) => (
                      <div key={i} className="p-3 bg-gray-50 dark:bg-gray-900 rounded-xl border border-gray-200 dark:border-gray-700 text-xs text-gray-700 dark:text-gray-300 flex items-start gap-2">
                        <CheckCircle className="w-3.5 h-3.5 text-blue-500 shrink-0 mt-0.5" />
                        <span>{s}</span>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            ) : (
              <div className="text-center py-12 text-sm text-gray-500">
                Connect your GitHub profile to generate your AI Developer Persona.
              </div>
            )}
          </div>

          {/* 1-Click Recruiter Email Pitch Generator */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-5">
            <div className="border-b pb-3">
              <h3 className="text-md font-bold text-gray-900 dark:text-white flex items-center gap-2">
                <Mail className="w-5 h-5 text-blue-600" /> Recruiter Outreach Pitch Generator
              </h3>
              <p className="text-xs text-gray-500 mt-0.5">
                Generate high-converting cold email pitches referencing your top GitHub code repositories.
              </p>
            </div>

            <form onSubmit={handleGeneratePitch} className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                    Target Role
                  </label>
                  <input
                    type="text"
                    value={pitchRole}
                    onChange={(e) => setPitchRole(e.target.value)}
                    placeholder="Full-Stack Engineer"
                    className="block w-full px-3 py-2 border rounded-lg text-xs dark:bg-gray-700"
                  />
                </div>

                <div>
                  <label className="block text-xs font-semibold text-gray-700 dark:text-gray-300 mb-1">
                    Pitch Tone
                  </label>
                  <select
                    value={pitchTone}
                    onChange={(e) => setPitchTone(e.target.value)}
                    className="block w-full px-3 py-2 border rounded-lg text-xs dark:bg-gray-700"
                  >
                    <option value="STANDARD">Standard Recruiter</option>
                    <option value="FOUNDER">Startup Founder / CTO</option>
                  </select>
                </div>
              </div>

              <button
                type="submit"
                disabled={generatingPitch || !profile}
                className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white rounded-lg text-xs font-bold flex items-center justify-center gap-2 transition-colors"
              >
                {generatingPitch ? 'Generating Recruiter Pitch...' : 'Generate 1-Click Recruiter Pitch'}
              </button>
            </form>

            {pitch && (
              <div className="space-y-3 border-t pt-4">
                <div className="bg-gray-900 text-gray-200 p-4 rounded-xl text-xs space-y-2 font-mono">
                  <div className="text-blue-400 font-bold border-b border-gray-800 pb-2">
                    Subject: {pitch.subject}
                  </div>
                  <div className="whitespace-pre-wrap leading-relaxed max-h-48 overflow-y-auto">
                    {pitch.body}
                  </div>
                </div>

                <div className="flex justify-end">
                  <button
                    onClick={() => copyPitchBody(pitch.body)}
                    className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold rounded-lg flex items-center gap-1.5 transition-colors"
                  >
                    {copiedPitch ? <Check className="w-3.5 h-3.5 text-green-300" /> : <Copy className="w-3.5 h-3.5" />}
                    {copiedPitch ? 'Copied Pitch!' : 'Copy Email Pitch'}
                  </button>
                </div>
              </div>
            )}
          </div>

        </div>
      )}

      {/* ==================== TAB 4: RECRUITER AUDIT & ACTIVITY ANALYTICS ==================== */}
      {activeTab === 'audit' && (
        <div className="space-y-6">

          {/* Activity & Commit Analytics Row */}
          {activityData && (
            <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex items-center gap-3">
                <div className="p-3 bg-blue-50 dark:bg-blue-950/40 text-blue-600 rounded-xl">
                  <TrendingUp className="w-5 h-5" />
                </div>
                <div>
                  <span className="text-[10px] text-gray-500 uppercase font-bold block">Commit Consistency</span>
                  <span className="text-lg font-extrabold text-gray-900 dark:text-white">{activityData.consistencyScore}%</span>
                </div>
              </div>

              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex items-center gap-3">
                <div className="p-3 bg-amber-50 dark:bg-amber-950/40 text-amber-600 rounded-xl">
                  <Flame className="w-5 h-5" />
                </div>
                <div>
                  <span className="text-[10px] text-gray-500 uppercase font-bold block">Active Commit Streak</span>
                  <span className="text-lg font-extrabold text-gray-900 dark:text-white">{activityData.currentStreakDays} Days</span>
                </div>
              </div>

              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex items-center gap-3">
                <div className="p-3 bg-indigo-50 dark:bg-indigo-950/40 text-indigo-600 rounded-xl">
                  <Clock className="w-5 h-5" />
                </div>
                <div>
                  <span className="text-[10px] text-gray-500 uppercase font-bold block">Peak Coding Pattern</span>
                  <span className="text-xs font-bold text-gray-900 dark:text-white">{activityData.peakCodingTime}</span>
                </div>
              </div>

              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex items-center gap-3">
                <div className="p-3 bg-green-50 dark:bg-green-950/40 text-green-600 rounded-xl">
                  <CheckCircle className="w-5 h-5" />
                </div>
                <div>
                  <span className="text-[10px] text-gray-500 uppercase font-bold block">Total Annual Commits</span>
                  <span className="text-lg font-extrabold text-gray-900 dark:text-white">{activityData.totalContributionsThisYear}</span>
                </div>
              </div>
            </div>
          )}

          {/* Recruiter Audit Section */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
            <div className="space-y-1 border-b pb-4">
              <h2 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
                <ShieldCheck className="w-5 h-5 text-blue-600" /> GitHub Recruiter Readiness Audit
              </h2>
              <p className="text-xs text-gray-500">
                Comprehensive evaluation of your GitHub portfolio's appeal to technical recruiters and engineering managers.
              </p>
            </div>

            {recruiterAudit ? (
              <div className="space-y-6">
                
                {/* Readiness Score Banner */}
                <div className="bg-gradient-to-r from-blue-50 to-indigo-50 dark:from-blue-950/30 dark:to-indigo-950/30 border border-blue-200 dark:border-blue-900 p-5 rounded-2xl flex flex-col sm:flex-row justify-between items-center gap-4">
                  <div>
                    <h3 className="text-md font-extrabold text-blue-900 dark:text-blue-200">
                      Employer Appeal Index: {recruiterAudit.recruiterReadinessScore}%
                    </h3>
                    <p className="text-xs text-blue-800 dark:text-blue-300 mt-1">
                      Based on repository density, descriptions, language diversity, and community stars.
                    </p>
                  </div>

                  <div className="bg-blue-600 text-white px-4 py-2 rounded-xl text-sm font-extrabold shadow-sm shrink-0">
                    {recruiterAudit.recruiterReadinessScore >= 80 ? 'Highly Employer Ready' : 'Good Portfolio Foundation'}
                  </div>
                </div>

                {/* Audit Checklist */}
                <div className="space-y-3">
                  <h3 className="text-sm font-bold text-gray-900 dark:text-white">
                    Employer Checklist Verification
                  </h3>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                    {recruiterAudit.checklist && recruiterAudit.checklist.map((item, idx) => (
                      <div key={idx} className="p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900/50 flex justify-between items-center">
                        <div className="flex items-center gap-2">
                          <CheckCircle className={`w-4 h-4 ${item.passed ? 'text-green-500' : 'text-amber-500'}`} />
                          <span className="text-xs font-bold text-gray-800 dark:text-white">{item.name}</span>
                        </div>
                        <span className="text-xs font-extrabold text-blue-600">{item.score}</span>
                      </div>
                    ))}
                  </div>
                </div>

                {/* Actionable Recommendations */}
                <div className="space-y-3 border-t pt-4">
                  <h3 className="text-sm font-bold text-gray-900 dark:text-white flex items-center gap-2">
                    <Sparkles className="w-4 h-4 text-blue-500" /> AI Recommendations to Boost Recruiter Score
                  </h3>

                  <div className="bg-gray-50 dark:bg-gray-900 p-4 rounded-xl border border-gray-200 dark:border-gray-700 space-y-2 text-xs leading-relaxed text-gray-700 dark:text-gray-300">
                    {recruiterAudit.recommendations && recruiterAudit.recommendations.map((tip, idx) => (
                      <div key={idx} className="flex items-start gap-2">
                        <span className="text-blue-600 font-bold">•</span>
                        <span>{tip}</span>
                      </div>
                    ))}
                  </div>
                </div>

              </div>
            ) : (
              <div className="text-center py-12 text-sm text-gray-500">
                Connect your GitHub account to generate your recruiter readiness audit.
              </div>
            )}
          </div>

        </div>
      )}

    </div>
  );
}
