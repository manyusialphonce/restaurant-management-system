import React, { createContext, useContext, useState, useCallback } from 'react';
import * as authApi from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user');
    return stored ? JSON.parse(stored) : null;
  });

  const persistSession = (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify(data));
    setUser(data);
  };

  const login = useCallback(async (username, password) => {
    const response = await authApi.login({ username, password });
    persistSession(response.data);
    return response.data;
  }, []);

  const registerCustomer = useCallback(async (payload) => {
    const response = await authApi.registerCustomer(payload);
    persistSession(response.data);
    return response.data;
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  }, []);

  const isAdmin = user?.role === 'ADMIN';
  const isStaff = user?.role === 'STAFF';
  const isStaffOrAdmin = isAdmin || isStaff;
  const isCustomer = user?.role === 'CUSTOMER';

  const value = {
    user,
    isAuthenticated: !!user,
    isAdmin,
    isStaff,
    isStaffOrAdmin,
    isCustomer,
    login,
    registerCustomer,
    logout,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
