package hus.vuhso.booking_service.kafka;

import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingPersistenceService {

    private final BookingRepository bookingRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Booking persistBooking(String idempotencyKey, Long userId, Long eventId,
                                   Long ticketTierId, int quantity) {
        Booking booking = Booking.builder()
                .userId(userId)
                .eventId(eventId)
                .totalAmount(BigDecimal.ZERO)
                .status(BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build();

        booking = bookingRepository.save(booking);
        log.debug("Booking persisted: idempotencyKey={}, bookingId={}",
                idempotencyKey, booking.getId());

        return booking;
    }
}
