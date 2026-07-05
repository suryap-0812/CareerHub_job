/**
 * CareerHub — Navbar Component
 * 
 * SYSTEM DESIGN NOTE:
 * The navbar is the primary navigation interface. It:
 * 1. Shows/hides menu items based on auth state (login vs. dashboard)
 * 2. Shows admin-only links for ADMIN role users
 * 3. Uses glassmorphism for a premium feel
 * 4. Is responsive — collapses to hamburger on mobile
 */

import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import {
  HiOutlineBriefcase,
  HiOutlineBookmark,
  HiOutlineClipboardList,
  HiOutlineBell,
  HiOutlineOfficeBuilding,
  HiOutlineCog,
  HiOutlineLogout,
  HiOutlineMenu,
  HiOutlineX,
  HiOutlineUser,
} from 'react-icons/hi';
import './Navbar.css';

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const isActive = (path: string) => location.pathname === path;

  const navLinks = [
    { path: '/jobs', label: 'Jobs', icon: <HiOutlineBriefcase /> },
    { path: '/companies', label: 'Companies', icon: <HiOutlineOfficeBuilding /> },
    ...(isAuthenticated
      ? [
          { path: '/bookmarks', label: 'Saved', icon: <HiOutlineBookmark /> },
          { path: '/tracker', label: 'Tracker', icon: <HiOutlineClipboardList /> },
          { path: '/notifications', label: 'Alerts', icon: <HiOutlineBell /> },
        ]
      : []),
    ...(user?.role === 'ADMIN'
      ? [{ path: '/admin', label: 'Admin', icon: <HiOutlineCog /> }]
      : []),
  ];

  return (
    <nav className="navbar" id="main-navbar">
      <div className="navbar-inner">
        {/* Logo */}
        <Link to="/" className="navbar-logo" id="navbar-logo">
          <div className="navbar-logo-icon">C</div>
          <span className="navbar-logo-text">CareerHub</span>
        </Link>

        {/* Desktop Navigation */}
        <div className="navbar-links">
          {navLinks.map((link) => (
            <Link
              key={link.path}
              to={link.path}
              className={`navbar-link ${isActive(link.path) ? 'active' : ''}`}
              id={`nav-link-${link.path.slice(1)}`}
            >
              {link.icon}
              <span>{link.label}</span>
            </Link>
          ))}
        </div>

        {/* Auth Section */}
        <div className="navbar-actions">
          {isAuthenticated ? (
            <div className="navbar-user">
              <Link to="/profile" className="navbar-avatar" id="nav-user-profile">
                {user?.avatarUrl ? (
                  <img src={user.avatarUrl} alt={user.fullName} />
                ) : (
                  <HiOutlineUser />
                )}
              </Link>
              <button
                className="btn btn-ghost btn-sm"
                onClick={handleLogout}
                id="nav-logout-btn"
              >
                <HiOutlineLogout />
              </button>
            </div>
          ) : (
            <div className="navbar-auth-btns">
              <Link to="/login" className="btn btn-ghost btn-sm" id="nav-login-btn">
                Log In
              </Link>
              <Link to="/register" className="btn btn-primary btn-sm" id="nav-register-btn">
                Sign Up
              </Link>
            </div>
          )}

          {/* Mobile hamburger */}
          <button
            className="navbar-hamburger"
            onClick={() => setIsMobileMenuOpen(!isMobileMenuOpen)}
            id="nav-hamburger"
          >
            {isMobileMenuOpen ? <HiOutlineX /> : <HiOutlineMenu />}
          </button>
        </div>
      </div>

      {/* Mobile Menu */}
      {isMobileMenuOpen && (
        <div className="navbar-mobile-menu" id="mobile-menu">
          {navLinks.map((link) => (
            <Link
              key={link.path}
              to={link.path}
              className={`navbar-mobile-link ${isActive(link.path) ? 'active' : ''}`}
              onClick={() => setIsMobileMenuOpen(false)}
            >
              {link.icon}
              <span>{link.label}</span>
            </Link>
          ))}
          {isAuthenticated && (
            <button className="navbar-mobile-link" onClick={handleLogout}>
              <HiOutlineLogout />
              <span>Logout</span>
            </button>
          )}
        </div>
      )}
    </nav>
  );
}
