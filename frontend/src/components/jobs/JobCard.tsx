/**
 * CareerHub — Job Card Component
 * 
 * SYSTEM DESIGN NOTE:
 * This is the most frequently rendered component in the app.
 * Design priorities:
 * 1. Scan-ability: key info (title, company, salary, type) visible at a glance
 * 2. Performance: minimal re-renders, no heavy calculations in render
 * 3. Accessibility: semantic HTML, proper ARIA labels
 */

import { Link } from 'react-router-dom';
import { HiOutlineLocationMarker, HiOutlineClock, HiOutlineExternalLink } from 'react-icons/hi';
import { formatSalary } from '../../utils/formatSalary';
import { formatRelativeTime, daysUntil } from '../../utils/formatDate';
import { EMPLOYMENT_TYPE_LABELS, WORK_MODE_LABELS, EMPLOYMENT_TYPE_COLORS } from '../../utils/constants';
import type { Job } from '../../types';
import './JobCard.css';

interface Props {
  job: Job;
}

export default function JobCard({ job }: Props) {
  const deadlineDays = daysUntil(job.deadline);
  const typeColor = EMPLOYMENT_TYPE_COLORS[job.employmentType] || '#6b7280';

  return (
    <Link to={`/jobs/${job.id}`} className="job-card glass-card" id={`job-card-${job.id}`}>
      {/* Header: Company Logo + Info */}
      <div className="job-card-header">
        <div className="job-card-company-logo">
          {job.company.logoUrl ? (
            <img src={job.company.logoUrl} alt={job.company.name} />
          ) : (
            <span>{job.company.name.charAt(0)}</span>
          )}
        </div>
        <div className="job-card-company-info">
          <span className="job-card-company-name">{job.company.name}</span>
          <span className="job-card-posted">{formatRelativeTime(job.postedAt || job.createdAt)}</span>
        </div>
        {job.sourceUrl && (
          <a
            href={job.sourceUrl}
            target="_blank"
            rel="noopener noreferrer"
            className="job-card-external"
            onClick={(e) => e.stopPropagation()}
            data-tooltip="View original"
          >
            <HiOutlineExternalLink />
          </a>
        )}
      </div>

      {/* Title */}
      <h3 className="job-card-title">{job.title}</h3>

      {/* Meta info */}
      <div className="job-card-meta">
        {job.location && (
          <span className="job-card-meta-item">
            <HiOutlineLocationMarker />
            {job.location}
          </span>
        )}
        {(job.salaryMin || job.salaryMax) && (
          <span className="job-card-meta-item job-card-salary">
            {formatSalary(job.salaryMin, job.salaryMax, job.salaryCurrency)}
          </span>
        )}
      </div>

      {/* Tags */}
      <div className="job-card-tags">
        <span
          className="badge"
          style={{
            background: `${typeColor}20`,
            color: typeColor,
          }}
        >
          {EMPLOYMENT_TYPE_LABELS[job.employmentType]}
        </span>
        {job.workMode && (
          <span className="badge badge-ghost">
            {WORK_MODE_LABELS[job.workMode]}
          </span>
        )}
        {job.skills?.slice(0, 3).map((skill) => (
          <span key={skill} className="badge badge-ghost">
            {skill}
          </span>
        ))}
      </div>

      {/* Deadline warning */}
      {deadlineDays !== null && deadlineDays >= 0 && deadlineDays <= 7 && (
        <div className="job-card-deadline">
          <HiOutlineClock />
          {deadlineDays === 0 ? 'Closes today!' : `${deadlineDays} day${deadlineDays > 1 ? 's' : ''} left`}
        </div>
      )}
    </Link>
  );
}
