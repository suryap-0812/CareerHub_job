/**
 * CareerHub — Authentication Context
 * 
 * SYSTEM DESIGN NOTE:
 * React Context is used here (instead of Redux/Zustand) because auth state is:
 * 1. Global (needed by Navbar, protected routes, API calls)
 * 2. Simple (user object + token + login/logout actions)
 * 3. Rarely changes (only on login/logout/token refresh)
 * 
 * For more complex state (job filters, search results), we'll use 
 * React Query which handles caching, refetching, and stale data automatically.
 * 
 * HOW IT WORKS:
 * 1. AuthProvider wraps the entire app
 * 2. On mount, checks localStorage for existing token/user
 * 3. Components use useAuth() hook to access user, login(), logout()
 * 4. login() stores JWT in localStorage AND updates context state
 * 5. logout() clears everything
 */

import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import type { User, AuthResponse } from '../types';

interface AuthContextType {
  user: User | null;
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (authResponse: AuthResponse) => void;
  logout: () => void;
  updateUser: (user: User) => void;
}

const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [token, setToken] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  /**
   * On mount: Rehydrate auth state from localStorage.
   * This is why the user stays logged in after page refresh.
   */
  useEffect(() => {
    try {
      const storedToken = localStorage.getItem('careerhub_token');
      const storedUser = localStorage.getItem('careerhub_user');
      
      if (storedToken && storedUser) {
        setToken(storedToken);
        setUser(JSON.parse(storedUser));
      }
    } catch {
      // Corrupted data — clear everything
      localStorage.removeItem('careerhub_token');
      localStorage.removeItem('careerhub_user');
    } finally {
      setIsLoading(false);
    }
  }, []);

  /**
   * Called after successful login API response.
   * Stores credentials in both state (React re-renders) 
   * and localStorage (persistence across page loads).
   */
  const login = useCallback((authResponse: AuthResponse) => {
    setToken(authResponse.token);
    setUser(authResponse.user);
    localStorage.setItem('careerhub_token', authResponse.token);
    localStorage.setItem('careerhub_refresh_token', authResponse.refreshToken);
    localStorage.setItem('careerhub_user', JSON.stringify(authResponse.user));
  }, []);

  /**
   * Clear all auth state. User is redirected to login page.
   */
  const logout = useCallback(() => {
    setToken(null);
    setUser(null);
    localStorage.removeItem('careerhub_token');
    localStorage.removeItem('careerhub_refresh_token');
    localStorage.removeItem('careerhub_user');
  }, []);

  /**
   * Update user data (e.g., after profile edit) without re-authentication.
   */
  const updateUser = useCallback((updatedUser: User) => {
    setUser(updatedUser);
    localStorage.setItem('careerhub_user', JSON.stringify(updatedUser));
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        isAuthenticated: !!token && !!user,
        isLoading,
        login,
        logout,
        updateUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

/**
 * Custom hook to consume auth context.
 * Throws if used outside AuthProvider (developer safety).
 */
export function useAuth(): AuthContextType {
  const context = useContext(AuthContext);
  if (context === undefined) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}
