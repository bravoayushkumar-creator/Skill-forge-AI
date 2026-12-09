import React, { createContext, useContext, useEffect, useState } from 'react';
import api from '../services/api';

const ThemeContext = createContext();

export function ThemeProvider({ children }) {
  const [theme, setThemeState] = useState(() => {
    return (localStorage.getItem('theme') || 'system').toLowerCase();
  });

  const applyThemeToDom = (targetTheme) => {
    const root = window.document.documentElement;
    root.classList.remove('light', 'dark');

    if (targetTheme === 'system') {
      const systemTheme = window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light';
      root.classList.add(systemTheme);
    } else {
      root.classList.add(targetTheme);
    }
  };

  useEffect(() => {
    // Optionally fetch theme from backend if logged in
    const token = localStorage.getItem('token');
    if (token) {
      api.get('/api/theme').then(res => {
        if (res.data && res.data.theme) {
          const backendTheme = res.data.theme.toLowerCase();
          setThemeState(backendTheme);
          localStorage.setItem('theme', backendTheme);
          applyThemeToDom(backendTheme);
        }
      }).catch(() => {});
    }
  }, []);

  const setTheme = (newTheme) => {
    const normalized = (newTheme || 'system').toLowerCase();
    localStorage.setItem('theme', normalized);
    setThemeState(normalized);
    applyThemeToDom(normalized);

    const token = localStorage.getItem('token');
    if (token) {
      api.put('/api/theme', { theme: normalized.toUpperCase() }).catch(() => {});
    }
  };

  useEffect(() => {
    applyThemeToDom(theme);
  }, [theme]);

  // Listener for system color scheme changes
  useEffect(() => {
    if (theme !== 'system') return;
    
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
    const handleChange = () => {
      applyThemeToDom('system');
    };

    mediaQuery.addEventListener('change', handleChange);
    return () => mediaQuery.removeEventListener('change', handleChange);
  }, [theme]);

  return (
    <ThemeContext.Provider value={{ theme, setTheme }}>
      {children}
    </ThemeContext.Provider>
  );
}

export function useTheme() {
  const context = useContext(ThemeContext);
  if (!context) {
    throw new Error('useTheme must be used within a ThemeProvider');
  }
  return context;
}
