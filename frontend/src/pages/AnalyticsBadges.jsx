import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  Trophy,
  Award,
  TrendingUp,
  CheckCircle,
  Lock,
  Flame,
  User,
  GraduationCap
} from 'lucide-react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';

export default function AnalyticsBadges() {
  const [analytics, setAnalytics] = useState(null);
  const [badges, setBadges] = useState([]);
  const [gamification, setGamification] = useState(null);
  const [xpHistory, setXpHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const [analRes, badgeRes, gamRes, xpRes] = await Promise.allSettled([
        api.get('/api/analytics'),
        api.get('/api/achievements'),
        api.get('/api/gamification'),
        api.get('/api/gamification/xp/history'),
      ]);
      if (analRes.status === 'fulfilled') setAnalytics(analRes.value.data);
      if (badgeRes.status === 'fulfilled') setBadges(badgeRes.value.data || []);
      if (gamRes.status === 'fulfilled') setGamification(gamRes.value.data);
      if (xpRes.status === 'fulfilled') setXpHistory(xpRes.value.data || []);
    } catch (err) {
      setError('Failed to fetch gamification and career analytics.');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="bg-red-50 dark:bg-red-950/20 border-l-4 border-red-500 p-4 rounded-md text-red-700 dark:text-red-300">
        {error}
      </div>
    );
  }

  return (
    <div className="space-y-6">

      {/* ==================== XP & LEVEL PROGRESS BANNER ==================== */}
      {gamification && (
        <div className="bg-gradient-to-r from-indigo-900 via-blue-900 to-slate-900 text-white p-6 rounded-2xl shadow-md border border-indigo-700/40">
          <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
            <div>
              <span className="text-[10px] font-extrabold uppercase tracking-wider px-2.5 py-0.5 rounded-full bg-indigo-500/30 text-indigo-200 border border-indigo-400/30">
                Level {gamification.level} • {gamification.title}
              </span>
              <h2 className="text-2xl font-black mt-2">{gamification.totalXp} Total XP</h2>
              <p className="text-xs text-blue-200 mt-0.5">
                {Math.max(0, (gamification.nextLevelXp || 0) - (gamification.totalXp || 0))} XP to Level {(gamification.level || 1) + 1}
              </p>
            </div>
            <div className="w-full sm:w-72 space-y-1.5">
              <div className="flex justify-between text-xs font-bold">
                <span>Level Progress</span>
                <span>{Math.round(gamification.progressPercentage || 0)}%</span>
              </div>
              <div className="w-full h-3 bg-white/15 rounded-full overflow-hidden">
                <div
                  className="h-full bg-gradient-to-r from-cyan-400 to-emerald-400 rounded-full transition-all duration-700"
                  style={{ width: `${Math.min(100, Math.round(gamification.progressPercentage || 0))}%` }}
                />
              </div>
            </div>
          </div>
        </div>
      )}
      
      {/* ==================== UPPER SECTION: PROGRESS GRAPH & OVERVIEW ==================== */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        
        {/* Readiness Overview Summary */}
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
          <h3 className="text-md font-bold flex items-center gap-2">
            <Award className="w-5 h-5 text-blue-600" /> Career Readiness Overview
          </h3>

          <div className="flex items-center justify-center py-6">
            <div className="relative w-36 h-36 rounded-full border-8 border-gray-100 dark:border-gray-700 flex flex-col items-center justify-center shadow-inner">
              <span className="text-4xl font-extrabold text-blue-600 dark:text-blue-400">
                {analytics?.careerReadinessScore || 0}%
              </span>
              <span className="text-[10px] font-bold text-gray-500 uppercase tracking-wide mt-1">Readiness</span>
              {/* Radial overlay */}
              <div 
                className="absolute inset-0 rounded-full border-8 border-blue-600 pointer-events-none transition-all duration-300"
                style={{ 
                  clipPath: `polygon(50% 50%, 50% 0%, ${analytics?.careerReadinessScore >= 25 ? '100% 0%,' : ''}${analytics?.careerReadinessScore >= 50 ? '100% 100%,' : ''}${analytics?.careerReadinessScore >= 75 ? '0% 100%,' : ''}50% 50%)`
                }}
              />
            </div>
          </div>

          <div className="space-y-2 border-t pt-4">
            <div className="flex justify-between text-xs">
              <span className="text-gray-500">Core Technical Skills:</span>
              <span className="font-semibold text-gray-800 dark:text-white">{analytics?.skillsScore || 0}%</span>
            </div>
            <div className="flex justify-between text-xs">
              <span className="text-gray-500">Portfolio Evidence:</span>
              <span className="font-semibold text-gray-800 dark:text-white">{analytics?.projectsScore || 0}%</span>
            </div>
            <div className="flex justify-between text-xs">
              <span className="text-gray-500">Interview Readiness:</span>
              <span className="font-semibold text-gray-800 dark:text-white">{analytics?.interviewScore || 0}%</span>
            </div>
            <div className="flex justify-between text-xs">
              <span className="text-gray-500">Consistency Score:</span>
              <span className="font-semibold text-gray-800 dark:text-white">{analytics?.consistencyScore || 0}%</span>
            </div>
          </div>
        </div>

        {/* Historical Line graph */}
        <div className="lg:col-span-2 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md flex flex-col justify-between">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-md font-bold flex items-center gap-2">
              <TrendingUp className="w-5 h-5 text-blue-600" /> Historical Performance Curve
            </h3>
            <span className="text-xs text-gray-500">30 Snapshots Log</span>
          </div>
          <div className="h-56 w-full">
            {analytics?.history && analytics.history.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={analytics.history}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#374151" opacity={0.2} />
                  <XAxis dataKey="date" stroke="#9CA3AF" fontSize={10} tickLine={false} />
                  <YAxis domain={[0, 100]} stroke="#9CA3AF" fontSize={10} tickLine={false} />
                  <Tooltip contentStyle={{ backgroundColor: '#1F2937', borderColor: '#374151', color: '#fff' }} />
                  <Legend />
                  <Line type="monotone" name="Readiness Score" dataKey="score" stroke="#2563EB" strokeWidth={3} activeDot={{ r: 6 }} />
                </LineChart>
              </ResponsiveContainer>
            ) : (
              <div className="flex items-center justify-center h-full text-sm text-gray-500">
                No historical trend data yet. Complete targets to trigger curve points.
              </div>
            )}
          </div>
        </div>

      </div>

      {/* ==================== LOWER SECTION: TROPHY ROOM & BADGES ==================== */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
        <div>
          <h3 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
            <Trophy className="w-6 h-6 text-yellow-500 fill-current" /> Gamification Trophy Room
          </h3>
          <p className="text-xs text-gray-500 mt-1">Unlock badges and achievements by completing real learning objectives.</p>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
          {badges.map((badge) => (
            <div
              key={badge.code}
              className={`p-5 rounded-2xl border transition-all duration-300 flex flex-col justify-between items-center text-center relative overflow-hidden ${
                badge.unlocked
                  ? 'border-blue-200 dark:border-blue-900/50 bg-blue-50/10 dark:bg-blue-950/5'
                  : 'border-gray-200 dark:border-gray-700 opacity-60 bg-gray-50/50 dark:bg-gray-900/20'
              }`}
            >
              {!badge.unlocked && (
                <div className="absolute top-2 right-2 bg-gray-200 dark:bg-gray-700 text-gray-500 p-1.5 rounded-full">
                  <Lock className="w-3.5 h-3.5" />
                </div>
              )}

              {badge.unlocked && (
                <div className="absolute top-2 right-2 bg-green-100 dark:bg-green-950/20 text-green-700 dark:text-green-300 text-[8px] font-bold px-2 py-0.5 rounded-full uppercase">
                  Unlocked
                </div>
              )}

              {/* Badge Icon */}
              <div className={`w-16 h-16 rounded-full flex items-center justify-center shadow-md mb-4 border ${
                badge.unlocked
                  ? 'bg-yellow-100 dark:bg-yellow-950/20 text-yellow-600 border-yellow-200'
                  : 'bg-gray-100 dark:bg-gray-800 text-gray-400 border-gray-200'
              }`}>
                {badge.code.includes('RESUME') && <Award className="w-8 h-8" />}
                {badge.code.includes('PROJECT') && <GraduationCap className="w-8 h-8" />}
                {badge.code.includes('INTERVIEW') && <Trophy className="w-8 h-8" />}
                {badge.code.includes('STREAK') && <Flame className="w-8 h-8" />}
                {badge.code.includes('LEVEL') && <User className="w-8 h-8" />}
              </div>

              <div>
                <h4 className="text-sm font-bold text-gray-850 dark:text-white">
                  {badge.title}
                </h4>
                <p className="text-xs text-gray-650 dark:text-gray-400 mt-2 min-h-[40px]">
                  {badge.description}
                </p>
              </div>

              <div className="mt-4 pt-3 border-t border-gray-100 dark:border-gray-700 w-full flex justify-between items-center text-xs">
                <span className="text-gray-500">Reward:</span>
                <span className="font-bold text-green-600">+{badge.xpReward} XP</span>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* ==================== RECENT XP LEDGER ==================== */}
      {xpHistory.length > 0 && (
        <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
          <h3 className="text-base font-bold text-gray-900 dark:text-white flex items-center gap-2">
            <TrendingUp className="w-5 h-5 text-emerald-600" /> Recent XP Activity Ledger
          </h3>
          <div className="space-y-2 max-h-64 overflow-y-auto pr-1">
            {xpHistory.slice(0, 12).map((tx, idx) => (
              <div key={tx.id || idx} className="flex items-center justify-between p-3 rounded-xl border border-gray-100 dark:border-gray-700 bg-gray-50/50 dark:bg-gray-900/20 text-xs">
                <div>
                  <span className="font-bold text-gray-900 dark:text-white">{tx.description || tx.activityType}</span>
                  <span className="block text-[10px] text-gray-400 mt-0.5">{tx.sourceModule} • {tx.createdAt ? new Date(tx.createdAt).toLocaleString() : 'Recent'}</span>
                </div>
                <span className="font-extrabold text-emerald-600 bg-emerald-50 dark:bg-emerald-950/40 px-2.5 py-1 rounded-full shrink-0">
                  +{tx.xpAmount} XP
                </span>
              </div>
            ))}
          </div>
        </div>
      )}

    </div>
  );
}
