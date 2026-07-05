/**
 * CareerHub — Auth API Module
 * 
 * All authentication-related API calls.
 * Uses the centralized axiosClient for automatic JWT injection.
 */

import axiosClient from './axiosClient';
import type { LoginRequest, RegisterRequest, AuthResponse, ApiResponse } from '../types';

export const authApi = {
  /**
   * Register a new user.
   * POST /api/auth/register
   */
  register: async (data: RegisterRequest): Promise<AuthResponse> => {
    const response = await axiosClient.post<ApiResponse<AuthResponse>>('/auth/register', data);
    return response.data.data;
  },

  /**
   * Login with email + password.
   * POST /api/auth/login
   * Returns JWT token + user object.
   */
  login: async (data: LoginRequest): Promise<AuthResponse> => {
    const response = await axiosClient.post<ApiResponse<AuthResponse>>('/auth/login', data);
    return response.data.data;
  },

  /**
   * Refresh an expired JWT token.
   * POST /api/auth/refresh
   */
  refresh: async (refreshToken: string): Promise<AuthResponse> => {
    const response = await axiosClient.post<ApiResponse<AuthResponse>>('/auth/refresh', {
      refreshToken,
    });
    return response.data.data;
  },
};
