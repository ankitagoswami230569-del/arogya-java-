import React, { createContext, useContext, useState, useEffect } from 'react';

/**
 * AuthContext — provides authentication state and helpers across the app.
 * Stores JWT token and user info in localStorage for persistence.
 */
const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [loading, setLoading] = useState(true);

  // Load auth state from localStorage on app start
  useEffect(() => {
    const storedToken = localStorage.getItem('arogya_token');
    const storedUser = localStorage.getItem('arogya_user');
    if (storedToken && storedUser) {
      setToken(storedToken);
      setUser(JSON.parse(storedUser));
    }
    setLoading(false);
  }, []);

  // Login: save token and user to state + localStorage
  const login = (authResponse) => {
    const userData = {
      id: authResponse.userId,
      name: authResponse.name,
      email: authResponse.email,
      role: authResponse.role,
    };
    setToken(authResponse.token);
    setUser(userData);
    localStorage.setItem('arogya_token', authResponse.token);
    localStorage.setItem('arogya_user', JSON.stringify(userData));
  };

  // Logout: clear state and localStorage
  const logout = () => {
    setToken(null);
    setUser(null);
    localStorage.removeItem('arogya_token');
    localStorage.removeItem('arogya_user');
  };

  // Role checks
  const isAdmin = () => user?.role === 'ADMIN';
  const isCounselor = () => user?.role === 'COUNSELOR';
  const isUser = () => user?.role === 'USER';
  const isAuthenticated = () => !!token;

  return (
    <AuthContext.Provider value={{
      user, token, loading,
      login, logout,
      isAdmin, isCounselor, isUser, isAuthenticated
    }}>
      {children}
    </AuthContext.Provider>
  );
};

// Custom hook for easy access
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
};
