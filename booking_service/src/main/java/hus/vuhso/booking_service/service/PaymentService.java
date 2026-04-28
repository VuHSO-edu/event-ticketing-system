package hus.vuhso.booking_service.service;

import hus.vuhso.booking_service.dto.request.PaymentConfirmationRequest;
import hus.vuhso.booking_service.dto.response.PaymentResponse;

public interface PaymentService {

    PaymentResponse confirmPayment(Long bookingId, PaymentConfirmationRequest request);

    PaymentResponse getPaymentStatus(Long bookingId);
}
