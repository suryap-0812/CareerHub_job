/**
 * CareerHub — Jobs API Module
 * 
 * Handles all job-related API calls: search, detail, history.
 * The search endpoint is the most complex — it supports keyword search,
 * multi-field filtering, sorting, and cursor-based pagination.
 */

import axiosClient from './axiosClient';
import type {
  Job,
  JobSearchParams,
  JobHistoryEntry,
  ApiResponse,
  PagedResponse,
} from '../types';

export const jobApi = {
  /**
   * Search and filter jobs.
   * GET /api/jobs?keyword=...&employmentType=...&page=0&size=20
   * 
   * Converts the JobSearchParams object to query parameters.
   * The backend uses these to build a dynamic WHERE clause.
   */
  searchJobs: async (params: JobSearchParams): Promise<PagedResponse<Job>> => {
    const response = await axiosClient.get<PagedResponse<Job>>('/jobs', { params });
    return response.data;
  },

  /**
   * Get a single job by ID.
   * GET /api/jobs/:id
   */
  getJob: async (id: number): Promise<Job> => {
    const response = await axiosClient.get<ApiResponse<Job>>(`/jobs/${id}`);
    return response.data.data;
  },

  /**
   * Get change history for a job.
   * GET /api/jobs/:id/history
   * Shows what changed (salary, deadline, etc.) and when.
   */
  getJobHistory: async (jobId: number): Promise<JobHistoryEntry[]> => {
    const response = await axiosClient.get<ApiResponse<JobHistoryEntry[]>>(
      `/jobs/${jobId}/history`
    );
    return response.data.data;
  },
};
