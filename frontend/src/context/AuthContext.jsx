import React, { createContext, useContext, useEffect, useState } from 'react';
import api from '../services/api';

const AuthContext = createContext();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadUser();
  }, []);

  const loadUser = async () => {
    const token = localStorage.getItem('token');
    if (!token) {
      setLoading(false);
      return;
    }

    try {
      const res = await api.get('/api/auth/me');
      setUser(res.data);
    } catch (err) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      setUser(null);
    } finally {
      setLoading(false);
    }
  };

  const extractErrorMessage = (err, fallback) => {
    // Network / server unreachable
    if (!err.response) {
      return 'Cannot connect to server. Please make sure the backend is running.';
    }
    // Server returned a message field
    const data = err.response?.data;
    if (typeof data === 'string') return data;
    if (data?.message) return data.message;
    if (data?.error) return data.error;
    // Validation errors (Spring returns errors array)
    if (Array.isArray(data?.errors) && data.errors.length > 0) {
      return data.errors.map((e) => e.defaultMessage || e.message).join('. ');
    }
    return fallback;
  };

  const login = async (email, password) => {
    try {
      const res = await api.post('/api/auth/login', { email, password });
      const { token } = res.data;
      localStorage.setItem('token', token);

      // Fetch user details
      const meRes = await api.get('/api/auth/me');
      setUser(meRes.data);
      localStorage.setItem('user', JSON.stringify(meRes.data));
      return meRes.data;
    } catch (err) {
      setUser(null);
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      throw extractErrorMessage(err, 'Login failed. Please check your credentials.');
    }
  };

  const register = async (signUpData) => {
    try {
      await api.post('/api/auth/register', signUpData);
    } catch (err) {
      throw extractErrorMessage(err, 'Registration failed. Please try again.');
    }
  };

  const logout = async () => {
    try {
      await api.post('/api/auth/logout');
    } catch (e) {
      // Ignore network errors on logout
    } finally {
      setUser(null);
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    }
  };

  return (
    <AuthContext.Provider value={{ user, setUser, loading, login, register, logout, authenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
