/**
 * CareerHub — Axios HTTP Client
 * 
 * SYSTEM DESIGN NOTE:
 * This is a centralized HTTP client configuration. ALL API calls 
 * go through this single Axios instance. This gives us:
 * 
 * 1. Base URL configuration (one place to change API endpoint)
 * 2. Request interceptor: automatically attaches JWT token to every request
 * 3. Response interceptor: handles 401 (token expired) → redirect to login
 * 4. Consistent error handling across the entire app
 * 
 * Without this, every API call would need to manually attach the token
 * and handle auth errors — massive code duplication.
 */

import axios from 'axios';
import type { AxiosError, InternalAxiosRequestConfig } from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api';

const axiosClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
  timeout: 15000, // 15 second timeout
});

/**
 * REQUEST INTERCEPTOR
 * Before every outgoing request, attach the JWT token from localStorage.
 * This is the "transparent auth" pattern — components don't need to know
 * about authentication at all.
 */
axiosClient.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = localStorage.getItem('careerhub_token');
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error: AxiosError) => {
    return Promise.reject(error);
  }
);

/**
 * RESPONSE INTERCEPTOR
 * If we get a 401 Unauthorized response, the token has expired.
 * Clear local storage and redirect to login.
 * 
 * In a more sophisticated setup, we'd try to refresh the token first
 * before giving up. We'll add that in Phase 2.
 */
axiosClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('careerhub_token');
      localStorage.removeItem('careerhub_user');
      // Only redirect if not already on login page
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export default axiosClient;
