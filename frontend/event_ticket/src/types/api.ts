export interface BaseResponse<T> {
  success: boolean;
  message: string;
  code: string;
  data: T;
  timestamp: string;
}

export interface AuthResponse {
  id: number;
  username: string;
  role: string;
  email: string;
  accessToken?: string;
  refreshToken?: string;
  fileId?: number;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
  role: string;
}

export interface UserProfileResponse {
  id: number;
  username: string;
  email: string;
  role: string;
  fileId?: number;
}

export interface EventResponse {
  id: number;
  title: string;
  description: string;
  location: string;
  eventDate: string;
  eventStatus: EventStatus;
  publishAt?: string;
  publishStatus?: PublishStatus;
  category?: string;
  currency?: string;
  fileId?: number;
  minPrice?: number;
}

export interface EventDetailResponse extends EventResponse {
  ticketTiers: TicketTierResponse[];
}

export interface TicketTierResponse {
  id: number;
  tierName: string;
  price: number;
  totalQuantity: number;
  availableQuantity: number;
}

export enum EventStatus {
  DRAFT = 'DRAFT',
  PUBLISHED = 'PUBLISHED',
  CANCELLED = 'CANCELLED',
  COMPLETED = 'COMPLETED'
}

export enum PublishStatus {
  DRAFT = 'DRAFT',
  SCHEDULED = 'SCHEDULED',
  PUBLISHED = 'PUBLISHED'
}

export interface CreateEventRequest {
  title: string;
  description: string;
  location: string;
  eventDate: string;
  eventStatus: EventStatus;
  publishAt?: string;
  publishStatus?: PublishStatus;
  category?: string;
  currency?: string;
}

export interface CreateTicketTierRequest {
  tierName: string;
  price: number;
  totalQuantity: number;
}

export interface BookingResponse {
  id: number;
  userId: number;
  eventId: number;
  totalAmount: number;
  status: BookingStatus;
  createdAt: string;
  expiresAt: string;
  items: BookingItemResponse[];
}

export interface BookingItemResponse {
  id: number;
  ticketTierId: number;
  quantity: number;
  priceAtBooking: number;
  subtotal: number;
}

export interface BookingSummaryResponse {
  id: number;
  eventId: number;
  eventTitle?: string;
  totalAmount: number;
  status: BookingStatus;
  createdAt: string;
  expiresAt: string;
}

export enum BookingStatus {
  PENDING = 'PENDING',
  PAID = 'PAID',
  CANCELLED = 'CANCELLED',
  EXPIRED = 'EXPIRED'
}

export interface BookingRequest {
  eventId: number;
  items: BookingItemRequest[];
}

export interface BookingItemRequest {
  ticketTierId: number;
  quantity: number;
}

export interface PaymentConfirmationRequest {
  transactionId: string;
  paymentMethod?: string;
}

export interface PaymentResponse {
  bookingId: number;
  transactionId: string;
  amount: number;
  status: BookingStatus;
  paidAt: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface PageRequest {
  page?: number;
  size?: number;
  sortBy?: string;
  sortDirection?: string;
}

export interface FileResponse {
  id: number;
  fileName: string;
  fileType: string;
  fileSize: number;
}
