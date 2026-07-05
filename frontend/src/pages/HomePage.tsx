/**
 * CareerHub — Landing Page
 * 
 * The first thing users see. Designed to:
 * 1. Immediately communicate what CareerHub does (value proposition)
 * 2. Show live stats (jobs aggregated, companies tracked)
 * 3. Provide a search bar for instant engagement
 * 4. Guide users to register/login
 */

import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  HiOutlineSearch,
  HiOutlineBriefcase,
  HiOutlineOfficeBuilding,
  HiOutlineBell,
  HiOutlineClipboardList,
  HiOutlineFilter,
  HiOutlineGlobe,
} from 'react-icons/hi';
import './HomePage.css';

export default function HomePage() {
  const [searchQuery, setSearchQuery] = useState('');
  const navigate = useNavigate();

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/jobs?keyword=${encodeURIComponent(searchQuery.trim())}`);
    } else {
      navigate('/jobs');
    }
  };

  const features = [
    {
      icon: <HiOutlineGlobe />,
      title: 'Multi-Source Aggregation',
      desc: 'Jobs from Indeed, Naukri, Glassdoor, LinkedIn & Internshala in one place.',
      color: '#6366f1',
    },
    {
      icon: <HiOutlineFilter />,
      title: 'Smart Filtering',
      desc: 'Filter by type, location, salary, skills, experience, and remote availability.',
      color: '#06b6d4',
    },
    {
      icon: <HiOutlineClipboardList />,
      title: 'Application Tracker',
      desc: 'Track your applications from Wishlist to Offer with a visual Kanban board.',
      color: '#10b981',
    },
    {
      icon: <HiOutlineBell />,
      title: 'Smart Alerts',
      desc: 'Get notified when new jobs match your preferences — never miss a deadline.',
      color: '#f59e0b',
    },
    {
      icon: <HiOutlineOfficeBuilding />,
      title: 'Company Profiles',
      desc: 'View company info, open positions, and hiring history at a glance.',
      color: '#8b5cf6',
    },
    {
      icon: <HiOutlineBriefcase />,
      title: 'Change Detection',
      desc: 'Know when jobs are updated — salary changes, deadline extensions, closures.',
      color: '#ec4899',
    },
  ];

  return (
    <div className="home-page" id="home-page">
      {/* Hero Section */}
      <section className="hero" id="hero-section">
        <div className="hero-bg-orb hero-bg-orb-1" />
        <div className="hero-bg-orb hero-bg-orb-2" />
        <div className="hero-bg-orb hero-bg-orb-3" />

        <div className="hero-content animate-fadeIn">
          <div className="hero-badge">
            <span className="hero-badge-dot" />
            Aggregating from 5+ job platforms
          </div>

          <h1 className="hero-title">
            One Platform to
            <span className="hero-title-gradient"> Discover & Track </span>
            Career Opportunities
          </h1>

          <p className="hero-subtitle">
            Stop visiting dozens of websites every day. CareerHub automatically aggregates
            internships and jobs from Indeed, Naukri, Glassdoor, LinkedIn & Internshala
            into a single searchable dashboard.
          </p>

          {/* Search Bar */}
          <form className="hero-search" onSubmit={handleSearch} id="hero-search-form">
            <div className="hero-search-inner">
              <HiOutlineSearch className="hero-search-icon" />
              <input
                type="text"
                className="hero-search-input"
                placeholder="Search jobs, skills, or companies..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                id="hero-search-input"
              />
              <button type="submit" className="btn btn-primary" id="hero-search-btn">
                Search Jobs
              </button>
            </div>
          </form>

          {/* Quick filters */}
          <div className="hero-tags">
            {['React', 'Python', 'Java', 'Data Science', 'Remote', 'Internship'].map((tag) => (
              <button
                key={tag}
                className="hero-tag"
                onClick={() => navigate(`/jobs?keyword=${encodeURIComponent(tag)}`)}
              >
                {tag}
              </button>
            ))}
          </div>
        </div>

        {/* Stats */}
        <div className="hero-stats animate-fadeIn">
          <div className="hero-stat">
            <span className="hero-stat-number">10,000+</span>
            <span className="hero-stat-label">Jobs Aggregated</span>
          </div>
          <div className="hero-stat-divider" />
          <div className="hero-stat">
            <span className="hero-stat-number">500+</span>
            <span className="hero-stat-label">Companies Tracked</span>
          </div>
          <div className="hero-stat-divider" />
          <div className="hero-stat">
            <span className="hero-stat-number">5</span>
            <span className="hero-stat-label">Sources Synced</span>
          </div>
          <div className="hero-stat-divider" />
          <div className="hero-stat">
            <span className="hero-stat-number">&lt;500ms</span>
            <span className="hero-stat-label">Search Speed</span>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="features-section" id="features-section">
        <div className="container">
          <h2 className="section-title">Why CareerHub?</h2>
          <p className="section-subtitle">
            Everything you need to streamline your job search — from discovery to offer.
          </p>

          <div className="features-grid">
            {features.map((feature) => (
              <div
                key={feature.title}
                className="feature-card glass-card stagger-item"
                style={{ '--feature-color': feature.color } as React.CSSProperties}
              >
                <div className="feature-icon">{feature.icon}</div>
                <h3 className="feature-title">{feature.title}</h3>
                <p className="feature-desc">{feature.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* CTA Section */}
      <section className="cta-section" id="cta-section">
        <div className="container">
          <div className="cta-card glass-card">
            <h2 className="cta-title">Ready to simplify your job search?</h2>
            <p className="cta-desc">
              Join thousands of students and graduates who've streamlined their career journey.
            </p>
            <div className="cta-actions">
              <button
                className="btn btn-primary btn-lg"
                onClick={() => navigate('/register')}
                id="cta-signup-btn"
              >
                Get Started — It's Free
              </button>
              <button
                className="btn btn-secondary btn-lg"
                onClick={() => navigate('/jobs')}
                id="cta-browse-btn"
              >
                Browse Jobs
              </button>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
