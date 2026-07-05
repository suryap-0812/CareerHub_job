/**
 * CareerHub — Application Tracker API Module
 */

import axiosClient from './axiosClient';
import type {
  Application,
  CreateApplicationRequest,
  UpdateApplicationRequest,
  ApiResponse,
} from '../types';

export const applicationApi = {
  getApplications: async (): Promise<Application[]> => {
    const response = await axiosClient.get<ApiResponse<Application[]>>('/applications');
    return response.data.data;
  },

  createApplication: async (data: CreateApplicationRequest): Promise<Application> => {
    const response = await axiosClient.post<ApiResponse<Application>>('/applications', data);
    return response.data.data;
  },

  updateApplication: async (id: number, data: UpdateApplicationRequest): Promise<Application> => {
    const response = await axiosClient.put<ApiResponse<Application>>(`/applications/${id}`, data);
    return response.data.data;
  },

  deleteApplication: async (id: number): Promise<void> => {
    await axiosClient.delete(`/applications/${id}`);
  },
};
