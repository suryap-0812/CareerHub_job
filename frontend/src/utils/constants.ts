/**
 * CareerHub — Utility Constants & Helpers
 */

/** Display-friendly labels for employment types */
export const EMPLOYMENT_TYPE_LABELS: Record<string, string> = {
  INTERNSHIP: 'Internship',
  FULL_TIME: 'Full Time',
  PART_TIME: 'Part Time',
  CONTRACT: 'Contract',
  FREELANCE: 'Freelance',
};

/** Display-friendly labels for work modes */
export const WORK_MODE_LABELS: Record<string, string> = {
  ONSITE: 'On-site',
  REMOTE: 'Remote',
  HYBRID: 'Hybrid',
};

/** Display-friendly labels for application statuses */
export const APPLICATION_STATUS_LABELS: Record<string, string> = {
  WISHLIST: 'Wishlist',
  APPLIED: 'Applied',
  ASSESSMENT: 'Assessment',
  INTERVIEW: 'Interview',
  OFFER: 'Offer',
  REJECTED: 'Rejected',
  WITHDRAWN: 'Withdrawn',
};

/** Color mapping for application statuses (used in Kanban board) */
export const APPLICATION_STATUS_COLORS: Record<string, string> = {
  WISHLIST: '#8b5cf6',
  APPLIED: '#3b82f6',
  ASSESSMENT: '#f59e0b',
  INTERVIEW: '#06b6d4',
  OFFER: '#10b981',
  REJECTED: '#ef4444',
  WITHDRAWN: '#6b7280',
};

/** Color mapping for employment types */
export const EMPLOYMENT_TYPE_COLORS: Record<string, string> = {
  INTERNSHIP: '#8b5cf6',
  FULL_TIME: '#10b981',
  PART_TIME: '#f59e0b',
  CONTRACT: '#3b82f6',
  FREELANCE: '#ec4899',
};
