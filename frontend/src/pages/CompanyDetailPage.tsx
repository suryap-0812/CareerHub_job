import { useEffect, useState } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { companyApi } from '../api/companyApi';
import { jobApi } from '../api/jobApi';
import type { Company, Job } from '../types';
import JobCard from '../components/jobs/JobCard';
import {
  HiOutlineLocationMarker,
  HiOutlineUserGroup,
  HiOutlineGlobeAlt,
  HiOutlineLink,
  HiOutlineArrowLeft,
  HiOutlineLibrary,
} from 'react-icons/hi';
import toast from 'react-hot-toast';
import './CompanyDetailPage.css';

export default function CompanyDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  
  const [company, setCompany] = useState<Company | null>(null);
  const [jobs, setJobs] = useState<Job[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isLoadingJobs, setIsLoadingJobs] = useState(true);

  useEffect(() => {
    if (!id) return;
    const fetchCompanyData = async () => {
      try {
        setIsLoading(true);
        const compId = parseInt(id, 10);
        const companyData = await companyApi.getCompany(compId);
        setCompany(companyData);
        
        // Fetch jobs for this company
        try {
          setIsLoadingJobs(true);
          const jobsData = await jobApi.searchJobs({ companyId: compId });
          setJobs(jobsData.content);
        } catch (jobErr) {
          console.warn('Failed to load company jobs', jobErr);
        } finally {
          setIsLoadingJobs(false);
        }
      } catch (error) {
        toast.error('Failed to load company details');
        navigate('/companies');
      } finally {
        setIsLoading(false);
      }
    };
    fetchCompanyData();
  }, [id, navigate]);

  if (isLoading) {
    return (
      <div className="page-wrapper company-detail-loading">
        <div className="spinner" />
      </div>
    );
  }

  if (!company) return null;

  return (
    <div className="page-wrapper company-detail-page">
      <div className="glow-orb glow-orb-1"></div>
      <div className="glow-orb glow-orb-2"></div>

      <div className="page-content container">
        {/* Back Link */}
        <Link to="/companies" className="back-link btn-text">
          <HiOutlineArrowLeft /> Back to Companies
        </Link>

        {/* Company Header Card */}
        <div className="company-profile-card glass-card">
          <div className="company-profile-main">
            <div className="company-profile-logo">
              {company.logoUrl ? (
                <img src={company.logoUrl} alt={company.name} />
              ) : (
                <span>{company.name.charAt(0)}</span>
              )}
            </div>
            
            <div className="company-profile-details">
              <h1 className="company-profile-name">{company.name}</h1>
              <p className="company-profile-industry">
                <HiOutlineLibrary className="inline-icon" /> {company.industry || 'Tech & Software'}
              </p>
              
              <div className="company-profile-meta-grid">
                <div className="profile-meta-item">
                  <HiOutlineLocationMarker className="profile-meta-icon" />
                  <span>{company.location || 'Remote / India'}</span>
                </div>
                <div className="profile-meta-item">
                  <HiOutlineUserGroup className="profile-meta-icon" />
                  <span>{company.companySize || 'Not Specified'}</span>
                </div>
              </div>
            </div>
          </div>

          <div className="company-profile-links">
            {company.website && (
              <a
                href={company.website}
                target="_blank"
                rel="noopener noreferrer"
                className="btn btn-secondary company-link-btn"
              >
                <HiOutlineGlobeAlt /> Visit Website
              </a>
            )}
            {company.careerPageUrl && (
              <a
                href={company.careerPageUrl}
                target="_blank"
                rel="noopener noreferrer"
                className="btn btn-primary company-link-btn"
              >
                <HiOutlineLink /> Career Page
              </a>
            )}
          </div>
        </div>

        {/* Layout Grid */}
        <div className="company-detail-content-grid">
          {/* Left: About company */}
          <div className="company-about-section glass-card">
            <h2 className="section-title-sub">About {company.name}</h2>
            <p className="company-about-text whitespace-pre-wrap">
              {company.description || 'No description available for this company.'}
            </p>
          </div>

          {/* Right/Bottom: Job Openings list */}
          <div className="company-jobs-section">
            <h2 className="section-title-sub">Open Positions ({jobs.length})</h2>
            
            {isLoadingJobs ? (
              <div className="company-jobs-loading">
                <div className="spinner" />
              </div>
            ) : jobs.length === 0 ? (
              <div className="empty-state glass-card">
                <div className="empty-state-icon">💼</div>
                <h3 className="empty-state-title">No Openings Found</h3>
                <p className="empty-state-text">
                  We currently do not track any active job listings for {company.name}. Check back later!
                </p>
              </div>
            ) : (
              <div className="company-jobs-list">
                {jobs.map((job) => (
                  <JobCard key={job.id} job={job} />
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
