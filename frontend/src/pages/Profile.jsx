import React, { useState, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import { User, School, BookOpen, GraduationCap, Calendar, Compass, Save, CheckCircle } from 'lucide-react';

export default function Profile() {
  const { user, setUser } = useAuth();
  const [formData, setFormData] = useState({
    name: '',
    education: '',
    college: '',
    degree: '',
    year: 1,
    targetCareer: '',
  });

  const [saving, setSaving] = useState(false);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    if (user?.profile) {
      setFormData({
        name: user.profile.name || '',
        education: user.profile.education || '',
        college: user.profile.college || '',
        degree: user.profile.degree || '',
        year: user.profile.year || 1,
        targetCareer: user.profile.targetCareer || '',
      });
    }
  }, [user]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({
      ...prev,
      [name]: name === 'year' ? parseInt(value) || 1 : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setSuccess('');
    setError('');

    try {
      const res = await api.put('/api/profile', formData);
      setSuccess('Profile updated successfully!');
      
      // Update local storage and context state
      const updatedUser = {
        ...user,
        profile: res.data,
      };
      setUser(updatedUser);
      localStorage.setItem('user', JSON.stringify(updatedUser));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to update profile.');
    } finally {
      setSaving(false);
    }
  };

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
          <User className="w-5 h-5 text-blue-600" /> Academic & Personal Profile
        </h2>

        <form onSubmit={handleSubmit} className="space-y-6">
          
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            
            {/* Full Name */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 flex items-center gap-1.5 mb-1">
                <User className="w-4 h-4 text-gray-400" /> Full Name
              </label>
              <input
                type="text"
                name="name"
                required
                value={formData.name}
                onChange={handleChange}
                className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
              />
            </div>

            {/* Email (Read Only) */}
            <div>
              <label className="block text-sm font-semibold text-gray-500 dark:text-gray-450 flex items-center gap-1.5 mb-1">
                <User className="w-4 h-4 text-gray-400" /> Account Email (Read-Only)
              </label>
              <input
                type="email"
                readOnly
                disabled
                value={user?.email || ''}
                className="block w-full px-3 py-2 border border-gray-200 dark:border-gray-700 rounded-lg bg-gray-100 dark:bg-gray-800 text-gray-500 sm:text-sm cursor-not-allowed"
              />
            </div>

            {/* Education */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 flex items-center gap-1.5 mb-1">
                <BookOpen className="w-4 h-4 text-gray-400" /> Education Level
              </label>
              <input
                type="text"
                name="education"
                required
                value={formData.education}
                onChange={handleChange}
                placeholder="Undergraduate / Postgraduate"
                className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
              />
            </div>

            {/* College */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 flex items-center gap-1.5 mb-1">
                <School className="w-4 h-4 text-gray-400" /> Institution Name
              </label>
              <input
                type="text"
                name="college"
                required
                value={formData.college}
                onChange={handleChange}
                placeholder="University Name"
                className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
              />
            </div>

            {/* Degree */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 flex items-center gap-1.5 mb-1">
                <GraduationCap className="w-4 h-4 text-gray-400" /> Degree & Branch
              </label>
              <input
                type="text"
                name="degree"
                required
                value={formData.degree}
                onChange={handleChange}
                placeholder="B.Tech Computer Science"
                className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
              />
            </div>

            {/* Academic Year */}
            <div>
              <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 flex items-center gap-1.5 mb-1">
                <Calendar className="w-4 h-4 text-gray-400" /> Graduation Year
              </label>
              <select
                name="year"
                value={formData.year}
                onChange={handleChange}
                className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
              >
                <option value={1}>1st Year</option>
                <option value={2}>2nd Year</option>
                <option value={3}>3rd Year</option>
                <option value={4}>4th Year</option>
              </select>
            </div>

            {/* Target Career */}
            <div className="md:col-span-2">
              <label className="block text-sm font-semibold text-gray-700 dark:text-gray-300 flex items-center gap-1.5 mb-1">
                <Compass className="w-4 h-4 text-gray-400" /> Target Career Objective
              </label>
              <select
                name="targetCareer"
                value={formData.targetCareer}
                onChange={handleChange}
                className="block w-full px-3 py-2 border border-gray-300 dark:border-gray-600 rounded-lg dark:bg-gray-700 focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
              >
                <option value="Java Backend Developer">Java Backend Developer</option>
                <option value="Frontend Developer">Frontend Developer</option>
                <option value="Full-Stack Developer">Full-Stack Developer</option>
                <option value="Data Scientist / AI Engineer">Data Scientist / AI Engineer</option>
                <option value="DevOps Engineer">DevOps Engineer</option>
              </select>
            </div>

          </div>

          <div className="flex justify-end pt-4 border-t border-gray-200 dark:border-gray-700">
            <button
              type="submit"
              disabled={saving}
              className="flex items-center gap-2 px-5 py-2 rounded-lg text-sm font-semibold text-white bg-blue-600 hover:bg-blue-700 transition-colors disabled:bg-blue-400"
            >
              <Save className="w-4 h-4" />
              {saving ? 'Saving Profile...' : 'Save Profile'}
            </button>
          </div>

        </form>
      </div>

    </div>
  );
}
