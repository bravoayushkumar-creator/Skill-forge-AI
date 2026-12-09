import React, { useState, useEffect, useRef, useMemo } from 'react';
import api from '../services/api';
import { createSpeechRecognitionService } from '../services/speechRecognitionService';
import { createSpeechSynthesisService } from '../services/speechSynthesisService';
import {
  MessageSquareText, PlayCircle, CheckCircle, Sparkles, Cpu,
  Mic, MicOff, Volume2, VolumeX, Square, Send, Plus, Zap, AlertCircle,
  HelpCircle, ChevronLeft, ChevronRight, Info, ShieldAlert,
  LayoutList, Focus, Loader, Pause, Play, RotateCcw, Radio, Headphones,
  Trash2, Download, Clock, Trophy, Target, BookOpen, RefreshCw, ChevronDown, ChevronUp
} from 'lucide-react';

const FOCUS_TOPICS = [
  'All Topics (Role + Skill Gaps)',
  'Java & Spring Boot',
  'React & Frontend',
  'System Design & Architecture',
  'Databases & SQL',
  'Docker, Cloud & CI/CD',
  'Python, Data & AI/ML',
  'DSA & Problem Solving',
];

const INTERVIEW_PRESETS = [
  { label: 'Backend & System Design', role: 'Java Backend Developer', difficulty: 'INTERMEDIATE', type: 'TECHNICAL', topic: 'Java & Spring Boot', count: 5 },
  { label: 'React Frontend', role: 'Frontend Developer', difficulty: 'INTERMEDIATE', type: 'TECHNICAL', topic: 'React & Frontend', count: 5 },
  { label: 'FAANG Hard Round', role: 'Full-Stack Developer', difficulty: 'ADVANCED', type: 'TECHNICAL', topic: 'System Design & Architecture', count: 5 },
  { label: 'STAR Behavioral', role: 'Software Engineer', difficulty: 'INTERMEDIATE', type: 'BEHAVIORAL', topic: 'All Topics (Role + Skill Gaps)', count: 3 },
];

const PIPELINE_STEPS = [
  { id: 'mic',       label: '1. Mic Ready' },
  { id: 'tts_q',     label: '2. AI Reads Question' },
  { id: 'listening', label: '3. Speech → Text' },
  { id: 'ai',        label: '4. AI Evaluation' },
  { id: 'tts_fb',    label: '5. AI Speaks Feedback' },
];

export default function InterviewPrep() {
  // Decoupled STT & TTS services behind provider interfaces
  const sttRef = useRef(null);
  const ttsRef = useRef(null);
  if (!sttRef.current) sttRef.current = createSpeechRecognitionService();
  if (!ttsRef.current) ttsRef.current = createSpeechSynthesisService();

  const sttCaps = useMemo(() => sttRef.current.getCapabilities(), []);
  const ttsCaps = useMemo(() => ttsRef.current.getCapabilities(), []);

  // Core interview state
  const [history, setHistory]             = useState([]);
  const [stats, setStats]                 = useState(null);
  const [activeSession, setActiveSession] = useState(null);
  const [currentIdx, setCurrentIdx]       = useState(0);
  const [viewMode, setViewMode]           = useState('focused'); // 'focused' | 'all'

  // Setup configuration form
  const [targetRole, setTargetRole]       = useState('Java Backend Developer');
  const [difficulty, setDifficulty]       = useState('INTERMEDIATE');
  const [interviewType, setInterviewType] = useState('TECHNICAL');
  const [focusTopic, setFocusTopic]       = useState(FOCUS_TOPICS[0]);
  const [questionCount, setQuestionCount] = useState(3);
  const [timeLimitSec, setTimeLimitSec]   = useState(0); // 0 = untimed, 120, 180, 300

  // Answers & per-question evaluation state
  const [studentAnswers, setStudentAnswers] = useState({});
  const [evaluatedMap, setEvaluatedMap]     = useState({});
  const [showHints, setShowHints]           = useState({});
  const [showIdealMap, setShowIdealMap]     = useState({});
  const [elapsedSec, setElapsedSec]         = useState(0);

  // Loading & feedback alerts
  const [loading, setLoading]               = useState(true);
  const [generating, setGenerating]         = useState(false);
  const [addingQuestion, setAddingQuestion] = useState(false);
  const [evaluatingId, setEvaluatingId]     = useState(null);
  const [submitting, setSubmitting]         = useState(false);
  const [error, setError]                   = useState('');
  const [success, setSuccess]               = useState('');

  // Voice Interaction Engine state (STT + TTS)
  const [micPermission, setMicPermission] = useState('prompt');
  const [isRecording, setIsRecording]     = useState(false);
  const [interimText, setInterimText]     = useState('');
  const [voiceNotice, setVoiceNotice]     = useState('');
  const [voiceError, setVoiceError]       = useState('');
  const [showPermissionHelp, setShowPermissionHelp] = useState(false);

  // Enhanced AI Voice Output (TTS) state
  const [voices, setVoices]               = useState([]);
  const [selectedVoiceURI, setSelectedVoiceURI] = useState('');
  const [isSpeaking, setIsSpeaking]       = useState(false);
  const [isPaused, setIsPaused]           = useState(false);
  const [speakingKind, setSpeakingKind]   = useState(''); // 'question' | 'feedback' | 'test'
  const [spokenCaption, setSpokenCaption] = useState('');
  const [lastSpokenText, setLastSpokenText] = useState('');
  const [autoSpeak, setAutoSpeak]         = useState(true);
  const [autoListenAfterQ, setAutoListenAfterQ] = useState(false);
  const [speechRate, setSpeechRate]       = useState(1.0);
  const [speechVolume, setSpeechVolume]   = useState(1.0);
  const [autoplayBlocked, setAutoplayBlocked] = useState(false);

  // Refs for guards and latest async state
  const inFlightEvalRef = useRef(false);
  const lastEvaluatedSigRef = useRef({});
  const activeQuestionIdRef = useRef(null);
  const autoListenRef = useRef(autoListenAfterQ);
  const micPermRef = useRef(micPermission);
  const autoSpeakTimerRef = useRef(null);

  const questions = activeSession?.questions || [];
  const currentQuestion = questions[currentIdx] || null;

  useEffect(() => {
    activeQuestionIdRef.current = currentQuestion?.questionId || null;
  }, [currentQuestion]);

  useEffect(() => {
    autoListenRef.current = autoListenAfterQ;
  }, [autoListenAfterQ]);

  useEffect(() => {
    micPermRef.current = micPermission;
  }, [micPermission]);

  useEffect(() => {
    // Load available browser TTS voices + subscribe to async voice loading
    const initialVoices = ttsRef.current.getVoices();
    if (initialVoices.length) setVoices(initialVoices);
    const unsubVoices = ttsRef.current.onVoicesChanged((loaded) => {
      setVoices(loaded);
    });

    const init = async () => {
      try {
        const [histRes, profRes, statsRes, perm] = await Promise.allSettled([
          api.get('/api/interviews'),
          api.get('/api/profile'),
          api.get('/api/interviews/stats'),
          sttRef.current.checkPermission(),
        ]);
        if (histRes.status === 'fulfilled') setHistory(histRes.value.data || []);
        if (profRes.status === 'fulfilled' && profRes.value.data?.targetCareer) {
          setTargetRole(profRes.value.data.targetCareer);
        }
        if (statsRes.status === 'fulfilled') setStats(statsRes.value.data);
        if (perm.status === 'fulfilled') setMicPermission(perm.value);
      } catch {
        setError('Failed to fetch interview history.');
      } finally {
        setLoading(false);
      }
    };
    init();

    return () => {
      if (autoSpeakTimerRef.current) clearTimeout(autoSpeakTimerRef.current);
      sttRef.current?.abort();
      ttsRef.current?.stop();
      unsubVoices?.();
    };
  }, []);

  // Question answer timer while session is active
  useEffect(() => {
    if (!activeSession || activeSession.status !== 'IN_PROGRESS') return;
    setElapsedSec(0);
    const id = setInterval(() => setElapsedSec((s) => s + 1), 1000);
    return () => clearInterval(id);
  }, [activeSession?.id, activeSession?.status, currentIdx]);

  const formatDuration = (sec) => {
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  };

  const fetchHistory = async () => {
    try {
      const [res, statsRes] = await Promise.allSettled([
        api.get('/api/interviews'),
        api.get('/api/interviews/stats'),
      ]);
      if (res.status === 'fulfilled') setHistory(res.value.data || []);
      if (statsRes.status === 'fulfilled') setStats(statsRes.value.data);
    } catch {}
  };

  const applyPreset = (preset) => {
    setTargetRole(preset.role);
    setDifficulty(preset.difficulty);
    setInterviewType(preset.type);
    setFocusTopic(preset.topic);
    setQuestionCount(preset.count);
  };

  const handleDeleteSession = async (e, id) => {
    e.stopPropagation();
    if (!window.confirm('Delete this interview session from history?')) return;
    try {
      await api.delete(`/api/interviews/${id}`);
      if (activeSession?.id === id) {
        setActiveSession(null);
      }
      fetchHistory();
      setSuccess('Interview session deleted.');
    } catch {
      setError('Failed to delete interview session.');
    }
  };

  const insertStarTemplate = (questionId) => {
    const existing = (studentAnswers[questionId] || '').trim();
    const starPrompt = `Situation: \nTask: \nAction: \nResult: `;
    handleAnswerChange(questionId, existing ? `${existing}\n\n${starPrompt}` : starPrompt);
  };

  const handleDownloadReport = () => {
    if (!activeSession) return;
    const lines = [
      `# SkillForge AI Mock Interview Report`,
      `Role: ${activeSession.targetRole}`,
      `Difficulty: ${activeSession.difficulty} | Type: ${activeSession.interviewType}`,
      `Overall Score: ${activeSession.score}%`,
      `Criteria: Accuracy ${activeSession.technicalAccuracy}% | Completeness ${activeSession.completeness}% | Relevance ${activeSession.relevance}% | Communication ${activeSession.communication}% | Clarity ${activeSession.clarity}%`,
      '',
      ...(activeSession.questions || []).flatMap((q, idx) => [
        `## Q${idx + 1} (${q.category}) — Score: ${q.score ?? 0}/100`,
        `**Question:** ${q.questionText}`,
        `**Your Answer:** ${q.studentAnswer || '(Not answered)'}`,
        `**Feedback:** ${q.aiFeedback || 'N/A'}`,
        q.idealAnswer ? `**Model Answer:** ${q.idealAnswer}` : '',
        '',
      ]),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/markdown' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `interview-report-${activeSession.id}.md`;
    a.click();
    URL.revokeObjectURL(url);
  };

  /* ─── TTS Controls (AI Voice Reading Questions & Feedback) ─────────────── */

  const stopAISpeech = () => {
    if (autoSpeakTimerRef.current) {
      clearTimeout(autoSpeakTimerRef.current);
      autoSpeakTimerRef.current = null;
    }
    ttsRef.current.stop();
    setIsSpeaking(false);
    setIsPaused(false);
    setSpeakingKind('');
  };

  const pauseOrResumeAISpeech = () => {
    if (!isSpeaking) return;
    if (isPaused) {
      ttsRef.current.resume();
      setIsPaused(false);
    } else {
      ttsRef.current.pause();
      setIsPaused(true);
    }
  };

  const speakText = (text, kind = 'question', questionIdForAutoListen = null) => {
    if (!ttsCaps.isSupported || !text?.trim()) return;
    setAutoplayBlocked(false);
    setLastSpokenText(text);
    setSpokenCaption(text);
    setSpeakingKind(kind);
    setIsPaused(false);

    // Stop mic if recording before AI speaks to prevent feedback loop
    if (isRecording) {
      sttRef.current.stop();
      setIsRecording(false);
      setInterimText('');
    }

    ttsRef.current.speak(
      text,
      {
        rate: speechRate,
        volume: speechVolume,
        lang: 'en-US',
        voiceURI: selectedVoiceURI,
      },
      {
        onStart: (chunk) => {
          setIsSpeaking(true);
          setIsPaused(false);
          if (chunk) setSpokenCaption(chunk);
        },
        onChunk: (chunk) => {
          setSpokenCaption(chunk);
        },
        onEnd: () => {
          setIsSpeaking(false);
          setIsPaused(false);
          setSpeakingKind('');
          // Hands-free mode: automatically open mic after AI finishes reading a question
          if (
            kind === 'question' &&
            autoListenRef.current &&
            micPermRef.current === 'granted' &&
            questionIdForAutoListen
          ) {
            autoSpeakTimerRef.current = setTimeout(() => {
              startVoiceRecording(questionIdForAutoListen);
            }, 550);
          }
        },
        onInterrupted: () => {
          setIsSpeaking(false);
          setIsPaused(false);
          setSpeakingKind('');
        },
        onAutoplayBlocked: (msg) => {
          setIsSpeaking(false);
          setIsPaused(false);
          setSpeakingKind('');
          setAutoplayBlocked(true);
          setVoiceNotice(msg);
        },
        onError: (msg) => {
          setIsSpeaking(false);
          setIsPaused(false);
          setSpeakingKind('');
          setVoiceNotice(`AI Voice notice: ${msg}`);
        },
        onUnsupported: () => {
          setIsSpeaking(false);
          setSpeakingKind('');
        },
      }
    );
  };

  const speakQuestionAloud = (q, indexNum) => {
    if (!q?.questionText) return;
    ttsRef.current.warmUp();
    const categoryLabel = (q.category || 'Interview').replace('_', ' ').toLowerCase();
    const speech = `Question ${indexNum + 1}, ${categoryLabel}. ${q.questionText}`;
    speakText(speech, 'question', q.questionId);
  };

  const handleTestAIVoice = () => {
    ttsRef.current.warmUp();
    speakText(
      `Hello! I am your SkillForge AI Interviewer. I will read each ${targetRole} question aloud clearly, listen to your answer, and speak personalized feedback.`,
      'test'
    );
  };

  /* ─── STT Controls (User Microphone) ───────────────────────────────────── */

  const handleRequestPermission = async () => {
    setVoiceError('');
    setVoiceNotice('');
    const result = await sttRef.current.requestMicrophonePermission();
    setMicPermission(result.state);
    if (!result.granted) {
      setVoiceError(result.message);
      setShowPermissionHelp(true);
      return false;
    }
    setVoiceNotice('Microphone permission granted! Click "Start Voice Answer" or turn on Hands-Free Mode.');
    setShowPermissionHelp(false);
    return true;
  };

  const startVoiceRecording = async (targetQuestionId) => {
    setVoiceError('');
    setVoiceNotice('');

    if (!sttCaps.isSupported) {
      setVoiceError(
        'Live speech recognition is not supported in this browser. Please type your answer in the text box below.'
      );
      return;
    }

    // Interrupt AI speech immediately when user begins speaking
    if (isSpeaking) {
      stopAISpeech();
    }

    if (micPermRef.current !== 'granted') {
      const ok = await handleRequestPermission();
      if (!ok) return;
    }

    const qId = targetQuestionId || activeQuestionIdRef.current;
    if (!qId) return;

    setInterimText('');

    sttRef.current.start(
      { lang: 'en-US', continuous: true, interimResults: true, silenceTimeoutMs: 10000, maxDurationMs: 90000 },
      {
        onStart: () => {
          setIsRecording(true);
          setVoiceNotice('Listening… speak clearly. Say "repeat question" anytime to hear the question again.');
        },
        onInterimResult: (chunk) => {
          setInterimText(chunk);
        },
        onFinalResult: (chunk) => {
          setInterimText('');
          const normalizedCmd = chunk.toLowerCase().replace(/[.!?]/g, '').trim();
          if (normalizedCmd === 'repeat question' || normalizedCmd === 'repeat the question' || normalizedCmd === 'read again') {
            const q = (activeSession?.questions || []).find((item) => item.questionId === qId);
            const idx = (activeSession?.questions || []).findIndex((item) => item.questionId === qId);
            if (q) {
              speakQuestionAloud(q, idx >= 0 ? idx : 0);
            }
            return;
          }
          setStudentAnswers((prev) => {
            const existing = (prev[qId] || '').trim();
            const updated = existing ? `${existing} ${chunk}` : chunk;
            return { ...prev, [qId]: updated };
          });
        },
        onSilenceTimeout: (msg) => {
          setIsRecording(false);
          setInterimText('');
          setVoiceNotice(msg);
        },
        onTimeout: (msg) => {
          setIsRecording(false);
          setInterimText('');
          setVoiceNotice(msg);
        },
        onError: (code, friendlyMsg) => {
          setIsRecording(false);
          setInterimText('');
          if (code === 'not-allowed' || code === 'service-not-allowed') {
            setMicPermission('denied');
            setShowPermissionHelp(true);
          }
          if (code !== 'aborted') {
            setVoiceError(friendlyMsg);
          }
        },
        onEnd: () => {
          setIsRecording(false);
          setInterimText('');
        },
      }
    );
  };

  const stopVoiceRecording = () => {
    sttRef.current.stop();
    setIsRecording(false);
    setInterimText('');
    setVoiceNotice('Recording stopped. Review or edit your transcript, then click "Evaluate Answer + AI Voice".');
  };

  /* ─── Session & Question Actions ───────────────────────────────────────── */

  const handleStartSession = async (e) => {
    e.preventDefault();
    ttsRef.current.warmUp(); // Unlock browser audio on user submit gesture
    stopAISpeech();
    if (isRecording) stopVoiceRecording();

    setGenerating(true);
    setError('');
    setSuccess('');
    setVoiceError('');
    setVoiceNotice('');
    setStudentAnswers({});
    setEvaluatedMap({});
    lastEvaluatedSigRef.current = {};

    try {
      const res = await api.post('/api/interviews', {
        targetRole,
        difficulty,
        interviewType,
        questionCount,
        focusTopic: focusTopic.startsWith('All Topics') ? '' : focusTopic,
      });
      setActiveSession(res.data);
      setCurrentIdx(0);
      setSuccess(`Generated ${res.data.questions?.length || 0} fresh non-repeating questions!`);
      const firstQ = res.data.questions?.[0];
      if (autoSpeak && firstQ?.questionText) {
        speakQuestionAloud(firstQ, 0);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to start interview session.');
    } finally {
      setGenerating(false);
    }
  };

  const handleAnswerChange = (questionId, value) => {
    setStudentAnswers((prev) => ({ ...prev, [questionId]: value }));
  };

  const handleEvaluateQuestion = async (questionObj) => {
    const q = questionObj || currentQuestion;
    if (!q) return;

    const answerText = (studentAnswers[q.questionId] || '').trim();
    if (!answerText) {
      setError('Please speak or type an answer before submitting for AI evaluation.');
      return;
    }

    if (inFlightEvalRef.current) return;
    const sig = `${q.questionId}::${answerText}`;
    if (lastEvaluatedSigRef.current[q.questionId] === sig) {
      setVoiceNotice('This exact answer was already evaluated. Edit your answer or move to the next question.');
      return;
    }

    ttsRef.current.warmUp();
    if (isRecording) stopVoiceRecording();
    stopAISpeech();

    inFlightEvalRef.current = true;
    setEvaluatingId(q.questionId);
    setError('');
    setSuccess('');

    try {
      const res = await api.post(`/api/interviews/${activeSession.id}/questions/${q.questionId}/evaluate`, {
        answer: answerText,
      });

      const evaluatedQ = res.data.question;
      const spokenResponse = res.data.spokenResponse;

      lastEvaluatedSigRef.current[q.questionId] = sig;
      setEvaluatedMap((prev) => ({
        ...prev,
        [q.questionId]: { question: evaluatedQ, spokenResponse },
      }));

      setSuccess(`Question evaluated! Score: ${evaluatedQ.score}/100`);

      if (autoSpeak && spokenResponse) {
        speakText(spokenResponse, 'feedback');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to evaluate answer.');
    } finally {
      inFlightEvalRef.current = false;
      setEvaluatingId(null);
    }
  };

  const handleAddDynamicQuestion = async (mode = 'NEW_QUESTION') => {
    if (!activeSession || activeSession.status !== 'IN_PROGRESS' || addingQuestion) return;
    ttsRef.current.warmUp();
    stopAISpeech();
    if (isRecording) stopVoiceRecording();

    setAddingQuestion(true);
    setError('');
    setSuccess('');

    try {
      const prevQ = currentQuestion?.questionText || '';
      const prevA = currentQuestion ? (studentAnswers[currentQuestion.questionId] || '') : '';
      const res = await api.post(`/api/interviews/${activeSession.id}/next-question`, {
        mode,
        focusTopic: focusTopic.startsWith('All Topics') ? '' : focusTopic,
        previousQuestion: prevQ,
        previousAnswer: prevA,
      });

      const newQ = res.data.question;
      const updatedQuestions = [...(activeSession.questions || []), newQ];
      setActiveSession((prev) => ({
        ...prev,
        questionCount: updatedQuestions.length,
        questions: updatedQuestions,
      }));
      const newIndex = updatedQuestions.length - 1;
      setCurrentIdx(newIndex);
      setSuccess(
        mode === 'FOLLOW_UP'
          ? 'Generated an adaptive AI follow-up question based on your response!'
          : 'Generated a new unique interview question!'
      );
      if (autoSpeak && newQ?.questionText) {
        speakQuestionAloud(newQ, newIndex);
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Could not generate next question.');
    } finally {
      setAddingQuestion(false);
    }
  };

  const handleSubmitSession = async (e) => {
    if (e) e.preventDefault();
    if (!activeSession || submitting) return;

    const answeredCount = questions.filter((q) => (studentAnswers[q.questionId] || '').trim().length > 0).length;
    if (answeredCount === 0) {
      setError('Please answer at least one question before finishing the interview session.');
      return;
    }

    ttsRef.current.warmUp();
    if (isRecording) stopVoiceRecording();
    stopAISpeech();

    setSubmitting(true);
    setError('');
    setSuccess('');

    try {
      const res = await api.post(`/api/interviews/${activeSession.id}/submit`, {
        answers: studentAnswers,
      });
      setActiveSession(res.data);
      setSuccess(`Mock interview completed! Final Average Score: ${res.data.score}% (+${100 + 2 * res.data.score} XP)`);
      fetchHistory();
      if (autoSpeak) {
        speakText(`Interview complete. Your overall score is ${res.data.score} percent. Great effort!`, 'feedback');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Evaluation failed. Please try again.');
    } finally {
      setSubmitting(false);
    }
  };

  const selectPastSession = async (id) => {
    stopAISpeech();
    if (isRecording) stopVoiceRecording();
    setLoading(true);
    setError('');
    try {
      const res = await api.get(`/api/interviews/${id}`);
      setActiveSession(res.data);
      setCurrentIdx(0);
      const prefilled = {};
      const restoredEval = {};
      (res.data.questions || []).forEach((q) => {
        if (q.studentAnswer) prefilled[q.questionId] = q.studentAnswer;
        if (q.aiFeedback && q.studentAnswer) {
          restoredEval[q.questionId] = {
            question: q,
            spokenResponse: `Score ${q.score} out of 100. ${q.strengths || ''} ${q.improvementSuggestions || ''}`.trim(),
          };
        }
      });
      setStudentAnswers(prefilled);
      setEvaluatedMap(restoredEval);
    } catch {
      setError('Failed to load session details.');
    } finally {
      setLoading(false);
    }
  };

  const goToQuestion = (idx) => {
    if (idx < 0 || idx >= questions.length) return;
    ttsRef.current.warmUp();
    if (isRecording) stopVoiceRecording();
    stopAISpeech();
    setCurrentIdx(idx);
    const targetQ = questions[idx];
    if (autoSpeak && activeSession?.status === 'IN_PROGRESS' && targetQ?.questionText) {
      speakQuestionAloud(targetQ, idx);
    }
  };

  const activePipelineStep = isSpeaking
    ? (speakingKind === 'feedback' ? 'tts_fb' : 'tts_q')
    : evaluatingId || submitting || generating || addingQuestion
    ? 'ai'
    : isRecording
    ? 'listening'
    : 'mic';

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600" />
      </div>
    );
  }

  return (
    <div className="space-y-5">
      {/* TOP VOICE STUDIO HEADER & HONEST CAPABILITY NOTICE */}
      <div className="bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 text-white rounded-2xl p-4 md:p-5 border border-indigo-500/20 shadow-lg space-y-3">
        <div className="flex flex-col lg:flex-row lg:items-center justify-between gap-4">
          <div className="space-y-1">
            <div className="flex items-center gap-2 flex-wrap">
              <span className="px-2.5 py-0.5 rounded-full text-[10px] font-extrabold uppercase tracking-wider bg-indigo-500/25 text-indigo-200 border border-indigo-400/30 flex items-center gap-1">
                <Headphones className="w-3 h-3" />AI Voice Interviewer Studio
              </span>
              <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold ${sttCaps.isSupported ? 'bg-emerald-500/20 text-emerald-300' : 'bg-amber-500/20 text-amber-300'}`}>
                STT: {sttCaps.isSupported ? 'Mic Speech-to-Text Ready' : 'Unsupported (Text Fallback)'}
              </span>
              <span className={`px-2.5 py-0.5 rounded-full text-[10px] font-bold ${ttsCaps.isSupported ? 'bg-emerald-500/20 text-emerald-300' : 'bg-amber-500/20 text-amber-300'}`}>
                TTS: {ttsCaps.isSupported ? `AI Voice Ready (${voices.length} voices)` : 'Text-Only Mode'}
              </span>
            </div>
            <p className="text-xs text-slate-300">
              AI Interviewer reads questions aloud so you can hear them, listens to your spoken or typed answers, and speaks instant multi-criteria feedback.
            </p>
            <p className="text-[11px] text-slate-400 flex items-center gap-1.5">
              <Info className="w-3.5 h-3.5 shrink-0 text-cyan-400" />
              {sttCaps.limitationNotice}
            </p>
          </div>

          <div className="flex items-center gap-2 flex-wrap shrink-0">
            {ttsCaps.isSupported && (
              <button
                type="button"
                onClick={handleTestAIVoice}
                className="px-3 py-2 bg-white/10 hover:bg-white/20 border border-white/20 text-white rounded-xl text-xs font-bold flex items-center gap-1.5"
              >
                <Volume2 className="w-3.5 h-3.5 text-cyan-300" />Test AI Voice
              </button>
            )}

            <button
              type="button"
              onClick={() => setAutoSpeak((v) => !v)}
              className={`px-3 py-2 rounded-xl text-xs font-bold flex items-center gap-1.5 border transition-colors ${
                autoSpeak
                  ? 'bg-indigo-600 border-indigo-400 text-white'
                  : 'bg-slate-800 border-slate-700 text-slate-300'
              }`}
            >
              {autoSpeak ? <Volume2 className="w-3.5 h-3.5" /> : <VolumeX className="w-3.5 h-3.5" />}
              Auto-Read Qs: {autoSpeak ? 'ON' : 'OFF'}
            </button>

            {sttCaps.isSupported && ttsCaps.isSupported && (
              <button
                type="button"
                onClick={async () => {
                  if (!autoListenAfterQ && micPermission !== 'granted') {
                    const ok = await handleRequestPermission();
                    if (!ok) return;
                  }
                  setAutoListenAfterQ((v) => !v);
                }}
                title="Automatically start your mic right after AI finishes reading each question"
                className={`px-3 py-2 rounded-xl text-xs font-bold flex items-center gap-1.5 border transition-colors ${
                  autoListenAfterQ
                    ? 'bg-emerald-600 border-emerald-400 text-white'
                    : 'bg-slate-800 border-slate-700 text-slate-300'
                }`}
              >
                <Radio className="w-3.5 h-3.5" />
                Hands-Free Mic: {autoListenAfterQ ? 'ON' : 'OFF'}
              </button>
            )}
          </div>
        </div>

        {/* Voice Settings Strip (Voice Picker, Speed, Volume) */}
        {ttsCaps.isSupported && (
          <div className="pt-2.5 border-t border-white/10 flex flex-wrap items-center gap-3 text-xs">
            <div className="flex items-center gap-2">
              <span className="text-[11px] font-bold text-slate-300">AI Voice:</span>
              <select
                value={selectedVoiceURI}
                onChange={(e) => setSelectedVoiceURI(e.target.value)}
                className="px-2.5 py-1.5 rounded-lg text-xs bg-slate-800 border border-slate-700 text-slate-100 max-w-[230px]"
              >
                <option value="">Auto (Best English Voice)</option>
                {voices.map((v) => (
                  <option key={v.voiceURI} value={v.voiceURI}>
                    {v.name} ({v.lang})
                  </option>
                ))}
              </select>
            </div>

            <div className="flex items-center gap-2">
              <span className="text-[11px] font-bold text-slate-300">Speed:</span>
              <select
                value={speechRate}
                onChange={(e) => setSpeechRate(Number(e.target.value))}
                className="px-2.5 py-1.5 rounded-lg text-xs bg-slate-800 border border-slate-700 text-slate-100"
              >
                <option value={0.85}>0.85x Slow</option>
                <option value={1.0}>1.0x Normal</option>
                <option value={1.15}>1.15x Clear Fast</option>
                <option value={1.25}>1.25x Rapid</option>
              </select>
            </div>

            <div className="flex items-center gap-2">
              <span className="text-[11px] font-bold text-slate-300">Volume:</span>
              <select
                value={speechVolume}
                onChange={(e) => setSpeechVolume(Number(e.target.value))}
                className="px-2.5 py-1.5 rounded-lg text-xs bg-slate-800 border border-slate-700 text-slate-100"
              >
                <option value={0.6}>60%</option>
                <option value={0.85}>85%</option>
                <option value={1.0}>100% Max</option>
              </select>
            </div>
          </div>
        )}
      </div>

      {/* STATS SUMMARY STRIP */}
      {stats && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
          {[
            { label: 'Completed Mocks', value: stats.completedSessions ?? 0, icon: CheckCircle, color: 'text-emerald-600 bg-emerald-50 dark:bg-emerald-950/30' },
            { label: 'Average Score', value: `${stats.averageScore ?? 0}%`, icon: Target, color: 'text-blue-600 bg-blue-50 dark:bg-blue-950/30' },
            { label: 'Best Score', value: `${stats.bestScore ?? 0}%`, icon: Trophy, color: 'text-amber-600 bg-amber-50 dark:bg-amber-950/30' },
            { label: 'Total Sessions', value: stats.totalSessions ?? history.length, icon: Sparkles, color: 'text-indigo-600 bg-indigo-50 dark:bg-indigo-950/30' },
          ].map((item) => {
            const Icon = item.icon;
            return (
              <div key={item.label} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-3.5 flex items-center gap-3 shadow-sm">
                <div className={`p-2.5 rounded-xl ${item.color}`}>
                  <Icon className="w-4 h-4" />
                </div>
                <div>
                  <span className="text-[10px] font-bold uppercase tracking-wider text-gray-500 dark:text-gray-400 block">{item.label}</span>
                  <span className="text-lg font-black text-gray-900 dark:text-white">{item.value}</span>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* ALERTS */}
      {success && (
        <div className="bg-emerald-50 dark:bg-emerald-950/20 border border-emerald-200 dark:border-emerald-800 p-3.5 rounded-xl text-xs font-semibold text-emerald-700 dark:text-emerald-300 flex items-center gap-2">
          <CheckCircle className="w-4 h-4 shrink-0" />
          <span className="flex-1">{success}</span>
        </div>
      )}
      {error && (
        <div className="bg-red-50 dark:bg-red-950/20 border border-red-200 dark:border-red-800 p-3.5 rounded-xl text-xs font-semibold text-red-700 dark:text-red-300 flex items-center gap-2">
          <AlertCircle className="w-4 h-4 shrink-0" />
          <span className="flex-1">{error}</span>
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* ==================== LEFT PANEL: CONFIGURATOR & HISTORY ==================== */}
        <div className="lg:col-span-1 space-y-5">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-4">
            <h3 className="text-sm font-extrabold flex items-center gap-2 text-gray-900 dark:text-white">
              <PlayCircle className="w-5 h-5 text-blue-600" /> Configure Dynamic Interview
            </h3>

            {/* Quick Round Presets */}
            <div className="space-y-1.5">
              <span className="text-[10px] font-bold uppercase tracking-wider text-gray-500">Quick Presets</span>
              <div className="flex flex-wrap gap-1.5">
                {INTERVIEW_PRESETS.map((p) => (
                  <button
                    key={p.label}
                    type="button"
                    onClick={() => applyPreset(p)}
                    className="px-2.5 py-1 text-[10px] font-bold rounded-lg border border-gray-200 dark:border-gray-700 bg-gray-50 dark:bg-gray-900/60 text-gray-700 dark:text-gray-300 hover:border-blue-400 hover:text-blue-600 transition-colors"
                  >
                    {p.label}
                  </button>
                ))}
              </div>
            </div>

            <form onSubmit={handleStartSession} className="space-y-3.5">
              <div>
                <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Target Career Role</label>
                <input
                  type="text"
                  required
                  value={targetRole}
                  onChange={(e) => setTargetRole(e.target.value)}
                  placeholder="Java Backend Developer"
                  className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 dark:text-white text-xs focus:ring-2 focus:ring-blue-500 focus:outline-none"
                />
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Difficulty</label>
                  <select
                    value={difficulty}
                    onChange={(e) => setDifficulty(e.target.value)}
                    className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 dark:text-white text-xs"
                  >
                    <option value="BEGINNER">Beginner</option>
                    <option value="INTERMEDIATE">Intermediate</option>
                    <option value="ADVANCED">Advanced</option>
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Initial Batch</label>
                  <select
                    value={questionCount}
                    onChange={(e) => setQuestionCount(Number(e.target.value))}
                    className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 dark:text-white text-xs"
                  >
                    <option value={3}>3 Questions (+Unlimited)</option>
                    <option value={5}>5 Questions (+Unlimited)</option>
                    <option value={7}>7 Questions (+Unlimited)</option>
                    <option value={10}>10 Questions (+Unlimited)</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Interview Type</label>
                <select
                  value={interviewType}
                  onChange={(e) => setInterviewType(e.target.value)}
                  className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 dark:text-white text-xs"
                >
                  <option value="TECHNICAL">Technical & System Design</option>
                  <option value="BEHAVIORAL">Behavioral / STAR Scenario</option>
                  <option value="MIXED">Mixed (Technical + Behavioral)</option>
                </select>
              </div>

              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Topic Focus</label>
                  <select
                    value={focusTopic}
                    onChange={(e) => setFocusTopic(e.target.value)}
                    className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 dark:text-white text-xs"
                  >
                    {FOCUS_TOPICS.map((t) => (
                      <option key={t} value={t}>{t}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block text-xs font-bold text-gray-700 dark:text-gray-300 mb-1">Time Limit / Q</label>
                  <select
                    value={timeLimitSec}
                    onChange={(e) => setTimeLimitSec(Number(e.target.value))}
                    className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl dark:bg-gray-700 dark:text-white text-xs"
                  >
                    <option value={0}>Untimed</option>
                    <option value={120}>2 min Target</option>
                    <option value={180}>3 min Target</option>
                    <option value={300}>5 min Target</option>
                  </select>
                </div>
              </div>

              <button
                type="submit"
                disabled={generating}
                className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-extrabold transition-colors disabled:bg-blue-400 flex items-center justify-center gap-2"
              >
                {generating ? <><Loader className="w-3.5 h-3.5 animate-spin" />Generating Unique Questions…</> : 'Start Fresh Interview'}
              </button>
            </form>
          </div>

          {/* MICROPHONE PERMISSION CARD */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-3">
            <div className="flex items-center justify-between">
              <h3 className="text-xs font-extrabold uppercase tracking-wider text-gray-700 dark:text-gray-200 flex items-center gap-1.5">
                <Mic className="w-4 h-4 text-indigo-500" /> Microphone Setup
              </h3>
              <span className={`text-[10px] font-extrabold px-2 py-0.5 rounded-full ${
                micPermission === 'granted'
                  ? 'bg-emerald-100 text-emerald-700'
                  : micPermission === 'denied'
                  ? 'bg-red-100 text-red-700'
                  : 'bg-amber-100 text-amber-700'
              }`}>
                {micPermission.toUpperCase()}
              </span>
            </div>

            <p className="text-[11px] text-gray-600 dark:text-gray-400 leading-relaxed">
              {micPermission === 'granted'
                ? 'Microphone is ready. Speak answers or say "repeat question" to replay the AI voice.'
                : micPermission === 'denied'
                ? 'Microphone access is blocked. Click the lock/mic icon in your browser URL bar → Microphone → Allow, then click Retry.'
                : 'Grant microphone permission before recording voice answers. Manual typing is always available as fallback.'}
            </p>

            {sttCaps.isSupported && micPermission !== 'granted' && (
              <button
                type="button"
                onClick={handleRequestPermission}
                className="w-full py-2 bg-indigo-50 dark:bg-indigo-950/40 hover:bg-indigo-100 text-indigo-700 dark:text-indigo-300 border border-indigo-200 dark:border-indigo-800 rounded-xl text-xs font-bold"
              >
                {micPermission === 'denied' ? 'Retry Microphone Permission' : 'Allow Microphone Access'}
              </button>
            )}
          </div>

          {/* HISTORY */}
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-3">
            <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">Interview History</h3>
            <div className="space-y-2 max-h-60 overflow-y-auto pr-1">
              {history.length > 0 ? (
                history.map((session) => (
                  <div
                    key={session.id}
                    onClick={() => selectPastSession(session.id)}
                    className={`p-3 rounded-xl border cursor-pointer transition-colors flex items-center justify-between ${
                      activeSession?.id === session.id
                        ? 'border-blue-500 bg-blue-50/40 dark:bg-blue-950/20'
                        : 'border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700/40'
                    }`}
                  >
                    <div>
                      <h4 className="text-xs font-bold text-gray-900 dark:text-white truncate max-w-[140px]">{session.targetRole}</h4>
                      <p className="text-[10px] text-gray-500 mt-0.5">
                        {session.difficulty} • {session.interviewType} • {session.questionCount} Qs
                      </p>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <span className="text-xs font-extrabold bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300 px-2.5 py-1 rounded-lg">
                        {session.score}%
                      </span>
                      <button
                        type="button"
                        onClick={(e) => handleDeleteSession(e, session.id)}
                        title="Delete Session"
                        className="p-1.5 text-gray-400 hover:text-rose-500 rounded-lg transition-colors"
                      >
                        <Trash2 className="w-3.5 h-3.5" />
                      </button>
                    </div>
                  </div>
                ))
              ) : (
                <div className="text-center py-6 text-xs text-gray-500">No interview sessions completed yet.</div>
              )}
            </div>
          </div>
        </div>

        {/* ==================== RIGHT PANEL: VOICE INTERVIEWER & QUESTIONS ==================== */}
        <div className="lg:col-span-2 space-y-5">
          {activeSession ? (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 md:p-6 rounded-2xl shadow-sm space-y-5">

              {/* Session Header */}
              <div className="flex flex-wrap justify-between items-start gap-3 border-b border-gray-200 dark:border-gray-700 pb-4">
                <div>
                  <div className="flex items-center gap-2 flex-wrap">
                    <span className="text-xs font-extrabold text-blue-600 uppercase tracking-wider">Live AI Interview</span>
                    {activeSession.aiProvider && (
                      <span className={`text-[10px] font-extrabold px-2.5 py-0.5 rounded-full ${
                        activeSession.aiProvider === 'REAL_GEMINI'
                          ? 'bg-purple-100 text-purple-700 border border-purple-200'
                          : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300'
                      }`}>
                        <Cpu className="w-3 h-3 inline mr-1" />
                        {activeSession.aiProvider === 'REAL_GEMINI' ? 'Online Gemini AI' : 'Dynamic Fallback Engine'}
                      </span>
                    )}
                    <span className="text-[10px] font-bold px-2.5 py-0.5 rounded-full bg-indigo-50 dark:bg-indigo-950/40 text-indigo-700 dark:text-indigo-300">
                      {questions.length} Questions (Unlimited)
                    </span>
                  </div>
                  <h2 className="text-lg font-extrabold text-gray-900 dark:text-white mt-1">{activeSession.targetRole} Mock</h2>
                  <p className="text-xs text-gray-500 flex items-center gap-2 flex-wrap">
                    <span>{activeSession.difficulty} • {activeSession.interviewType}</span>
                    {activeSession.status === 'IN_PROGRESS' && (
                      <span className={`inline-flex items-center gap-1 font-mono font-bold px-2 py-0.5 rounded-md ${
                        timeLimitSec > 0 && (timeLimitSec - elapsedSec) <= 20
                          ? 'bg-rose-100 text-rose-700 dark:bg-rose-950/40 dark:text-rose-300 animate-pulse'
                          : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-200'
                      }`}>
                        <Clock className="w-3 h-3" />
                        {timeLimitSec > 0
                          ? `Remaining: ${formatDuration(Math.max(0, timeLimitSec - elapsedSec))}`
                          : `Timer: ${formatDuration(elapsedSec)}`}
                      </span>
                    )}
                  </p>
                </div>

                <div className="flex items-center gap-2">
                  {activeSession.status === 'IN_PROGRESS' && (
                    <div className="flex border border-gray-200 dark:border-gray-700 rounded-xl overflow-hidden">
                      <button
                        type="button"
                        onClick={() => setViewMode('focused')}
                        className={`px-2.5 py-1.5 text-xs font-bold flex items-center gap-1 ${viewMode === 'focused' ? 'bg-blue-600 text-white' : 'text-gray-600 dark:text-gray-300'}`}
                      >
                        <Focus className="w-3.5 h-3.5" />Live Mode
                      </button>
                      <button
                        type="button"
                        onClick={() => setViewMode('all')}
                        className={`px-2.5 py-1.5 text-xs font-bold flex items-center gap-1 ${viewMode === 'all' ? 'bg-blue-600 text-white' : 'text-gray-600 dark:text-gray-300'}`}
                      >
                        <LayoutList className="w-3.5 h-3.5" />All Qs
                      </button>
                    </div>
                  )}

                  {activeSession.status === 'COMPLETED' && (
                    <>
                      <button
                        type="button"
                        onClick={handleDownloadReport}
                        className="px-3 py-2 bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-gray-800 dark:text-white rounded-xl text-xs font-bold flex items-center gap-1.5"
                      >
                        <Download className="w-3.5 h-3.5" />Export Report
                      </button>
                      <div className="bg-blue-50 dark:bg-blue-950/30 text-blue-700 dark:text-blue-300 w-16 h-16 rounded-full flex flex-col items-center justify-center border border-blue-200 dark:border-blue-900">
                        <span className="text-xl font-extrabold">{activeSession.score}</span>
                        <span className="text-[9px] font-bold uppercase">Score</span>
                      </div>
                    </>
                  )}
                </div>
              </div>

              {/* AI VOICE INTERVIEWER CONSOLE (SPEAKS QUESTIONS & FEEDBACK ALOUD) */}
              {ttsCaps.isSupported && activeSession.status === 'IN_PROGRESS' && currentQuestion && (
                <div className={`rounded-2xl p-4 border transition-all ${
                  isSpeaking
                    ? 'bg-gradient-to-r from-indigo-900 to-violet-900 text-white border-indigo-500 shadow-md'
                    : 'bg-slate-50 dark:bg-gray-900/50 border-gray-200 dark:border-gray-700'
                }`}>
                  <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-3 min-w-0">
                      <div className={`w-10 h-10 rounded-xl flex items-center justify-center shrink-0 ${
                        isSpeaking ? 'bg-white/20' : 'bg-indigo-100 dark:bg-indigo-950/60 text-indigo-600 dark:text-indigo-400'
                      }`}>
                        {isSpeaking ? (
                          <div className="flex items-end gap-0.5 h-4">
                            <span className="w-1 bg-cyan-300 rounded-full animate-pulse h-3" />
                            <span className="w-1 bg-white rounded-full animate-bounce h-4" />
                            <span className="w-1 bg-cyan-300 rounded-full animate-pulse h-2.5" />
                            <span className="w-1 bg-white rounded-full animate-bounce h-3.5" />
                          </div>
                        ) : (
                          <Volume2 className="w-5 h-5" />
                        )}
                      </div>
                      <div className="min-w-0">
                        <div className={`text-xs font-extrabold ${isSpeaking ? 'text-white' : 'text-gray-900 dark:text-white'}`}>
                          {isSpeaking
                            ? (isPaused
                                ? 'AI Voice Paused'
                                : speakingKind === 'feedback'
                                ? 'AI Interviewer is speaking your feedback…'
                                : `AI Interviewer is reading Question ${currentIdx + 1} aloud…`)
                            : 'AI Voice Interviewer Ready'}
                        </div>
                        <div className={`text-[11px] truncate max-w-md ${isSpeaking ? 'text-indigo-200' : 'text-gray-500 dark:text-gray-400'}`}>
                          {isSpeaking && spokenCaption
                            ? `"${spokenCaption}"`
                            : 'Click "Read Question" anytime or keep Auto-Read ON to hear questions automatically.'}
                        </div>
                      </div>
                    </div>

                    <div className="flex items-center gap-1.5 flex-wrap">
                      <button
                        type="button"
                        onClick={() => speakQuestionAloud(currentQuestion, currentIdx)}
                        className={`px-3 py-1.5 rounded-xl text-xs font-bold flex items-center gap-1 transition-colors ${
                          isSpeaking
                            ? 'bg-white/15 hover:bg-white/25 text-white'
                            : 'bg-indigo-600 hover:bg-indigo-700 text-white'
                        }`}
                      >
                        <Volume2 className="w-3.5 h-3.5" />Read Question
                      </button>

                      {isSpeaking && (
                        <>
                          <button
                            type="button"
                            onClick={pauseOrResumeAISpeech}
                            className="px-2.5 py-1.5 bg-white/15 hover:bg-white/25 text-white rounded-xl text-xs font-bold flex items-center gap-1"
                          >
                            {isPaused ? <><Play className="w-3.5 h-3.5" />Resume</> : <><Pause className="w-3.5 h-3.5" />Pause</>}
                          </button>
                          <button
                            type="button"
                            onClick={stopAISpeech}
                            className="px-3 py-1.5 bg-rose-600 hover:bg-rose-700 text-white rounded-xl text-xs font-extrabold flex items-center gap-1"
                          >
                            <Square className="w-3 h-3 fill-white" />Stop AI
                          </button>
                        </>
                      )}

                      {!isSpeaking && lastSpokenText && (
                        <button
                          type="button"
                          onClick={() => speakText(lastSpokenText, speakingKind || 'question')}
                          className="px-2.5 py-1.5 bg-white dark:bg-gray-800 border border-gray-300 dark:border-gray-600 text-gray-700 dark:text-gray-200 rounded-xl text-xs font-bold flex items-center gap-1"
                        >
                          <RotateCcw className="w-3.5 h-3.5" />Replay
                        </button>
                      )}
                    </div>
                  </div>
                </div>
              )}

              {/* Autoplay Blocked Prompt */}
              {autoplayBlocked && currentQuestion && (
                <div className="bg-amber-50 dark:bg-amber-950/30 border border-amber-300 dark:border-amber-800 rounded-xl p-3 flex items-center justify-between gap-3">
                  <span className="text-xs font-semibold text-amber-800 dark:text-amber-200">
                    Your browser blocked automatic speech playback. Click the button to hear the question aloud:
                  </span>
                  <button
                    type="button"
                    onClick={() => speakQuestionAloud(currentQuestion, currentIdx)}
                    className="px-3 py-1.5 bg-amber-600 hover:bg-amber-700 text-white rounded-xl text-xs font-extrabold shrink-0 flex items-center gap-1"
                  >
                    <Volume2 className="w-3.5 h-3.5" />Play Question Audio
                  </button>
                </div>
              )}

              {/* Voice Interaction Pipeline Bar */}
              {activeSession.status === 'IN_PROGRESS' && (
                <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
                  {PIPELINE_STEPS.map((step) => {
                    const isActive = activePipelineStep === step.id;
                    return (
                      <div
                        key={step.id}
                        className={`px-2.5 py-2 rounded-xl border text-[10px] font-bold text-center transition-all ${
                          isActive
                            ? 'bg-indigo-600 text-white border-indigo-600 shadow-sm'
                            : 'bg-gray-50 dark:bg-gray-900/40 text-gray-500 border-gray-200 dark:border-gray-700'
                        }`}
                      >
                        {step.label}
                      </div>
                    );
                  })}
                </div>
              )}

              {/* Permission / Voice Errors / Live Notices */}
              {showPermissionHelp && (
                <div className="bg-amber-50 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-800 rounded-xl p-3.5 text-xs text-amber-900 dark:text-amber-200 space-y-1.5">
                  <div className="font-extrabold flex items-center gap-1.5">
                    <ShieldAlert className="w-4 h-4 text-amber-600" />How to Enable Microphone Permission
                  </div>
                  <ol className="list-decimal list-inside space-y-0.5 text-[11px]">
                    <li>Click the <strong>lock / site-settings icon</strong> on the left of your browser address bar.</li>
                    <li>Find <strong>Microphone</strong> and switch it to <strong>Allow</strong>.</li>
                    <li>Click <strong>Retry Microphone Permission</strong> or type in the manual text box below.</li>
                  </ol>
                </div>
              )}

              {voiceError && (
                <div className="bg-rose-50 dark:bg-rose-950/20 border border-rose-200 dark:border-rose-800 rounded-xl p-3 text-xs text-rose-700 dark:text-rose-300 flex items-center gap-2">
                  <AlertCircle className="w-4 h-4 shrink-0" />
                  <span className="flex-1">{voiceError}</span>
                </div>
              )}

              {voiceNotice && !voiceError && (
                <div className="bg-indigo-50 dark:bg-indigo-950/20 border border-indigo-200 dark:border-indigo-800 rounded-xl p-3 text-xs text-indigo-700 dark:text-indigo-300 flex items-center gap-2">
                  <Info className="w-4 h-4 shrink-0" />
                  <span className="flex-1">{voiceNotice}</span>
                </div>
              )}

              {/* Completed Session Multi-Criteria Breakdown */}
              {activeSession.status === 'COMPLETED' && (
                <div className="bg-blue-50/50 dark:bg-blue-950/20 p-4 rounded-xl border border-blue-100 dark:border-blue-900 space-y-2">
                  <h4 className="text-xs font-extrabold text-gray-700 dark:text-gray-300 uppercase tracking-wider">Multi-Criteria Score Analysis</h4>
                  <div className="grid grid-cols-2 sm:grid-cols-5 gap-2 text-center text-xs">
                    {[
                      { label: 'Accuracy', val: activeSession.technicalAccuracy || activeSession.score },
                      { label: 'Completeness', val: activeSession.completeness || activeSession.score },
                      { label: 'Relevance', val: activeSession.relevance || activeSession.score },
                      { label: 'Communication', val: activeSession.communication || activeSession.score },
                      { label: 'Clarity', val: activeSession.clarity || activeSession.score },
                    ].map((m) => (
                      <div key={m.label} className="bg-white dark:bg-gray-800 p-2.5 rounded-xl border border-gray-200 dark:border-gray-700">
                        <span className="text-[10px] text-gray-500 block">{m.label}</span>
                        <span className="font-extrabold text-blue-600">{m.val}%</span>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* FOCUSED LIVE INTERVIEW MODE */}
              {activeSession.status === 'IN_PROGRESS' && viewMode === 'focused' && currentQuestion && (
                <div className="space-y-4">
                  {/* Question Selector Dots + Next/Prev */}
                  <div className="flex items-center justify-between gap-2 flex-wrap">
                    <div className="flex items-center gap-1.5 flex-wrap">
                      {questions.map((q, i) => {
                        const isDone = !!evaluatedMap[q.questionId];
                        const hasText = !!(studentAnswers[q.questionId] || '').trim();
                        return (
                          <button
                            key={q.questionId}
                            type="button"
                            onClick={() => goToQuestion(i)}
                            className={`px-2.5 py-1 rounded-lg text-xs font-extrabold border transition-all ${
                              i === currentIdx
                                ? 'bg-blue-600 text-white border-blue-600'
                                : isDone
                                ? 'bg-emerald-50 text-emerald-700 border-emerald-300'
                                : hasText
                                ? 'bg-indigo-50 text-indigo-700 border-indigo-200'
                                : 'bg-gray-50 dark:bg-gray-700 text-gray-600 dark:text-gray-300 border-gray-200 dark:border-gray-600'
                            }`}
                          >
                            Q{i + 1}{isDone ? ' ✓' : ''}
                          </button>
                        );
                      })}
                    </div>

                    <div className="flex items-center gap-1.5">
                      <button
                        type="button"
                        onClick={() => goToQuestion(currentIdx - 1)}
                        disabled={currentIdx === 0}
                        className="p-1.5 rounded-lg border border-gray-200 dark:border-gray-700 disabled:opacity-40"
                      >
                        <ChevronLeft className="w-4 h-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => goToQuestion(currentIdx + 1)}
                        disabled={currentIdx >= questions.length - 1}
                        className="p-1.5 rounded-lg border border-gray-200 dark:border-gray-700 disabled:opacity-40"
                      >
                        <ChevronRight className="w-4 h-4" />
                      </button>
                    </div>
                  </div>

                  {/* Active Question Card */}
                  <div className="p-5 border border-indigo-200 dark:border-indigo-800/60 rounded-2xl bg-indigo-50/40 dark:bg-indigo-950/20 space-y-3">
                    <div className="flex items-center justify-between gap-2 flex-wrap">
                      <span className="text-xs font-extrabold text-indigo-700 dark:text-indigo-300 uppercase tracking-wider">
                        Question {currentIdx + 1} of {questions.length} • {currentQuestion.category}
                      </span>
                      <div className="flex items-center gap-2">
                        {ttsCaps.isSupported && (
                          <button
                            type="button"
                            onClick={() => speakQuestionAloud(currentQuestion, currentIdx)}
                            className="px-2.5 py-1 bg-white dark:bg-gray-800 border border-indigo-200 dark:border-indigo-700 rounded-lg text-[11px] font-bold text-indigo-600 dark:text-indigo-300 flex items-center gap-1"
                          >
                            <Volume2 className="w-3.5 h-3.5" />Hear Question
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => setShowHints((p) => ({ ...p, [currentQuestion.questionId]: !p[currentQuestion.questionId] }))}
                          className="px-2.5 py-1 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-lg text-[11px] font-bold text-gray-600 dark:text-gray-300 flex items-center gap-1"
                        >
                          <HelpCircle className="w-3.5 h-3.5" />
                          {showHints[currentQuestion.questionId] ? 'Hide Rubric' : 'Key Points'}
                        </button>
                      </div>
                    </div>

                    <p className="text-sm md:text-base font-bold text-gray-900 dark:text-white leading-relaxed">
                      {currentQuestion.questionText}
                    </p>

                    {showHints[currentQuestion.questionId] && currentQuestion.expectedPoints && (
                      <div className="text-xs bg-white dark:bg-gray-800 border border-indigo-100 dark:border-indigo-900 rounded-xl p-3 text-indigo-800 dark:text-indigo-300">
                        <strong>Interviewer looks for:</strong> {currentQuestion.expectedPoints}
                      </div>
                    )}
                  </div>

                  {/* Voice Controls + Live Transcription + Manual Fallback */}
                  <div className="space-y-3">
                    <div className="flex items-center justify-between gap-2 flex-wrap">
                      <label className="text-xs font-extrabold text-gray-700 dark:text-gray-300 uppercase tracking-wider">
                        Your Spoken or Typed Answer
                      </label>
                      <div className="flex items-center gap-2 flex-wrap">
                        {sttCaps.isSupported ? (
                          isRecording ? (
                            <button
                              type="button"
                              onClick={stopVoiceRecording}
                              className="px-4 py-2 bg-rose-600 hover:bg-rose-700 text-white rounded-xl text-xs font-extrabold flex items-center gap-1.5 animate-pulse shadow"
                            >
                              <MicOff className="w-3.5 h-3.5" />Stop Recording
                            </button>
                          ) : (
                            <button
                              type="button"
                              onClick={() => startVoiceRecording(currentQuestion.questionId)}
                              className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-xs font-extrabold flex items-center gap-1.5 shadow"
                            >
                              <Mic className="w-3.5 h-3.5" />Start Voice Answer
                            </button>
                          )
                        ) : (
                          <span className="text-[11px] font-semibold text-amber-600 bg-amber-50 px-2.5 py-1 rounded-lg border border-amber-200">
                            Voice STT unavailable in this browser — type manually below
                          </span>
                        )}
                      </div>
                    </div>

                    {/* Live Interim Transcription Preview */}
                    {isRecording && (
                      <div className="bg-slate-900 text-emerald-300 rounded-xl px-4 py-2.5 text-xs font-mono flex items-center gap-2 border border-emerald-500/40">
                        <span className="w-2.5 h-2.5 rounded-full bg-rose-500 animate-ping shrink-0" />
                        <span className="truncate">
                          {interimText ? `Live Transcription: "${interimText}"` : 'Listening for speech…'}
                        </span>
                      </div>
                    )}

                    <textarea
                      rows={5}
                      value={studentAnswers[currentQuestion.questionId] || ''}
                      onChange={(e) => handleAnswerChange(currentQuestion.questionId, e.target.value)}
                      placeholder="Speak with your microphone or type your structured engineering / STAR answer here…"
                      className="block w-full px-3.5 py-3 border border-gray-300 dark:border-gray-600 rounded-xl text-xs md:text-sm dark:bg-gray-700 dark:text-white focus:ring-2 focus:ring-indigo-500 focus:outline-none leading-relaxed"
                    />

                    {/* Live Answer Coaching Strip */}
                    {(() => {
                      const ansText = (studentAnswers[currentQuestion.questionId] || '').trim();
                      const words = ansText ? ansText.split(/\s+/).length : 0;
                      const wpm = elapsedSec > 5 && words > 0 ? Math.round((words / elapsedSec) * 60) : 0;
                      const depthLabel = words < 15 ? 'Too Brief' : words < 45 ? 'Good Start' : 'Strong Depth';
                      const depthColor = words < 15 ? 'text-amber-600' : words < 45 ? 'text-blue-600' : 'text-emerald-600';
                      return (
                        <div className="flex flex-wrap items-center justify-between gap-2 text-[11px] text-gray-500 dark:text-gray-400">
                          <div className="flex items-center gap-3">
                            <span><strong>{words}</strong> words</span>
                            <span className={`font-bold ${depthColor}`}>• {depthLabel}</span>
                            {wpm > 0 && <span>• ~{wpm} wpm</span>}
                          </div>
                          <div className="flex items-center gap-2">
                            <button
                              type="button"
                              onClick={() => insertStarTemplate(currentQuestion.questionId)}
                              className="px-2.5 py-1 rounded-lg bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-gray-700 dark:text-gray-200 font-bold"
                            >
                              + STAR Outline
                            </button>
                            {ansText && (
                              <button
                                type="button"
                                onClick={() => handleAnswerChange(currentQuestion.questionId, '')}
                                className="px-2.5 py-1 rounded-lg text-rose-500 hover:bg-rose-50 dark:hover:bg-rose-950/30 font-bold"
                              >
                                Clear
                              </button>
                            )}
                          </div>
                        </div>
                      );
                    })()}

                    {/* Action Bar */}
                    <div className="flex items-center justify-between gap-2 flex-wrap pt-1">
                      <div className="flex items-center gap-2 flex-wrap">
                        <button
                          type="button"
                          onClick={() => handleEvaluateQuestion(currentQuestion)}
                          disabled={evaluatingId === currentQuestion.questionId}
                          className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white rounded-xl text-xs font-extrabold flex items-center gap-1.5"
                        >
                          {evaluatingId === currentQuestion.questionId
                            ? <><Loader className="w-3.5 h-3.5 animate-spin" />Evaluating…</>
                            : <><Send className="w-3.5 h-3.5" />Evaluate Answer + AI Voice</>}
                        </button>

                        <button
                          type="button"
                          onClick={() => handleAddDynamicQuestion('FOLLOW_UP')}
                          disabled={addingQuestion}
                          className="px-3.5 py-2 bg-violet-50 dark:bg-violet-950/40 hover:bg-violet-100 text-violet-700 dark:text-violet-300 border border-violet-200 dark:border-violet-800 rounded-xl text-xs font-bold flex items-center gap-1.5 disabled:opacity-50"
                        >
                          <Zap className="w-3.5 h-3.5" />
                          {addingQuestion ? 'Generating…' : 'Ask AI Follow-Up'}
                        </button>

                        <button
                          type="button"
                          onClick={() => handleAddDynamicQuestion('NEW_QUESTION')}
                          disabled={addingQuestion}
                          className="px-3.5 py-2 bg-indigo-50 dark:bg-indigo-950/40 hover:bg-indigo-100 text-indigo-700 dark:text-indigo-300 border border-indigo-200 dark:border-indigo-800 rounded-xl text-xs font-bold flex items-center gap-1.5 disabled:opacity-50"
                        >
                          <Plus className="w-3.5 h-3.5" />Next Fresh Question
                        </button>
                      </div>

                      <button
                        type="button"
                        onClick={handleSubmitSession}
                        disabled={submitting}
                        className="px-5 py-2 bg-blue-600 hover:bg-blue-700 disabled:opacity-50 text-white rounded-xl text-xs font-extrabold"
                      >
                        {submitting ? 'Finalizing…' : 'Finish & Save Session'}
                      </button>
                    </div>
                  </div>

                  {/* Instant Per-Question Evaluation + TTS Replay */}
                  {evaluatedMap[currentQuestion.questionId] && (() => {
                    const ev = evaluatedMap[currentQuestion.questionId];
                    const eq = ev.question;
                    const showIdeal = !!showIdealMap[currentQuestion.questionId];
                    const criteria = [
                      { label: 'Accuracy', val: eq.technicalAccuracy ?? eq.score },
                      { label: 'Completeness', val: eq.completeness ?? eq.score },
                      { label: 'Relevance', val: eq.relevance ?? eq.score },
                      { label: 'Communication', val: eq.communication ?? eq.score },
                      { label: 'Clarity', val: eq.clarity ?? eq.score },
                    ];
                    return (
                      <div className="bg-emerald-50/60 dark:bg-emerald-950/20 border border-emerald-200 dark:border-emerald-800 rounded-2xl p-4 space-y-3.5">
                        <div className="flex items-center justify-between gap-2 flex-wrap">
                          <div className="flex items-center gap-2">
                            <Sparkles className="w-4 h-4 text-emerald-600" />
                            <span className="text-xs font-extrabold text-emerald-800 dark:text-emerald-300">
                              Instant AI Feedback — Score: {eq.score}/100
                            </span>
                          </div>
                          {ttsCaps.isSupported && (
                            <div className="flex items-center gap-2">
                              <button
                                type="button"
                                onClick={() => {
                                  ttsRef.current.warmUp();
                                  speakText(ev.spokenResponse, 'feedback');
                                }}
                                className="px-2.5 py-1 bg-white dark:bg-gray-800 border border-emerald-300 rounded-lg text-[11px] font-bold text-emerald-700 flex items-center gap-1"
                              >
                                <Volume2 className="w-3.5 h-3.5" />Speak Feedback
                              </button>
                              {isSpeaking && (
                                <button
                                  type="button"
                                  onClick={stopAISpeech}
                                  className="px-2.5 py-1 bg-rose-600 text-white rounded-lg text-[11px] font-bold flex items-center gap-1"
                                >
                                  <Square className="w-3 h-3 fill-white" />Stop
                                </button>
                              )}
                            </div>
                          )}
                        </div>

                        {/* 5-Criteria Mini Bars */}
                        <div className="grid grid-cols-2 sm:grid-cols-5 gap-2">
                          {criteria.map((c) => (
                            <div key={c.label} className="bg-white dark:bg-gray-800 p-2 rounded-xl border border-emerald-100 dark:border-gray-700">
                              <div className="flex justify-between text-[10px] font-bold text-gray-500 mb-1">
                                <span>{c.label}</span>
                                <span className="text-emerald-600">{c.val}%</span>
                              </div>
                              <div className="w-full h-1.5 bg-gray-100 dark:bg-gray-700 rounded-full overflow-hidden">
                                <div className="h-full bg-emerald-500 rounded-full" style={{ width: `${c.val}%` }} />
                              </div>
                            </div>
                          ))}
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-3 gap-2 text-xs">
                          <div className="bg-white dark:bg-gray-800 p-2.5 rounded-xl border border-emerald-100 dark:border-gray-700">
                            <strong className="text-emerald-600 block text-[10px] uppercase">Strengths</strong>
                            <span className="text-gray-700 dark:text-gray-300">{eq.strengths}</span>
                          </div>
                          <div className="bg-white dark:bg-gray-800 p-2.5 rounded-xl border border-amber-100 dark:border-gray-700">
                            <strong className="text-amber-600 block text-[10px] uppercase">Improve</strong>
                            <span className="text-gray-700 dark:text-gray-300">{eq.weaknesses}</span>
                          </div>
                          <div className="bg-white dark:bg-gray-800 p-2.5 rounded-xl border border-indigo-100 dark:border-gray-700">
                            <strong className="text-indigo-600 block text-[10px] uppercase">Next Step</strong>
                            <span className="text-gray-700 dark:text-gray-300">{eq.improvementSuggestions}</span>
                          </div>
                        </div>

                        {/* Covered vs Missing Rubric Points */}
                        {((eq.coveredPoints && eq.coveredPoints.length > 0) || (eq.missingPoints && eq.missingPoints.length > 0)) && (
                          <div className="flex flex-wrap gap-1.5 pt-1">
                            {(eq.coveredPoints || []).map((pt, i) => (
                              <span key={`cov-${i}`} className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-100 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300">
                                ✓ {pt}
                              </span>
                            ))}
                            {(eq.missingPoints || []).map((pt, i) => (
                              <span key={`mis-${i}`} className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-amber-100 dark:bg-amber-950/50 text-amber-700 dark:text-amber-300">
                                ○ Missing: {pt}
                              </span>
                            ))}
                          </div>
                        )}

                        {/* Collapsible Model / Ideal Answer */}
                        {eq.idealAnswer && (
                          <div className="border-t border-emerald-200 dark:border-emerald-800/60 pt-2.5">
                            <div className="flex items-center justify-between">
                              <button
                                type="button"
                                onClick={() => setShowIdealMap((p) => ({ ...p, [currentQuestion.questionId]: !showIdeal }))}
                                className="text-xs font-extrabold text-indigo-700 dark:text-indigo-300 flex items-center gap-1.5 hover:underline"
                              >
                                <BookOpen className="w-3.5 h-3.5" />
                                {showIdeal ? 'Hide Model / Ideal Answer' : 'View Model / Ideal Answer'}
                                {showIdeal ? <ChevronUp className="w-3.5 h-3.5" /> : <ChevronDown className="w-3.5 h-3.5" />}
                              </button>
                              {showIdeal && ttsCaps.isSupported && (
                                <button
                                  type="button"
                                  onClick={() => {
                                    ttsRef.current.warmUp();
                                    speakText(eq.idealAnswer, 'feedback');
                                  }}
                                  className="text-[11px] font-bold text-indigo-600 dark:text-indigo-400 flex items-center gap-1 hover:underline"
                                >
                                  <Volume2 className="w-3 h-3" />Read Ideal Answer
                                </button>
                              )}
                            </div>
                            {showIdeal && (
                              <div className="mt-2 p-3 rounded-xl bg-white dark:bg-gray-800 border border-indigo-100 dark:border-gray-700 text-xs text-gray-700 dark:text-gray-300 leading-relaxed">
                                {eq.idealAnswer}
                              </div>
                            )}
                          </div>
                        )}
                      </div>
                    );
                  })()}
                </div>
              )}

              {/* ALL QUESTIONS LIST / COMPLETED REVIEW MODE */}
              {(activeSession.status === 'COMPLETED' || viewMode === 'all') && (
                <form onSubmit={handleSubmitSession} className="space-y-4">
                  {questions.map((q, index) => (
                    <div key={q.questionId} className="space-y-3 p-4 border border-gray-200 dark:border-gray-700 rounded-xl bg-gray-50/50 dark:bg-gray-900/20">
                      <div className="flex justify-between items-start gap-2">
                        <span className="text-xs font-extrabold text-blue-600">Q{index + 1}. {q.category}</span>
                        <div className="flex items-center gap-2">
                          {ttsCaps.isSupported && (
                            <button
                              type="button"
                              onClick={() => speakQuestionAloud(q, index)}
                              className="text-[11px] font-bold text-indigo-600 hover:underline flex items-center gap-1"
                            >
                              <Volume2 className="w-3.5 h-3.5" />Listen
                            </button>
                          )}
                          {activeSession.status === 'COMPLETED' && (
                            <span className="bg-blue-50 dark:bg-blue-950/30 text-blue-700 dark:text-blue-300 text-[10px] font-bold px-2 py-0.5 rounded-full">
                              Score: {q.score}/100
                            </span>
                          )}
                        </div>
                      </div>

                      <p className="text-xs font-bold text-gray-900 dark:text-white">{q.questionText}</p>

                      {activeSession.status === 'COMPLETED' ? (
                        <div className="space-y-2.5 pt-1">
                          <div className="text-xs border-l-2 border-gray-300 pl-3">
                            <span className="text-[10px] font-bold text-gray-500 block mb-0.5">YOUR RESPONSE:</span>
                            <p className="text-gray-700 dark:text-gray-300 italic">"{q.studentAnswer || '(No answer provided)'}"</p>
                          </div>
                          <div className="bg-blue-50/40 dark:bg-blue-950/20 p-3 rounded-xl text-xs space-y-1 border border-blue-100 dark:border-blue-900/30">
                            <span className="text-[10px] font-bold text-blue-600 flex items-center gap-1">
                              <Sparkles className="w-3.5 h-3.5" /> AI FEEDBACK & IMPROVEMENTS
                            </span>
                            {q.aiFeedback && q.aiFeedback.split('|').map((part, pIdx) => (
                              part.trim() ? <p key={pIdx} className="text-gray-700 dark:text-gray-300">• {part.trim()}</p> : null
                            ))}
                          </div>
                          {q.idealAnswer && (
                            <div className="bg-indigo-50/40 dark:bg-indigo-950/20 p-3 rounded-xl text-xs border border-indigo-100 dark:border-indigo-900/30">
                              <span className="text-[10px] font-bold text-indigo-600 flex items-center gap-1 mb-1">
                                <BookOpen className="w-3.5 h-3.5" /> MODEL ANSWER GUIDE
                              </span>
                              <p className="text-gray-700 dark:text-gray-300 leading-relaxed">{q.idealAnswer}</p>
                            </div>
                          )}
                        </div>
                      ) : (
                        <textarea
                          rows={3}
                          value={studentAnswers[q.questionId] || ''}
                          onChange={(e) => handleAnswerChange(q.questionId, e.target.value)}
                          placeholder="Type your response detailing engineering solutions or behavioral examples…"
                          className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-xl text-xs dark:bg-gray-700 dark:text-white focus:ring-blue-500 focus:border-blue-500"
                        />
                      )}
                    </div>
                  ))}

                  {activeSession.status === 'IN_PROGRESS' && (
                    <div className="flex justify-between items-center gap-3 pt-2 border-t border-gray-200 dark:border-gray-700 flex-wrap">
                      <button
                        type="button"
                        onClick={() => handleAddDynamicQuestion('NEW_QUESTION')}
                        disabled={addingQuestion}
                        className="px-4 py-2 bg-indigo-50 hover:bg-indigo-100 text-indigo-700 border border-indigo-200 rounded-xl text-xs font-bold flex items-center gap-1.5"
                      >
                        <Plus className="w-3.5 h-3.5" />
                        {addingQuestion ? 'Generating…' : 'Add Another Dynamic Question'}
                      </button>
                      <button
                        type="submit"
                        disabled={submitting}
                        className="px-6 py-2.5 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-extrabold transition-colors disabled:opacity-50"
                      >
                        {submitting ? 'Evaluating Responses…' : 'Submit & Finish Interview'}
                      </button>
                    </div>
                  )}
                </form>
              )}
            </div>
          ) : (
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-8 rounded-2xl shadow-sm text-center py-20 space-y-3">
              <MessageSquareText className="w-16 h-16 text-gray-300 dark:text-gray-600 mx-auto" />
              <h3 className="text-lg font-extrabold text-gray-900 dark:text-white">Ready for Your Voice + AI Interview</h3>
              <p className="text-xs text-gray-600 dark:text-gray-400 max-w-md mx-auto leading-relaxed">
                Choose your role, difficulty, and topic on the left to start. The AI interviewer will read each question aloud, listen to your mic or typed answer, and speak instant feedback.
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
