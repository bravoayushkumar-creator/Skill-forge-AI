import React, { useState, useEffect, useRef, useCallback } from 'react';
import { useLocation } from 'react-router-dom';
import api from '../services/api';
import {
  Timer,
  Play,
  Pause,
  RotateCcw,
  Coffee,
  Brain,
  Zap,
  CheckCircle2,
  Volume2,
  VolumeX,
  Settings2,
  ChevronDown,
  ChevronUp,
  Target,
  Sparkles,
  Clock
} from 'lucide-react';

const MODES = [
  { key: 'focus', label: 'Focus', icon: Brain, minutes: 25, color: 'blue', gradient: 'from-blue-600 to-indigo-600', ring: 'text-blue-500', bg: 'bg-blue-50 dark:bg-blue-950/30' },
  { key: 'short', label: 'Short Break', icon: Coffee, minutes: 5, color: 'emerald', gradient: 'from-emerald-500 to-teal-600', ring: 'text-emerald-500', bg: 'bg-emerald-50 dark:bg-emerald-950/30' },
  { key: 'long', label: 'Long Break', icon: Zap, minutes: 15, color: 'purple', gradient: 'from-purple-500 to-violet-600', ring: 'text-purple-500', bg: 'bg-purple-50 dark:bg-purple-950/30' },
];

export default function PomodoroTimer({ compact = false }) {
  const location = useLocation();
  const initialMins = location?.state?.minutes
    ? Math.min(90, Math.max(5, Number(location.state.minutes) || 25))
    : 25;
  const [modeIdx, setModeIdx] = useState(0);
  const [timeLeft, setTimeLeft] = useState(initialMins * 60);
  const [running, setRunning] = useState(false);
  const [sessions, setSessions] = useState(0);
  const [soundOn, setSoundOn] = useState(true);
  const [showSettings, setShowSettings] = useState(false);
  const [customMinutes, setCustomMinutes] = useState(initialMins);
  const [todayFocusMin, setTodayFocusMin] = useState(0);
  const [topic, setTopic] = useState(() => location?.state?.topic || 'Deep Skill Practice');
  const [todayTargets, setTodayTargets] = useState([]);
  const [recentSessions, setRecentSessions] = useState([]);
  const [xpBanner, setXpBanner] = useState('');
  const intervalRef = useRef(null);

  useEffect(() => {
    const loadFocusData = async () => {
      try {
        const [todayRes, targetsRes] = await Promise.allSettled([
          api.get('/api/focus-sessions/today'),
          api.get('/api/targets'),
        ]);
        if (todayRes.status === 'fulfilled' && todayRes.value.data) {
          setSessions(todayRes.value.data.sessionsCount || 0);
          setTodayFocusMin(todayRes.value.data.todayFocusMinutes || 0);
          setRecentSessions(todayRes.value.data.recentSessions || []);
        }
        if (targetsRes.status === 'fulfilled' && Array.isArray(targetsRes.value.data)) {
          setTodayTargets(targetsRes.value.data);
        }
      } catch {}
    };
    loadFocusData();
  }, []);

  const mode = MODES[modeIdx];
  const totalSeconds = (modeIdx === 0 ? customMinutes : mode.minutes) * 60;
  const progress = ((totalSeconds - timeLeft) / totalSeconds) * 100;
  const radius = compact ? 40 : 54;
  const circumference = 2 * Math.PI * radius;
  const strokeDashoffset = circumference - (progress / 100) * circumference;

  const formatTime = (secs) => {
    const m = Math.floor(secs / 60);
    const s = secs % 60;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  };

  const playBeep = useCallback(() => {
    if (!soundOn) return;
    try {
      const ctx = new (window.AudioContext || window.webkitAudioContext)();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.frequency.value = 880;
      gain.gain.setValueAtTime(0.3, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.001, ctx.currentTime + 0.8);
      osc.start();
      osc.stop(ctx.currentTime + 0.8);
    } catch (e) { /* Audio not supported */ }
  }, [soundOn]);

  const persistCompletedSession = useCallback(async (completedModeIdx, mins) => {
    const modeCode = completedModeIdx === 0 ? 'FOCUS' : completedModeIdx === 1 ? 'SHORT_BREAK' : 'LONG_BREAK';
    try {
      const res = await api.post('/api/focus-sessions', {
        mode: modeCode,
        durationMinutes: mins,
        topic: topic || 'Deep Skill Practice',
      });
      if (res.data) {
        setSessions(res.data.sessionsCount ?? (s => s + 1));
        setTodayFocusMin(res.data.todayFocusMinutes ?? (t => t + mins));
        if (res.data.recentSessions) setRecentSessions(res.data.recentSessions);
        if (res.data.xpEarned > 0) {
          setXpBanner(`Focus sprint saved! +${res.data.xpEarned} XP earned.`);
          setTimeout(() => setXpBanner(''), 5000);
        }
      }
    } catch {
      if (completedModeIdx === 0) {
        setSessions(s => s + 1);
        setTodayFocusMin(t => t + mins);
      }
    }
  }, [topic]);

  useEffect(() => {
    if (running) {
      intervalRef.current = setInterval(() => {
        setTimeLeft(prev => {
          if (prev <= 1) {
            clearInterval(intervalRef.current);
            setRunning(false);
            playBeep();
            const mins = modeIdx === 0 ? customMinutes : MODES[modeIdx].minutes;
            persistCompletedSession(modeIdx, mins);
            return 0;
          }
          return prev - 1;
        });
      }, 1000);
    }
    return () => clearInterval(intervalRef.current);
  }, [running, modeIdx, playBeep, customMinutes, persistCompletedSession]);

  const handleModeChange = (idx) => {
    setModeIdx(idx);
    setRunning(false);
    clearInterval(intervalRef.current);
    const mins = idx === 0 ? customMinutes : MODES[idx].minutes;
    setTimeLeft(mins * 60);
  };

  const handleReset = () => {
    setRunning(false);
    clearInterval(intervalRef.current);
    const mins = modeIdx === 0 ? customMinutes : mode.minutes;
    setTimeLeft(mins * 60);
  };

  if (compact) {
    return (
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm">
        <div className="flex items-center justify-between mb-3">
          <h3 className="text-sm font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
            <Timer className="w-4 h-4 text-blue-600" /> Focus Timer
          </h3>
          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${running ? 'bg-emerald-100 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300' : 'bg-gray-100 dark:bg-gray-700 text-gray-500'}`}>
            {running ? '● RUNNING' : 'PAUSED'}
          </span>
        </div>

        <div className="flex items-center gap-4">
          {/* Compact Ring */}
          <div className="relative w-20 h-20 flex items-center justify-center shrink-0">
            <svg className="w-full h-full -rotate-90" viewBox="0 0 100 100">
              <circle cx="50" cy="50" r={radius} className="text-gray-100 dark:text-gray-700 stroke-current" strokeWidth="8" fill="transparent" />
              <circle
                cx="50" cy="50" r={radius}
                className={`${mode.ring} stroke-current transition-all duration-500`}
                strokeWidth="8"
                strokeDasharray={circumference}
                strokeDashoffset={strokeDashoffset}
                strokeLinecap="round"
                fill="transparent"
              />
            </svg>
            <div className="absolute text-center">
              <span className="text-xs font-black text-gray-900 dark:text-white font-mono">{formatTime(timeLeft)}</span>
            </div>
          </div>

          <div className="flex-1">
            <div className="text-xs font-bold text-gray-600 dark:text-gray-300 mb-2">{mode.label} · Session #{sessions + 1}</div>
            <div className="flex gap-1.5">
              {['focus', 'short', 'long'].map((m, i) => (
                <button
                  key={m}
                  onClick={() => handleModeChange(i)}
                  className={`px-2 py-1 text-[10px] font-bold rounded-lg border transition-all ${modeIdx === i ? 'bg-blue-600 text-white border-blue-600' : 'bg-gray-50 dark:bg-gray-900 text-gray-500 border-gray-200 dark:border-gray-700'}`}
                >
                  {MODES[i].label.split(' ')[0]}
                </button>
              ))}
            </div>
            <div className="flex gap-2 mt-2">
              <button
                onClick={() => setRunning(!running)}
                className={`flex-1 py-1.5 text-xs font-bold rounded-xl transition-all text-white ${running ? 'bg-amber-500 hover:bg-amber-600' : 'bg-blue-600 hover:bg-blue-700'}`}
              >
                {running ? 'Pause' : 'Start'}
              </button>
              <button onClick={handleReset} className="p-1.5 rounded-xl bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 transition-all">
                <RotateCcw className="w-3.5 h-3.5 text-gray-500" />
              </button>
            </div>
          </div>
        </div>

        <div className="mt-3 pt-3 border-t border-gray-100 dark:border-gray-700 flex gap-4 text-center text-xs">
          <div><div className="font-black text-gray-900 dark:text-white">{sessions}</div><div className="text-gray-400">Sessions</div></div>
          <div><div className="font-black text-gray-900 dark:text-white">{todayFocusMin}m</div><div className="text-gray-400">Focus Today</div></div>
          <div><div className="font-black text-gray-900 dark:text-white">{sessions >= 4 ? '🔥' : `${sessions}/4`}</div><div className="text-gray-400">To Long Break</div></div>
        </div>
      </div>
    );
  }

  // Full page view
  return (
    <div className="space-y-6 max-w-2xl mx-auto pb-10">
      <div className="border-b border-gray-200 dark:border-gray-700 pb-5">
        <h1 className="text-2xl font-black text-gray-900 dark:text-white flex items-center gap-3">
          <Timer className="w-7 h-7 text-blue-600" /> Pomodoro Focus Timer
        </h1>
        <p className="text-sm text-gray-500 dark:text-gray-400 mt-1">
          Stay in the zone with structured focus sessions and breaks
        </p>
      </div>

      {/* Topic / Daily Target Link */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl shadow-sm space-y-2.5">
        <label className="text-xs font-extrabold text-gray-700 dark:text-gray-300 flex items-center gap-1.5">
          <Target className="w-3.5 h-3.5 text-blue-600" /> Focus Session Topic
        </label>
        <div className="flex flex-col sm:flex-row gap-2">
          <input
            type="text"
            value={topic}
            onChange={(e) => setTopic(e.target.value)}
            placeholder="What are you focusing on?"
            className="flex-1 px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900 focus:ring-2 focus:ring-blue-500 focus:outline-none"
          />
          {todayTargets.length > 0 && (
            <select
              onChange={(e) => { if (e.target.value) setTopic(e.target.value); }}
              defaultValue=""
              className="px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900 max-w-[220px]"
            >
              <option value="">Pick a Daily Target…</option>
              {todayTargets.map((t) => (
                <option key={t.id} value={t.title}>{t.title}</option>
              ))}
            </select>
          )}
        </div>
        {xpBanner && (
          <div className="text-xs font-bold text-emerald-600 dark:text-emerald-400 flex items-center gap-1.5">
            <Sparkles className="w-3.5 h-3.5" /> {xpBanner}
          </div>
        )}
      </div>

      {/* Mode Selector */}
      <div className="flex bg-gray-100 dark:bg-gray-800 p-1.5 rounded-2xl gap-1">
        {MODES.map((m, i) => {
          const Icon = m.icon;
          return (
            <button
              key={m.key}
              onClick={() => handleModeChange(i)}
              className={`flex-1 flex items-center justify-center gap-1.5 py-2.5 text-xs font-bold rounded-xl transition-all ${modeIdx === i ? `bg-gradient-to-r ${m.gradient} text-white shadow-lg` : 'text-gray-500 hover:text-gray-700 dark:hover:text-gray-200'}`}
            >
              <Icon className="w-3.5 h-3.5" /> {m.label}
            </button>
          );
        })}
      </div>

      {/* Main Timer */}
      <div className={`${mode.bg} border border-gray-200 dark:border-gray-700 p-8 rounded-3xl text-center space-y-6`}>
        {/* Ring Timer */}
        <div className="relative w-48 h-48 mx-auto flex items-center justify-center">
          <svg className="w-full h-full -rotate-90" viewBox="0 0 130 130">
            <circle cx="65" cy="65" r={radius} className="text-gray-200 dark:text-gray-700 stroke-current" strokeWidth="10" fill="transparent" />
            <circle
              cx="65" cy="65" r={radius}
              className={`${mode.ring} stroke-current transition-all duration-500`}
              strokeWidth="10"
              strokeDasharray={circumference}
              strokeDashoffset={strokeDashoffset}
              strokeLinecap="round"
              fill="transparent"
            />
          </svg>
          <div className="absolute text-center">
            <span className="text-5xl font-black text-gray-900 dark:text-white font-mono tracking-tight">{formatTime(timeLeft)}</span>
            <span className="text-xs text-gray-500 dark:text-gray-400 font-semibold block mt-1">{mode.label}</span>
          </div>
        </div>

        {/* Controls */}
        <div className="flex items-center justify-center gap-3">
          <button onClick={handleReset} className="p-3 rounded-2xl bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700 transition-all shadow-sm">
            <RotateCcw className="w-5 h-5 text-gray-600 dark:text-gray-300" />
          </button>
          <button
            onClick={() => setRunning(!running)}
            className={`flex items-center gap-2 px-8 py-3.5 font-extrabold text-white rounded-2xl shadow-xl transition-all hover:scale-105 bg-gradient-to-r ${mode.gradient}`}
          >
            {running ? <Pause className="w-5 h-5" /> : <Play className="w-5 h-5" />}
            {running ? 'Pause' : 'Start Focus'}
          </button>
          <button onClick={() => setSoundOn(!soundOn)} className="p-3 rounded-2xl bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:bg-gray-50 dark:hover:bg-gray-700 transition-all shadow-sm">
            {soundOn ? <Volume2 className="w-5 h-5 text-gray-600 dark:text-gray-300" /> : <VolumeX className="w-5 h-5 text-gray-400" />}
          </button>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-3 gap-4">
        {[
          { label: 'Sessions Done', value: sessions, icon: CheckCircle2, color: 'text-emerald-600' },
          { label: 'Focus Time Today', value: `${todayFocusMin}m`, icon: Target, color: 'text-blue-600' },
          { label: 'Until Long Break', value: `${4 - (sessions % 4)} left`, icon: Coffee, color: 'text-purple-600' },
        ].map((s, i) => {
          const Icon = s.icon;
          return (
            <div key={i} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-4 rounded-2xl text-center shadow-sm">
              <Icon className={`w-5 h-5 ${s.color} mx-auto mb-1`} />
              <div className="text-xl font-black text-gray-900 dark:text-white">{s.value}</div>
              <div className="text-[11px] text-gray-500">{s.label}</div>
            </div>
          );
        })}
      </div>

      {/* Custom Duration Settings */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm">
        <button
          onClick={() => setShowSettings(!showSettings)}
          className="flex items-center justify-between w-full text-sm font-bold text-gray-700 dark:text-gray-300"
        >
          <span className="flex items-center gap-2"><Settings2 className="w-4 h-4" /> Custom Duration</span>
          {showSettings ? <ChevronUp className="w-4 h-4" /> : <ChevronDown className="w-4 h-4" />}
        </button>
        {showSettings && (
          <div className="mt-4 flex items-center gap-4">
            <label className="text-xs text-gray-500 font-semibold">Focus Minutes:</label>
            <input
              type="number"
              min={1} max={60}
              value={customMinutes}
              onChange={(e) => {
                const v = parseInt(e.target.value) || 25;
                setCustomMinutes(v);
                if (modeIdx === 0 && !running) setTimeLeft(v * 60);
              }}
              className="w-20 px-3 py-1.5 text-sm border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900 focus:ring-2 focus:ring-blue-500 focus:outline-none text-center font-bold"
            />
            <span className="text-xs text-gray-400">min</span>
          </div>
        )}
      </div>

      {/* Recent Focus Sessions */}
      {recentSessions.length > 0 && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm space-y-3">
          <h3 className="text-xs font-extrabold uppercase tracking-wider text-gray-700 dark:text-gray-200 flex items-center gap-1.5">
            <Clock className="w-4 h-4 text-blue-600" /> Today's Focus Log
          </h3>
          <div className="space-y-2 max-h-48 overflow-y-auto">
            {recentSessions.map((s) => (
              <div key={s.id} className="flex items-center justify-between text-xs p-2.5 rounded-xl bg-gray-50 dark:bg-gray-900/50 border border-gray-100 dark:border-gray-700">
                <div>
                  <span className="font-bold text-gray-900 dark:text-white">{s.topic}</span>
                  <span className="text-[10px] text-gray-400 ml-2">{s.mode} · {s.durationMinutes}m</span>
                </div>
                {s.xpEarned > 0 && (
                  <span className="text-[10px] font-extrabold text-emerald-600 bg-emerald-50 dark:bg-emerald-950/40 px-2 py-0.5 rounded-full">
                    +{s.xpEarned} XP
                  </span>
                )}
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Pomodoro Guide */}
      <div className="bg-gradient-to-br from-slate-900 to-gray-900 border border-gray-700 p-5 rounded-2xl text-white">
        <h3 className="font-bold text-sm mb-3 text-gray-200">How to use Pomodoro?</h3>
        <div className="space-y-2">
          {['🎯 Work for 25 minutes — no distractions', '☕ Take a 5-minute short break', '🔁 Repeat 4 times', '🌟 Take a 15-minute long break'].map((step, i) => (
            <p key={i} className="text-xs text-gray-400">{step}</p>
          ))}
        </div>
      </div>
    </div>
  );
}
