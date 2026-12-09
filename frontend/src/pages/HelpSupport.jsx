import React from 'react';
import { HelpCircle, Terminal, Shield, BookOpen, Compass, Mail } from 'lucide-react';

export default function HelpSupport() {
  const faqs = [
    {
      q: 'How is the Career Readiness Score calculated?',
      a: 'The readiness score is a weighted aggregation of your technical skill gaps (35%), completed recommended projects (25%), mock interview performance (25%), and target checklist consistency (15%). Completing items directly shifts this metric.'
    },
    {
      q: 'How does the AI Fallback Engine work?',
      a: 'If external AI API keys are missing or rate limits are reached, the platform delegates tasks to a deterministic local pattern-matching engine. This ensures analysis profiles never crash and return matching keyword feedback.'
    },
    {
      q: 'How can I level up and unlock achievements?',
      a: 'You earn XP for actions: uploading a resume (50 XP), completing daily targets (20 XP), completing projects (200 XP), and scoring highly in mock interviews. Gaining enough experience advances your level and unlocks badges.'
    },
    {
      q: 'How do I import skills from GitHub?',
      a: 'Navigate to the GitHub Analyzer tab, input your public username, and click Sync. The system fetches repository details, calculates primary language statistics, and translates these into student skill proficiencies.'
    }
  ];

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      
      {/* FAQ Room */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
        <h2 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2 border-b pb-4">
          <HelpCircle className="w-5 h-5 text-blue-600" /> Support Knowledge Base
        </h2>

        <div className="space-y-4">
          {faqs.map((faq, index) => (
            <div key={index} className="p-4 border border-gray-100 dark:border-gray-700 rounded-xl bg-gray-50/30 dark:bg-gray-900/10">
              <h3 className="text-xs font-bold text-gray-900 dark:text-white flex items-start gap-2">
                <span className="bg-blue-100 dark:bg-blue-950/20 text-blue-650 dark:text-blue-300 text-[10px] font-bold px-2 py-0.5 rounded uppercase">Q</span>
                <span>{faq.q}</span>
              </h3>
              <p className="text-xs text-gray-650 dark:text-gray-400 mt-2 pl-7 leading-relaxed">
                {faq.a}
              </p>
            </div>
          ))}
        </div>
      </div>

      {/* System info */}
      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-4">
        <h3 className="text-sm font-bold text-gray-900 dark:text-white flex items-center gap-2">
          <Terminal className="w-4.5 h-4.5 text-blue-600" /> Platform Diagnostic Information
        </h3>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 text-center">
          <div className="p-3 bg-gray-50 dark:bg-gray-900 rounded-xl border border-gray-100 dark:border-gray-700">
            <span className="text-[10px] text-gray-500 font-bold block">BACKEND RUNTIME</span>
            <span className="text-xs font-bold text-gray-800 dark:text-white mt-1 block">Java 25 (LTS)</span>
          </div>
          <div className="p-3 bg-gray-50 dark:bg-gray-900 rounded-xl border border-gray-100 dark:border-gray-700">
            <span className="text-[10px] text-gray-500 font-bold block">FRONTEND ENGINE</span>
            <span className="text-xs font-bold text-gray-800 dark:text-white mt-1 block">React 19 + Vite</span>
          </div>
          <div className="p-3 bg-gray-50 dark:bg-gray-900 rounded-xl border border-gray-100 dark:border-gray-700">
            <span className="text-[10px] text-gray-500 font-bold block">DATABASE SYSTEM</span>
            <span className="text-xs font-bold text-gray-800 dark:text-white mt-1 block">PostgreSQL</span>
          </div>
        </div>
      </div>

    </div>
  );
}
