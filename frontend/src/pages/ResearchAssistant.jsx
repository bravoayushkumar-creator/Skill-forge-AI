import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  BookMarked,
  Upload,
  Sparkles,
  Trash2,
  Bookmark,
  FileText,
  Search,
  CheckCircle2,
  Lightbulb,
  BookOpen,
  Award,
  TrendingUp,
  RefreshCw,
  Eye,
  GitCompare,
  Download,
  Copy,
  Check,
  ExternalLink,
  Calendar,
  Compass,
  RotateCw,
  Quote,
  ClipboardPaste
} from 'lucide-react';

const SUGGESTED_QUESTIONS = [
  'What core problem does this paper solve?',
  'What dataset, benchmarks, or metrics were used?',
  'What are the key limitations or future research gaps?',
  'How can the methodology be applied in industry projects?'
];

const PAPER_SECTIONS = ['Abstract', 'Introduction', 'Related Work', 'Methodology', 'Experiments & Results', 'Conclusion'];

export default function ResearchAssistant() {
  const [papers, setPapers] = useState([]);
  const [researchProfile, setResearchProfile] = useState(null);
  const [uploadMode, setUploadMode] = useState('PDF'); // 'PDF' | 'TEXT'
  const [selectedFile, setSelectedFile] = useState(null);
  const [pasteTitle, setPasteTitle] = useState('');
  const [pasteText, setPasteText] = useState('');

  // Library search & external paper finder
  const [libraryQuery, setLibraryQuery] = useState('');
  const [searchResults, setSearchResults] = useState(null);
  const [searching, setSearching] = useState(false);
  const [scholarTopic, setScholarTopic] = useState('');

  const [activePaper, setActivePaper] = useState(null);
  const [activeAnalysis, setActiveAnalysis] = useState(null);
  const [activeTab, setActiveTab] = useState('OVERVIEW');

  // Interactive Sub-Features State
  const [notes, setNotes] = useState([]);
  const [newNote, setNewNote] = useState('');
  const [insights, setInsights] = useState([]);
  const [newInsightType, setNewInsightType] = useState('KEY_FINDING');
  const [newInsightText, setNewInsightText] = useState('');

  const [bookmarks, setBookmarks] = useState([]);
  const [bmSection, setBmSection] = useState('Methodology');
  const [bmSnippet, setBmSnippet] = useState('');
  const [bmNote, setBmNote] = useState('');

  const [readingProgress, setReadingProgress] = useState({ progressPercent: 0, lastReadSection: 'Abstract' });

  const [questions, setQuestions] = useState([]);
  const [newQuestion, setNewQuestion] = useState('');
  const [askingQuestion, setAskingQuestion] = useState(false);

  const [flashcards, setFlashcards] = useState([]);
  const [generatingFlashcards, setGeneratingFlashcards] = useState(false);
  const [activeCardIndex, setActiveCardIndex] = useState(0);
  const [showCardAnswer, setShowCardAnswer] = useState(false);

  const [knowledgeCheck, setKnowledgeCheck] = useState([]);
  const [userAnswers, setUserAnswers] = useState({});
  const [quizSubmitted, setQuizSubmitted] = useState(false);

  const [comparePaperId, setComparePaperId] = useState('');
  const [comparisonResult, setComparisonResult] = useState(null);

  const [selectedText, setSelectedText] = useState('');
  const [explanationMode, setExplanationMode] = useState('SIMPLE');
  const [explanationResult, setExplanationResult] = useState(null);

  const [careerRelevance, setCareerRelevance] = useState(null);
  const [studyPlan, setStudyPlan] = useState(null);
  const [citations, setCitations] = useState(null);
  const [copiedFormat, setCopiedFormat] = useState('');

  const [uploading, setUploading] = useState(false);
  const [analyzing, setAnalyzing] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    fetchPapersAndProfile();
  }, []);

  const fetchPapersAndProfile = async () => {
    try {
      const [pRes, profRes] = await Promise.allSettled([
        api.get('/api/research'),
        api.get('/api/research/profile'),
      ]);
      if (pRes.status === 'fulfilled') setPapers(pRes.value.data || []);
      if (profRes.status === 'fulfilled') {
        setResearchProfile(profRes.value.data);
        if (profRes.value.data?.targetCareer) {
          setScholarTopic((t) => t || profRes.value.data.targetCareer);
        }
      }
    } catch {
      setError('Failed to fetch research papers.');
    } finally {
      setLoading(false);
    }
  };

  const handleFileChange = (e) => {
    setSelectedFile(e.target.files[0]);
    setError('');
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!selectedFile) return;

    setUploading(true);
    setError('');
    setSuccess('');

    const formData = new FormData();
    formData.append('file', selectedFile);

    try {
      const res = await api.post('/api/research/upload', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });

      setSuccess('Research paper uploaded successfully! +10 XP awarded.');
      setSelectedFile(null);
      await fetchPapersAndProfile();
      viewPaperDetails(res.data.id);
    } catch (err) {
      setError(err.response?.data?.message || 'Paper upload failed. Support limit: PDF, max 10MB.');
    } finally {
      setUploading(false);
    }
  };

  const handleImportText = async (e) => {
    e.preventDefault();
    if (!pasteText.trim()) return;
    setUploading(true);
    setError('');
    setSuccess('');

    try {
      const res = await api.post('/api/research/import-text', {
        title: pasteTitle.trim() || 'Research Excerpt',
        text: pasteText.trim(),
      });
      setSuccess('Research text imported! +10 XP awarded.');
      setPasteTitle('');
      setPasteText('');
      await fetchPapersAndProfile();
      viewPaperDetails(res.data.id);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to import research text.');
    } finally {
      setUploading(false);
    }
  };

  const handleSearchLibrary = async (e) => {
    e.preventDefault();
    if (!libraryQuery.trim()) {
      setSearchResults(null);
      return;
    }
    setSearching(true);
    try {
      const res = await api.get(`/api/research/search?query=${encodeURIComponent(libraryQuery.trim())}`);
      setSearchResults(res.data || []);
    } catch {
      setError('Smart search failed.');
    } finally {
      setSearching(false);
    }
  };

  const viewPaperDetails = async (id) => {
    setLoading(true);
    setError('');
    setActivePaper(null);
    setActiveAnalysis(null);
    setCareerRelevance(null);
    setStudyPlan(null);
    setCitations(null);
    setKnowledgeCheck([]);
    setQuizSubmitted(false);
    setComparisonResult(null);
    setExplanationResult(null);

    try {
      const res = await api.get(`/api/research/${id}`);
      setActivePaper(res.data.paper);
      setActiveAnalysis(res.data.analysis);

      const [nRes, iRes, qRes, fRes, bRes, rpRes] = await Promise.all([
        api.get(`/api/research/${id}/notes`).catch(() => ({ data: [] })),
        api.get(`/api/research/${id}/insights`).catch(() => ({ data: [] })),
        api.get(`/api/research/${id}/questions`).catch(() => ({ data: [] })),
        api.get(`/api/research/${id}/flashcards`).catch(() => ({ data: [] })),
        api.get(`/api/research/${id}/bookmarks`).catch(() => ({ data: [] })),
        api.get(`/api/research/${id}/reading-progress`).catch(() => ({ data: null })),
      ]);

      setNotes(nRes.data || []);
      setInsights(iRes.data || []);
      setQuestions(qRes.data || []);
      setFlashcards(fRes.data || []);
      setBookmarks(bRes.data || []);
      setActiveCardIndex(0);
      setShowCardAnswer(false);
      if (rpRes.data) {
        setReadingProgress({
          progressPercent: rpRes.data.progressPercent ?? 0,
          lastReadSection: rpRes.data.lastReadSection || 'Abstract',
        });
      } else {
        setReadingProgress({ progressPercent: 0, lastReadSection: 'Abstract' });
      }
    } catch {
      setError('Failed to load research paper details.');
    } finally {
      setLoading(false);
    }
  };

  const handleAnalyze = async (id) => {
    setAnalyzing(true);
    setError('');
    setSuccess('');

    try {
      const res = await api.post(`/api/research/${id}/analyze`);
      setSuccess('Research paper analyzed successfully! +50 XP awarded.');
      setActiveAnalysis(res.data);
      setPapers(papers.map(p => p.id === id ? { ...p, status: 'COMPLETED' } : p));
      if (activePaper) {
        setActivePaper({ ...activePaper, status: 'COMPLETED' });
      }
      fetchPapersAndProfile();
    } catch {
      setError('AI Research analysis failed.');
    } finally {
      setAnalyzing(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this research paper?')) return;
    try {
      await api.delete(`/api/research/${id}`);
      setPapers(papers.filter(p => p.id !== id));
      if (activePaper?.id === id) {
        setActivePaper(null);
        setActiveAnalysis(null);
      }
      setSuccess('Research paper deleted.');
      fetchPapersAndProfile();
    } catch {
      setError('Deletion failed.');
    }
  };

  const handleUpdateProgress = async (pct, section) => {
    if (!activePaper) return;
    const nextPct = pct !== undefined ? pct : readingProgress.progressPercent;
    const nextSec = section !== undefined ? section : readingProgress.lastReadSection;
    setReadingProgress({ progressPercent: nextPct, lastReadSection: nextSec });
    try {
      await api.put(`/api/research/${activePaper.id}/reading-progress`, {
        progressPercent: nextPct,
        lastReadSection: nextSec,
      });
    } catch {}
  };

  // Sub-feature Handlers
  const handleAddNote = async (e) => {
    e.preventDefault();
    if (!newNote.trim() || !activePaper) return;
    try {
      const res = await api.post(`/api/research/${activePaper.id}/notes`, { content: newNote });
      setNotes([res.data, ...notes]);
      setNewNote('');
      setSuccess('Research note saved.');
      fetchPapersAndProfile();
    } catch {
      setError('Failed to save note.');
    }
  };

  const handleDeleteNote = async (noteId) => {
    try {
      await api.delete(`/api/research/notes/${noteId}`);
      setNotes(notes.filter(n => n.id !== noteId));
    } catch {}
  };

  const handleSaveInsight = async (e, customType, customContent) => {
    if (e) e.preventDefault();
    const content = (customContent || newInsightText).trim();
    if (!content || !activePaper) return;
    try {
      const res = await api.post(`/api/research/${activePaper.id}/insights`, {
        insightType: customType || newInsightType,
        content,
      });
      setInsights([res.data, ...insights]);
      if (!customContent) setNewInsightText('');
      setSuccess('Key insight pinned to paper!');
      fetchPapersAndProfile();
    } catch {
      setError('Failed to save insight.');
    }
  };

  const handleDeleteInsight = async (insightId) => {
    try {
      await api.delete(`/api/research/insights/${insightId}`);
      setInsights(insights.filter(i => i.id !== insightId));
    } catch {}
  };

  const handleAddBookmark = async (e) => {
    e.preventDefault();
    if (!bmSnippet.trim() || !activePaper) return;
    try {
      const res = await api.post(`/api/research/${activePaper.id}/bookmarks`, {
        sectionName: bmSection,
        paragraphSnippet: bmSnippet.trim(),
        noteText: bmNote.trim(),
      });
      setBookmarks([res.data, ...bookmarks]);
      setBmSnippet('');
      setBmNote('');
      setSuccess('Section bookmark saved!');
    } catch {
      setError('Failed to save bookmark.');
    }
  };

  const handleDeleteBookmark = async (bookmarkId) => {
    try {
      await api.delete(`/api/research/bookmarks/${bookmarkId}`);
      setBookmarks(bookmarks.filter(b => b.id !== bookmarkId));
    } catch {}
  };

  const handleAskQuestion = async (e, customQ) => {
    if (e) e.preventDefault();
    const qText = (customQ || newQuestion).trim();
    if (!qText || !activePaper) return;
    setAskingQuestion(true);
    try {
      const res = await api.post(`/api/research/${activePaper.id}/questions`, { question: qText });
      setQuestions([res.data, ...questions]);
      if (!customQ) setNewQuestion('');
      fetchPapersAndProfile();
    } catch {
      setError('Failed to process paper Q&A.');
    } finally {
      setAskingQuestion(false);
    }
  };

  const handleGenerateFlashcards = async () => {
    if (!activePaper) return;
    setGeneratingFlashcards(true);
    try {
      const res = await api.post(`/api/research/${activePaper.id}/flashcards`);
      setFlashcards(res.data || []);
      setActiveCardIndex(0);
      setShowCardAnswer(false);
      setSuccess('Flashcards generated from paper content.');
    } catch {
      setError('Failed to generate flashcards.');
    } finally {
      setGeneratingFlashcards(false);
    }
  };

  const handleReviewFlashcard = async (cardId, understood) => {
    try {
      const res = await api.put(`/api/research/flashcards/${cardId}/review`, { understood });
      setFlashcards(prev => prev.map(c => c.id === cardId ? res.data : c));
      if (activeCardIndex < flashcards.length - 1) {
        setActiveCardIndex(activeCardIndex + 1);
        setShowCardAnswer(false);
      }
    } catch {}
  };

  const handleLoadKnowledgeCheck = async () => {
    if (!activePaper) return;
    try {
      const res = await api.get(`/api/research/${activePaper.id}/knowledge-check`);
      setKnowledgeCheck(res.data || []);
      setUserAnswers({});
      setQuizSubmitted(false);
    } catch {
      setError('Failed to load knowledge check.');
    }
  };

  const handleLoadCareerAndPlan = async (paperId) => {
    try {
      const [crRes, spRes] = await Promise.all([
        api.get(`/api/research/${paperId}/career-relevance`),
        api.get(`/api/research/${paperId}/study-plan`),
      ]);
      setCareerRelevance(crRes.data);
      setStudyPlan(spRes.data);
    } catch {}
  };

  const handleLoadCitations = async (paperId) => {
    try {
      const res = await api.get(`/api/research/${paperId}/citations`);
      setCitations(res.data);
    } catch {}
  };

  const handleCopyCitation = (key, text) => {
    navigator.clipboard.writeText(text);
    setCopiedFormat(key);
    setTimeout(() => setCopiedFormat(''), 2000);
  };

  const handleCompare = async () => {
    if (!activePaper || !comparePaperId) return;
    try {
      const res = await api.post('/api/research/compare', {
        paperId1: activePaper.id,
        paperId2: parseInt(comparePaperId)
      });
      setComparisonResult(res.data);
    } catch {
      setError('Paper comparison failed.');
    }
  };

  const handleExplainText = async (e) => {
    e.preventDefault();
    if (!selectedText.trim() || !activePaper) return;
    try {
      const res = await api.post(`/api/research/${activePaper.id}/explain-text`, {
        selectedText,
        mode: explanationMode
      });
      setExplanationResult(res.data);
    } catch {
      setError('Text explanation failed.');
    }
  };

  const handleExportStudyGuide = () => {
    if (!activePaper) return;
    const lines = [
      `# Research Study Guide: ${activePaper.fileName}`,
      `Reading Progress: ${readingProgress.progressPercent}% (Last Section: ${readingProgress.lastReadSection})`,
      '',
      ...(activeAnalysis ? [
        '## Executive Summary', activeAnalysis.summary, '',
        '## Objectives', activeAnalysis.objectives, '',
        '## Methodology', activeAnalysis.methodology, '',
        '## Key Findings', activeAnalysis.findings, '',
        '## Limitations', activeAnalysis.limitations, '',
        '## Research Gaps', activeAnalysis.researchGapSuggestions, '',
      ] : []),
      ...(notes.length > 0 ? ['## My Notes', ...notes.map(n => `- ${n.content}`), ''] : []),
      ...(insights.length > 0 ? ['## Key Insights', ...insights.map(i => `- [${i.insightType}] ${i.content}`), ''] : []),
      ...(questions.length > 0 ? ['## Q&A Log', ...questions.flatMap(q => [`**Q:** ${q.question}`, `**A:** ${q.answer}`, '']), ''] : []),
      ...(citations ? ['## Citations', `**APA:** ${citations.apa}`, `**IEEE:** ${citations.ieee}`, '```bibtex\n' + citations.bibtex + '\n```'] : []),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/markdown' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `study-guide-${activePaper.fileName.replace(/\.[^.]+$/, '')}.md`;
    a.click();
    URL.revokeObjectURL(url);
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  const understoodCount = flashcards.filter(c => c.understood).length;
  const quizScore = knowledgeCheck.filter((q) => userAnswers[q.id] === q.correctAnswerIndex).length;
  const encodedTopic = encodeURIComponent(scholarTopic.trim() || researchProfile?.targetCareer || 'Machine Learning');

  return (
    <div className="space-y-6 max-w-[1400px] mx-auto pb-10">

      {/* RESEARCH PROFILE STATS BAR */}
      {researchProfile && (
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-3">
          {[
            { label: 'Papers in Library', value: researchProfile.papersUploaded ?? papers.length, icon: BookOpen, color: 'text-blue-600 bg-blue-50 dark:bg-blue-950/30' },
            { label: 'AI Analyzed', value: researchProfile.papersAnalyzed ?? 0, icon: Sparkles, color: 'text-purple-600 bg-purple-50 dark:bg-purple-950/30' },
            { label: 'Notes & Insights', value: (researchProfile.notesCount ?? 0) + (researchProfile.insightsCount ?? 0), icon: Lightbulb, color: 'text-amber-600 bg-amber-50 dark:bg-amber-950/30' },
            { label: 'Paper Q&A Asked', value: researchProfile.questionsAsked ?? 0, icon: CheckCircle2, color: 'text-emerald-600 bg-emerald-50 dark:bg-emerald-950/30' },
          ].map((stat) => {
            const Icon = stat.icon;
            return (
              <div key={stat.label} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm flex items-center gap-3">
                <div className={`p-2.5 rounded-xl ${stat.color}`}>
                  <Icon className="w-4 h-4" />
                </div>
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider text-gray-500 block">{stat.label}</span>
                  <span className="text-lg font-black text-gray-900 dark:text-white">{stat.value}</span>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {success && (
        <div className="bg-green-50 dark:bg-green-950/20 border-l-4 border-green-500 p-4 rounded-md text-xs font-semibold text-green-700 dark:text-green-300">
          {success}
        </div>
      )}

      {error && (
        <div className="bg-red-50 dark:bg-red-950/20 border-l-4 border-red-500 p-4 rounded-md text-xs font-semibold text-red-700 dark:text-red-300">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

        {/* ==================== LEFT PANEL: UPLOAD / PASTE, FIND PAPERS & LIBRARY ==================== */}
        <div className="lg:col-span-1 space-y-5">

          {/* Upload PDF OR Paste Abstract/Text */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-4">
            <div className="flex items-center justify-between gap-2">
              <h3 className="text-sm font-extrabold flex items-center gap-2 text-gray-900 dark:text-white">
                <Upload className="w-4 h-4 text-blue-600" /> Add Research Paper
              </h3>
              <div className="flex bg-gray-100 dark:bg-gray-900 p-1 rounded-xl text-[10px] font-bold">
                <button
                  type="button"
                  onClick={() => setUploadMode('PDF')}
                  className={`px-2.5 py-1 rounded-lg ${uploadMode === 'PDF' ? 'bg-blue-600 text-white' : 'text-gray-500'}`}
                >
                  PDF Upload
                </button>
                <button
                  type="button"
                  onClick={() => setUploadMode('TEXT')}
                  className={`px-2.5 py-1 rounded-lg ${uploadMode === 'TEXT' ? 'bg-blue-600 text-white' : 'text-gray-500'}`}
                >
                  Paste Text
                </button>
              </div>
            </div>

            {uploadMode === 'PDF' ? (
              <form onSubmit={handleUpload} className="space-y-3">
                <div className="border-2 border-dashed border-gray-300 dark:border-gray-600 rounded-xl p-4 text-center hover:bg-gray-50 dark:hover:bg-gray-750/30 transition-colors">
                  <input
                    type="file"
                    accept=".pdf"
                    onChange={handleFileChange}
                    className="hidden"
                    id="research-file-input"
                  />
                  <label htmlFor="research-file-input" className="cursor-pointer flex flex-col items-center">
                    <BookMarked className="w-9 h-9 text-gray-400 mb-1.5" />
                    <span className="text-xs font-bold text-blue-600 hover:underline">Select PDF Paper</span>
                    <span className="text-[10px] text-gray-500 mt-0.5">Maximum 10MB • Academic PDFs</span>
                  </label>
                </div>

                {selectedFile && (
                  <div className="bg-gray-50 dark:bg-gray-900 p-2.5 rounded-lg flex items-center justify-between text-xs">
                    <span className="font-medium text-gray-700 dark:text-gray-300 truncate max-w-[180px]">
                      {selectedFile.name}
                    </span>
                    <span className="text-gray-500">{(selectedFile.size / 1024 / 1024).toFixed(2)} MB</span>
                  </div>
                )}

                <button
                  type="submit"
                  disabled={!selectedFile || uploading}
                  className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white rounded-xl text-xs font-extrabold transition-colors"
                >
                  {uploading ? 'Extracting Text…' : 'Upload Paper (+10 XP)'}
                </button>
              </form>
            ) : (
              <form onSubmit={handleImportText} className="space-y-3">
                <input
                  type="text"
                  value={pasteTitle}
                  onChange={(e) => setPasteTitle(e.target.value)}
                  placeholder="Paper title or topic..."
                  className="w-full px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900"
                />
                <textarea
                  rows={4}
                  required
                  value={pasteText}
                  onChange={(e) => setPasteText(e.target.value)}
                  placeholder="Paste paper abstract, introduction, or technical excerpt (min 40 chars)..."
                  className="w-full px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900"
                />
                <button
                  type="submit"
                  disabled={pasteText.trim().length < 40 || uploading}
                  className="w-full py-2.5 bg-indigo-600 hover:bg-indigo-700 disabled:opacity-50 text-white rounded-xl text-xs font-extrabold flex items-center justify-center gap-1.5"
                >
                  <ClipboardPaste className="w-3.5 h-3.5" />
                  {uploading ? 'Importing…' : 'Import Text & Analyze (+10 XP)'}
                </button>
              </form>
            )}
          </div>

          {/* Open-Access Academic Paper Finder */}
          <div className="bg-gradient-to-br from-slate-900 to-indigo-950 text-white p-5 rounded-2xl border border-indigo-500/20 space-y-3 shadow-sm">
            <h3 className="text-xs font-extrabold uppercase tracking-wider flex items-center gap-1.5 text-indigo-200">
              <Compass className="w-4 h-4 text-cyan-400" /> Find Free Academic Papers
            </h3>
            <input
              type="text"
              value={scholarTopic}
              onChange={(e) => setScholarTopic(e.target.value)}
              placeholder="Topic (e.g. Microservices, RAG LLMs)"
              className="w-full px-3 py-2 text-xs rounded-xl bg-white/10 border border-white/15 text-white placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-cyan-400"
            />
            <div className="grid grid-cols-2 gap-2 text-[11px] font-bold">
              <a
                href={`https://arxiv.org/search/?query=${encodedTopic}&searchtype=all`}
                target="_blank"
                rel="noopener noreferrer"
                className="px-3 py-2 rounded-xl bg-white/10 hover:bg-white/20 flex items-center justify-between"
              >
                arXiv.org <ExternalLink className="w-3 h-3" />
              </a>
              <a
                href={`https://www.semanticscholar.org/search?q=${encodedTopic}`}
                target="_blank"
                rel="noopener noreferrer"
                className="px-3 py-2 rounded-xl bg-white/10 hover:bg-white/20 flex items-center justify-between"
              >
                Semantic Scholar <ExternalLink className="w-3 h-3" />
              </a>
              <a
                href={`https://scholar.google.com/scholar?q=${encodedTopic}`}
                target="_blank"
                rel="noopener noreferrer"
                className="px-3 py-2 rounded-xl bg-white/10 hover:bg-white/20 flex items-center justify-between"
              >
                Google Scholar <ExternalLink className="w-3 h-3" />
              </a>
              <a
                href={`https://paperswithcode.com/search?q_meta=&q=${encodedTopic}`}
                target="_blank"
                rel="noopener noreferrer"
                className="px-3 py-2 rounded-xl bg-white/10 hover:bg-white/20 flex items-center justify-between"
              >
                Papers With Code <ExternalLink className="w-3 h-3" />
              </a>
            </div>
          </div>

          {/* Library Widget + Smart Search Across All Papers */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-3">
            <h3 className="text-sm font-extrabold flex items-center gap-2 text-gray-900 dark:text-white">
              <BookOpen className="w-4 h-4 text-purple-600" /> Research Library ({papers.length})
            </h3>

            <form onSubmit={handleSearchLibrary} className="flex gap-1.5">
              <div className="relative flex-1">
                <Search className="w-3.5 h-3.5 text-gray-400 absolute left-2.5 top-1/2 -translate-y-1/2" />
                <input
                  type="text"
                  value={libraryQuery}
                  onChange={(e) => {
                    setLibraryQuery(e.target.value);
                    if (!e.target.value.trim()) setSearchResults(null);
                  }}
                  placeholder="Search inside all papers..."
                  className="w-full pl-8 pr-2.5 py-1.5 text-xs border border-gray-200 dark:border-gray-700 rounded-xl bg-gray-50 dark:bg-gray-900"
                />
              </div>
              <button
                type="submit"
                disabled={searching}
                className="px-3 py-1.5 bg-purple-600 hover:bg-purple-700 text-white rounded-xl text-xs font-bold"
              >
                {searching ? '…' : 'Find'}
              </button>
            </form>

            {searchResults && (
              <div className="bg-purple-50/50 dark:bg-purple-950/20 border border-purple-200 dark:border-purple-800 rounded-xl p-2.5 space-y-2">
                <div className="flex justify-between items-center text-[10px] font-bold text-purple-700 dark:text-purple-300">
                  <span>{searchResults.length} match(es) across papers</span>
                  <button type="button" onClick={() => { setSearchResults(null); setLibraryQuery(''); }} className="underline">Clear</button>
                </div>
                {searchResults.map((r) => (
                  <button
                    key={r.paperId}
                    type="button"
                    onClick={() => viewPaperDetails(r.paperId)}
                    className="w-full text-left p-2 rounded-lg bg-white dark:bg-gray-900 border border-purple-100 dark:border-gray-700 text-[11px] hover:border-purple-400"
                  >
                    <div className="font-bold text-gray-900 dark:text-white truncate">{r.fileName}</div>
                    <div className="text-gray-500 line-clamp-2 mt-0.5">{r.matchedSnippet}</div>
                  </button>
                ))}
              </div>
            )}

            <div className="space-y-2 max-h-72 overflow-y-auto pr-1">
              {papers.length > 0 ? (
                papers.map((p) => (
                  <div
                    key={p.id}
                    className={`p-3 rounded-xl border flex items-center justify-between transition-colors ${
                      activePaper?.id === p.id
                        ? 'border-blue-500 bg-blue-50/30 dark:bg-blue-950/20'
                        : 'border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-750'
                    }`}
                  >
                    <div className="flex-1 min-w-0 cursor-pointer" onClick={() => viewPaperDetails(p.id)}>
                      <h4 className="text-xs font-bold text-gray-800 dark:text-white truncate">
                        {p.fileName}
                      </h4>
                      <p className="text-[10px] text-gray-500 mt-0.5">
                        Status: <span className={`font-bold ${p.status === 'COMPLETED' ? 'text-emerald-600' : 'text-amber-600'}`}>{p.status}</span>
                      </p>
                    </div>

                    <button
                      onClick={() => handleDelete(p.id)}
                      className="p-1.5 text-gray-400 hover:text-red-500 dark:hover:text-red-400 rounded-md shrink-0"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                ))
              ) : (
                <div className="text-center py-6 text-xs text-gray-500">
                  No research papers cataloged yet.
                </div>
              )}
            </div>
          </div>

        </div>

        {/* ==================== RIGHT PANEL: RESEARCH WORKSPACE ==================== */}
        <div className="lg:col-span-2 space-y-6">
          {activePaper ? (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-sm space-y-5">

              {/* Workspace Header + Reading Progress + Export */}
              <div className="space-y-4 border-b border-gray-200 dark:border-gray-700 pb-4">
                <div className="flex flex-wrap justify-between items-start gap-3">
                  <div>
                    <span className="text-[11px] font-extrabold text-blue-600 uppercase tracking-wider">Research Intelligence Workspace</span>
                    <h2 className="text-lg font-extrabold text-gray-900 dark:text-white mt-0.5">
                      {activePaper.fileName}
                    </h2>
                    <p className="text-xs text-gray-500">
                      Added: {new Date(activePaper.createdAt).toLocaleDateString()} • Size: {(activePaper.fileSize / 1024).toFixed(1)} KB
                    </p>
                  </div>

                  <div className="flex items-center gap-2 flex-wrap">
                    <button
                      type="button"
                      onClick={handleExportStudyGuide}
                      className="px-3 py-2 bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-gray-800 dark:text-white rounded-xl text-xs font-bold flex items-center gap-1.5"
                    >
                      <Download className="w-3.5 h-3.5" /> Export Study Guide
                    </button>
                    <button
                      onClick={() => handleAnalyze(activePaper.id)}
                      disabled={analyzing}
                      className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-extrabold transition-colors disabled:opacity-50 flex items-center gap-1.5"
                    >
                      <Sparkles className="w-3.5 h-3.5" />
                      {analyzing ? 'AI Summarizing…' : activePaper.status === 'COMPLETED' ? 'Re-Run Analysis' : 'Run AI Analysis (+50 XP)'}
                    </button>
                  </div>
                </div>

                {/* Reading Progress Strip */}
                <div className="bg-gray-50 dark:bg-gray-900/60 border border-gray-200 dark:border-gray-700 rounded-xl p-3 flex flex-wrap items-center justify-between gap-3">
                  <div className="flex items-center gap-2 text-xs">
                    <span className="font-bold text-gray-700 dark:text-gray-300">Reading Progress:</span>
                    <span className="font-black text-blue-600">{readingProgress.progressPercent}%</span>
                    <div className="flex gap-1">
                      {[0, 25, 50, 75, 100].map((pct) => (
                        <button
                          key={pct}
                          type="button"
                          onClick={() => handleUpdateProgress(pct, undefined)}
                          className={`px-2 py-0.5 rounded-md text-[10px] font-bold ${
                            readingProgress.progressPercent === pct
                              ? 'bg-blue-600 text-white'
                              : 'bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 text-gray-600 dark:text-gray-300'
                          }`}
                        >
                          {pct}%
                        </button>
                      ))}
                    </div>
                  </div>
                  <div className="flex items-center gap-2 text-xs">
                    <span className="text-gray-500 font-semibold">Section:</span>
                    <select
                      value={readingProgress.lastReadSection}
                      onChange={(e) => handleUpdateProgress(undefined, e.target.value)}
                      className="px-2.5 py-1 rounded-lg border border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800 text-xs font-bold"
                    >
                      {PAPER_SECTIONS.map(sec => <option key={sec} value={sec}>{sec}</option>)}
                    </select>
                  </div>
                </div>
              </div>

              {/* Workspace Feature Tabs */}
              <div className="flex flex-wrap gap-1.5 border-b border-gray-200 dark:border-gray-700 pb-3 text-[11px]">
                {[
                  'OVERVIEW',
                  'PAPER Q&A',
                  'NOTES & BOOKMARKS',
                  'FLASHCARDS',
                  'KNOWLEDGE CHECK',
                  'CAREER & STUDY PLAN',
                  'CITATIONS',
                  'COMPARE',
                  'EXPLAIN TEXT'
                ].map(tab => (
                  <button
                    key={tab}
                    onClick={() => {
                      setActiveTab(tab);
                      if (tab === 'KNOWLEDGE CHECK' && knowledgeCheck.length === 0) handleLoadKnowledgeCheck();
                      if (tab === 'FLASHCARDS' && flashcards.length === 0) handleGenerateFlashcards();
                      if (tab === 'CAREER & STUDY PLAN' && !careerRelevance) handleLoadCareerAndPlan(activePaper.id);
                      if (tab === 'CITATIONS' && !citations) handleLoadCitations(activePaper.id);
                    }}
                    className={`px-3 py-1.5 rounded-xl font-bold transition-all ${
                      activeTab === tab
                        ? 'bg-blue-600 text-white shadow-sm'
                        : 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 hover:bg-gray-200'
                    }`}
                  >
                    {tab}
                  </button>
                ))}
              </div>

              {/* TAB 1: OVERVIEW & SCIENTIFIC BREAKDOWN */}
              {activeTab === 'OVERVIEW' && (
                activeAnalysis ? (
                  <div className="space-y-6 text-xs leading-relaxed text-gray-700 dark:text-gray-300">
                    <div className="space-y-2">
                      <div className="flex items-center justify-between">
                        <h4 className="text-xs font-extrabold text-blue-600 uppercase tracking-wider">Structured Executive Summary</h4>
                        <button
                          type="button"
                          onClick={() => handleSaveInsight(null, 'SUMMARY_HIGHLIGHT', activeAnalysis.summary?.slice(0, 220))}
                          className="text-[11px] font-bold text-amber-600 hover:underline flex items-center gap-1"
                        >
                          <Lightbulb className="w-3.5 h-3.5" /> Pin Summary Insight
                        </button>
                      </div>
                      <p className="bg-gray-50 dark:bg-gray-900/50 p-4 rounded-xl border border-gray-200 dark:border-gray-700 whitespace-pre-line">
                        {activeAnalysis.summary}
                      </p>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                      <div className="space-y-2">
                        <h4 className="text-xs font-extrabold text-gray-900 dark:text-white border-b pb-1">Core Objectives</h4>
                        <p className="whitespace-pre-line">{activeAnalysis.objectives}</p>
                      </div>

                      <div className="space-y-2">
                        <h4 className="text-xs font-extrabold text-gray-900 dark:text-white border-b pb-1">Research Methodology</h4>
                        <p className="whitespace-pre-line">{activeAnalysis.methodology}</p>
                      </div>

                      <div className="space-y-2">
                        <h4 className="text-xs font-extrabold text-gray-900 dark:text-white border-b pb-1">Key Findings</h4>
                        <p className="whitespace-pre-line">{activeAnalysis.findings}</p>
                      </div>

                      <div className="space-y-2">
                        <h4 className="text-xs font-extrabold text-gray-900 dark:text-white border-b pb-1">Limitations & Scope</h4>
                        <p className="whitespace-pre-line">{activeAnalysis.limitations}</p>
                      </div>
                    </div>

                    <div className="space-y-2 border-t pt-4">
                      <h4 className="text-xs font-extrabold text-purple-700 dark:text-purple-300 flex items-center gap-1.5">
                        <Sparkles className="w-4 h-4 text-purple-500" /> Research Gap & Future Directions
                      </h4>
                      <p className="whitespace-pre-line bg-purple-50/30 dark:bg-purple-950/15 border border-purple-200 dark:border-purple-900/40 p-4 rounded-xl">
                        {activeAnalysis.researchGapSuggestions}
                      </p>
                    </div>
                  </div>
                ) : (
                  <div className="text-center py-16 bg-gray-50/50 dark:bg-gray-900/20 rounded-xl border border-dashed">
                    <Sparkles className="w-12 h-12 text-gray-300 dark:text-gray-600 mx-auto mb-3" />
                    <h4 className="text-sm font-bold text-gray-800 dark:text-white">AI Analysis Ready</h4>
                    <p className="text-xs text-gray-500 max-w-xs mx-auto mt-1.5 mb-4">
                      Click "Run AI Analysis (+50 XP)" above to generate structured summaries, methodology breakdowns, and research gap intelligence.
                    </p>
                    <button
                      type="button"
                      onClick={() => handleAnalyze(activePaper.id)}
                      disabled={analyzing}
                      className="px-4 py-2 bg-blue-600 text-white rounded-xl text-xs font-bold"
                    >
                      {analyzing ? 'Analyzing…' : 'Analyze Paper Now (+50 XP)'}
                    </button>
                  </div>
                )
              )}

              {/* TAB 2: SOURCE-GROUNDED PAPER Q&A */}
              {activeTab === 'PAPER Q&A' && (
                <div className="space-y-5">
                  <div className="flex flex-wrap gap-1.5">
                    {SUGGESTED_QUESTIONS.map((sq) => (
                      <button
                        key={sq}
                        type="button"
                        onClick={() => handleAskQuestion(null, sq)}
                        disabled={askingQuestion}
                        className="px-2.5 py-1 text-[11px] font-bold rounded-lg bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300 border border-blue-200 dark:border-blue-800 hover:bg-blue-100"
                      >
                        + {sq}
                      </button>
                    ))}
                  </div>

                  <form onSubmit={handleAskQuestion} className="space-y-2">
                    <div className="flex gap-2">
                      <input
                        type="text"
                        value={newQuestion}
                        onChange={(e) => setNewQuestion(e.target.value)}
                        placeholder="Ask a question about this paper (e.g. What dataset was used?)"
                        className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs bg-white dark:bg-gray-900"
                      />
                      <button
                        type="submit"
                        disabled={askingQuestion || !newQuestion.trim()}
                        className="px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-bold disabled:opacity-50"
                      >
                        {askingQuestion ? 'Querying…' : 'Ask Question'}
                      </button>
                    </div>
                    <span className="text-[10px] text-gray-500 flex items-center gap-1">
                      <CheckCircle2 className="w-3 h-3 text-green-500" /> Anti-Hallucination Active: Answers cite exact text evidence or return NOT_FOUND_IN_PAPER.
                    </span>
                  </form>

                  <div className="space-y-3 max-h-96 overflow-y-auto pr-1">
                    {questions.map((q) => (
                      <div key={q.id} className="p-4 rounded-xl border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900 space-y-2 text-xs">
                        <div className="font-bold text-blue-600 flex justify-between">
                          <span>Q: {q.question}</span>
                          <span className="text-[10px] text-gray-400">[{q.provider || 'AI'}]</span>
                        </div>
                        <p className="text-gray-800 dark:text-gray-200"><strong>Answer:</strong> {q.answer}</p>
                        {q.evidenceText && q.evidenceText !== 'NOT_AVAILABLE' && (
                          <div className="bg-blue-50/50 dark:bg-blue-950/20 border-l-2 border-blue-500 p-2 rounded text-[11px] text-gray-600 dark:text-gray-400">
                            <strong>Source Evidence ({q.section}):</strong> "{q.evidenceText}"
                          </div>
                        )}
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* TAB 3: NOTES, KEY INSIGHTS & BOOKMARKS */}
              {activeTab === 'NOTES & BOOKMARKS' && (
                <div className="space-y-6 text-xs">
                  {/* Notes */}
                  <div className="space-y-3">
                    <h4 className="font-extrabold text-gray-900 dark:text-white flex items-center gap-1.5">
                      <FileText className="w-4 h-4 text-blue-600" /> Private Study Notes ({notes.length})
                    </h4>
                    <form onSubmit={handleAddNote} className="flex gap-2">
                      <input
                        type="text"
                        value={newNote}
                        onChange={(e) => setNewNote(e.target.value)}
                        placeholder="Add a personal summary or exam takeaway..."
                        className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900"
                      />
                      <button type="submit" className="px-4 py-2 bg-blue-600 text-white rounded-xl font-bold">
                        Save Note
                      </button>
                    </form>
                    <div className="space-y-2">
                      {notes.map(n => (
                        <div key={n.id} className="p-3 border border-gray-200 dark:border-gray-700 rounded-xl bg-gray-50 dark:bg-gray-900 flex items-start justify-between gap-2">
                          <span>{n.content}</span>
                          <button type="button" onClick={() => handleDeleteNote(n.id)} className="text-gray-400 hover:text-rose-500 shrink-0">
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Key Insights */}
                  <div className="space-y-3 border-t border-gray-200 dark:border-gray-700 pt-4">
                    <h4 className="font-extrabold text-gray-900 dark:text-white flex items-center gap-1.5">
                      <Lightbulb className="w-4 h-4 text-amber-500" /> Saved Key Insights ({insights.length})
                    </h4>
                    <form onSubmit={(e) => handleSaveInsight(e)} className="flex flex-wrap gap-2">
                      <select
                        value={newInsightType}
                        onChange={(e) => setNewInsightType(e.target.value)}
                        className="px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900 font-bold"
                      >
                        <option value="KEY_FINDING">Key Finding</option>
                        <option value="METHODOLOGY">Methodology</option>
                        <option value="RESEARCH_GAP">Research Gap</option>
                        <option value="EXAM_POINT">Exam / Viva Point</option>
                      </select>
                      <input
                        type="text"
                        value={newInsightText}
                        onChange={(e) => setNewInsightText(e.target.value)}
                        placeholder="Pin an important insight..."
                        className="flex-1 min-w-[180px] px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900"
                      />
                      <button type="submit" className="px-4 py-2 bg-amber-600 text-white rounded-xl font-bold">
                        Pin Insight
                      </button>
                    </form>
                    <div className="space-y-2">
                      {insights.map((ins) => (
                        <div key={ins.id} className="p-3 border border-amber-200 dark:border-amber-900/40 rounded-xl bg-amber-50/40 dark:bg-amber-950/15 flex items-start justify-between gap-2">
                          <div>
                            <span className="text-[10px] font-extrabold text-amber-700 dark:text-amber-300 uppercase mr-2">[{ins.insightType}]</span>
                            <span>{ins.content}</span>
                          </div>
                          <button type="button" onClick={() => handleDeleteInsight(ins.id)} className="text-gray-400 hover:text-rose-500 shrink-0">
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Section Bookmarks */}
                  <div className="space-y-3 border-t border-gray-200 dark:border-gray-700 pt-4">
                    <h4 className="font-extrabold text-gray-900 dark:text-white flex items-center gap-1.5">
                      <Bookmark className="w-4 h-4 text-purple-600" /> Section Bookmarks ({bookmarks.length})
                    </h4>
                    <form onSubmit={handleAddBookmark} className="space-y-2">
                      <div className="flex gap-2">
                        <select
                          value={bmSection}
                          onChange={(e) => setBmSection(e.target.value)}
                          className="px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900 font-bold"
                        >
                          {PAPER_SECTIONS.map(sec => <option key={sec} value={sec}>{sec}</option>)}
                        </select>
                        <input
                          type="text"
                          value={bmSnippet}
                          onChange={(e) => setBmSnippet(e.target.value)}
                          placeholder="Paste important quote or formula snippet..."
                          className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900"
                        />
                        <button type="submit" className="px-4 py-2 bg-purple-600 text-white rounded-xl font-bold">
                          Bookmark
                        </button>
                      </div>
                    </form>
                    <div className="space-y-2">
                      {bookmarks.map((bm) => (
                        <div key={bm.id} className="p-3 border border-purple-200 dark:border-purple-900/40 rounded-xl bg-purple-50/30 dark:bg-purple-950/15 flex items-start justify-between gap-2">
                          <div>
                            <span className="text-[10px] font-extrabold text-purple-700 dark:text-purple-300 uppercase block">{bm.sectionName}</span>
                            <p className="italic text-gray-700 dark:text-gray-300 mt-0.5">"{bm.paragraphSnippet}"</p>
                          </div>
                          <button type="button" onClick={() => handleDeleteBookmark(bm.id)} className="text-gray-400 hover:text-rose-500 shrink-0">
                            <Trash2 className="w-3.5 h-3.5" />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              )}

              {/* TAB 4: INTERACTIVE FLIP FLASHCARDS WITH MASTERY */}
              {activeTab === 'FLASHCARDS' && (
                <div className="space-y-5 text-center">
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="text-xs font-bold text-gray-600 dark:text-gray-300">
                      Mastered: <span className="text-emerald-600 font-black">{understoodCount} / {flashcards.length}</span>
                    </div>
                    <button
                      onClick={handleGenerateFlashcards}
                      disabled={generatingFlashcards}
                      className="px-4 py-2 bg-purple-600 hover:bg-purple-700 text-white rounded-xl text-xs font-bold"
                    >
                      {generatingFlashcards ? 'Generating Flashcards…' : 'Regenerate Flashcards'}
                    </button>
                  </div>

                  {flashcards.length > 0 ? (
                    <div className="max-w-lg mx-auto p-6 rounded-2xl border border-purple-200 dark:border-purple-800/50 bg-gray-50 dark:bg-gray-900 space-y-4 shadow-sm">
                      <div className="flex items-center justify-between text-[10px] font-bold">
                        <span className="text-purple-600 uppercase">
                          Card {activeCardIndex + 1} of {flashcards.length} • {flashcards[activeCardIndex].category}
                        </span>
                        {flashcards[activeCardIndex].reviewed && (
                          <span className={`px-2 py-0.5 rounded-full ${flashcards[activeCardIndex].understood ? 'bg-emerald-100 text-emerald-700' : 'bg-amber-100 text-amber-700'}`}>
                            {flashcards[activeCardIndex].understood ? '✓ Mastered' : 'Needs Review'}
                          </span>
                        )}
                      </div>

                      <h4 className="text-sm font-extrabold text-gray-900 dark:text-white leading-relaxed">
                        {flashcards[activeCardIndex].question}
                      </h4>

                      {showCardAnswer ? (
                        <div className="p-4 rounded-xl bg-white dark:bg-gray-800 border border-purple-100 dark:border-gray-700 text-xs text-gray-700 dark:text-gray-300 leading-relaxed">
                          {flashcards[activeCardIndex].answer}
                        </div>
                      ) : (
                        <button
                          type="button"
                          onClick={() => setShowCardAnswer(true)}
                          className="px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-bold inline-flex items-center gap-1.5"
                        >
                          <Eye className="w-3.5 h-3.5" /> Flip to Reveal Answer
                        </button>
                      )}

                      {showCardAnswer && (
                        <div className="flex justify-center gap-2 pt-1">
                          <button
                            type="button"
                            onClick={() => handleReviewFlashcard(flashcards[activeCardIndex].id, false)}
                            className="px-3.5 py-1.5 bg-amber-100 hover:bg-amber-200 text-amber-800 rounded-xl text-xs font-bold flex items-center gap-1"
                          >
                            <RotateCw className="w-3.5 h-3.5" /> Review Again
                          </button>
                          <button
                            type="button"
                            onClick={() => handleReviewFlashcard(flashcards[activeCardIndex].id, true)}
                            className="px-3.5 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white rounded-xl text-xs font-bold flex items-center gap-1"
                          >
                            <CheckCircle2 className="w-3.5 h-3.5" /> Got It ✓
                          </button>
                        </div>
                      )}

                      <div className="flex justify-between pt-2 border-t border-gray-200 dark:border-gray-700">
                        <button
                          disabled={activeCardIndex === 0}
                          onClick={() => { setActiveCardIndex(activeCardIndex - 1); setShowCardAnswer(false); }}
                          className="px-3 py-1 bg-gray-200 dark:bg-gray-700 rounded-lg text-xs font-bold disabled:opacity-50"
                        >
                          Previous
                        </button>
                        <button
                          disabled={activeCardIndex === flashcards.length - 1}
                          onClick={() => { setActiveCardIndex(activeCardIndex + 1); setShowCardAnswer(false); }}
                          className="px-3 py-1 bg-gray-200 dark:bg-gray-700 rounded-lg text-xs font-bold disabled:opacity-50"
                        >
                          Next
                        </button>
                      </div>
                    </div>
                  ) : (
                    <div className="text-xs text-gray-500 py-10">No flashcards generated yet.</div>
                  )}
                </div>
              )}

              {/* TAB 5: KNOWLEDGE CHECK */}
              {activeTab === 'KNOWLEDGE CHECK' && (
                <div className="space-y-4">
                  {quizSubmitted && knowledgeCheck.length > 0 && (
                    <div className="p-4 rounded-xl bg-blue-50 dark:bg-blue-950/30 border border-blue-200 dark:border-blue-800 flex items-center justify-between text-xs font-bold">
                      <span className="text-blue-800 dark:text-blue-200">
                        Quiz Score: {quizScore} / {knowledgeCheck.length} ({Math.round((quizScore / knowledgeCheck.length) * 100)}%)
                      </span>
                      <button
                        type="button"
                        onClick={handleLoadKnowledgeCheck}
                        className="px-3 py-1 bg-blue-600 text-white rounded-lg"
                      >
                        Retake Quiz
                      </button>
                    </div>
                  )}

                  {knowledgeCheck.map((q, idx) => (
                    <div key={q.id} className="p-4 rounded-xl border border-gray-200 dark:border-gray-700 space-y-3 bg-gray-50 dark:bg-gray-900 text-xs">
                      <h4 className="font-bold text-gray-900 dark:text-white">
                        Q{idx + 1}: {q.question}
                      </h4>
                      <div className="space-y-1">
                        {q.options.map((opt, oIdx) => (
                          <label key={oIdx} className="flex items-center gap-2 cursor-pointer p-1.5 rounded-lg hover:bg-gray-100 dark:hover:bg-gray-800">
                            <input
                              type="radio"
                              name={`quiz-${q.id}`}
                              checked={userAnswers[q.id] === oIdx}
                              onChange={() => setUserAnswers({ ...userAnswers, [q.id]: oIdx })}
                            />
                            <span>{opt}</span>
                          </label>
                        ))}
                      </div>
                      {quizSubmitted && (
                        <div className={`p-2.5 rounded-lg font-semibold ${userAnswers[q.id] === q.correctAnswerIndex ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'}`}>
                          {userAnswers[q.id] === q.correctAnswerIndex ? 'Correct!' : `Incorrect. Correct answer: ${q.options[q.correctAnswerIndex]}`}
                          <p className="font-normal text-[11px] mt-1">{q.explanation}</p>
                        </div>
                      )}
                    </div>
                  ))}
                  {knowledgeCheck.length > 0 && !quizSubmitted && (
                    <button
                      onClick={() => setQuizSubmitted(true)}
                      className="w-full py-2.5 bg-blue-600 text-white font-bold rounded-xl text-xs"
                    >
                      Submit Quiz Answers
                    </button>
                  )}
                </div>
              )}

              {/* TAB 6: CAREER RELEVANCE & 5-DAY STUDY PLAN */}
              {activeTab === 'CAREER & STUDY PLAN' && (
                <div className="space-y-5 text-xs">
                  {careerRelevance && (
                    <div className="p-5 rounded-2xl border border-indigo-200 dark:border-indigo-800/50 bg-indigo-50/40 dark:bg-indigo-950/20 space-y-3">
                      <div className="flex items-center justify-between gap-2 flex-wrap">
                        <h4 className="font-extrabold text-indigo-800 dark:text-indigo-200 flex items-center gap-1.5">
                          <TrendingUp className="w-4 h-4" /> Career Alignment: {careerRelevance.targetCareer}
                        </h4>
                        <span className="px-3 py-1 rounded-full bg-indigo-600 text-white font-black">
                          {careerRelevance.alignmentScore ?? 75}% Alignment
                        </span>
                      </div>
                      <p className="text-gray-700 dark:text-gray-300 leading-relaxed">{careerRelevance.careerRelevance}</p>

                      <div className="flex flex-wrap gap-1.5 pt-1">
                        {(careerRelevance.matchedStudentSkills || []).map((t, i) => (
                          <span key={`ms-${i}`} className="px-2.5 py-1 rounded-lg bg-emerald-100 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 font-bold">
                            ✓ You know: {t}
                          </span>
                        ))}
                        {(careerRelevance.learnNextSkills || []).map((t, i) => (
                          <span key={`ln-${i}`} className="px-2.5 py-1 rounded-lg bg-amber-100 dark:bg-amber-950/40 text-amber-700 dark:text-amber-300 font-bold">
                            + Explore: {t}
                          </span>
                        ))}
                      </div>
                    </div>
                  )}

                  {studyPlan?.schedule && (
                    <div className="space-y-3">
                      <h4 className="font-extrabold text-gray-900 dark:text-white flex items-center gap-1.5">
                        <Calendar className="w-4 h-4 text-blue-600" /> 5-Day Research Mastery Plan
                      </h4>
                      <div className="space-y-2">
                        {studyPlan.schedule.map((item, idx) => (
                          <div key={idx} className="p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900 flex items-center gap-3">
                            <span className="px-2.5 py-1 rounded-lg bg-blue-600 text-white font-extrabold shrink-0">{item.day}</span>
                            <span className="text-gray-800 dark:text-gray-200 font-medium">{item.focus}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </div>
              )}

              {/* TAB 7: ACADEMIC CITATIONS (APA / IEEE / MLA / BIBTEX) */}
              {activeTab === 'CITATIONS' && (
                <div className="space-y-4 text-xs">
                  <div className="flex items-center justify-between">
                    <h4 className="font-extrabold text-gray-900 dark:text-white flex items-center gap-1.5">
                      <Quote className="w-4 h-4 text-purple-600" /> Ready-to-Use Academic Citations
                    </h4>
                    <button
                      type="button"
                      onClick={() => handleLoadCitations(activePaper.id)}
                      className="text-blue-600 font-bold hover:underline flex items-center gap-1"
                    >
                      <RefreshCw className="w-3 h-3" /> Refresh
                    </button>
                  </div>

                  {citations && [
                    { key: 'apa', label: 'APA 7th Edition', text: citations.apa },
                    { key: 'ieee', label: 'IEEE Format', text: citations.ieee },
                    { key: 'mla', label: 'MLA Format', text: citations.mla },
                    { key: 'bibtex', label: 'BibTeX (LaTeX)', text: citations.bibtex, mono: true },
                  ].map((c) => (
                    <div key={c.key} className="p-4 rounded-xl border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900 space-y-2">
                      <div className="flex items-center justify-between">
                        <span className="font-extrabold text-purple-700 dark:text-purple-300">{c.label}</span>
                        <button
                          type="button"
                          onClick={() => handleCopyCitation(c.key, c.text)}
                          className="px-2.5 py-1 rounded-lg bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 font-bold flex items-center gap-1"
                        >
                          {copiedFormat === c.key ? <><Check className="w-3 h-3 text-emerald-500" /> Copied</> : <><Copy className="w-3 h-3" /> Copy</>}
                        </button>
                      </div>
                      <pre className={`whitespace-pre-wrap text-gray-800 dark:text-gray-200 ${c.mono ? 'font-mono text-[11px]' : 'font-sans'}`}>
                        {c.text}
                      </pre>
                    </div>
                  ))}
                </div>
              )}

              {/* TAB 8: COMPARE PAPERS */}
              {activeTab === 'COMPARE' && (
                <div className="space-y-4 text-xs">
                  <div className="flex gap-2">
                    <select
                      value={comparePaperId}
                      onChange={(e) => setComparePaperId(e.target.value)}
                      className="flex-1 px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900"
                    >
                      <option value="">Select paper to compare against...</option>
                      {papers.filter(p => p.id !== activePaper.id).map(p => (
                        <option key={p.id} value={p.id}>{p.fileName}</option>
                      ))}
                    </select>
                    <button onClick={handleCompare} disabled={!comparePaperId} className="px-4 py-2 bg-blue-600 text-white font-bold rounded-xl disabled:opacity-50">
                      Compare
                    </button>
                  </div>

                  {comparisonResult && (
                    <div className="p-4 rounded-xl border border-purple-200 dark:border-purple-800 bg-purple-50/20 dark:bg-purple-950/10 space-y-3">
                      <h4 className="font-bold text-purple-700 dark:text-purple-300">Topic Similarity: {comparisonResult.topicSimilarity}</h4>
                      <p><strong>Similarities:</strong> {comparisonResult.similarities}</p>
                      <p><strong>Differences:</strong> {comparisonResult.differences}</p>
                      <p><strong>Future Direction:</strong> {comparisonResult.futureResearchDirection}</p>
                    </div>
                  )}
                </div>
              )}

              {/* TAB 9: EXPLAIN SELECTED TEXT */}
              {activeTab === 'EXPLAIN TEXT' && (
                <div className="space-y-4 text-xs">
                  <form onSubmit={handleExplainText} className="space-y-3">
                    <textarea
                      value={selectedText}
                      onChange={(e) => setSelectedText(e.target.value)}
                      placeholder="Paste selected paragraph, equation description, or technical term from the paper..."
                      className="w-full h-24 p-3 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900"
                    />
                    <div className="flex gap-2">
                      <select
                        value={explanationMode}
                        onChange={(e) => setExplanationMode(e.target.value)}
                        className="px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl bg-white dark:bg-gray-900"
                      >
                        <option value="SIMPLE">Explain Simply (ELI5)</option>
                        <option value="TECHNICAL">Explain Technically</option>
                        <option value="EXAMPLE">Give Real-World Example</option>
                        <option value="WHY_IMPORTANT">Why Is This Important?</option>
                      </select>
                      <button type="submit" disabled={!selectedText.trim()} className="px-4 py-2 bg-blue-600 text-white font-bold rounded-xl disabled:opacity-50">
                        Explain Snippet
                      </button>
                    </div>
                  </form>

                  {explanationResult && (
                    <div className="p-4 rounded-xl border border-blue-200 dark:border-blue-800 bg-blue-50/30 dark:bg-blue-950/20 space-y-2">
                      <span className="font-bold text-blue-600 uppercase">[{explanationResult.explanationMode} MODE EXPLANATION]</span>
                      <p className="leading-relaxed">{explanationResult.explanation}</p>
                    </div>
                  )}
                </div>
              )}

            </div>
          ) : (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-8 rounded-2xl shadow-sm text-center py-20">
              <BookMarked className="w-16 h-16 text-gray-300 dark:text-gray-600 mx-auto mb-4" />
              <h3 className="text-lg font-bold text-gray-900 dark:text-white">Research Desk Ready</h3>
              <p className="text-sm text-gray-500 mt-2 max-w-md mx-auto">
                Upload a research PDF or paste an abstract/excerpt on the left to unlock AI summaries, Q&A, flip flashcards, quizzes, study plans, and APA/IEEE/BibTeX citations.
              </p>
            </div>
          )}
        </div>

      </div>

    </div>
  );
}
