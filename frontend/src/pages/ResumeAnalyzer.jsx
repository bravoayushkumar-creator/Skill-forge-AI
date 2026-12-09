import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  FileText,
  Upload,
  Sparkles,
  CheckCircle,
  AlertTriangle,
  Trash2,
  Copy,
  Check,
  GitCompare,
  Gauge,
  Zap,
  BarChart2,
  Layers,
  ArrowRight
} from 'lucide-react';

export default function ResumeAnalyzer() {
  const [resumes, setResumes] = useState([]);
  const [selectedFile, setSelectedFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [loading, setLoading] = useState(true);
  const [activeAnalysis, setActiveAnalysis] = useState(null);
  const [activeTab, setActiveTab] = useState('analysis'); // 'analysis' | 'enhancer' | 'compare'
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // AI Bullet Enhancer State
  const [bulletText, setBulletText] = useState('');
  const [enhancing, setEnhancing] = useState(false);
  const [enhancedResult, setEnhancedResult] = useState(null);
  const [copiedIndex, setCopiedIndex] = useState(null);

  // Resume Comparison State
  const [compareId1, setCompareId1] = useState('');
  const [compareId2, setCompareId2] = useState('');
  const [comparing, setComparing] = useState(false);
  const [comparisonResult, setComparisonResult] = useState(null);

  useEffect(() => {
    fetchResumes();
  }, []);

  const fetchResumes = async () => {
    try {
      const res = await api.get('/api/resumes');
      setResumes(res.data);
      if (res.data.length > 0) {
        const latest = res.data[res.data.length - 1];
        setActiveAnalysis(latest);
        if (res.data.length >= 2) {
          setCompareId1(res.data[res.data.length - 2].id);
          setCompareId2(latest.id);
        } else {
          setCompareId1(latest.id);
        }
      }
    } catch (err) {
      setError('Failed to fetch resumes.');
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
      const res = await api.post('/api/resumes/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });

      setSuccess('Resume uploaded & parsed successfully! Multi-criteria ATS analysis generated. +50 XP!');
      setSelectedFile(null);
      await fetchResumes();
      setActiveAnalysis(res.data);
      setActiveTab('analysis');
    } catch (err) {
      setError(err.response?.data?.message || 'Resume upload and extraction failed. Support limit: PDF only, max 10MB.');
    } finally {
      setUploading(false);
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this resume?')) return;
    try {
      await api.delete(`/api/resumes/${id}`);
      setResumes(resumes.filter(r => r.id !== id));
      if (activeAnalysis?.id === id) {
        setActiveAnalysis(null);
      }
      setSuccess('Resume deleted.');
    } catch (err) {
      setError('Deletion failed.');
    }
  };

  const viewAnalysis = async (resume) => {
    if (resume.status === 'PENDING' || !resume.detectedSkills) {
      try {
        const res = await api.post(`/api/resumes/${resume.id}/analyze`);
        setActiveAnalysis(res.data);
        fetchResumes();
      } catch (e) {
        setActiveAnalysis(resume);
      }
    } else {
      setActiveAnalysis(resume);
    }
    setActiveTab('analysis');
  };

  const handleEnhanceBullet = async (e) => {
    e.preventDefault();
    if (!bulletText.trim()) return;
    setEnhancing(true);
    setError('');
    try {
      const res = await api.post('/api/resumes/enhance-bullet', { bulletText });
      setEnhancedResult(res.data);
    } catch (err) {
      setError('Failed to enhance bullet point.');
    } finally {
      setEnhancing(false);
    }
  };

  const copyToClipboard = (text, index) => {
    navigator.clipboard.writeText(text);
    setCopiedIndex(index);
    setTimeout(() => setCopiedIndex(null), 2000);
  };

  const handleCompare = async () => {
    if (!compareId1 || !compareId2) {
      setError('Please select two resumes to compare.');
      return;
    }
    if (compareId1 === compareId2) {
      setError('Please select two different resumes for comparison.');
      return;
    }
    setComparing(true);
    setError('');
    try {
      const res = await api.get(`/api/resumes/compare?id1=${compareId1}&id2=${compareId2}`);
      setComparisonResult(res.data);
    } catch (err) {
      setError('Resume comparison failed.');
    } finally {
      setComparing(false);
    }
  };

  const parseAtsBreakdown = (atsStr) => {
    if (!atsStr) return { skills: 70, sections: 80, metrics: 60, verbs: 75, structure: 80 };
    try {
      return JSON.parse(atsStr);
    } catch (e) {
      return { skills: 70, sections: 80, metrics: 60, verbs: 75, structure: 80 };
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  const atsScores = activeAnalysis ? parseAtsBreakdown(activeAnalysis.atsBreakdown) : null;

  return (
    <div className="space-y-6">

      {/* Top Banner Navigation & Tabs */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md flex flex-col md:flex-row justify-between items-center gap-4">
        <div>
          <h1 className="text-xl font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
            <Gauge className="w-6 h-6 text-blue-600" /> Resume & ATS Skill Intelligence Analyzer
          </h1>
          <p className="text-xs text-gray-650 dark:text-gray-400 mt-1">
            Dynamic ATS scoring, keyword heatmap, side-by-side resume comparison & AI bullet point rewriting.
          </p>
        </div>

        {/* Tab Switcher */}
        <div className="flex bg-gray-100 dark:bg-gray-900 p-1.5 rounded-xl border border-gray-200 dark:border-gray-700 space-x-1">
          <button
            onClick={() => setActiveTab('analysis')}
            className={`px-4 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'analysis'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <BarChart2 className="w-3.5 h-3.5" /> ATS Health Check
          </button>

          <button
            onClick={() => setActiveTab('enhancer')}
            className={`px-4 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'enhancer'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <Zap className="w-3.5 h-3.5" /> AI Bullet Enhancer
          </button>

          <button
            onClick={() => setActiveTab('compare')}
            className={`px-4 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-1.5 ${
              activeTab === 'compare'
                ? 'bg-blue-600 text-white shadow-sm'
                : 'text-gray-600 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white'
            }`}
          >
            <GitCompare className="w-3.5 h-3.5" /> Multi-Resume Compare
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

      {/* ==================== TAB 1: ATS RESUME ANALYSIS & HEALTH CHECK ==================== */}
      {activeTab === 'analysis' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          
          {/* LEFT SIDEBAR: UPLOAD & HISTORY */}
          <div className="lg:col-span-1 space-y-6">
            
            {/* Upload Widget */}
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
              <h3 className="text-md font-bold flex items-center gap-2">
                <Upload className="w-5 h-5 text-blue-600" /> Upload Resume PDF
              </h3>
              
              <form onSubmit={handleUpload} className="space-y-4">
                <div className="border-2 border-dashed border-gray-300 dark:border-gray-600 rounded-xl p-4 text-center hover:bg-gray-50 dark:hover:bg-gray-750/30 transition-colors">
                  <input
                    type="file"
                    accept=".pdf"
                    onChange={handleFileChange}
                    className="hidden"
                    id="resume-file-input"
                  />
                  <label htmlFor="resume-file-input" className="cursor-pointer flex flex-col items-center">
                    <FileText className="w-10 h-10 text-gray-400 mb-2" />
                    <span className="text-sm font-semibold text-blue-600 hover:underline">Select PDF File</span>
                    <span className="text-xs text-gray-500 mt-1">Maximum 10MB</span>
                  </label>
                </div>

                {selectedFile && (
                  <div className="bg-gray-50 dark:bg-gray-900 p-3 rounded-lg flex items-center justify-between text-xs">
                    <span className="font-medium text-gray-700 dark:text-gray-300 truncate max-w-[200px]">
                      {selectedFile.name}
                    </span>
                    <span className="text-gray-500">{(selectedFile.size / 1024 / 1024).toFixed(2)} MB</span>
                  </div>
                )}

                <button
                  type="submit"
                  disabled={!selectedFile || uploading}
                  className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white rounded-lg text-sm font-semibold transition-colors flex items-center justify-center gap-2"
                >
                  {uploading ? 'Parsing PDF & Multi-Criteria ATS Scoring...' : 'Upload & Dynamic Analyze'}
                </button>
              </form>
            </div>

            {/* Upload History List */}
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
              <div className="flex justify-between items-center">
                <h3 className="text-md font-bold">Uploaded Resumes ({resumes.length})</h3>
              </div>
              
              <div className="space-y-2 max-h-72 overflow-y-auto pr-1">
                {resumes.length > 0 ? (
                  resumes.map((resume) => (
                    <div
                      key={resume.id}
                      className={`p-3 rounded-xl border flex items-center justify-between transition-colors ${
                        activeAnalysis?.id === resume.id
                          ? 'border-blue-500 bg-blue-50/20 dark:bg-blue-950/20 shadow-sm'
                          : 'border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-750/30'
                      }`}
                    >
                      <div className="flex-1 min-w-0 cursor-pointer" onClick={() => viewAnalysis(resume)}>
                        <h4 className="text-xs font-bold text-gray-800 dark:text-white truncate">
                          {resume.fileName}
                        </h4>
                        <div className="flex items-center gap-2 text-[10px] text-gray-500 mt-1">
                          <span className={`px-1.5 py-0.5 rounded font-bold ${
                            resume.score >= 80 ? 'bg-green-100 text-green-700 dark:bg-green-950/40 dark:text-green-300' :
                            resume.score >= 60 ? 'bg-amber-100 text-amber-700 dark:bg-amber-950/40 dark:text-amber-300' :
                            'bg-red-100 text-red-700 dark:bg-red-950/40 dark:text-red-300'
                          }`}>
                            Score: {resume.score}%
                          </span>
                          <span>• {new Date(resume.createdAt).toLocaleDateString()}</span>
                        </div>
                      </div>
                      
                      <button
                        onClick={() => handleDelete(resume.id)}
                        className="p-1.5 text-gray-400 hover:text-red-500 dark:hover:text-red-400 rounded-md"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ))
                ) : (
                  <div className="text-center py-6 text-xs text-gray-500">
                    No resumes uploaded yet.
                  </div>
                )}
              </div>
            </div>

          </div>

          {/* RIGHT DETAILED ATS DASHBOARD */}
          <div className="lg:col-span-2 space-y-6">
            {activeAnalysis ? (
              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
                
                {/* Fallback mode alert */}
                {activeAnalysis.fallbackModeActive && (
                  <div className="bg-amber-50 dark:bg-amber-950/20 border border-amber-200 dark:border-amber-900/50 p-4 rounded-xl flex gap-3 items-start">
                    <AlertTriangle className="w-5 h-5 text-amber-600 dark:text-amber-400 shrink-0 mt-0.5" />
                    <div>
                      <h4 className="text-sm font-bold text-amber-900 dark:text-amber-300">Multi-Criteria Dynamic Parsing Engine Active</h4>
                      <p className="text-xs text-amber-800 dark:text-amber-400 mt-1">
                        Resume evaluated across 5 weighted dimensions derived directly from raw extracted text.
                      </p>
                    </div>
                  </div>
                )}

                {/* Top Header Card */}
                <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 border-b pb-4">
                  <div>
                    <span className="text-xs font-bold text-blue-600 uppercase tracking-wider">ATS Evaluation Result</span>
                    <h2 className="text-lg font-bold text-gray-900 dark:text-white mt-1">
                      {activeAnalysis.fileName}
                    </h2>
                    <p className="text-xs text-gray-500">
                      Format: {activeAnalysis.mimeType} • Size: {(activeAnalysis.fileSize / 1024).toFixed(1)} KB
                    </p>
                  </div>
                  
                  <div className="flex items-center gap-4">
                    <div className="text-right hidden sm:block">
                      <div className="text-xs font-semibold text-gray-500">Overall Readiness</div>
                      <div className="text-xs font-bold text-blue-600">
                        {activeAnalysis.score >= 80 ? 'ATS Compatible (Strong)' : activeAnalysis.score >= 60 ? 'Moderate (Needs Metrics)' : 'Low (Gaps Detected)'}
                      </div>
                    </div>
                    <div className={`w-20 h-20 rounded-2xl flex flex-col items-center justify-center border ${
                      activeAnalysis.score >= 80
                        ? 'bg-green-50 border-green-200 text-green-700 dark:bg-green-950/30 dark:border-green-900 dark:text-green-300'
                        : activeAnalysis.score >= 60
                        ? 'bg-amber-50 border-amber-200 text-amber-700 dark:bg-amber-950/30 dark:border-amber-900 dark:text-amber-300'
                        : 'bg-red-50 border-red-200 text-red-700 dark:bg-red-950/30 dark:border-red-900 dark:text-red-300'
                    }`}>
                      <span className="text-2xl font-extrabold">{activeAnalysis.score}</span>
                      <span className="text-[10px] font-bold uppercase">ATS Score</span>
                    </div>
                  </div>
                </div>

                {/* ATS 5-Dimension Section Health Check Cards */}
                {atsScores && (
                  <div className="space-y-3">
                    <h3 className="text-sm font-bold text-gray-800 dark:text-white flex items-center gap-2">
                      <Layers className="w-4 h-4 text-blue-600" /> ATS Section Health Breakdown
                    </h3>
                    
                    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                      
                      {/* Skill Alignment Card */}
                      <div className="bg-gray-50 dark:bg-gray-900/50 p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 space-y-2">
                        <div className="flex justify-between text-xs font-semibold">
                          <span className="text-gray-700 dark:text-gray-300">Skill Alignment</span>
                          <span className="text-blue-600 font-bold">{atsScores.skills}%</span>
                        </div>
                        <div className="w-full bg-gray-200 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                          <div className="bg-blue-600 h-full transition-all duration-500" style={{ width: `${atsScores.skills}%` }}></div>
                        </div>
                        <p className="text-[10px] text-gray-500">Weight: 40% • Career expected skills match ratio.</p>
                      </div>

                      {/* Section Completeness Card */}
                      <div className="bg-gray-50 dark:bg-gray-900/50 p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 space-y-2">
                        <div className="flex justify-between text-xs font-semibold">
                          <span className="text-gray-700 dark:text-gray-300">Section Completeness</span>
                          <span className="text-green-600 font-bold">{atsScores.sections}%</span>
                        </div>
                        <div className="w-full bg-gray-200 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                          <div className="bg-green-500 h-full transition-all duration-500" style={{ width: `${atsScores.sections}%` }}></div>
                        </div>
                        <p className="text-[10px] text-gray-500">Weight: 20% • Headers for Edu, Exp, Skills, Contact.</p>
                      </div>

                      {/* Quantifiable Impact Card */}
                      <div className="bg-gray-50 dark:bg-gray-900/50 p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 space-y-2">
                        <div className="flex justify-between text-xs font-semibold">
                          <span className="text-gray-700 dark:text-gray-300">Impact & Metrics</span>
                          <span className="text-purple-600 font-bold">{activeAnalysis.quantifiableMetricsCount || 0} Metrics</span>
                        </div>
                        <div className="w-full bg-gray-200 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                          <div className="bg-purple-500 h-full transition-all duration-500" style={{ width: `${atsScores.metrics}%` }}></div>
                        </div>
                        <p className="text-[10px] text-gray-500">Weight: 20% • Percentages, %, $, and numbers.</p>
                      </div>

                      {/* Action Verbs Card */}
                      <div className="bg-gray-50 dark:bg-gray-900/50 p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 space-y-2">
                        <div className="flex justify-between text-xs font-semibold">
                          <span className="text-gray-700 dark:text-gray-300">Action Verbs Density</span>
                          <span className="text-indigo-600 font-bold">{activeAnalysis.actionVerbsCount || 0} Verbs</span>
                        </div>
                        <div className="w-full bg-gray-200 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                          <div className="bg-indigo-500 h-full transition-all duration-500" style={{ width: `${atsScores.verbs}%` }}></div>
                        </div>
                        <p className="text-[10px] text-gray-500">Weight: 10% • Verbs like Architected, Engineered.</p>
                      </div>

                      {/* Word Count & Structure */}
                      <div className="bg-gray-50 dark:bg-gray-900/50 p-3.5 rounded-xl border border-gray-200 dark:border-gray-700 space-y-2 sm:col-span-2 lg:col-span-2">
                        <div className="flex justify-between text-xs font-semibold">
                          <span className="text-gray-700 dark:text-gray-300">Word Count & Structure Quality</span>
                          <span className="text-teal-600 font-bold">{activeAnalysis.wordCount || 0} Words</span>
                        </div>
                        <div className="w-full bg-gray-200 dark:bg-gray-700 h-2 rounded-full overflow-hidden">
                          <div className="bg-teal-500 h-full transition-all duration-500" style={{ width: `${atsScores.structure}%` }}></div>
                        </div>
                        <p className="text-[10px] text-gray-500">Weight: 10% • Optimal resume range is 200-800 words per page.</p>
                      </div>

                    </div>
                  </div>
                )}

                {/* Career Assessment Summary */}
                {activeAnalysis.careerRelevance && (
                  <div className="bg-blue-50/50 dark:bg-blue-950/20 border border-blue-100 dark:border-blue-900/40 p-4 rounded-xl text-xs text-blue-900 dark:text-blue-200 leading-relaxed">
                    <strong className="font-bold block mb-1">Career Assessment Summary:</strong>
                    {activeAnalysis.careerRelevance}
                  </div>
                )}

                {/* Extracted Skills Heatmap & Gaps */}
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  
                  {/* Detected Skills */}
                  <div className="space-y-3">
                    <h3 className="text-sm font-bold text-gray-800 dark:text-white flex items-center gap-1.5">
                      <CheckCircle className="w-4 h-4 text-green-500" /> Detected Core Skills ({activeAnalysis.detectedSkills ? activeAnalysis.detectedSkills.split(',').filter(s => s.trim()).length : 0})
                    </h3>
                    <div className="flex flex-wrap gap-2">
                      {activeAnalysis.detectedSkills && activeAnalysis.detectedSkills.split(',').map((skill, index) => {
                        const cleanSkill = skill.trim();
                        if (cleanSkill.length === 0) return null;
                        return (
                          <span key={index} className="bg-green-50 dark:bg-green-950/30 border border-green-200 dark:border-green-900 text-green-700 dark:text-green-300 text-xs px-2.5 py-1 rounded-md font-medium">
                            {cleanSkill}
                          </span>
                        );
                      })}
                      {(!activeAnalysis.detectedSkills || !activeAnalysis.detectedSkills.trim()) && (
                        <span className="text-xs text-gray-400 italic">No standard technical skills matched in PDF text.</span>
                      )}
                    </div>
                  </div>

                  {/* Missing Skills */}
                  <div className="space-y-3">
                    <h3 className="text-sm font-bold text-gray-800 dark:text-white flex items-center gap-1.5">
                      <AlertTriangle className="w-4 h-4 text-amber-500" /> Target Career Skill Gaps
                    </h3>
                    <div className="flex flex-wrap gap-2">
                      {activeAnalysis.missingSkills && activeAnalysis.missingSkills.split(',').map((skill, index) => {
                        const cleanSkill = skill.trim();
                        if (cleanSkill.length === 0) return null;
                        return (
                          <span key={index} className="bg-amber-50 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-900 text-amber-700 dark:text-amber-300 text-xs px-2.5 py-1 rounded-md font-medium">
                            {cleanSkill}
                          </span>
                        );
                      })}
                    </div>
                  </div>

                </div>

                {/* Recommendations */}
                <div className="space-y-3 border-t pt-4">
                  <h3 className="text-sm font-bold text-gray-800 dark:text-white flex items-center gap-1.5">
                    <Sparkles className="w-4 h-4 text-blue-500" /> Dynamic Recommendations to Elevate ATS Score
                  </h3>
                  <div className="bg-gray-50 dark:bg-gray-900/50 border border-gray-150 dark:border-gray-700 p-4 rounded-xl text-xs leading-relaxed text-gray-700 dark:text-gray-300 space-y-2 whitespace-pre-line">
                    {activeAnalysis.improvementSuggestions}
                  </div>
                </div>

                {/* Extracted PDF Text Preview */}
                {activeAnalysis.rawText && (
                  <div className="space-y-2 border-t pt-4">
                    <h4 className="text-xs font-bold text-gray-500 dark:text-gray-400 uppercase tracking-wider font-mono">
                      Extracted PDF Raw Text Snippet
                    </h4>
                    <div className="bg-gray-900 text-gray-200 p-3 rounded-xl text-[11px] font-mono max-h-36 overflow-y-auto whitespace-pre-wrap leading-relaxed opacity-90">
                      {activeAnalysis.rawText.substring(0, 800)}{activeAnalysis.rawText.length > 800 ? '...' : ''}
                    </div>
                  </div>
                )}

              </div>
            ) : (
              <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-8 rounded-2xl shadow-md text-center py-20">
                <FileText className="w-16 h-16 text-gray-300 dark:text-gray-600 mx-auto mb-4" />
                <h3 className="text-lg font-bold text-gray-900 dark:text-white">No Resume Selected</h3>
                <p className="text-sm text-gray-500 dark:text-gray-400 mt-2 max-w-sm mx-auto">
                  Upload a resume in the left panel to trigger parsing, or select an existing resume from history to view details.
                </p>
              </div>
            )}
          </div>

        </div>
      )}

      {/* ==================== TAB 2: AI BULLET POINT ENHANCER ==================== */}
      {activeTab === 'enhancer' && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
          <div className="space-y-1 border-b pb-4">
            <h2 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <Zap className="w-5 h-5 text-blue-600" /> AI Bullet Point Rewriter & Quantifier
            </h2>
            <p className="text-xs text-gray-500">
              Transform generic resume bullet points into high-impact, quantified achievement statements starting with strong action verbs.
            </p>
          </div>

          <form onSubmit={handleEnhanceBullet} className="space-y-4">
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-2">
                Paste your current resume bullet point:
              </label>
              <textarea
                value={bulletText}
                onChange={(e) => setBulletText(e.target.value)}
                placeholder="e.g. Worked on backend APIs for project and fixed database bugs"
                rows={3}
                className="w-full p-3 text-sm bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-700 rounded-xl focus:ring-2 focus:ring-blue-500 focus:outline-none"
              />
            </div>

            <button
              type="submit"
              disabled={!bulletText.trim() || enhancing}
              className="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white font-semibold text-xs rounded-xl shadow-md transition-colors flex items-center gap-2"
            >
              {enhancing ? 'AI Rewriting Bullet Point...' : 'Enhance & Quantify Bullet'}
              <ArrowRight className="w-4 h-4" />
            </button>
          </form>

          {/* Enhancement Results */}
          {enhancedResult && (
            <div className="space-y-4 border-t pt-4">
              <div className="flex justify-between items-center">
                <h3 className="text-sm font-bold text-gray-900 dark:text-white flex items-center gap-2">
                  <Sparkles className="w-4 h-4 text-blue-500" /> Enhanced Bullet Point Suggestions
                </h3>
                <span className="text-[11px] bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300 px-2.5 py-1 rounded-md font-semibold">
                  Target Career: {enhancedResult.targetCareer}
                </span>
              </div>

              <div className="space-y-3">
                {enhancedResult.suggestions && enhancedResult.suggestions.map((suggestion, idx) => (
                  <div key={idx} className="bg-gray-50 dark:bg-gray-900 p-4 rounded-xl border border-gray-200 dark:border-gray-700 flex justify-between items-start gap-4 hover:border-blue-300 transition-colors">
                    <p className="text-xs font-medium text-gray-800 dark:text-gray-200 leading-relaxed flex-1">
                      <span className="inline-block w-5 h-5 bg-blue-100 dark:bg-blue-950/60 text-blue-700 dark:text-blue-300 rounded-full text-[10px] font-bold text-center leading-5 mr-2">
                        {idx + 1}
                      </span>
                      {suggestion}
                    </p>

                    <button
                      onClick={() => copyToClipboard(suggestion, idx)}
                      className="px-3 py-1.5 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:bg-blue-50 dark:hover:bg-blue-950/30 text-xs font-bold rounded-lg text-gray-700 dark:text-gray-300 flex items-center gap-1.5 transition-colors shrink-0"
                    >
                      {copiedIndex === idx ? (
                        <>
                          <Check className="w-3.5 h-3.5 text-green-600" /> Copied!
                        </>
                      ) : (
                        <>
                          <Copy className="w-3.5 h-3.5 text-blue-600" /> Copy
                        </>
                      )}
                    </button>
                  </div>
                ))}
              </div>

              {/* Added Metrics & Action Verbs Metadata */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-xs pt-2">
                <div className="bg-green-50/50 dark:bg-green-950/20 border border-green-200 dark:border-green-900/40 p-3 rounded-xl">
                  <span className="font-bold text-green-800 dark:text-green-300 block mb-1">Power Action Verbs Added:</span>
                  <div className="flex flex-wrap gap-1.5">
                    {enhancedResult.actionVerbsUsed && enhancedResult.actionVerbsUsed.map((v, i) => (
                      <span key={i} className="bg-green-100 dark:bg-green-950/50 text-green-800 dark:text-green-300 px-2 py-0.5 rounded font-mono text-[11px]">
                        {v}
                      </span>
                    ))}
                  </div>
                </div>

                <div className="bg-purple-50/50 dark:bg-purple-950/20 border border-purple-200 dark:border-purple-900/40 p-3 rounded-xl">
                  <span className="font-bold text-purple-800 dark:text-purple-300 block mb-1">Quantified Metrics Integrated:</span>
                  <div className="flex flex-wrap gap-1.5">
                    {enhancedResult.quantifiedMetricsAdded && enhancedResult.quantifiedMetricsAdded.map((m, i) => (
                      <span key={i} className="bg-purple-100 dark:bg-purple-950/50 text-purple-800 dark:text-purple-300 px-2 py-0.5 rounded font-mono text-[11px]">
                        {m}
                      </span>
                    ))}
                  </div>
                </div>
              </div>

            </div>
          )}
        </div>
      )}

      {/* ==================== TAB 3: SIDE-BY-SIDE RESUME COMPARISON ==================== */}
      {activeTab === 'compare' && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
          <div className="space-y-1 border-b pb-4">
            <h2 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
              <GitCompare className="w-5 h-5 text-blue-600" /> Side-by-Side Multi-Resume Comparison Matrix
            </h2>
            <p className="text-xs text-gray-500">
              Select two uploaded resumes from your history to perform side-by-side metric comparison, score differentials, and winner analysis.
            </p>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-4 items-end">
            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">
                Select Resume 1:
              </label>
              <select
                value={compareId1}
                onChange={(e) => setCompareId1(e.target.value)}
                className="w-full p-2.5 text-xs bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-700 rounded-xl font-medium"
              >
                <option value="">Select a resume...</option>
                {resumes.map(r => (
                  <option key={r.id} value={r.id}>
                    {r.fileName} (Score: {r.score}%)
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">
                Select Resume 2:
              </label>
              <select
                value={compareId2}
                onChange={(e) => setCompareId2(e.target.value)}
                className="w-full p-2.5 text-xs bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-700 rounded-xl font-medium"
              >
                <option value="">Select a resume...</option>
                {resumes.map(r => (
                  <option key={r.id} value={r.id}>
                    {r.fileName} (Score: {r.score}%)
                  </option>
                ))}
              </select>
            </div>

            <div>
              <button
                onClick={handleCompare}
                disabled={!compareId1 || !compareId2 || compareId1 === compareId2 || comparing}
                className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white text-xs font-semibold rounded-xl transition-colors flex items-center justify-center gap-2"
              >
                {comparing ? 'Analyzing Resumes...' : 'Execute Comparison'}
              </button>
            </div>
          </div>

          {/* Comparison Output Table */}
          {comparisonResult && (
            <div className="space-y-6 border-t pt-6">
              
              {/* Summary Winner Card */}
              <div className="bg-gradient-to-r from-blue-50 to-indigo-50 dark:from-blue-950/30 dark:to-indigo-950/30 border border-blue-200 dark:border-blue-900 p-4 rounded-xl flex items-center justify-between gap-4">
                <div>
                  <h3 className="text-sm font-extrabold text-blue-900 dark:text-blue-200">
                    Winner: {comparisonResult.winnerFileName}
                  </h3>
                  <p className="text-xs text-blue-800 dark:text-blue-300 mt-0.5">
                    {comparisonResult.comparisonSummary}
                  </p>
                </div>
                <div className="bg-blue-600 text-white px-3 py-1.5 rounded-lg text-xs font-extrabold shrink-0">
                  +{comparisonResult.scoreDiff} pts Advantage
                </div>
              </div>

              {/* Side by Side Grid */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                
                {/* Resume 1 Card */}
                <div className="bg-gray-50 dark:bg-gray-900 p-5 rounded-2xl border border-gray-200 dark:border-gray-700 space-y-4">
                  <div className="flex justify-between items-center border-b pb-3">
                    <h4 className="text-sm font-bold truncate text-gray-900 dark:text-white">
                      {comparisonResult.resume1.fileName}
                    </h4>
                    <span className="text-lg font-extrabold text-blue-600">
                      {comparisonResult.resume1.score}%
                    </span>
                  </div>

                  <div className="grid grid-cols-3 gap-2 text-center text-xs">
                    <div className="bg-white dark:bg-gray-800 p-2 rounded-lg border border-gray-200 dark:border-gray-700">
                      <div className="font-bold text-gray-800 dark:text-white">{comparisonResult.resume1.wordCount}</div>
                      <div className="text-[10px] text-gray-500">Words</div>
                    </div>

                    <div className="bg-white dark:bg-gray-800 p-2 rounded-lg border border-gray-200 dark:border-gray-700">
                      <div className="font-bold text-purple-600">{comparisonResult.resume1.quantifiableMetricsCount}</div>
                      <div className="text-[10px] text-gray-500">Metrics</div>
                    </div>

                    <div className="bg-white dark:bg-gray-800 p-2 rounded-lg border border-gray-200 dark:border-gray-700">
                      <div className="font-bold text-indigo-600">{comparisonResult.resume1.actionVerbsCount}</div>
                      <div className="text-[10px] text-gray-500">Action Verbs</div>
                    </div>
                  </div>

                  <div>
                    <span className="text-[11px] font-bold text-gray-600 dark:text-gray-400 block mb-1">Detected Technical Skills:</span>
                    <div className="flex flex-wrap gap-1">
                      {comparisonResult.resume1.detectedSkills && comparisonResult.resume1.detectedSkills.split(',').map((s, i) => (
                        <span key={i} className="bg-green-50 text-green-700 dark:bg-green-950/40 dark:text-green-300 text-[10px] px-2 py-0.5 rounded font-medium">
                          {s.trim()}
                        </span>
                      ))}
                    </div>
                  </div>
                </div>

                {/* Resume 2 Card */}
                <div className="bg-gray-50 dark:bg-gray-900 p-5 rounded-2xl border border-gray-200 dark:border-gray-700 space-y-4">
                  <div className="flex justify-between items-center border-b pb-3">
                    <h4 className="text-sm font-bold truncate text-gray-900 dark:text-white">
                      {comparisonResult.resume2.fileName}
                    </h4>
                    <span className="text-lg font-extrabold text-blue-600">
                      {comparisonResult.resume2.score}%
                    </span>
                  </div>

                  <div className="grid grid-cols-3 gap-2 text-center text-xs">
                    <div className="bg-white dark:bg-gray-800 p-2 rounded-lg border border-gray-200 dark:border-gray-700">
                      <div className="font-bold text-gray-800 dark:text-white">{comparisonResult.resume2.wordCount}</div>
                      <div className="text-[10px] text-gray-500">Words</div>
                    </div>

                    <div className="bg-white dark:bg-gray-800 p-2 rounded-lg border border-gray-200 dark:border-gray-700">
                      <div className="font-bold text-purple-600">{comparisonResult.resume2.quantifiableMetricsCount}</div>
                      <div className="text-[10px] text-gray-500">Metrics</div>
                    </div>

                    <div className="bg-white dark:bg-gray-800 p-2 rounded-lg border border-gray-200 dark:border-gray-700">
                      <div className="font-bold text-indigo-600">{comparisonResult.resume2.actionVerbsCount}</div>
                      <div className="text-[10px] text-gray-500">Action Verbs</div>
                    </div>
                  </div>

                  <div>
                    <span className="text-[11px] font-bold text-gray-600 dark:text-gray-400 block mb-1">Detected Technical Skills:</span>
                    <div className="flex flex-wrap gap-1">
                      {comparisonResult.resume2.detectedSkills && comparisonResult.resume2.detectedSkills.split(',').map((s, i) => (
                        <span key={i} className="bg-green-50 text-green-700 dark:bg-green-950/40 dark:text-green-300 text-[10px] px-2 py-0.5 rounded font-medium">
                          {s.trim()}
                        </span>
                      ))}
                    </div>
                  </div>
                </div>

              </div>

              {/* Key Differential Insights */}
              <div className="space-y-2 border-t pt-4">
                <h4 className="text-xs font-bold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                  Key Contrast Findings
                </h4>
                <div className="space-y-1.5 text-xs text-gray-700 dark:text-gray-300">
                  {comparisonResult.keyDifferences && comparisonResult.keyDifferences.map((diff, i) => (
                    <div key={i} className="flex items-center gap-2">
                      <div className="w-1.5 h-1.5 rounded-full bg-blue-600"></div>
                      <span>{diff}</span>
                    </div>
                  ))}
                </div>
              </div>

            </div>
          )}
        </div>
      )}

    </div>
  );
}
