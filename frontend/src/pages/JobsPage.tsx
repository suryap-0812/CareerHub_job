/**
 * CareerHub — Jobs Page
 * 
 * SYSTEM DESIGN NOTE:
 * This is the most complex page in the app. It combines:
 * 1. Full-text keyword search
 * 2. Multi-criteria filtering (type, location, salary, etc.)
 * 3. Pagination
 * 4. URL-driven state (search params in URL for shareable links)
 * 
 * We use useSearchParams from React Router to keep filter state in the URL.
 * This means users can bookmark/share filtered views.
 */

import { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { jobApi } from '../api/jobApi';
import JobCard from '../components/jobs/JobCard';
import type { Job, JobSearchParams, PagedResponse } from '../types';
import {
  HiOutlineSearch,
  HiOutlineFilter,
  HiOutlineX,
  HiOutlineChevronLeft,
  HiOutlineChevronRight,
} from 'react-icons/hi';
import './JobsPage.css';

export default function JobsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [jobs, setJobs] = useState<Job[]>([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [isLoading, setIsLoading] = useState(true);
  const [showFilters, setShowFilters] = useState(false);

  // Local state for form inputs (synced to URL on submit)
  const [keyword, setKeyword] = useState(searchParams.get('keyword') || '');
  const [filters, setFilters] = useState({
    employmentType: searchParams.get('employmentType') || '',
    workMode: searchParams.get('workMode') || '',
    location: searchParams.get('location') || '',
    minSalary: searchParams.get('minSalary') || '',
    maxExperience: searchParams.get('maxExperience') || '',
  });

  const currentPage = parseInt(searchParams.get('page') || '0');

  const fetchJobs = useCallback(async () => {
    setIsLoading(true);
    try {
      const params: JobSearchParams = {
        page: currentPage,
        size: 12,
        keyword: searchParams.get('keyword') || undefined,
        employmentType: (searchParams.get('employmentType') as JobSearchParams['employmentType']) || undefined,
        workMode: (searchParams.get('workMode') as JobSearchParams['workMode']) || undefined,
        location: searchParams.get('location') || undefined,
        minSalary: searchParams.get('minSalary') ? Number(searchParams.get('minSalary')) : undefined,
        maxExperience: searchParams.get('maxExperience') ? Number(searchParams.get('maxExperience')) : undefined,
      };

      const data: PagedResponse<Job> = await jobApi.searchJobs(params);
      setJobs(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch {
      // For now, show empty state on error
      setJobs([]);
    } finally {
      setIsLoading(false);
    }
  }, [searchParams, currentPage]);

  useEffect(() => {
    fetchJobs();
  }, [fetchJobs]);

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    const params: Record<string, string> = {};
    if (keyword.trim()) params.keyword = keyword.trim();
    if (filters.employmentType) params.employmentType = filters.employmentType;
    if (filters.workMode) params.workMode = filters.workMode;
    if (filters.location) params.location = filters.location;
    if (filters.minSalary) params.minSalary = filters.minSalary;
    if (filters.maxExperience) params.maxExperience = filters.maxExperience;
    params.page = '0';
    setSearchParams(params);
  };

  const clearFilters = () => {
    setKeyword('');
    setFilters({
      employmentType: '',
      workMode: '',
      location: '',
      minSalary: '',
      maxExperience: '',
    });
    setSearchParams({});
  };

  const goToPage = (page: number) => {
    const current = Object.fromEntries(searchParams.entries());
    current.page = page.toString();
    setSearchParams(current);
  };

  const hasActiveFilters = searchParams.toString().length > 0;

  return (
    <div className="page-wrapper" id="jobs-page">
      <div className="page-content">
        <div className="page-header">
          <h1 className="page-title">Explore Opportunities</h1>
          <p className="page-subtitle">
            {totalElements > 0
              ? `${totalElements.toLocaleString()} jobs found`
              : 'Search across multiple platforms'}
          </p>
        </div>

        {/* Search & Filter Bar */}
        <form onSubmit={handleSearch} className="jobs-search-bar" id="jobs-search-form">
          <div className="jobs-search-inner">
            <HiOutlineSearch className="jobs-search-icon" />
            <input
              type="text"
              className="jobs-search-input"
              placeholder="Search by title, skill, or company..."
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              id="jobs-search-input"
            />
            <button
              type="button"
              className={`btn btn-ghost jobs-filter-toggle ${showFilters ? 'active' : ''}`}
              onClick={() => setShowFilters(!showFilters)}
              id="jobs-filter-toggle"
            >
              <HiOutlineFilter />
              Filters
            </button>
            <button type="submit" className="btn btn-primary" id="jobs-search-btn">
              Search
            </button>
          </div>

          {/* Expandable Filters */}
          {showFilters && (
            <div className="jobs-filters animate-fadeIn" id="jobs-filters-panel">
              <div className="jobs-filter-row">
                <div className="form-group">
                  <label className="form-label">Employment Type</label>
                  <select
                    className="form-select"
                    value={filters.employmentType}
                    onChange={(e) => setFilters({ ...filters, employmentType: e.target.value })}
                    id="filter-employment-type"
                  >
                    <option value="">All Types</option>
                    <option value="INTERNSHIP">Internship</option>
                    <option value="FULL_TIME">Full Time</option>
                    <option value="PART_TIME">Part Time</option>
                    <option value="CONTRACT">Contract</option>
                    <option value="FREELANCE">Freelance</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Work Mode</label>
                  <select
                    className="form-select"
                    value={filters.workMode}
                    onChange={(e) => setFilters({ ...filters, workMode: e.target.value })}
                    id="filter-work-mode"
                  >
                    <option value="">All Modes</option>
                    <option value="REMOTE">Remote</option>
                    <option value="ONSITE">On-site</option>
                    <option value="HYBRID">Hybrid</option>
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input
                    type="text"
                    className="form-input"
                    placeholder="e.g. Bangalore"
                    value={filters.location}
                    onChange={(e) => setFilters({ ...filters, location: e.target.value })}
                    id="filter-location"
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Min Salary (₹)</label>
                  <input
                    type="number"
                    className="form-input"
                    placeholder="e.g. 50000"
                    value={filters.minSalary}
                    onChange={(e) => setFilters({ ...filters, minSalary: e.target.value })}
                    id="filter-min-salary"
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Max Experience (yrs)</label>
                  <input
                    type="number"
                    className="form-input"
                    placeholder="e.g. 2"
                    value={filters.maxExperience}
                    onChange={(e) => setFilters({ ...filters, maxExperience: e.target.value })}
                    id="filter-max-experience"
                  />
                </div>
              </div>

              {hasActiveFilters && (
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={clearFilters}
                  id="clear-filters-btn"
                >
                  <HiOutlineX /> Clear all filters
                </button>
              )}
            </div>
          )}
        </form>

        {/* Job Results */}
        {isLoading ? (
          <div className="jobs-grid">
            {Array.from({ length: 6 }).map((_, i) => (
              <div key={i} className="job-card-skeleton glass-card">
                <div className="skeleton" style={{ height: 20, width: '60%', marginBottom: 12 }} />
                <div className="skeleton" style={{ height: 16, width: '40%', marginBottom: 20 }} />
                <div className="skeleton" style={{ height: 14, width: '100%', marginBottom: 8 }} />
                <div className="skeleton" style={{ height: 14, width: '80%', marginBottom: 20 }} />
                <div style={{ display: 'flex', gap: 8 }}>
                  <div className="skeleton" style={{ height: 24, width: 80 }} />
                  <div className="skeleton" style={{ height: 24, width: 60 }} />
                </div>
              </div>
            ))}
          </div>
        ) : jobs.length > 0 ? (
          <>
            <div className="jobs-grid">
              {jobs.map((job, i) => (
                <div key={job.id} className="stagger-item" style={{ animationDelay: `${i * 0.05}s` }}>
                  <JobCard job={job} />
                </div>
              ))}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="jobs-pagination" id="jobs-pagination">
                <button
                  className="btn btn-ghost btn-sm"
                  disabled={currentPage === 0}
                  onClick={() => goToPage(currentPage - 1)}
                >
                  <HiOutlineChevronLeft /> Previous
                </button>
                <span className="jobs-pagination-info">
                  Page {currentPage + 1} of {totalPages}
                </span>
                <button
                  className="btn btn-ghost btn-sm"
                  disabled={currentPage >= totalPages - 1}
                  onClick={() => goToPage(currentPage + 1)}
                >
                  Next <HiOutlineChevronRight />
                </button>
              </div>
            )}
          </>
        ) : (
          <div className="empty-state">
            <div className="empty-state-icon">🔍</div>
            <h3 className="empty-state-title">No jobs found</h3>
            <p className="empty-state-text">
              Try adjusting your search or filters to find more opportunities.
            </p>
          </div>
        )}
      </div>
    </div>
  );
}
