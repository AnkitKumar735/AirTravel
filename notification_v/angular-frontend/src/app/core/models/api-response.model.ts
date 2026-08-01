// Core API Response Model
export interface ApiResponse<T = any> {
  success: boolean;
  message?: string;
  data?: T;
  error?: string;
}

// Pagination Model
export interface PaginationResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  currentPage: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

// Generic Error Response
export interface ErrorResponse {
  success: false;
  message: string;
  error?: string;
  timestamp?: string;
  path?: string;
}
