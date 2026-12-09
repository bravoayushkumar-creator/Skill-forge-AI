import React, { lazy, Suspense } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import DashboardLayout from '../layouts/DashboardLayout';

// Lazy-loaded Page Components for Route Code Splitting
const LandingPage = lazy(() => import('../pages/LandingPage'));
const Login = lazy(() => import('../pages/Login'));
const Register = lazy(() => import('../pages/Register'));
const Dashboard = lazy(() => import('../pages/Dashboard'));
const Profile = lazy(() => import('../pages/Profile'));
const ResumeAnalyzer = lazy(() => import('../pages/ResumeAnalyzer'));
const GitHubAnalyzer = lazy(() => import('../pages/GitHubAnalyzer'));
const SkillGap = lazy(() => import('../pages/SkillGap'));
const LearningRoadmap = lazy(() => import('../pages/LearningRoadmap'));
const ProjectRecommendations = lazy(() => import('../pages/ProjectRecommendations'));
const InterviewPrep = lazy(() => import('../pages/InterviewPrep'));
const DailyTargets = lazy(() => import('../pages/DailyTargets'));
const AnalyticsBadges = lazy(() => import('../pages/AnalyticsBadges'));
const ResearchAssistant = lazy(() => import('../pages/ResearchAssistant'));
const Notifications = lazy(() => import('../pages/Notifications'));
const Settings = lazy(() => import('../pages/Settings'));
const HelpSupport = lazy(() => import('../pages/HelpSupport'));
const JobMarket = lazy(() => import('../pages/JobMarket'));
const CoverLetterGenerator = lazy(() => import('../pages/CoverLetterGenerator'));
const PomodoroPage = lazy(() => import('../components/PomodoroTimer'));

// Loading Fallback Spinner
function PageLoader() {
  return (
    <div className="flex items-center justify-center min-h-[50vh]">
      <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-blue-600"></div>
    </div>
  );
}

// Protected Route Wrapper
function ProtectedRoute({ children }) {
  const { authenticated, loading } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center bg-gray-50 dark:bg-gray-900">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  if (!authenticated) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

export default function AppRoutes() {
  const { authenticated } = useAuth();

  return (
    <Suspense fallback={<PageLoader />}>
      <Routes>
        {/* Landing Page */}
        <Route path="/" element={<LandingPage />} />

        {/* Unauthenticated Routes */}
        <Route
          path="/login"
          element={authenticated ? <Navigate to="/dashboard" replace /> : <Login />}
        />
        <Route
          path="/register"
          element={authenticated ? <Navigate to="/dashboard" replace /> : <Register />}
        />

        {/* Protected Routes wrapped in DashboardLayout */}
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <Dashboard />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/profile"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <Profile />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/resume-analyzer"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <ResumeAnalyzer />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/github-analyzer"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <GitHubAnalyzer />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/skill-gap"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <SkillGap />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/learning-roadmap"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <LearningRoadmap />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/project-recommendations"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <ProjectRecommendations />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/interview-prep"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <InterviewPrep />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/daily-targets"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <DailyTargets />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/analytics-badges"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <AnalyticsBadges />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/research-assistant"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <ResearchAssistant />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/notifications"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <Notifications />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/settings"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <Settings />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/help-support"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <HelpSupport />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/job-market"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <JobMarket />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/cover-letter"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <CoverLetterGenerator />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />
        <Route
          path="/focus-timer"
          element={
            <ProtectedRoute>
              <DashboardLayout>
                <PomodoroPage />
              </DashboardLayout>
            </ProtectedRoute>
          }
        />

        {/* Fallback Redirect */}
        <Route
          path="*"
          element={<Navigate to={authenticated ? "/dashboard" : "/login"} replace />}
        />
      </Routes>
    </Suspense>
  );
}
