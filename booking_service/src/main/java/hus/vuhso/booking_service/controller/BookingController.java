package hus.vuhso.booking_service.controller;

import hus.vuhso.booking_service.dto.request.BookingRequest;
import hus.vuhso.booking_service.dto.response.BookingResponse;
import hus.vuhso.booking_service.dto.response.BookingSummaryResponse;
import hus.vuhso.booking_service.service.BookingService;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Bookings", description = "API for creating and viewing ticket bookings")
@RestController
@RequestMapping(ApiPaths.BOOKINGS)
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @Operation(summary = "Create a booking", description = "Starts the booking process for one or more ticket tiers. " +
            "Uses pessimistic locking to prevent overselling under concurrency. " +
            "Booking expires in 10 minutes if not paid.\n\n" +
            "`X-User-Id` header is injected by the API Gateway after authentication — do not send from client.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Booking created with PENDING status", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Ticket tier not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Not enough tickets available", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<BookingResponse> createBooking(
            @Parameter(description = "User ID injected by API Gateway from JWT token", required = true, example = "42") @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody BookingRequest request) {
        return BaseResponse.success("Booking created successfully",
                bookingService.createBooking(userId, request));
    }

    @Operation(summary = "Get booking detail", description = "Returns full booking details including all ticket items. "
            +
            "Uses JOIN fetch to avoid N+1 query.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking found", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content)
    })
    @GetMapping("/{id}")
    public BaseResponse<BookingResponse> getBookingById(
            @Parameter(description = "Booking ID", required = true, example = "1") @PathVariable Long id) {
        return BaseResponse.success(bookingService.getBookingById(id));
    }

    @Operation(summary = "Get my booking history", description = "Returns all bookings for the currently authenticated user, sorted newest first. "
            +
            "`X-User-Id` is extracted from the JWT by the API Gateway — never sent directly from the client.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of user bookings", content = @Content(schema = @Schema(implementation = BaseResponse.class)))
    })
    @GetMapping("/my-bookings")
    public BaseResponse<List<BookingSummaryResponse>> getMyBookings(
            @Parameter(description = "User ID injected by API Gateway", required = true, example = "42") @RequestHeader("X-User-Id") Long userId) {
        return BaseResponse.success(bookingService.getMyBookings(userId));
    }

    @Operation(summary = "Cancel a booking", description = "Cancels a PENDING booking and restores ticket quantities. Requires authentication.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Booking cancelled successfully", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Booking cannot be cancelled (not pending)", content = @Content)
    })
    @PutMapping("/{id}/cancel")
    public BaseResponse<BookingResponse> cancelBooking(
            @Parameter(description = "Booking ID", required = true) @PathVariable Long id) {
        return BaseResponse.success("Booking cancelled successfully", bookingService.cancelBooking(id));
    }

    @Operation(summary = "Expire a booking", description = "Marks an expired PENDING booking as EXPIRED and restores tickets. Called by scheduler.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Booking expired", content = @Content),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content)
    })
    @PutMapping("/{id}/expire")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void expireBooking(
            @Parameter(description = "Booking ID", required = true) @PathVariable Long id) {
        bookingService.expireBooking(id);
    }
}
