import React, { useState, useEffect, useRef } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import api from '../services/api';
import AiChatWidget from '../components/AiChatWidget';
import {
  LayoutDashboard,
  User,
  FileText,
  Award,
  BookOpen,
  FolderKanban,
  MessageSquareText,
  Target,
  Trophy,
  BookMarked,
  Bell,
  Settings,
  HelpCircle,
  LogOut,
  Menu,
  X,
  Sun,
  Moon,
  Laptop,
  Sparkles,
  Bot,
  TrendingUp,
  PenLine,
  Timer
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

export default function DashboardLayout({ children }) {
  const { user, logout } = useAuth();
  const { theme, setTheme } = useTheme();
  const location = useLocation();
  const navigate = useNavigate();
  const mainRef = useRef(null);

  const [mobileOpen, setMobileOpen] = useState(false);
  const [unreadCount, setUnreadCount] = useState(0);
  const [profileDropdownOpen, setProfileDropdownOpen] = useState(false);
  const [themeDropdownOpen, setThemeDropdownOpen] = useState(false);
  const [aiModalOpen, setAiModalOpen] = useState(false);

  useEffect(() => {
    if (mainRef.current) {
      mainRef.current.scrollTop = 0;
    }
    window.scrollTo(0, 0);
  }, [location.pathname]);

  useEffect(() => {
    fetchUnreadCount();
    const handleNotifUpdate = () => fetchUnreadCount();
    window.addEventListener('notifications-updated', handleNotifUpdate);
    // Poll unread notifications count every 30 seconds
    const interval = setInterval(fetchUnreadCount, 30000);
    return () => {
      window.removeEventListener('notifications-updated', handleNotifUpdate);
      clearInterval(interval);
    };
  }, []);

  const fetchUnreadCount = async () => {
    try {
      const res = await api.get('/api/notifications/unread-count');
      setUnreadCount(res.data.count);
    } catch (e) {
      // Ignore
    }
  };

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const navItems = [
    { name: 'Dashboard', path: '/dashboard', icon: LayoutDashboard },
    { name: '01 Profile & Account', path: '/profile', icon: User },
    { name: '02 Resume Analyzer', path: '/resume-analyzer', icon: FileText },
    { name: '03 GitHub Analyzer', path: '/github-analyzer', icon: Github },
    { name: '04 Skill Gap & Intelligence', path: '/skill-gap', icon: Award },
    { name: '05 Personalized Learning', path: '/learning-roadmap', icon: BookOpen },
    { name: '06 Project Recommendations', path: '/project-recommendations', icon: FolderKanban },
    { name: '07 AI Interview Prep', path: '/interview-prep', icon: MessageSquareText },
    { name: '08 Daily Targets & Streak', path: '/daily-targets', icon: Target },
    { name: '09 Analytics & Badges', path: '/analytics-badges', icon: Trophy },
    { name: '10 Research Assistant', path: '/research-assistant', icon: BookMarked },
    { name: '11 Job Market Intel', path: '/job-market', icon: TrendingUp },
    { name: '12 Cover Letter AI', path: '/cover-letter', icon: PenLine },
    { name: '13 Focus Timer', path: '/focus-timer', icon: Timer },
    { name: 'Notifications', path: '/notifications', icon: Bell, badge: unreadCount },
    { name: 'Settings', path: '/settings', icon: Settings },
    { name: 'Help & Support', path: '/help-support', icon: HelpCircle },
  ];

  const activeItem = navItems.find((item) => item.path === location.pathname) || navItems[0];

  return (
    <div className="min-h-screen flex bg-gray-50 dark:bg-gray-900 text-gray-900 dark:text-gray-100 transition-colors duration-200">
      
      {/* ==================== DESKTOP SIDEBAR ==================== */}
      <aside className="hidden lg:flex flex-col w-64 bg-brand-navy dark:bg-brand-navy border-r border-gray-800 dark:border-gray-800 text-gray-300">
        <div className="h-16 flex items-center px-6 border-b border-gray-800">
          <Link to="/dashboard" className="text-xl font-bold tracking-wider text-white flex items-center gap-2">
            <span className="bg-blue-600 text-white p-1.5 rounded-md font-mono text-sm">SF</span>
            SKILLFORGE AI
          </Link>
        </div>
        
        <nav className="flex-1 overflow-y-auto py-4 px-3 space-y-1">
          {navItems.map((item) => {
            const Icon = item.icon;
            const isActive = location.pathname === item.path;
            return (
              <Link
                key={item.name}
                to={item.path}
                className={`flex items-center justify-between px-4 py-2.5 rounded-lg text-sm font-medium transition-all ${
                  isActive
                    ? 'bg-blue-600 text-white'
                    : 'hover:bg-gray-800 hover:text-white text-gray-400'
                }`}
              >
                <div className="flex items-center gap-3">
                  <Icon className="w-4 h-4" />
                  <span>{item.name}</span>
                </div>
                {item.badge > 0 && (
                  <span className="bg-red-500 text-white text-[10px] font-bold px-2 py-0.5 rounded-full">
                    {item.badge}
                  </span>
                )}
              </Link>
            );
          })}
        </nav>

        <div className="p-4 border-t border-gray-800">
          <button
            onClick={handleLogout}
            className="w-full flex items-center gap-3 px-4 py-2.5 rounded-lg text-sm font-medium text-gray-400 hover:bg-red-950 hover:text-red-300 transition-colors"
          >
            <LogOut className="w-4 h-4" />
            <span>Logout</span>
          </button>
        </div>
      </aside>

      {/* ==================== MOBILE DRAWER ==================== */}
      {mobileOpen && (
        <div className="fixed inset-0 z-50 flex lg:hidden">
          <div className="fixed inset-0 bg-black/60 backdrop-blur-sm" onClick={() => setMobileOpen(false)} />
          <aside className="relative flex flex-col w-64 bg-brand-navy border-r border-gray-800 text-gray-300">
            <div className="h-16 flex items-center justify-between px-6 border-b border-gray-800">
              <span className="text-xl font-bold tracking-wider text-white">SKILLFORGE AI</span>
              <button onClick={() => setMobileOpen(false)} className="text-gray-400 hover:text-white">
                <X className="w-6 h-6" />
              </button>
            </div>
            
            <nav className="flex-1 overflow-y-auto py-4 px-3 space-y-1">
              {navItems.map((item) => {
                const Icon = item.icon;
                const isActive = location.pathname === item.path;
                return (
                  <Link
                    key={item.name}
                    to={item.path}
                    onClick={() => setMobileOpen(false)}
                    className={`flex items-center justify-between px-4 py-2.5 rounded-lg text-sm font-medium transition-all ${
                      isActive
                        ? 'bg-blue-600 text-white'
                        : 'hover:bg-gray-800 hover:text-white text-gray-400'
                    }`}
                  >
                    <div className="flex items-center gap-3">
                      <Icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </div>
                    {item.badge > 0 && (
                      <span className="bg-red-500 text-white text-[10px] font-bold px-2 py-0.5 rounded-full">
                        {item.badge}
                      </span>
                    )}
                  </Link>
                );
              })}
            </nav>

            <div className="p-4 border-t border-gray-800">
              <button
                onClick={handleLogout}
                className="w-full flex items-center gap-3 px-4 py-2.5 rounded-lg text-sm font-medium text-gray-400 hover:bg-red-950 hover:text-red-300 transition-colors"
              >
                <LogOut className="w-4 h-4" />
                <span>Logout</span>
              </button>
            </div>
          </aside>
        </div>
      )}

      {/* ==================== CONTENT WORKSPACE ==================== */}
      <div className="flex-1 flex flex-col overflow-hidden">
        
        {/* ==================== TOP NAVIGATION NAVBAR ==================== */}
        <header className="h-16 flex items-center justify-between px-4 lg:px-8 bg-white dark:bg-gray-800 border-b border-gray-200 dark:border-gray-800 shadow-sm z-30">
          <div className="flex items-center gap-4">
            <button
              onClick={() => setMobileOpen(true)}
              className="lg:hidden p-2 rounded-lg text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800"
            >
              <Menu className="w-6 h-6" />
            </button>
            <h1 className="text-lg font-semibold text-gray-800 dark:text-white hidden sm:block">
              {activeItem.name}
            </h1>
          </div>

          <div className="flex items-center gap-4">
            
            {/* Theme switcher */}
            <div className="relative">
              <button
                onClick={() => setThemeDropdownOpen(!themeDropdownOpen)}
                className="p-2 rounded-lg text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800 flex items-center transition-colors"
                title="Toggle Theme"
              >
                {theme === 'light' && <Sun className="w-5 h-5 text-amber-500" />}
                {theme === 'dark' && <Moon className="w-5 h-5 text-indigo-400" />}
                {theme === 'system' && <Laptop className="w-5 h-5 text-blue-500" />}
              </button>
              {themeDropdownOpen && (
                <>
                  <div className="fixed inset-0 z-40" onClick={() => setThemeDropdownOpen(false)} />
                  <div className="absolute right-0 mt-2 w-36 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-xl shadow-xl py-1 z-50">
                    <button
                      onClick={() => { setTheme('light'); setThemeDropdownOpen(false); }}
                      className={`w-full text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-gray-700 flex items-center gap-2.5 transition-colors ${
                        theme === 'light' ? 'text-blue-600 dark:text-blue-400 font-semibold bg-blue-50/50 dark:bg-blue-950/30' : 'text-gray-700 dark:text-gray-200'
                      }`}
                    >
                      <Sun className="w-4 h-4 text-amber-500" /> Light
                    </button>
                    <button
                      onClick={() => { setTheme('dark'); setThemeDropdownOpen(false); }}
                      className={`w-full text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-gray-700 flex items-center gap-2.5 transition-colors ${
                        theme === 'dark' ? 'text-blue-600 dark:text-blue-400 font-semibold bg-blue-50/50 dark:bg-blue-950/30' : 'text-gray-700 dark:text-gray-200'
                      }`}
                    >
                      <Moon className="w-4 h-4 text-indigo-400" /> Dark
                    </button>
                    <button
                      onClick={() => { setTheme('system'); setThemeDropdownOpen(false); }}
                      className={`w-full text-left px-4 py-2 text-sm hover:bg-gray-100 dark:hover:bg-gray-700 flex items-center gap-2.5 transition-colors ${
                        theme === 'system' ? 'text-blue-600 dark:text-blue-400 font-semibold bg-blue-50/50 dark:bg-blue-950/30' : 'text-gray-700 dark:text-gray-200'
                      }`}
                    >
                      <Laptop className="w-4 h-4 text-blue-500" /> System
                    </button>
                  </div>
                </>
              )}
            </div>

            {/* Notification center bell */}
            <Link to="/notifications" className="relative p-2 rounded-lg text-gray-500 dark:text-gray-400 hover:bg-gray-100 dark:hover:bg-gray-800">
              <Bell className="w-5 h-5" />
              {unreadCount > 0 && (
                <span className="absolute top-1 right-1 bg-red-500 text-white text-[9px] font-bold w-4 h-4 flex items-center justify-center rounded-full">
                  {unreadCount}
                </span>
              )}
            </Link>

            {/* Divider */}
            <div className="w-px h-6 bg-gray-200 dark:bg-gray-700" />

            {/* User Profile avatar dropdown */}
            <div className="relative">
              <button
                onClick={() => setProfileDropdownOpen(!profileDropdownOpen)}
                className="flex items-center gap-2 focus:outline-none"
              >
                <div className="w-8 h-8 rounded-full bg-blue-600 text-white flex items-center justify-center text-sm font-bold shadow-sm">
                  {user?.profile?.name ? user.profile.name.charAt(0).toUpperCase() : 'S'}
                </div>
                <div className="hidden md:flex flex-col items-start text-xs">
                  <span className="font-semibold text-gray-700 dark:text-gray-300">
                    {user?.profile?.name || 'Student'}
                  </span>
                  <span className="text-gray-500 dark:text-gray-500">Student</span>
                </div>
              </button>
              {profileDropdownOpen && (
                <>
                  <div className="fixed inset-0 z-40" onClick={() => setProfileDropdownOpen(false)} />
                  <div className="absolute right-0 mt-2 w-48 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-lg shadow-lg py-1 z-50">
                    <Link
                      to="/profile"
                      onClick={() => setProfileDropdownOpen(false)}
                      className="block px-4 py-2 text-sm text-gray-700 dark:text-gray-200 hover:bg-gray-100 dark:hover:bg-gray-700"
                    >
                      My Profile
                    </Link>
                    <Link
                      to="/settings"
                      onClick={() => setProfileDropdownOpen(false)}
                      className="block px-4 py-2 text-sm text-gray-700 dark:text-gray-200 hover:bg-gray-100 dark:hover:bg-gray-700"
                    >
                      Settings
                    </Link>
                    <hr className="my-1 border-gray-200 dark:border-gray-700" />
                    <button
                      onClick={() => { setProfileDropdownOpen(false); handleLogout(); }}
                      className="w-full text-left px-4 py-2 text-sm text-red-600 hover:bg-red-50 dark:hover:bg-red-950/20"
                    >
                      Logout
                    </button>
                  </div>
                </>
              )}
            </div>

          </div>
        </header>

        {/* ==================== CHILDREN VIEWPORT ==================== */}
        <main ref={mainRef} className="flex-1 overflow-y-auto p-4 lg:p-8">
          {children}
        </main>
      </div>

      {/* Floating AI Chat Assistant Launcher */}
      <div className="fixed bottom-6 right-6 z-40">
        {!aiModalOpen && (
          <button
            onClick={() => setAiModalOpen(true)}
            className="flex items-center gap-2 bg-gradient-to-r from-blue-600 to-indigo-700 text-white font-semibold px-4 py-3 rounded-full shadow-xl hover:shadow-2xl hover:scale-105 transition-all"
          >
            <Bot className="w-5 h-5" />
            <span className="text-xs">Ask AI Assistant</span>
            <Sparkles className="w-3.5 h-3.5 text-yellow-300 fill-current" />
          </button>
        )}

        {aiModalOpen && (
          <div className="fixed inset-0 sm:inset-auto sm:bottom-6 sm:right-6 z-50 flex justify-end items-end p-4 sm:p-0">
            <AiChatWidget
              embedded={false}
              targetCareer={user?.profile?.targetCareer || "Software Engineer"}
              readinessScore={72}
              onClose={() => setAiModalOpen(false)}
            />
          </div>
        )}
      </div>

    </div>
  );
}
