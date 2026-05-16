import axios from 'axios';
import type { AxiosRequestConfig } from 'axios';
import type { BaseResponse, AuthResponse, EventResponse, EventDetailResponse, PagedResponse, BookingResponse, BookingSummaryResponse, BookingRequest, PaymentConfirmationRequest, PaymentResponse, TicketTierResponse, UserProfileResponse, FileResponse } from '../types/api';
import { showToast } from '../contexts/ToastContext';

const createApiInstance = (baseURL: string) => {
  const instance = axios.create({
    baseURL,
    headers: {
      'Accept': 'application/json',
    },
  });

  instance.interceptors.request.use((config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  });

  instance.interceptors.response.use(
    (response) => response,
    (error) => {
      if (error.response?.status === 401) {
        localStorage.removeItem('accessToken');
        localStorage.removeItem('user');
        window.location.href = '/login';
        return Promise.reject(error);
      }
      const message = error.response?.data?.message
        || error.response?.data?.error
        || error.message
        || 'An unexpected error occurred';
      showToast(message, 'error');
      return Promise.reject(error);
    }
  );

  return instance;
};

const eventApi = createApiInstance('http://localhost:8888/event/v1');
const userApi = createApiInstance('http://localhost:8888/user/v1');
const bookingApi = createApiInstance('http://localhost:8888/booking/v1');

export const authService = {
  login: (username: string, password: string) =>
    userApi.post<BaseResponse<AuthResponse>>('/auth/login', { username, password }),

  register: (data: { username: string; password: string; email: string; role: string }) =>
    userApi.post<BaseResponse<AuthResponse>>('/auth/register', data),

  verifyEmail: (data: { email: string; otp: string }) =>
    userApi.post<BaseResponse<void>>('/auth/verify-email', data),

  changePassword: (data: { oldPassword: string; newPassword: string }) =>
    userApi.put<BaseResponse<void>>('/auth/change-password', data),
};

export const fileService = {
  upload: async (file: File, service: 'event' | 'user' = 'event') => {
    const formData = new FormData();
    formData.append('file', file);
    const token = localStorage.getItem('accessToken');
    const config: AxiosRequestConfig = token ? {
      headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'multipart/form-data' }
    } : {};
    const api = service === 'event' ? eventApi : userApi;
    return api.post<FileResponse>('/files/upload', formData, config);
  },

  deleteFile: (fileId: number, service: 'event' | 'user' = 'event') => {
    const token = localStorage.getItem('accessToken');
    const config: AxiosRequestConfig = token ? {
      headers: { Authorization: `Bearer ${token}` }
    } : {};
    const api = service === 'event' ? eventApi : userApi;
    return api.delete(`/files/${fileId}`, config);
  },

  getFileUrl: (fileId: number | null | undefined, service: 'event' | 'user' = 'event') => {
    if (!fileId) return '';
    return `http://localhost:8888/${service}/v1/files/${fileId}`;
  },
};

export const dashboardService = {
  getEventOverview: () =>
    eventApi.get<BaseResponse<{
      totalEvents: number; publishedEvents: number; scheduledEvents: number;
      draftEvents: number; cancelledEvents: number;
      eventsByCategory: Record<string, number>; eventsByCurrency: Record<string, number>;
    }>>('/admin/dashboard/overview'),

  getBookingOverview: () =>
    bookingApi.get<BaseResponse<{
      totalBookings: number; paidBookings: number; pendingBookings: number;
      cancelledBookings: number; expiredBookings: number; totalRevenue: number;
      bookingsByDay: Record<string, number>; topBookedEvents: Record<string, number>;
    }>>('/admin/dashboard/overview'),

  getRevenueStats: () =>
    bookingApi.get<BaseResponse<{
      totalRevenue: number; revenueByDay: Record<string, number>;
      revenueByEvent: Record<string, number>;
    }>>('/admin/dashboard/revenue'),
};

export const eventService = {
  getEvents: (params?: { location?: string; dateFrom?: string; dateTo?: string; page?: number; size?: number }) =>
    eventApi.get<BaseResponse<PagedResponse<EventResponse>>>('/events', { params }),

  searchEvents: (params: { q: string; status?: string; location?: string; dateFrom?: string; dateTo?: string; page?: number; size?: number }) =>
    eventApi.get<BaseResponse<PagedResponse<EventResponse>>>('/events/search', { params }),

  getEventById: (id: number) =>
    eventApi.get<BaseResponse<EventDetailResponse>>(`/events/${id}`),

  createEvent: (data: Record<string, unknown>) =>
    eventApi.post<BaseResponse<EventResponse>>('/events', data),

  updateEvent: (id: number, data: Record<string, unknown>) =>
    eventApi.put<BaseResponse<EventResponse>>(`/events/${id}`, data),

  deleteEvent: (id: number) =>
    eventApi.delete(`/events/${id}`),

  addTicketTiers: (eventId: number, tiers: { tierName: string; price: number; totalQuantity: number }[]) =>
    eventApi.post<BaseResponse<TicketTierResponse[]>>(`/events/${eventId}/tiers`, tiers),

  updateTicketTier: (eventId: number, tierId: number, data: { tierName: string; price: number; totalQuantity: number }) =>
    eventApi.put<BaseResponse<TicketTierResponse>>(`/events/${eventId}/tiers/${tierId}`, data),

  deleteTicketTier: (eventId: number, tierId: number) =>
    eventApi.delete(`/events/${eventId}/tiers/${tierId}`),
};

export const bookingService = {
  createBooking: (data: BookingRequest) =>
    bookingApi.post<BaseResponse<BookingResponse>>('/bookings', data),

  getBookingById: (id: number) =>
    bookingApi.get<BaseResponse<BookingResponse>>(`/bookings/${id}`),

  getMyBookings: () =>
    bookingApi.get<BaseResponse<BookingSummaryResponse[]>>('/bookings/my-bookings'),

  cancelBooking: (id: number) =>
    bookingApi.put<BaseResponse<BookingResponse>>(`/bookings/${id}/cancel`),

  confirmPayment: (bookingId: number, data: PaymentConfirmationRequest) =>
    bookingApi.post<BaseResponse<PaymentResponse>>(`/payments/confirm?bookingId=${bookingId}`, data),

  getPaymentStatus: (bookingId: number) =>
    bookingApi.get<BaseResponse<PaymentResponse>>(`/payments/status/${bookingId}`),
};

export const userService = {
  getProfile: () =>
    userApi.get<BaseResponse<UserProfileResponse>>('/users/get-profile'),

  updateProfile: (data: { email: string; fileId?: number }) =>
    userApi.put<BaseResponse<UserProfileResponse>>('/users/update-profile', data),

  getAllUsers: () =>
    userApi.get<BaseResponse<UserProfileResponse[]>>('/users'),

  getUserById: (id: number) =>
    userApi.get<BaseResponse<UserProfileResponse>>(`/users/${id}`),

  deleteUser: (id: number) =>
    userApi.delete(`/users/${id}`),
};

export default { eventApi, userApi, bookingApi };
