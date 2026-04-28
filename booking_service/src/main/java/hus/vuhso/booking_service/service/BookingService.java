package hus.vuhso.booking_service.service;

import hus.vuhso.booking_service.dto.request.BookingRequest;
import hus.vuhso.booking_service.dto.response.BookingResponse;
import hus.vuhso.booking_service.dto.response.BookingSummaryResponse;

import java.util.List;

public interface BookingService {

    /** POST /api/bookings — create booking with pessimistic locking */
    BookingResponse createBooking(Long userId, BookingRequest request);

    /** GET /api/bookings/{id} — booking detail with items (N+1-safe) */
    BookingResponse getBookingById(Long id);

    /** GET /api/bookings/my-bookings — user's order history */
    List<BookingSummaryResponse> getMyBookings(Long userId);

    /** PUT /api/bookings/{id}/cancel — cancel a pending booking (restores ticket quantities) */
    BookingResponse cancelBooking(Long bookingId);

    /** PUT /api/bookings/{id}/expire — mark booking as expired (called by scheduler) */
    void expireBooking(Long bookingId);
}
