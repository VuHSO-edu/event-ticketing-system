import axios from 'axios';
import type { AxiosRequestConfig } from 'axios';
import type { BaseResponse, AuthResponse, EventResponse, EventDetailResponse, PagedResponse, BookingResponse, BookingSummaryResponse, BookingRequest, PaymentConfirmationRequest, PaymentResponse, TicketTierResponse, UserProfileResponse, FileResponse } from '../types/api';

const api = axios.create({
  baseURL: 'http://localhost:8888/api/v1',
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('accessToken');
      localStorage.removeItem('user');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export const authService = {
  login: (username: string, password: string) =>
    api.post<BaseResponse<AuthResponse>>('/auth/login', { username, password }),

  register: (data: { username: string; password: string; email: string; role: string }) =>
    api.post<BaseResponse<AuthResponse>>('/auth/register', data),
};

export const fileService = {
  upload: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post<BaseResponse<FileResponse>>('/files/upload', formData);
  },

  getFileUrl: (fileId: number) => `http://localhost:8888/api/v1/files/${fileId}`,
};

export const eventService = {
  getEvents: (params?: { location?: string; dateFrom?: string; dateTo?: string; page?: number; size?: number }) =>
    api.get<BaseResponse<PagedResponse<EventResponse>>>('/events', { params }),

  getEventById: (id: number) =>
    api.get<BaseResponse<EventDetailResponse>>(`/events/${id}`),

  createEvent: (data: { title: string; description: string; location: string; eventDate: string; eventStatus: string; fileId?: number }) =>
    api.post<BaseResponse<EventResponse>>('/events', data),

  updateEvent: (id: number, data: { title: string; description: string; location: string; eventDate: string; eventStatus: string; fileId?: number }) =>
    api.put<BaseResponse<EventResponse>>(`/events/${id}`, data),

  deleteEvent: (id: number) =>
    api.delete(`/events/${id}`),

  addTicketTiers: (eventId: number, tiers: { tierName: string; price: number; totalQuantity: number }[]) =>
    api.post<BaseResponse<TicketTierResponse[]>>(`/events/${eventId}/tiers`, tiers),
};

export const bookingService = {
  createBooking: (data: BookingRequest) =>
    api.post<BaseResponse<BookingResponse>>('/bookings', data),

  getBookingById: (id: number) =>
    api.get<BaseResponse<BookingResponse>>(`/bookings/${id}`),

  getMyBookings: () =>
    api.get<BaseResponse<BookingSummaryResponse[]>>('/bookings/my-bookings'),

  cancelBooking: (id: number) =>
    api.put<BaseResponse<BookingResponse>>(`/bookings/${id}/cancel`),

  confirmPayment: (bookingId: number, data: PaymentConfirmationRequest) =>
    api.post<BaseResponse<PaymentResponse>>(`/payments/confirm?bookingId=${bookingId}`, data),

  getPaymentStatus: (bookingId: number) =>
    api.get<BaseResponse<PaymentResponse>>(`/payments/status/${bookingId}`),
};

export const userService = {
  getProfile: () =>
    api.get<BaseResponse<UserProfileResponse>>('/users/get-profile'),

  updateProfile: (data: { email: string; fileId?: number }) =>
    api.put<BaseResponse<UserProfileResponse>>('/users/update-profile', data),

  getAllUsers: () =>
    api.get<BaseResponse<UserProfileResponse[]>>('/users'),

  getUserById: (id: number) =>
    api.get<BaseResponse<UserProfileResponse>>(`/users/${id}`),

  deleteUser: (id: number) =>
    api.delete(`/users/${id}`),
};

export default api;