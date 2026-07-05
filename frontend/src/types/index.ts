/**
 * CareerHub — TypeScript Type Definitions
 * 
 * SYSTEM DESIGN NOTE:
 * These types mirror our database schema and API contracts exactly.
 * By defining them once here, we get compile-time safety across
 * the entire frontend — components, API calls, and state management
 * all agree on the shape of data.
 */

// ========================================
// User & Authentication
// ========================================

export type UserRole = 'USER' | 'ADMIN';

export interface User {
  id: number;
  email: string;
  fullName: string;
  role: UserRole;
  avatarUrl?: string;
  preferences: Record<string, unknown>;
  createdAt: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  email: string;
  password: string;
  fullName: string;
}

export interface AuthResponse {
  token: string;
  refreshToken: string;
  user: User;
}

// ========================================
// Job Listings
// ========================================

export type EmploymentType = 'INTERNSHIP' | 'FULL_TIME' | 'PART_TIME' | 'CONTRACT' | 'FREELANCE';
export type WorkMode = 'ONSITE' | 'REMOTE' | 'HYBRID';
export type JobStatus = 'ACTIVE' | 'CLOSED' | 'EXPIRED' | 'ARCHIVED';

export interface Job {
  id: number;
  title: string;
  company: CompanySummary;
  description: string;
  requirements?: string;
  location?: string;
  employmentType: EmploymentType;
  workMode: WorkMode;
  experienceMin: number;
  experienceMax?: number;
  salaryMin?: number;
  salaryMax?: number;
  salaryCurrency: string;
  skills: string[];
  sourceUrl: string;
  status: JobStatus;
  postedAt?: string;
  deadline?: string;
  createdAt: string;
  updatedAt: string;
  isBookmarked?: boolean;
  applicationStatus?: ApplicationStatusType;
}

export interface JobSearchParams {
  keyword?: string;
  company?: string;
  location?: string;
  employmentType?: EmploymentType;
  workMode?: WorkMode;
  skills?: string[];
  minSalary?: number;
  maxSalary?: number;
  minExperience?: number;
  maxExperience?: number;
  status?: JobStatus;
  companyId?: number;
  sortBy?: 'posted_at' | 'salary' | 'relevance';
  sortOrder?: 'asc' | 'desc';
  page?: number;
  size?: number;
}

// ========================================
// Companies
// ========================================

export interface Company {
  id: number;
  name: string;
  website?: string;
  careerPageUrl?: string;
  logoUrl?: string;
  description?: string;
  location?: string;
  industry?: string;
  companySize?: string;
  openPositions?: number;
  activeJobsCount?: number;
  createdAt: string;
}

/** Lightweight company ref embedded in Job objects */
export interface CompanySummary {
  id: number;
  name: string;
  logoUrl?: string;
}

// ========================================
// Bookmarks
// ========================================

export interface Bookmark {
  id: number;
  job: Job;
  collectionName: string;
  createdAt: string;
}

export interface CreateBookmarkRequest {
  jobId: number;
  collectionName?: string;
}

// ========================================
// Application Tracker
// ========================================

export type ApplicationStatusType = 
  | 'WISHLIST' 
  | 'APPLIED' 
  | 'ASSESSMENT' 
  | 'INTERVIEW' 
  | 'OFFER' 
  | 'REJECTED' 
  | 'WITHDRAWN';

export interface Application {
  id: number;
  job: Job;
  status: ApplicationStatusType;
  notes?: string;
  appliedAt?: string;
  interviewDate?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateApplicationRequest {
  jobId: number;
  status?: ApplicationStatusType;
  notes?: string;
}

export interface UpdateApplicationRequest {
  status?: ApplicationStatusType;
  notes?: string;
  interviewDate?: string;
}

// ========================================
// Notifications
// ========================================

export interface NotificationSubscription {
  id: number;
  name: string;
  filters: JobSearchParams;
  channel: string;
  isActive: boolean;
  lastNotifiedAt?: string;
  createdAt: string;
}

export interface CreateSubscriptionRequest {
  name: string;
  filters: JobSearchParams;
  channel?: string;
}

// ========================================
// Admin / Scraping
// ========================================

export interface ScrapeSource {
  id: number;
  name: string;
  baseUrl: string;
  scraperType: string;
  scheduleCron?: string;
  isActive: boolean;
  lastSyncedAt?: string;
  createdAt: string;
}

export interface ScrapeLog {
  id: number;
  sourceId: number;
  sourceName: string;
  startedAt: string;
  finishedAt?: string;
  status: string;
  jobsFound: number;
  jobsNew: number;
  jobsUpdated: number;
  jobsUnchanged: number;
  errorMessage?: string;
}

export interface DashboardStats {
  totalJobs: number;
  activeJobs: number;
  totalCompanies: number;
  totalUsers: number;
  totalSources: number;
  activeSources: number;
  recentScrapes: ScrapeLog[];
}

// ========================================
// API Response Wrappers
// ========================================

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

// ========================================
// Job History (Change Tracking)
// ========================================

export interface JobHistoryEntry {
  id: number;
  jobId: number;
  fieldChanged: string;
  oldValue?: string;
  newValue?: string;
  detectedAt: string;
}
