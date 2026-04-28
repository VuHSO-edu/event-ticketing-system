package hus.vuhso.booking_service.controller;

import hus.vuhso.booking_service.dto.request.PaymentConfirmationRequest;
import hus.vuhso.booking_service.dto.response.PaymentResponse;
import hus.vuhso.booking_service.service.PaymentService;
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

@Tag(name = "Payments", description = "API for processing and confirming payments")
@RestController
@RequestMapping(ApiPaths.PAYMENTS)
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Confirm payment", description = "Confirms payment for a booking. Marks booking as PAID if transaction is successful.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment confirmed", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request or booking expired", content = @Content),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content),
            @ApiResponse(responseCode = "409", description = "Booking not in PENDING status", content = @Content)
    })
    @PostMapping("/confirm")
    @ResponseStatus(HttpStatus.OK)
    public BaseResponse<PaymentResponse> confirmPayment(
            @Parameter(description = "Booking ID", required = true, example = "1") @RequestParam Long bookingId,
            @Valid @RequestBody PaymentConfirmationRequest request) {
        return BaseResponse.success("Payment confirmed successfully", paymentService.confirmPayment(bookingId, request));
    }

    @Operation(summary = "Get payment status", description = "Returns the payment status of a booking.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Payment status retrieved", content = @Content(schema = @Schema(implementation = BaseResponse.class))),
            @ApiResponse(responseCode = "404", description = "Booking not found", content = @Content)
    })
    @GetMapping("/status/{bookingId}")
    public BaseResponse<PaymentResponse> getPaymentStatus(
            @Parameter(description = "Booking ID", required = true, example = "1") @PathVariable Long bookingId) {
        return BaseResponse.success(paymentService.getPaymentStatus(bookingId));
    }
}
