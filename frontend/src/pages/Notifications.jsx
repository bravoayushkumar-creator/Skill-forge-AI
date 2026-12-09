import React, { useState, useEffect } from 'react';
import api from '../services/api';
import {
  Bell,
  CheckCircle,
  Clock,
  Trash2,
  AlertTriangle,
  Award,
  BookOpen,
  FolderKanban,
  MessageSquareText,
  Mail
} from 'lucide-react';

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    fetchNotifications();
  }, []);

  const fetchNotifications = async () => {
    try {
      const res = await api.get('/api/notifications');
      setNotifications(res.data);
    } catch (err) {
      setError('Failed to load notifications.');
    } finally {
      setLoading(false);
    }
  };

  const handleMarkRead = async (id) => {
    try {
      await api.patch(`/api/notifications/${id}/read`);
      setNotifications(notifications.map((n) => (n.id === id ? { ...n, isRead: true } : n)));
    } catch (err) {
      setError('Failed to mark notification as read.');
    }
  };

  const handleMarkAllRead = async () => {
    try {
      await api.patch('/api/notifications/read-all');
      setNotifications(notifications.map((n) => ({ ...n, isRead: true })));
      setSuccess('All notifications marked as read.');
    } catch (err) {
      setError('Operation failed.');
    }
  };

  const handleDelete = async (id) => {
    try {
      await api.delete(`/api/notifications/${id}`);
      setNotifications(notifications.filter((n) => n.id !== id));
    } catch (err) {
      setError('Failed to delete notification.');
    }
  };

  const getIcon = (type) => {
    switch (type.toUpperCase()) {
      case 'PROJECT':
        return <FolderKanban className="w-5 h-5 text-blue-500" />;
      case 'ROADMAP':
      case 'SKILL_GAP':
        return <BookOpen className="w-5 h-5 text-green-500" />;
      case 'INTERVIEW':
        return <MessageSquareText className="w-5 h-5 text-purple-500" />;
      case 'ACHIEVEMENT':
      case 'STREAK':
        return <Award className="w-5 h-5 text-yellow-500" />;
      case 'SECURITY':
        return <AlertTriangle className="w-5 h-5 text-red-500" />;
      default:
        return <Bell className="w-5 h-5 text-gray-500" />;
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
    <div className="max-w-3xl mx-auto space-y-6">
      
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

      <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-md space-y-6">
        
        <div className="flex justify-between items-center border-b pb-4">
          <h2 className="text-lg font-bold text-gray-900 dark:text-white flex items-center gap-2">
            <Bell className="w-5 h-5 text-blue-600" /> Notifications Center ({notifications.filter(n => !n.isRead).length} Unread)
          </h2>
          {notifications.length > 0 && (
            <button
              onClick={handleMarkAllRead}
              className="text-xs font-semibold text-blue-600 hover:underline"
            >
              Mark all as read
            </button>
          )}
        </div>

        <div className="space-y-3">
          {notifications.length > 0 ? (
            notifications.map((n) => (
              <div
                key={n.id}
                className={`p-4 border rounded-xl flex gap-4 transition-all ${
                  n.isRead
                    ? 'border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800'
                    : 'border-blue-200 dark:border-blue-900 bg-blue-50/10 dark:bg-blue-950/5 shadow-sm'
                }`}
              >
                <div className="w-10 h-10 rounded-full bg-gray-100 dark:bg-gray-700 flex items-center justify-center shrink-0">
                  {getIcon(n.type)}
                </div>

                <div className="flex-1 space-y-1">
                  <div className="flex justify-between items-start gap-2">
                    <h4 className={`text-sm font-bold ${n.isRead ? 'text-gray-700 dark:text-gray-250' : 'text-gray-900 dark:text-white'}`}>
                      {n.title}
                    </h4>
                    <span className="text-[9px] text-gray-500 shrink-0">
                      {new Date(n.createdAt).toLocaleDateString()} {new Date(n.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                    </span>
                  </div>
                  
                  <p className="text-xs text-gray-655 dark:text-gray-400">
                    {n.message}
                  </p>
                  
                  <div className="flex gap-4 pt-2">
                    {!n.isRead && (
                      <button
                        onClick={() => handleMarkRead(n.id)}
                        className="text-[10px] font-bold text-blue-600 hover:underline flex items-center gap-0.5"
                      >
                        <CheckCircle className="w-3.5 h-3.5" /> Mark read
                      </button>
                    )}
                    <button
                      onClick={() => handleDelete(n.id)}
                      className="text-[10px] font-bold text-red-600 hover:underline flex items-center gap-0.5"
                    >
                      <Trash2 className="w-3.5 h-3.5" /> Delete
                    </button>
                  </div>
                </div>

              </div>
            ))
          ) : (
            <div className="text-center py-20 text-sm text-gray-500 dark:text-gray-500">
              <Mail className="w-12 h-12 text-gray-300 dark:text-gray-700 mx-auto mb-3" />
              Your notification inbox is clean.
            </div>
          )}
        </div>

      </div>

    </div>
  );
}
