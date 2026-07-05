/**
 * CareerHub — Companies API Module
 */

import axiosClient from './axiosClient';
import type { Company, ApiResponse, PagedResponse } from '../types';

export const companyApi = {
  getCompanies: async (page = 0, size = 20, search?: string): Promise<PagedResponse<Company>> => {
    const response = await axiosClient.get<PagedResponse<Company>>('/companies', {
      params: { page, size, search },
    });
    return response.data;
  },

  getCompany: async (id: number): Promise<Company> => {
    const response = await axiosClient.get<ApiResponse<Company>>(`/companies/${id}`);
    return response.data.data;
  },
};
