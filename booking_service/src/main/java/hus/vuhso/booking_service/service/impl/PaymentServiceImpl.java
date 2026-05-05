package hus.vuhso.booking_service.service.impl;

import hus.vuhso.booking_service.dto.request.PaymentConfirmationRequest;
import hus.vuhso.booking_service.dto.response.PaymentResponse;
import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.kafka.BookingEventProducer;
import hus.vuhso.booking_service.repository.BookingRepository;
import hus.vuhso.booking_service.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final BookingRepository bookingRepository;
    private final BookingEventProducer bookingEventProducer;

    @Override
    @Transactional
    public PaymentResponse confirmPayment(Long bookingId, PaymentConfirmationRequest request) {
        log.info("Processing payment for booking: {} with transactionId: {}", bookingId, request.getTransactionId());

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Booking is not in PENDING status. Current status: " + booking.getStatus());
        }

        if (booking.getExpiresAt() != null && booking.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("Booking has expired");
        }

        booking.setStatus(BookingStatus.PAID);
        booking.setExpiresAt(null);
        booking = bookingRepository.save(booking);

        log.info("Payment confirmed for booking: {}", bookingId);

        bookingEventProducer.sendBookingPaid(booking.getId(), booking.getUserId(), booking.getEventId());

        return PaymentResponse.builder()
                .bookingId(booking.getId())
                .transactionId(request.getTransactionId())
                .amount(booking.getTotalAmount())
                .status(booking.getStatus())
                .paidAt(booking.getCreatedAt())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse getPaymentStatus(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found: " + bookingId));

        return PaymentResponse.builder()
                .bookingId(booking.getId())
                .amount(booking.getTotalAmount())
                .status(booking.getStatus())
                .build();
    }
}
