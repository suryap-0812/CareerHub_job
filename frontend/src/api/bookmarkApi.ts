/**
 * CareerHub — Bookmarks API Module
 */

import axiosClient from './axiosClient';
import type { Bookmark, CreateBookmarkRequest, ApiResponse, PagedResponse } from '../types';

export const bookmarkApi = {
  getBookmarks: async (page = 0, size = 20): Promise<PagedResponse<Bookmark>> => {
    const response = await axiosClient.get<PagedResponse<Bookmark>>('/bookmarks', {
      params: { page, size },
    });
    return response.data;
  },

  createBookmark: async (data: CreateBookmarkRequest): Promise<Bookmark> => {
    const response = await axiosClient.post<ApiResponse<Bookmark>>('/bookmarks', data);
    return response.data.data;
  },

  deleteBookmark: async (id: number): Promise<void> => {
    await axiosClient.delete(`/bookmarks/${id}`);
  },
};
