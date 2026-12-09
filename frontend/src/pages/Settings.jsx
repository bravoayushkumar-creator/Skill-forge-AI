import React, { useState, useEffect } from 'react';
import api from '../services/api';
import { useTheme } from '../context/ThemeContext';
import {
  Settings as SettingsIcon,
  Bell,
  Sun,
  Moon,
  Laptop,
  Save,
  CheckCircle
} from 'lucide-react';

export default function Settings() {
  const { theme, setTheme } = useTheme();

  const [preferences, setPreferences] = useState({
    emailNotifications: true,
    inAppNotifications: true,
    careerRecommendations: true,
    learningReminders: true,
    interviewNotifications: true,
    achievementNotifications: true,
    securityNotifications: true,
  });

  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    fetchPreferences();
  }, []);

  const fetchPreferences = async () => {
    try {
      const res = await api.get('/api/notifications/preferences');
      setPreferences(res.data);
    } catch (err) {
      setError('Failed to fetch settings preferences.');
    } finally {
      setLoading(false);
    }
  };

  const handlePreferenceChange = (key) => {
    setPreferences((prev) => ({
      ...prev,
      [key]: !prev[key],
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setSuccess('');
    setError('');

    try {
      const res = await api.put('/api/notifications/preferences', preferences);
      setPreferences(res.data);
      setSuccess('Settings saved successfully!');
    } catch (err) {
      setError('Failed to update notification settings.');
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center min-h-[50vh]">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      </div>
    );
  }

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      
      {success && (
        <div className="bg-green-50 dark:bg-green-950/20 border-l-4 border-green-500 p-4 rounded-md text-sm text-green-700 dark:text-green-300 flex items-center gap-2">
          <CheckCircle className="w-5 h-5 text-green-500" />
          <span>{success}</span>
        </div>
      )}

      {error && (
        <div className="bg-red-50 dark:bg-red-950/20 border-l-4 border-red-500 p-4 rounded-md text-sm text-red-700 dark:text-red-300">
          {error}
        </div>
      )}

      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl shadow-md p-6">
        <h2 className="text-xl font-bold text-gray-900 dark:text-white flex items-center gap-2 border-b pb-4 mb-6">
          <SettingsIcon className="w-5 h-5 text-blue-600" /> System settings
        </h2>

        <form onSubmit={handleSubmit} className="space-y-6">
          
          {/* ==================== THEME PREFERENCES ==================== */}
          <div className="space-y-3">
            <h3 className="text-sm font-bold text-gray-900 dark:text-white border-b pb-1">
              Visual Appearance
            </h3>
            <p className="text-xs text-gray-500">Choose your system display color scheme.</p>
            
            <div className="grid grid-cols-3 gap-3 pt-1">
              <button
                type="button"
                onClick={() => setTheme('light')}
                className={`p-3 border rounded-xl flex flex-col items-center gap-1.5 transition-colors ${
                  theme === 'light'
                    ? 'border-blue-500 bg-blue-50/10 text-blue-600 dark:text-blue-400'
                    : 'border-gray-200 dark:border-gray-700 text-gray-500 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-700'
                }`}
              >
                <Sun className="w-5 h-5" />
                <span className="text-xs font-semibold">Light</span>
              </button>

              <button
                type="button"
                onClick={() => setTheme('dark')}
                className={`p-3 border rounded-xl flex flex-col items-center gap-1.5 transition-colors ${
                  theme === 'dark'
                    ? 'border-blue-500 bg-blue-50/10 text-blue-600 dark:text-blue-400'
                    : 'border-gray-200 dark:border-gray-700 text-gray-500 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-700'
                }`}
              >
                <Moon className="w-5 h-5" />
                <span className="text-xs font-semibold">Dark</span>
              </button>

              <button
                type="button"
                onClick={() => setTheme('system')}
                className={`p-3 border rounded-xl flex flex-col items-center gap-1.5 transition-colors ${
                  theme === 'system'
                    ? 'border-blue-500 bg-blue-50/10 text-blue-600 dark:text-blue-400'
                    : 'border-gray-200 dark:border-gray-700 text-gray-500 dark:text-gray-400 hover:bg-gray-50 dark:hover:bg-gray-700'
                }`}
              >
                <Laptop className="w-5 h-5" />
                <span className="text-xs font-semibold">System</span>
              </button>
            </div>
          </div>

          {/* ==================== NOTIFICATION PREFERENCES ==================== */}
          <div className="space-y-4 pt-4 border-t border-gray-200 dark:border-gray-700">
            <h3 className="text-sm font-bold text-gray-900 dark:text-white flex items-center gap-1.5">
              <Bell className="w-4.5 h-4.5 text-blue-600" /> Alerts & Notifications
            </h3>
            <p className="text-xs text-gray-500">Toggle channels for receiving career intelligence alerts.</p>
            
            <div className="space-y-3 pt-2">
              
              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">Email Alerts</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Receive digests and updates to your registered inbox.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.emailNotifications}
                  onChange={() => handlePreferenceChange('emailNotifications')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">In-App Banner Notifications</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Show notifications inside the alerts panel feed.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.inAppNotifications}
                  onChange={() => handlePreferenceChange('inAppNotifications')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">Career Target Recommendations</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Receive alerts when new projects or roles are recommended.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.careerRecommendations}
                  onChange={() => handlePreferenceChange('careerRecommendations')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">Learning Roadmap Reminders</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Get reminded when roadmap topics are due or updated.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.learningReminders}
                  onChange={() => handlePreferenceChange('learningReminders')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">Interview Evaluations</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Get alerted when mock technical results are compiled.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.interviewNotifications}
                  onChange={() => handlePreferenceChange('interviewNotifications')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">Achievements & Streaks</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Get notified when unlocking badges or achieving streak milestones.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.achievementNotifications}
                  onChange={() => handlePreferenceChange('achievementNotifications')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

              <div className="flex items-center justify-between p-3 border border-gray-100 dark:border-gray-700 rounded-xl">
                <div>
                  <h4 className="text-xs font-bold text-gray-800 dark:text-white">Security Alerts</h4>
                  <p className="text-[10px] text-gray-500 mt-0.5">Get notified on session events and password edits.</p>
                </div>
                <input
                  type="checkbox"
                  checked={preferences.securityNotifications}
                  onChange={() => handlePreferenceChange('securityNotifications')}
                  className="h-4.5 w-4.5 text-blue-600 border-gray-300 rounded focus:ring-blue-500"
                />
              </div>

            </div>
          </div>

          <div className="flex justify-end pt-4 border-t border-gray-200 dark:border-gray-700">
            <button
              type="submit"
              disabled={saving}
              className="flex items-center gap-2 px-5 py-2 rounded-lg text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors disabled:bg-blue-400"
            >
              <Save className="w-4.5 h-4.5" />
              {saving ? 'Saving preferences...' : 'Save Settings'}
            </button>
          </div>

        </form>
      </div>

    </div>
  );
}
