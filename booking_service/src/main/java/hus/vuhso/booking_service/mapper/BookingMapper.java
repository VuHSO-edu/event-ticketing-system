package hus.vuhso.booking_service.mapper;

import hus.vuhso.booking_service.dto.response.BookingItemResponse;
import hus.vuhso.booking_service.dto.response.BookingResponse;
import hus.vuhso.booking_service.dto.response.BookingSummaryResponse;
import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.BookingItem;

import java.util.Collections;
import java.util.List;

public class BookingMapper {

    public static BookingResponse mapToResponse(Booking booking) {
        List<BookingItemResponse> items = booking.getItems() != null
                ? booking.getItems().stream().map(BookingMapper::mapToItemResponse).toList()
                : Collections.emptyList();

        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .eventId(booking.getEventId())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .expiresAt(booking.getExpiresAt())
                .items(items)
                .build();
    }

    public static BookingItemResponse mapToItemResponse(BookingItem item) {
        return BookingItemResponse.builder()
                .id(item.getId())
                .ticketTierId(item.getTicketTierId())
                .quantity(item.getQuantity())
                .priceAtBooking(item.getPriceAtBooking())
                .subtotal(item.getPriceAtBooking() * item.getQuantity())
                .build();
    }

    public static BookingSummaryResponse mapToSummaryResponse(Booking booking) {
        return BookingSummaryResponse.builder()
                .id(booking.getId())
                .eventId(booking.getEventId())
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .expiresAt(booking.getExpiresAt())
                .build();
    }
}
