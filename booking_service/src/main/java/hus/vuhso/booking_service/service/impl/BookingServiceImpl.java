package hus.vuhso.booking_service.service.impl;

import hus.vuhso.booking_service.dto.request.BookingItemRequest;
import hus.vuhso.booking_service.dto.request.BookingRequest;
import hus.vuhso.booking_service.dto.response.BookingResponse;
import hus.vuhso.booking_service.dto.response.BookingSummaryResponse;
import hus.vuhso.booking_service.entity.Booking;
import hus.vuhso.booking_service.entity.BookingItem;
import hus.vuhso.booking_service.entity.TicketTier;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.mapper.BookingMapper;
import hus.vuhso.booking_service.repository.BookingItemRepository;
import hus.vuhso.booking_service.repository.BookingRepository;
import hus.vuhso.booking_service.repository.TicketTierRepository;
import hus.vuhso.booking_service.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final BookingItemRepository bookingItemRepository;
    private final TicketTierRepository ticketTierRepository;

    @Override
    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {

        Booking booking = Booking.builder()
                .userId(userId)
                .eventId(request.getEventId())
                .status(BookingStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .build();
        booking = bookingRepository.save(booking);

        BigDecimal totalAmount = BigDecimal.ZERO;


        for (BookingItemRequest itemReq : request.getItems()) {


            TicketTier tier = ticketTierRepository.findByIdForUpdate(itemReq.getTicketTierId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Ticket tier not found: " + itemReq.getTicketTierId()));


            if (tier.getAvailableQuantity() < itemReq.getQuantity()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Not enough tickets for tier '" + tier.getTierName() +
                                "'. Available: " + tier.getAvailableQuantity() +
                                ", Requested: " + itemReq.getQuantity());
            }

            tier.setAvailableQuantity(tier.getAvailableQuantity() - itemReq.getQuantity());
            ticketTierRepository.save(tier);

            BookingItem item = BookingItem.builder()
                    .bookingId(booking.getId())
                    .ticketTierId(tier.getId())
                    .quantity(itemReq.getQuantity())
                    .priceAtBooking(tier.getPrice())
                    .build();
            bookingItemRepository.save(item);

            BigDecimal itemTotal = BigDecimal.valueOf(tier.getPrice())
                    .multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }

        booking.setTotalAmount(totalAmount);
        Booking saved = bookingRepository.save(booking);

        Booking withItems = bookingRepository.findWithItemsById(saved.getId())
                .orElseThrow();
        return BookingMapper.mapToResponse(withItems);
    }

    @Override
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findWithItemsById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found: " + id));
        return BookingMapper.mapToResponse(booking);
    }

    @Override
    public List<BookingSummaryResponse> getMyBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(BookingMapper::mapToSummaryResponse)
                .toList();
    }

    // ─── PUT /api/bookings/{id}/cancel ────────────────────────────────────

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findWithItemsById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending bookings can be cancelled. Current status: " + booking.getStatus());
        }

        for (BookingItem item : booking.getItems()) {
            TicketTier tier = ticketTierRepository.findByIdForUpdate(item.getTicketTierId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Ticket tier not found: " + item.getTicketTierId()));
            tier.setAvailableQuantity(tier.getAvailableQuantity() + item.getQuantity());
            ticketTierRepository.save(tier);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);
        return BookingMapper.mapToResponse(saved);
    }

    // ─── PUT /api/bookings/{id}/expire ─────────────────────────────────────

    @Override
    @Transactional
    public void expireBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found: " + bookingId));

        if (booking.getStatus() == BookingStatus.PENDING) {
            for (BookingItem item : booking.getItems()) {
                TicketTier tier = ticketTierRepository.findByIdForUpdate(item.getTicketTierId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Ticket tier not found: " + item.getTicketTierId()));
                tier.setAvailableQuantity(tier.getAvailableQuantity() + item.getQuantity());
                ticketTierRepository.save(tier);
            }
            booking.setStatus(BookingStatus.EXPIRED);
            bookingRepository.save(booking);
        }
    }
}
