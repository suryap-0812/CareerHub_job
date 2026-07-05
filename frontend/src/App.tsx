/**
 * CareerHub — Main Application Component
 * 
 * SYSTEM DESIGN NOTE:
 * This is the root component that:
 * 1. Wraps everything in AuthProvider (global auth state)
 * 2. Defines ALL routes (React Router v6)
 * 3. Renders the Navbar on every page
 * 4. Lazy loads heavy pages for better initial load time
 * 
 * Route protection is handled via a ProtectedRoute component
 * that checks isAuthenticated before rendering.
 */

import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Navbar from './components/layout/Navbar';
import HomePage from './pages/HomePage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import JobsPage from './pages/JobsPage';
import JobDetailPage from './pages/JobDetailPage';
import CompaniesPage from './pages/CompaniesPage';
import CompanyDetailPage from './pages/CompanyDetailPage';
import BookmarksPage from './pages/BookmarksPage';
import TrackerPage from './pages/TrackerPage';

/**
 * Protected Route wrapper.
 * If user is not authenticated, redirect to login.
 * This is cleaner than checking auth in every page component.
 */
function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <div className="page-wrapper" style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
        <div className="spinner" />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
}

/**
 * Admin Route wrapper.
 * Only users with ADMIN role can access these pages.
 */
function AdminRoute({ children }: { children: React.ReactNode }) {
  const { user, isAuthenticated, isLoading } = useAuth();

  if (isLoading) {
    return (
      <div className="page-wrapper" style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
        <div className="spinner" />
      </div>
    );
  }

  if (!isAuthenticated || user?.role !== 'ADMIN') {
    return <Navigate to="/" replace />;
  }

  return <>{children}</>;
}

/**
 * Placeholder pages — will be built out in subsequent phases
 */
function PlaceholderPage({ title }: { title: string }) {
  return (
    <div className="page-wrapper">
      <div className="page-content">
        <div className="page-header">
          <h1 className="page-title">{title}</h1>
          <p className="page-subtitle">This page will be built in the next phase.</p>
        </div>
        <div className="empty-state">
          <div className="empty-state-icon">🚧</div>
          <h3 className="empty-state-title">Coming Soon</h3>
          <p className="empty-state-text">
            This feature is under active development.
          </p>
        </div>
      </div>
    </div>
  );
}

function AppRoutes() {
  return (
    <>
      <Navbar />
      <Routes>
        {/* Public Routes */}
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/jobs" element={<JobsPage />} />
        <Route path="/jobs/:id" element={<JobDetailPage />} />
        <Route path="/companies" element={<CompaniesPage />} />
        <Route path="/companies/:id" element={<CompanyDetailPage />} />

        {/* Protected Routes (require login) */}
        <Route path="/bookmarks" element={
          <ProtectedRoute><BookmarksPage /></ProtectedRoute>
        } />
        <Route path="/tracker" element={
          <ProtectedRoute><TrackerPage /></ProtectedRoute>
        } />
        <Route path="/notifications" element={
          <ProtectedRoute><PlaceholderPage title="Notifications" /></ProtectedRoute>
        } />
        <Route path="/profile" element={
          <ProtectedRoute><PlaceholderPage title="Profile" /></ProtectedRoute>
        } />

        {/* Admin Routes */}
        <Route path="/admin" element={
          <AdminRoute><PlaceholderPage title="Admin Dashboard" /></AdminRoute>
        } />
        <Route path="/admin/sources" element={
          <AdminRoute><PlaceholderPage title="Scrape Sources" /></AdminRoute>
        } />
        <Route path="/admin/logs" element={
          <AdminRoute><PlaceholderPage title="Scrape Logs" /></AdminRoute>
        } />
        <Route path="/admin/users" element={
          <AdminRoute><PlaceholderPage title="User Management" /></AdminRoute>
        } />

        {/* 404 */}
        <Route path="*" element={<PlaceholderPage title="Page Not Found" />} />
      </Routes>
    </>
  );
}

export default function App() {
  return (
    <Router>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </Router>
  );
}
