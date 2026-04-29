import { createContext, useContext, useState, useCallback } from 'react';
import api, { setAuthToken, syncAuthHeaderFromStorage } from '../api/client';
import { API_ENDPOINTS, STORAGE_KEYS, ROLES } from '../constants';

const AuthContext = createContext(undefined);

syncAuthHeaderFromStorage();

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = sessionStorage.getItem(STORAGE_KEYS.USER);
    return stored ? JSON.parse(stored) : null;
  });

  const login = useCallback(async (username, password) => {
    const { data } = await api.post(API_ENDPOINTS.AUTH_LOGIN, { username, password });
    const u = { username: data.username, role: data.role, token: data.token };
    sessionStorage.setItem(STORAGE_KEYS.TOKEN, data.token);
    sessionStorage.setItem(STORAGE_KEYS.USER, JSON.stringify(u));
    setAuthToken(data.token);
    setUser(u);
  }, []);

  const logout = useCallback(() => {
    sessionStorage.removeItem(STORAGE_KEYS.TOKEN);
    sessionStorage.removeItem(STORAGE_KEYS.USER);
    setAuthToken(null);
    setUser(null);
  }, []);

  const isAdmin = user?.role === ROLES.ADMIN;

  return (
    <AuthContext.Provider value={{ user, login, logout, isAdmin }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
