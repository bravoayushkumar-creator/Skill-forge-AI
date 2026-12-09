import React from 'react';
import { Link } from 'react-router-dom';
import {
  Sparkles,
  Target,
  Award,
  TrendingUp,
  BookOpen,
  FolderKanban,
  MessageSquareText,
  FileText,
  GitBranch,
  ShieldCheck,
  ArrowRight,
  CheckCircle2,
  Compass,
  Cpu,
  BarChart3,
  Search,
  Zap,
  Users
} from 'lucide-react';

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-slate-900 text-slate-100 flex flex-col font-sans selection:bg-blue-500 selection:text-white">
      
      {/* Top Header / Navigation */}
      <header className="border-b border-slate-800 bg-slate-950/80 backdrop-blur-md sticky top-0 z-50">
        <div className="max-w-7xl mx-auto px-6 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-blue-600 to-indigo-500 flex items-center justify-center text-white font-extrabold text-lg shadow-lg shadow-blue-500/25">
              SF
            </div>
            <div>
              <span className="text-lg font-black tracking-tight text-white block leading-none">
                SKILLFORGE <span className="text-blue-500 font-extrabold">AI</span>
              </span>
              <span className="text-[10px] text-slate-400 font-mono tracking-wider">CAREER INTELLIGENCE PLATFORM</span>
            </div>
          </div>

          <nav className="hidden md:flex items-center gap-8 text-xs font-semibold text-slate-300">
            <a href="#workflow" className="hover:text-blue-400 transition-colors">Core Workflow</a>
            <a href="#modules" className="hover:text-blue-400 transition-colors">10 Intelligence Modules</a>
            <a href="#architecture" className="hover:text-blue-400 transition-colors">Enterprise Stack</a>
          </nav>

          <div className="flex items-center gap-4">
            <Link
              to="/login"
              className="text-xs font-bold text-slate-300 hover:text-white px-4 py-2 rounded-xl transition-colors"
            >
              Sign In
            </Link>
            <Link
              to="/register"
              className="text-xs font-bold bg-blue-600 hover:bg-blue-500 text-white px-5 py-2.5 rounded-xl shadow-lg shadow-blue-600/30 transition-all flex items-center gap-2"
            >
              Get Started <ArrowRight className="w-4 h-4" />
            </Link>
          </div>
        </div>
      </header>

      {/* Hero Section */}
      <section className="relative pt-20 pb-24 px-6 overflow-hidden bg-gradient-to-b from-slate-950 via-slate-900 to-slate-950">
        <div className="absolute top-1/4 left-1/2 -translate-x-1/2 -translate-y-1/2 w-[600px] h-[600px] bg-blue-600/10 rounded-full blur-3xl pointer-events-none" />
        
        <div className="max-w-5xl mx-auto text-center relative z-10">
          <div className="inline-flex items-center gap-2 bg-blue-950/80 border border-blue-800/80 px-4 py-1.5 rounded-full text-xs font-semibold text-blue-300 mb-6 backdrop-blur-md">
            <Sparkles className="w-3.5 h-3.5 text-blue-400 animate-pulse" />
            <span>AI-Powered Personalized Student Career & Skill Development Platform</span>
          </div>

          <h1 className="text-4xl sm:text-6xl font-black text-white tracking-tight leading-tight">
            Stop Guessing Your Career Path. <br />
            <span className="bg-gradient-to-r from-blue-400 via-indigo-300 to-purple-400 bg-clip-text text-transparent">
              Forge Your Readiness with AI.
            </span>
          </h1>

          <p className="mt-6 text-base sm:text-lg text-slate-300 max-w-3xl mx-auto leading-relaxed">
            SkillForge AI unifies student profiles, resume extraction, GitHub repository analysis, skill-gap diagnostics, personalized learning roadmaps, targeted project recommendations, AI mock interviews, and academic research assistance into one continuous feedback ecosystem.
          </p>

          <div className="mt-10 flex flex-wrap justify-center gap-4">
            <Link
              to="/register"
              className="bg-blue-600 hover:bg-blue-500 text-white font-bold text-sm px-8 py-4 rounded-2xl shadow-xl shadow-blue-600/30 hover:scale-[1.02] transition-all flex items-center gap-2.5"
            >
              Launch Career Command Center <ArrowRight className="w-4 h-4" />
            </Link>
            <Link
              to="/login"
              className="bg-slate-800/80 hover:bg-slate-700/80 border border-slate-700 text-slate-200 font-bold text-sm px-8 py-4 rounded-2xl transition-all"
            >
              Sign In to Profile
            </Link>
          </div>

          {/* Continuous Loop Badge */}
          <div id="workflow" className="mt-16 pt-12 border-t border-slate-800/80 max-w-4xl mx-auto">
            <p className="text-xs font-mono uppercase tracking-widest text-slate-400 mb-6">
              THE CONTINUOUS INTELLIGENCE FEEDBACK LOOP
            </p>
            <div className="flex flex-wrap justify-center items-center gap-3 text-xs font-bold text-slate-300 font-mono">
              <span className="px-3.5 py-2 rounded-xl bg-slate-800/90 border border-slate-700 text-blue-400">ANALYZE</span>
              <span className="text-slate-600">→</span>
              <span className="px-3.5 py-2 rounded-xl bg-slate-800/90 border border-slate-700 text-indigo-400">IDENTIFY</span>
              <span className="text-slate-600">→</span>
              <span className="px-3.5 py-2 rounded-xl bg-slate-800/90 border border-slate-700 text-purple-400">LEARN</span>
              <span className="text-slate-600">→</span>
              <span className="px-3.5 py-2 rounded-xl bg-slate-800/90 border border-slate-700 text-emerald-400">BUILD</span>
              <span className="text-slate-600">→</span>
              <span className="px-3.5 py-2 rounded-xl bg-slate-800/90 border border-slate-700 text-amber-400">PRACTICE</span>
              <span className="text-slate-600">→</span>
              <span className="px-3.5 py-2 rounded-xl bg-slate-800/90 border border-slate-700 text-cyan-400">TRACK</span>
              <span className="text-slate-600">→</span>
              <span className="px-3.5 py-2 rounded-xl bg-blue-900/60 border border-blue-700 text-blue-200">RE-ANALYZE</span>
            </div>
          </div>
        </div>
      </section>

      {/* 10 Major Modules Grid Section */}
      <section id="modules" className="py-20 px-6 max-w-7xl mx-auto">
        <div className="text-center mb-16">
          <h2 className="text-xs font-mono uppercase tracking-widest text-blue-400 font-bold mb-2">
            INSTITUTIONAL GRADE ARCHITECTURE
          </h2>
          <h3 className="text-3xl font-black text-white tracking-tight">
            10 Fully Integrated Career Intelligence Modules
          </h3>
          <p className="text-slate-400 text-sm mt-3 max-w-2xl mx-auto">
            No disconnected features or fake data. Every module feeds into the central student intelligence model to dynamically update your readiness score and next actions.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          
          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-blue-500/10 text-blue-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              01
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-blue-400 transition-colors">Student Profile & Security</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              JWT authentication, BCrypt encryption, college background, target career roles, and baseline skill tracking.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-indigo-500/10 text-indigo-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              02
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-indigo-400 transition-colors">Resume & Skill Analyzer</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              PDF parsing, automated technical skill extraction, section scoring, and career relevance validation.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-purple-500/10 text-purple-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              03
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-purple-400 transition-colors">GitHub Code Analyzer</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              GitHub API integration analyzing public repos, language distributions, and verified coding activity.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-emerald-500/10 text-emerald-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              04
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-emerald-400 transition-colors">Skill Gap Intelligence</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Automated comparison between student skills and target career requirements to compute priority gaps.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-amber-500/10 text-amber-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              05
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-amber-400 transition-colors">Personalized Learning Roadmap</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Adaptive step-by-step topic milestones with estimated hours, resources, and progress updates.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-cyan-500/10 text-cyan-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              06
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-cyan-400 transition-colors">AI Project Recommendations</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Tailored portfolio project prompts engineered specifically to strengthen identified skill gaps.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-rose-500/10 text-rose-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              07
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-rose-400 transition-colors">AI Mock Interview Prep</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Role-specific technical & behavioral question practice with instant multi-criteria AI grading and feedback.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-orange-500/10 text-orange-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              08
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-orange-400 transition-colors">Daily Target Tracking</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Daily learning goals, real-time date logging, task status management, and active streak calculation.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group">
            <div className="w-10 h-10 rounded-xl bg-teal-500/10 text-teal-400 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              09
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-teal-400 transition-colors">Gamification & Career Analytics</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Experience Points (XP), student levels, badges, achievements, and dynamic career readiness math.
            </p>
          </div>

          <div className="bg-slate-950/60 border border-slate-800 p-6 rounded-2xl hover:border-blue-500/50 transition-all group lg:col-span-3">
            <div className="w-10 h-10 rounded-xl bg-blue-600/20 text-blue-300 flex items-center justify-center mb-4 font-mono font-bold text-xs">
              10
            </div>
            <h4 className="text-lg font-bold text-white group-hover:text-blue-400 transition-colors">Research Paper Assistant</h4>
            <p className="text-slate-400 text-xs mt-2 leading-relaxed">
              Academic research PDF parsing into structured summaries, methodology breakdowns, findings, limitations, and research gap identification.
            </p>
          </div>

        </div>
      </section>

      {/* Tech Stack Banner */}
      <section id="architecture" className="py-16 px-6 border-t border-slate-800 bg-slate-950/40">
        <div className="max-w-6xl mx-auto flex flex-col md:flex-row items-center justify-between gap-8">
          <div>
            <h4 className="text-xl font-extrabold text-white">Built for Industry & Academic Excellence</h4>
            <p className="text-slate-400 text-xs mt-1">Strict adherence to enterprise architecture standards.</p>
          </div>
          
          <div className="flex flex-wrap gap-4 text-xs font-mono font-bold">
            <span className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">Java 17 + Spring Boot</span>
            <span className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">PostgreSQL</span>
            <span className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">React + Vite + Tailwind</span>
            <span className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">Docker</span>
            <span className="px-3 py-1.5 rounded-lg bg-slate-900 border border-slate-800 text-slate-300">Gemini LLM API</span>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="py-8 border-t border-slate-800 text-center text-xs text-slate-500">
        <p>© 2026 SkillForge AI — AI-Powered Personalized Student Career & Skill Development Platform.</p>
      </footer>
    </div>
  );
}
