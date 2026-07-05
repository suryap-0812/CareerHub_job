import { useEffect, useState } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { jobApi } from '../api/jobApi';
import { bookmarkApi } from '../api/bookmarkApi';
import { applicationApi } from '../api/applicationApi';
import type { Job, JobHistoryEntry } from '../types';
import { formatDate } from '../utils/formatDate';
import { formatSalary } from '../utils/formatSalary';
import { EMPLOYMENT_TYPE_LABELS, WORK_MODE_LABELS } from '../utils/constants';
import {
  HiOutlineBriefcase,
  HiOutlineLocationMarker,
  HiOutlineCalendar,
  HiOutlineCurrencyDollar,
  HiOutlineBookmark,
  HiBookmark,
  HiOutlineExternalLink,
  HiOutlineArrowLeft,
  HiOutlineClock,
  HiOutlineCollection,
  HiOutlineClipboardCheck,
} from 'react-icons/hi';
import toast from 'react-hot-toast';
import './JobDetailPage.css';

export default function JobDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { isAuthenticated } = useAuth();
  
  const [job, setJob] = useState<Job | null>(null);
  const [history, setHistory] = useState<JobHistoryEntry[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isBookmarking, setIsBookmarking] = useState(false);
  const [isSavingToTracker, setIsSavingToTracker] = useState(false);

  useEffect(() => {
    if (!id) return;
    const fetchJobData = async () => {
      try {
        setIsLoading(true);
        const jobId = parseInt(id, 10);
        const jobData = await jobApi.getJob(jobId);
        setJob(jobData);
        
        try {
          const historyData = await jobApi.getJobHistory(jobId);
          setHistory(historyData);
        } catch (err) {
          console.warn('Failed to load job history', err);
        }
      } catch (error) {
        toast.error('Failed to load job details');
        navigate('/jobs');
      } finally {
        setIsLoading(false);
      }
    };
    fetchJobData();
  }, [id, navigate]);

  const handleToggleBookmark = async () => {
    if (!isAuthenticated) {
      toast.error('Please login to save jobs');
      navigate('/login');
      return;
    }
    if (!job) return;

    try {
      setIsBookmarking(true);
      if (job.isBookmarked) {
        // Find bookmark and delete it.
        // Wait, on the backend, deleting a bookmark needs the bookmark ID.
        // Let's call bookmarkApi.getBookmarks to find our bookmark, or we can expose a toggle endpoint.
        // Let's fetch the bookmarks first to find the bookmark ID for this job, or let the API handle delete by jobId.
        // Wait, let's look at bookmarkApi.ts to see what methods we have.
        // In bookmarkApi: getBookmarks, createBookmark, deleteBookmark.
        // Let's query getBookmarks to find the matching one.
        const paged = await bookmarkApi.getBookmarks(0, 100);
        const existing = paged.content.find((b) => b.job.id === job.id);
        if (existing) {
          await bookmarkApi.deleteBookmark(existing.id);
          setJob({ ...job, isBookmarked: false });
          toast.success('Job removed from saved list');
        } else {
          // Fallback if not found locally but backend says it is bookmarked
          toast.error('Could not determine bookmark ID to remove');
        }
      } else {
        await bookmarkApi.createBookmark({ jobId: job.id });
        setJob({ ...job, isBookmarked: true });
        toast.success('Job saved successfully');
      }
    } catch (error) {
      toast.error('Failed to update bookmark');
    } finally {
      setIsBookmarking(false);
    }
  };

  const handleAddToTracker = async () => {
    if (!isAuthenticated) {
      toast.error('Please login to track applications');
      navigate('/login');
      return;
    }
    if (!job) return;

    try {
      setIsSavingToTracker(true);
      await applicationApi.createApplication({ jobId: job.id, status: 'WISHLIST' });
      setJob({ ...job, applicationStatus: 'WISHLIST' });
      toast.success('Added to Application Tracker (Wishlist)!');
    } catch (error: any) {
      const msg = error.response?.data?.message || 'Failed to add to tracker';
      toast.error(msg);
    } finally {
      setIsSavingToTracker(false);
    }
  };

  if (isLoading) {
    return (
      <div className="page-wrapper job-detail-loading">
        <div className="spinner" />
      </div>
    );
  }

  if (!job) return null;

  const isDeadlineSoon = () => {
    if (!job.deadline) return false;
    const daysLeft = Math.ceil((new Date(job.deadline).getTime() - new Date().getTime()) / (1000 * 3600 * 24));
    return daysLeft > 0 && daysLeft <= 3;
  };

  return (
    <div className="page-wrapper job-detail-page">
      <div className="glow-orb glow-orb-1"></div>
      <div className="glow-orb glow-orb-2"></div>

      <div className="page-content container">
        {/* Back Link */}
        <Link to="/jobs" className="back-link btn-text">
          <HiOutlineArrowLeft /> Back to Jobs
        </Link>

        <div className="job-detail-grid">
          {/* Main Content Area */}
          <div className="job-detail-main glass-card">
            {/* Header section */}
            <div className="job-detail-header">
              <div className="company-logo-large">
                {job.company.logoUrl ? (
                  <img src={job.company.logoUrl} alt={job.company.name} />
                ) : (
                  <span>{job.company.name.charAt(0)}</span>
                )}
              </div>
              <div className="job-header-info">
                <span className="badge badge-primary">{EMPLOYMENT_TYPE_LABELS[job.employmentType] || job.employmentType}</span>
                <h1 className="job-title-primary">{job.title}</h1>
                <p className="job-company-name">
                  at <Link to={`/companies/${job.company.id}`} className="company-link">{job.company.name}</Link>
                </p>
              </div>
            </div>

            {/* Quick meta details grid */}
            <div className="job-meta-grid">
              <div className="meta-item">
                <HiOutlineLocationMarker className="meta-icon" />
                <div>
                  <span className="meta-label">Location</span>
                  <span className="meta-value">{job.location || 'Remote'} ({WORK_MODE_LABELS[job.workMode] || job.workMode})</span>
                </div>
              </div>
              <div className="meta-item">
                <HiOutlineCurrencyDollar className="meta-icon" />
                <div>
                  <span className="meta-label">Salary Range</span>
                  <span className="meta-value">{formatSalary(job.salaryMin, job.salaryMax, job.salaryCurrency)}</span>
                </div>
              </div>
              <div className="meta-item">
                <HiOutlineBriefcase className="meta-icon" />
                <div>
                  <span className="meta-label">Experience</span>
                  <span className="meta-value">
                    {job.experienceMin === 0 && !job.experienceMax 
                      ? 'Fresher / No bar' 
                      : `${job.experienceMin}${job.experienceMax ? ` - ${job.experienceMax}` : '+'} years`}
                  </span>
                </div>
              </div>
              <div className="meta-item">
                <HiOutlineCalendar className="meta-icon" />
                <div>
                  <span className="meta-label">Posted Date</span>
                  <span className="meta-value">{formatDate(job.postedAt || job.createdAt)}</span>
                </div>
              </div>
            </div>

            {/* Warn Banner if deadline soon */}
            {isDeadlineSoon() && (
              <div className="alert alert-warning deadline-alert animate-pulse">
                <HiOutlineClock className="alert-icon" />
                <div>
                  <strong>Apply soon!</strong> The application deadline is {formatDate(job.deadline)} (less than 3 days left).
                </div>
              </div>
            )}

            {/* Job Description */}
            <div className="job-description-section">
              <h2 className="section-title-sub">Job Description</h2>
              <div className="description-text whitespace-pre-wrap">{job.description}</div>
            </div>

            {/* Job Requirements */}
            {job.requirements && (
              <div className="job-requirements-section">
                <h2 className="section-title-sub">Requirements</h2>
                <div className="description-text whitespace-pre-wrap">{job.requirements}</div>
              </div>
            )}

            {/* Skills required */}
            {job.skills && job.skills.length > 0 && (
              <div className="job-skills-section">
                <h2 className="section-title-sub">Skills Required</h2>
                <div className="skills-tags-container">
                  {job.skills.map((skill) => (
                    <span key={skill} className="skill-tag-large">
                      {skill}
                    </span>
                  ))}
                </div>
              </div>
            )}

            {/* Job History / Audits */}
            {history.length > 0 && (
              <div className="job-history-section">
                <h2 className="section-title-sub">Listing Change History</h2>
                <p className="history-intro">
                  We monitor this job listing daily. Below are any updates detected since we discovered it:
                </p>
                <div className="history-timeline">
                  {history.map((entry) => (
                    <div key={entry.id} className="history-timeline-item">
                      <div className="history-dot"></div>
                      <div className="history-content">
                        <span className="history-date">{formatDate(entry.detectedAt)}</span>
                        <p className="history-text">
                          Field <strong>{entry.fieldChanged}</strong> updated from{' '}
                          <span className="old-val">"{entry.oldValue || 'none'}"</span> to{' '}
                          <span className="new-val">"{entry.newValue || 'none'}"</span>
                        </p>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>

          {/* Sidebar Actions */}
          <div className="job-detail-sidebar">
            <div className="glass-card sidebar-card sticky-sidebar">
              <h3 className="sidebar-card-title">Apply to Job</h3>
              <p className="sidebar-card-text">
                This job is listed on an external source. Click the button below to complete your application.
              </p>

              <div className="sidebar-actions">
                <a
                  href={job.sourceUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="btn btn-primary btn-full-width apply-btn"
                >
                  Apply Externally <HiOutlineExternalLink />
                </a>

                <button
                  onClick={handleToggleBookmark}
                  disabled={isBookmarking}
                  className={`btn btn-secondary btn-full-width bookmark-btn ${job.isBookmarked ? 'active' : ''}`}
                >
                  {job.isBookmarked ? (
                    <>
                      <HiBookmark className="btn-icon" /> Saved
                    </>
                  ) : (
                    <>
                      <HiOutlineBookmark className="btn-icon" /> Save Job
                    </>
                  )}
                </button>

                {job.applicationStatus ? (
                  <div className="application-status-tracker-info">
                    <HiOutlineClipboardCheck className="status-info-icon" />
                    <div>
                      <span className="status-info-label">Application Status</span>
                      <span className="status-info-value">{job.applicationStatus}</span>
                    </div>
                  </div>
                ) : (
                  <button
                    onClick={handleAddToTracker}
                    disabled={isSavingToTracker}
                    className="btn btn-text btn-full-width tracker-add-btn"
                  >
                    <HiOutlineCollection className="btn-icon" /> Add to Kanban Tracker
                  </button>
                )}
              </div>

              <div className="sidebar-meta-details">
                <div className="sidebar-meta-row">
                  <span className="meta-row-label">Source</span>
                  <span className="meta-row-val">{job.sourceUrl.includes('internshala') ? 'Internshala' : 'External Scraper'}</span>
                </div>
                {job.deadline && (
                  <div className="sidebar-meta-row">
                    <span className="meta-row-label">Deadline</span>
                    <span className="meta-row-val">{formatDate(job.deadline)}</span>
                  </div>
                )}
                <div className="sidebar-meta-row">
                  <span className="meta-row-label">Status</span>
                  <span className={`meta-row-val status-val-${job.status.toLowerCase()}`}>{job.status}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
