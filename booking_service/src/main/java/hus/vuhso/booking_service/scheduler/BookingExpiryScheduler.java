package hus.vuhso.booking_service.scheduler;

import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.repository.BookingRepository;
import hus.vuhso.booking_service.repository.TicketTierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {

    private final BookingRepository bookingRepository;
    private final TicketTierRepository ticketTierRepository;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void expirePendingBookings() {
        LocalDateTime now = LocalDateTime.now();

        List<Booking> expiredBookings = bookingRepository.findExpiredPendingBookings(now);

        for (Booking booking : expiredBookings) {
            try {
                booking.setStatus(BookingStatus.EXPIRED);
                bookingRepository.save(booking);

                log.info("Booking {} expired and status set to EXPIRED", booking.getId());
            } catch (Exception e) {
                log.error("Failed to expire booking {}: {}", booking.getId(), e.getMessage());
            }
        }

        if (!expiredBookings.isEmpty()) {
            log.info("Expired {} pending bookings", expiredBookings.size());
        }
    }
}
