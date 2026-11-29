import React, { createContext, useContext, useState } from 'react';
import {
  buildBasicAuthHeader,
  loginUser,
  registerStudent as registerStudentApi,
} from '../api/client';

const STORAGE_KEY = 'skillconnect_session';

const AuthContext = createContext(null);

function loadStoredSession() {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(loadStoredSession);

  const login = async (email, password) => {
    const user = await loginUser({ email, password });
    const nextSession = {
      user,
      authHeader: buildBasicAuthHeader(email.trim().toLowerCase(), password),
    };
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(nextSession));
    setSession(nextSession);
    return user;
  };

  const register = async (name, email, password) => {
    return registerStudentApi({ name, email, password });
  };

  const logout = () => {
    sessionStorage.removeItem(STORAGE_KEY);
    setSession(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user: session?.user || null,
        authHeader: session?.authHeader || '',
        isAuthenticated: Boolean(session?.user),
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return ctx;
}
