/**
 * CareerHub — Admin API Module
 */

import axiosClient from './axiosClient';
import type {
  DashboardStats,
  ScrapeSource,
  ScrapeLog,
  ApiResponse,
  PagedResponse,
} from '../types';

export const adminApi = {
  getDashboardStats: async (): Promise<DashboardStats> => {
    const response = await axiosClient.get<ApiResponse<DashboardStats>>('/admin/dashboard');
    return response.data.data;
  },

  getSources: async (): Promise<ScrapeSource[]> => {
    const response = await axiosClient.get<ApiResponse<ScrapeSource[]>>('/admin/sources');
    return response.data.data;
  },

  triggerSync: async (sourceId: number): Promise<void> => {
    await axiosClient.post(`/admin/sources/${sourceId}/sync`);
  },

  getLogs: async (page = 0, size = 20): Promise<PagedResponse<ScrapeLog>> => {
    const response = await axiosClient.get<PagedResponse<ScrapeLog>>('/admin/logs', {
      params: { page, size },
    });
    return response.data;
  },
};
