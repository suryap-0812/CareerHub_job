import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { companyApi } from '../api/companyApi';
import type { Company } from '../types';
import { HiOutlineSearch, HiOutlineLocationMarker, HiOutlineBriefcase, HiOutlineUserGroup } from 'react-icons/hi';
import toast from 'react-hot-toast';
import './CompaniesPage.css';

export default function CompaniesPage() {
  const [companies, setCompanies] = useState<Company[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  // Debounce search input
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearch(search);
      setPage(0); // Reset page on new search
    }, 400);
    return () => clearTimeout(timer);
  }, [search]);

  useEffect(() => {
    const fetchCompanies = async () => {
      try {
        setIsLoading(true);
        const data = await companyApi.getCompanies(page, 12, debouncedSearch);
        setCompanies(data.content);
        setTotalPages(data.totalPages);
      } catch (error) {
        toast.error('Failed to load companies');
      } finally {
        setIsLoading(false);
      }
    };
    fetchCompanies();
  }, [page, debouncedSearch]);

  return (
    <div className="page-wrapper companies-page">
      <div className="glow-orb glow-orb-1"></div>
      <div className="glow-orb glow-orb-2"></div>

      <div className="page-content container">
        <div className="page-header">
          <h1 className="page-title">Hiring Companies</h1>
          <p className="page-subtitle">
            Explore company profiles and discover active job openings at top organizations.
          </p>
        </div>

        {/* Search Bar */}
        <div className="companies-search-bar glass-card">
          <HiOutlineSearch className="search-icon" />
          <input
            type="text"
            placeholder="Search companies by name..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="search-input"
          />
        </div>

        {/* Content list */}
        {isLoading ? (
          <div className="companies-loading">
            <div className="spinner" />
          </div>
        ) : companies.length === 0 ? (
          <div className="empty-state glass-card">
            <div className="empty-state-icon">🏢</div>
            <h3 className="empty-state-title">No Companies Found</h3>
            <p className="empty-state-text">
              We couldn't find any companies matching your search criteria. Try a different term.
            </p>
          </div>
        ) : (
          <>
            <div className="companies-grid">
              {companies.map((company) => (
                <Link
                  to={`/companies/${company.id}`}
                  key={company.id}
                  className="company-card glass-card hover-glow"
                >
                  <div className="company-card-header">
                    <div className="company-card-logo">
                      {company.logoUrl ? (
                        <img src={company.logoUrl} alt={company.name} />
                      ) : (
                        <span>{company.name.charAt(0)}</span>
                      )}
                    </div>
                    <div className="company-card-title-block">
                      <h3 className="company-card-name">{company.name}</h3>
                      <span className="company-card-industry">
                        {company.industry || 'Tech & Software'}
                      </span>
                    </div>
                  </div>

                  <div className="company-card-meta">
                    <div className="company-meta-item">
                      <HiOutlineLocationMarker className="meta-item-icon" />
                      <span>{company.location || 'Remote'}</span>
                    </div>
                    <div className="company-meta-item">
                      <HiOutlineUserGroup className="meta-item-icon" />
                      <span>{company.companySize || 'Not Specified'}</span>
                    </div>
                  </div>

                  {company.description && (
                    <p className="company-card-description">{company.description}</p>
                  )}

                  <div className="company-card-footer">
                    <HiOutlineBriefcase className="footer-icon" />
                    <span className="openings-count">
                      {company.activeJobsCount !== undefined ? company.activeJobsCount : 0} Active Job
                      {company.activeJobsCount !== 1 ? 's' : ''}
                    </span>
                  </div>
                </Link>
              ))}
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="pagination-container">
                <button
                  disabled={page === 0}
                  onClick={() => setPage(page - 1)}
                  className="btn btn-secondary btn-pagination"
                >
                  Prev
                </button>
                <span className="pagination-info">
                  Page {page + 1} of {totalPages}
                </span>
                <button
                  disabled={page === totalPages - 1}
                  onClick={() => setPage(page + 1)}
                  className="btn btn-secondary btn-pagination"
                >
                  Next
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
