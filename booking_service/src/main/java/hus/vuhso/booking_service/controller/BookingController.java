package hus.vuhso.booking_service.controller;

import hus.vuhso.booking_service.dto.kafka.BookingMessage;
import hus.vuhso.booking_service.dto.request.BookingRequest;
import hus.vuhso.booking_service.dto.response.BookingResponse;
import hus.vuhso.booking_service.dto.response.BookingStatusResponse;
import hus.vuhso.booking_service.dto.response.BookingSummaryResponse;
import hus.vuhso.booking_service.entity.role.BookingStatus;
import hus.vuhso.booking_service.exception.DuplicateBookingException;
import hus.vuhso.booking_service.kafka.BookingProducer;
import hus.vuhso.booking_service.service.BookingService;
import hus.vuhso.booking_service.service.IdempotencyService;
import hus.vuhso.booking_service.util.ApiPaths;
import hus.vuhso.booking_service.util.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Tag(name = "Bookings", description = "Kafka-based async booking API with idempotency support")
@RestController
@RequestMapping(ApiPaths.BOOKINGS)
@RequiredArgsConstructor
@Slf4j
public class BookingController {

    private final BookingService bookingService;
    private final BookingProducer bookingProducer;
    private final IdempotencyService idempotencyService;

    @Operation(summary = "Create a booking (async via Kafka)",
            description = """
                    Submits a booking request to Kafka for async processing.
                    Include `idempotencyKey` (UUID v4) to prevent duplicates.
                    If omitted, one is auto-generated.
                    Returns 202 Accepted immediately.
                    Poll GET /bookings/{idempotencyKey}/status for result.
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Booking accepted"),
            @ApiResponse(responseCode = "409", description = "Duplicate idempotency key"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public BaseResponse<BookingResponse> createBooking(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody BookingRequest request) {

        String idempotencyKey = request.getIdempotencyKey() != null
                ? request.getIdempotencyKey()
                : UUID.randomUUID().toString();

        if (idempotencyService.isDuplicate(idempotencyKey)) {
            throw new DuplicateBookingException(
                    "Duplicate request. Idempotency key already used: " + idempotencyKey);
        }

        idempotencyService.markProcessing(idempotencyKey, userId);

        BookingMessage message = BookingMessage.from(request, userId, idempotencyKey);
        bookingProducer.send(message);

        BookingResponse response = BookingResponse.builder()
                .id(0L)
                .userId(userId)
                .eventId(request.getEventId())
                .status(BookingStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .idempotencyKey(idempotencyKey)
                .build();

        log.info("Booking submitted: idempotencyKey={}, userId={}, eventId={}",
                idempotencyKey, userId, request.getEventId());

        return BaseResponse.success(
                "Booking submitted. Track: /booking/v1/bookings/" + idempotencyKey + "/status",
                response);
    }

    @Operation(summary = "Get booking status by idempotency key")
    @GetMapping("/{idempotencyKey}/status")
    public BaseResponse<BookingStatusResponse> getBookingStatus(
            @PathVariable String idempotencyKey) {
        return BaseResponse.success(idempotencyService.getStatus(idempotencyKey));
    }

    @Operation(summary = "Get booking detail")
    @GetMapping("/detail/{id}")
    public BaseResponse<BookingResponse> getBookingById(@PathVariable Long id) {
        return BaseResponse.success(bookingService.getBookingById(id));
    }

    @Operation(summary = "Get my booking history")
    @GetMapping("/my-bookings")
    public BaseResponse<List<BookingSummaryResponse>> getMyBookings(
            @RequestHeader("X-User-Id") Long userId) {
        return BaseResponse.success(bookingService.getMyBookings(userId));
    }

    @Operation(summary = "Cancel a booking")
    @PutMapping("/{id}/cancel")
    public BaseResponse<BookingResponse> cancelBooking(@PathVariable Long id) {
        return BaseResponse.success("Booking cancelled", bookingService.cancelBooking(id));
    }

    @Operation(summary = "Expire a booking")
    @PutMapping("/{id}/expire")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void expireBooking(@PathVariable Long id) {
        bookingService.expireBooking(id);
    }
}
